package com.library.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.BusinessException;
import com.library.common.Constants;
import com.library.dto.CommentDTO;
import com.library.dto.ReplyDTO;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.Comment;
import com.library.entity.User;
import com.library.mapper.BookMapper;
import com.library.mapper.BorrowRecordMapper;
import com.library.mapper.CommentMapper;
import com.library.mapper.UserMapper;
import com.library.service.ICommentService;
import com.library.vo.CommentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements ICommentService {
    
    @Autowired
    private CommentMapper commentMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private BookMapper bookMapper;
    
    @Autowired
    private BorrowRecordMapper borrowRecordMapper;
    
    @Transactional
    @Override
    public void addComment(Long userId, Long bookId, CommentDTO dto) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        
        // 检查用户是否借阅过该图书
        Long borrowCount = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getUserId, userId)
                .eq(BorrowRecord::getBookId, bookId)
                .eq(BorrowRecord::getStatus, Constants.BORROW_STATUS_RETURNED));
        
        if (borrowCount == 0) {
            throw new BusinessException("只有借阅过的图书才能评论");
        }
        
        // 检查是否已评论过
        Comment existComment = commentMapper.selectOne(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getUserId, userId)
                .eq(Comment::getBookId, bookId)
                .eq(Comment::getParentId, 0));
        
        if (existComment != null) {
            throw new BusinessException("您已评论过该图书");
        }
        
        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setBookId(bookId);
        comment.setParentId(0L);
        comment.setContent(dto.getContent());
        comment.setRating(dto.getRating());
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUpdatedAt(LocalDateTime.now());
        
        commentMapper.insert(comment);
        
        // 更新图书评分
        updateBookRating(bookId);
    }
    
    @Transactional
    @Override
    public void replyComment(Long userId, Long commentId, ReplyDTO dto) {
        Comment parentComment = commentMapper.selectById(commentId);
        if (parentComment == null) {
            throw new BusinessException("评论不存在");
        }
        
        Comment reply = new Comment();
        reply.setUserId(userId);
        reply.setBookId(parentComment.getBookId());
        reply.setParentId(commentId);
        reply.setContent(dto.getContent());
        reply.setCreatedAt(LocalDateTime.now());
        reply.setUpdatedAt(LocalDateTime.now());
        
        commentMapper.insert(reply);
    }
    
    @Transactional
    @Override
    public void deleteComment(Long commentId, Long userId, String role) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        
        // 非管理员只能删除自己的评论
        if (!Constants.ROLE_ADMIN.equals(role) && !comment.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此评论");
        }
        
        // 如果是主评论，删除所有回复
        if (comment.getParentId() == 0) {
            commentMapper.delete(new LambdaQueryWrapper<Comment>()
                    .eq(Comment::getParentId, commentId));
            
            // 更新图书评分
            commentMapper.deleteById(commentId);
            updateBookRating(comment.getBookId());
        } else {
            commentMapper.deleteById(commentId);
        }
    }
    
    @Override
    public IPage<CommentVO> getBookComments(Long bookId, Integer page, Integer size) {
        Page<Comment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getBookId, bookId);
        wrapper.eq(Comment::getParentId, 0);
        wrapper.orderByDesc(Comment::getCreatedAt);
        
        IPage<Comment> commentPage = commentMapper.selectPage(pageParam, wrapper);
        
        return commentPage.convert(comment -> {
            CommentVO vo = convertToVO(comment);
            
            // 加载回复
            List<Comment> replies = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                    .eq(Comment::getParentId, comment.getId())
                    .orderByAsc(Comment::getCreatedAt));
            
            vo.setReplies(replies.stream().map(this::convertToVO).collect(Collectors.toList()));
            
            return vo;
        });
    }
    
    @Override
    public IPage<CommentVO> getAllComments(Integer page, Integer size, Long bookId, Long userId) {
        Page<Comment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        
        if (bookId != null) {
            wrapper.eq(Comment::getBookId, bookId);
        }
        
        if (userId != null) {
            wrapper.eq(Comment::getUserId, userId);
        }
        
        wrapper.orderByDesc(Comment::getCreatedAt);
        IPage<Comment> commentPage = commentMapper.selectPage(pageParam, wrapper);
        
        return commentPage.convert(this::convertToVO);
    }
    
    private void updateBookRating(Long bookId) {
        List<Comment> comments = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getBookId, bookId)
                .eq(Comment::getParentId, 0)
                .isNotNull(Comment::getRating));
        
        if (comments.isEmpty()) {
            Book book = bookMapper.selectById(bookId);
            book.setRating(BigDecimal.ZERO);
            book.setUpdatedAt(LocalDateTime.now());
            bookMapper.updateById(book);
            return;
        }
        
        double avgRating = comments.stream()
                .mapToInt(Comment::getRating)
                .average()
                .orElse(0.0);
        
        Book book = bookMapper.selectById(bookId);
        book.setRating(BigDecimal.valueOf(avgRating).setScale(2, RoundingMode.HALF_UP));
        book.setUpdatedAt(LocalDateTime.now());
        bookMapper.updateById(book);
    }
    
    private CommentVO convertToVO(Comment comment) {
        CommentVO vo = new CommentVO();
        BeanUtil.copyProperties(comment, vo);
        
        User user = userMapper.selectById(comment.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setUserAvatar(user.getAvatar());
        }
        
        return vo;
    }
}


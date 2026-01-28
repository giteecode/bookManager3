package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.dto.CommentDTO;
import com.library.dto.ReplyDTO;
import com.library.vo.CommentVO;

/**
 * 评论服务接口
 */
public interface ICommentService {
    
    /**
     * 添加评论
     */
    void addComment(Long userId, Long bookId, CommentDTO dto);
    
    /**
     * 回复评论
     */
    void replyComment(Long userId, Long commentId, ReplyDTO dto);
    
    /**
     * 删除评论
     */
    void deleteComment(Long commentId, Long userId, String role);
    
    /**
     * 获取图书评论列表
     */
    IPage<CommentVO> getBookComments(Long bookId, Integer page, Integer size);
    
    /**
     * 获取所有评论（管理员）
     */
    IPage<CommentVO> getAllComments(Integer page, Integer size, Long bookId, Long userId);
}


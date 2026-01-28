package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.common.Result;
import com.library.dto.CommentDTO;
import com.library.dto.ReplyDTO;
import com.library.service.ICommentService;
import com.library.vo.CommentVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books/{bookId}/comments")
public class CommentController {
    
    @Autowired
    private ICommentService commentService;
    
    @GetMapping
    public Result<IPage<CommentVO>> getBookComments(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(commentService.getBookComments(bookId, page, size));
    }
    
    @PostMapping
    public Result<Void> addComment(@PathVariable Long bookId, @Valid @RequestBody CommentDTO dto, 
                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        commentService.addComment(userId, bookId, dto);
        return Result.success();
    }
}


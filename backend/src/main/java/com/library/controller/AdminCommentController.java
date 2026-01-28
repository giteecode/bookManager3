package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.common.Result;
import com.library.service.ICommentService;
import com.library.vo.CommentVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/comments")
public class AdminCommentController {
    
    @Autowired
    private ICommentService commentService;
    
    @GetMapping
    public Result<IPage<CommentVO>> getAllComments(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) Long userId) {
        return Result.success(commentService.getAllComments(page, size, bookId, userId));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteComment(@PathVariable Long id, HttpServletRequest request) {
        Long adminId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        commentService.deleteComment(id, adminId, role);
        return Result.success();
    }
}


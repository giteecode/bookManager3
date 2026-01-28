package com.library.controller;

import com.library.common.Result;
import com.library.dto.ReplyDTO;
import com.library.service.ICommentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments")
public class CommentReplyController {
    
    @Autowired
    private ICommentService commentService;
    
    @PostMapping("/{id}/reply")
    public Result<Void> replyComment(@PathVariable Long id, @Valid @RequestBody ReplyDTO dto, 
                                      HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        commentService.replyComment(userId, id, dto);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteComment(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        commentService.deleteComment(id, userId, role);
        return Result.success();
    }
}


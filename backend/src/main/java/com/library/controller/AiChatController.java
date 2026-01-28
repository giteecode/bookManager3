package com.library.controller;

import com.library.common.Result;
import com.library.entity.AiChatHistory;
import com.library.service.IAiChatService;
import com.library.util.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/ai/chat")
@RequiredArgsConstructor
public class AiChatController {
    private final IAiChatService aiChatService;
    
    /**
     * 发送消息
     */
    @PostMapping("/send")
    public Result<String> sendMessage(@RequestBody ChatRequest chatRequest, HttpServletRequest request) {
        Long userId = JwtUtil.getUserIdFromRequest(request);
        String response = aiChatService.chat(userId, chatRequest.getMessage());
        return Result.success(response);
    }
    
    /**
     * 获取对话历史
     */
    @GetMapping("/history")
    public Result<List<AiChatHistory>> getHistory(
            @RequestParam(required = false, defaultValue = "50") Integer limit,
            HttpServletRequest request) {
        Long userId = JwtUtil.getUserIdFromRequest(request);
        List<AiChatHistory> history = aiChatService.getChatHistory(userId, limit);
        return Result.success(history);
    }
    
    /**
     * 清空对话历史
     */
    @DeleteMapping("/history")
    public Result<Void> clearHistory(HttpServletRequest request) {
        Long userId = JwtUtil.getUserIdFromRequest(request);
        aiChatService.clearHistory(userId);
        return Result.success();
    }
    
    @Data
    public static class ChatRequest {
        private String message;
    }
}


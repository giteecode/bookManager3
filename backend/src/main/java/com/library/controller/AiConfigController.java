package com.library.controller;

import com.library.common.Result;
import com.library.entity.AiConfig;
import com.library.service.IAiConfigService;
import com.library.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/ai/config")
@RequiredArgsConstructor
public class AiConfigController {
    private final IAiConfigService aiConfigService;
    
    /**
     * 获取AI配置
     */
    @GetMapping
    public Result<AiConfig> getConfig(HttpServletRequest request) {
        Long userId = JwtUtil.getUserIdFromRequest(request);
        AiConfig config = aiConfigService.getUserConfig(userId);
        // 脱敏处理，不返回完整API Key
        if (config != null && config.getApiKey() != null) {
            String apiKey = config.getApiKey();
            if (apiKey.length() > 8) {
                config.setApiKey(apiKey.substring(0, 4) + "****" + apiKey.substring(apiKey.length() - 4));
            }
        }
        return Result.success(config);
    }
    
    /**
     * 保存或更新AI配置
     */
    @PostMapping
    public Result<Void> saveConfig(@RequestBody AiConfig config, HttpServletRequest request) {
        Long userId = JwtUtil.getUserIdFromRequest(request);
        aiConfigService.saveOrUpdate(userId, config);
        return Result.success();
    }
    
    /**
     * 删除AI配置
     */
    @DeleteMapping
    public Result<Void> deleteConfig(HttpServletRequest request) {
        Long userId = JwtUtil.getUserIdFromRequest(request);
        aiConfigService.deleteConfig(userId);
        return Result.success();
    }
}


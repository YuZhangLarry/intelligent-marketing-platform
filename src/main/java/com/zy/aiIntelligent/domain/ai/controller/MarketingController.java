package com.zy.aiIntelligent.domain.ai.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.zy.aiIntelligent.domain.ai.services.MarketingService;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 营销策略控制器
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@RestController
@RequestMapping("/api/marketing")
@RequiredArgsConstructor
public class MarketingController {

    private final MarketingService marketingService;

    /**
     * 生成智能营销策略（异步）
     *
     * @param request 请求参数
     * @return 任务ID
     */
    @PostMapping("/generate")
    @SaCheckLogin
    public Result<Map<String, Object>> generateStrategy(@RequestBody MarketingRequest request) {
        try {
            String taskId = marketingService.generateStrategyAsync(request.getInput());

            Map<String, Object> result = new HashMap<>();
            result.put("taskId", taskId);
            result.put("message", "营销策略生成中，请稍后查询结果");

            return Result.success(result);

        } catch (Exception e) {
            log.error("启动营销策略生成失败", e);
            return Result.error("启动失败: " + e.getMessage());
        }
    }

    /**
     * 查询营销策略生成结果
     *
     * @param taskId 任务ID
     * @return 生成结果
     */
    @GetMapping("/result/{taskId}")
    @SaCheckLogin
    public Result<Map<String, Object>> getResult(@PathVariable String taskId) {
        try {
            Map<String, Object> result = marketingService.getTaskResult(taskId);
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("查询任务结果失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 同步生成营销策略（用于测试）
     *
     * @param request 请求参数
     * @return 生成结果
     */
    @PostMapping("/generate-sync")
    @SaCheckLogin
    public Result<Map<String, Object>> generateStrategySync(@RequestBody MarketingRequest request) {
        try {
            Map<String, Object> result = marketingService.generateStrategySync(request.getInput());
            return Result.success(result);
        } catch (Exception e) {
            log.error("营销策略生成失败", e);
            return Result.error("生成失败: " + e.getMessage());
        }
    }

    /**
     * 营销策略请求参数
     */
    @lombok.Data
    public static class MarketingRequest {
        /**
         * 用户输入的产品/公司等信息
         */
        private String input;
    }
}

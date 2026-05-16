package com.zy.aiIntelligent.domain.ai.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zy.aiIntelligent.domain.ai.entities.ChatBot;
import com.zy.aiIntelligent.domain.ai.service.ChatBotService;
import com.zy.aiIntelligent.shared.result.PageResult;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端 - AI对话机器人控制器
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/bot")
@RequiredArgsConstructor
@SaCheckLogin
public class AdminBotController {

    private final ChatBotService chatBotService;

    /**
     * 分页查询机器人列表
     *
     * @param page    页码
     * @param size    每页大小
     * @param keyword 搜索关键词
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<ChatBot>> pageBots(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        try {
            IPage<ChatBot> pageResult = chatBotService.pageBots(page, size, keyword);
            return Result.success(PageResult.of(pageResult));
        } catch (Exception e) {
            log.error("分页查询机器人列表失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有机器人列表
     *
     * @return 机器人列表
     */
    @GetMapping("/list")
    public Result<List<ChatBot>> listAll() {
        try {
            List<ChatBot> list = chatBotService.listAll();
            return Result.success(list);
        } catch (Exception e) {
            log.error("获取机器人列表失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID获取机器人详情
     *
     * @param id 机器人ID
     * @return 机器人详情
     */
    @GetMapping("/{id}")
    public Result<ChatBot> getById(@PathVariable Long id) {
        try {
            ChatBot bot = chatBotService.getById(id);
            if (bot == null) {
                return Result.error("机器人不存在");
            }
            return Result.success(bot);
        } catch (Exception e) {
            log.error("获取机器人详情失败，id: {}", id, e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 创建机器人
     *
     * @param bot 机器人实体
     * @return 创建的机器人
     */
    @PostMapping
    public Result<ChatBot> create(@RequestBody ChatBot bot) {
        try {
            ChatBot created = chatBotService.create(bot);
            return Result.success(created);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("创建机器人失败", e);
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    /**
     * 更新机器人
     *
     * @param id  机器人ID
     * @param bot 机器人实体
     * @return 更新后的机器人
     */
    @PutMapping("/{id}")
    public Result<ChatBot> update(@PathVariable Long id, @RequestBody ChatBot bot) {
        try {
            ChatBot updated = chatBotService.update(id, bot);
            return Result.success(updated);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("更新机器人失败，id: {}", id, e);
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除机器人
     *
     * @param id 机器人ID
     * @return 成功响应
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            chatBotService.delete(id);
            return Result.success();
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("删除机器人失败，id: {}", id, e);
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 切换机器人状态
     *
     * @param id 机器人ID
     * @return 成功响应
     */
    @PutMapping("/{id}/toggle-status")
    public Result<Void> toggleStatus(@PathVariable Long id) {
        try {
            chatBotService.toggleStatus(id);
            return Result.success();
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("切换机器人状态失败，id: {}", id, e);
            return Result.error("操作失败: " + e.getMessage());
        }
    }
}

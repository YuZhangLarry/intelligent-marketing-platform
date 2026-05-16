package com.zy.aiIntelligent.domain.content.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zy.aiIntelligent.domain.content.entities.Article;
import com.zy.aiIntelligent.domain.content.service.ArticleService;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/admin/article")
@RequiredArgsConstructor
@SaCheckRole("ROLE_ADMIN")
public class AdminArticleController {

    private final ArticleService articleService;

    @GetMapping("/page")
    public Result<IPage<Article>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer type) {
        return Result.success(articleService.page(page, size, keyword, type));
    }

    @GetMapping("/{id}")
    public Result<Article> getById(@PathVariable Long id) {
        return Result.success(articleService.getById(id));
    }

    @PostMapping
    public Result<Article> create(@RequestBody Article article) {
        return Result.success(articleService.create(article));
    }

    @PutMapping
    public Result<Article> update(@RequestBody Article article) {
        return Result.success(articleService.update(article));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        articleService.delete(id);
        return Result.success();
    }
}

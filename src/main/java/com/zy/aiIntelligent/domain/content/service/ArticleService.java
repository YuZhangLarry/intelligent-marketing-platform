package com.zy.aiIntelligent.domain.content.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.content.entities.Article;
import com.zy.aiIntelligent.domain.content.mapper.ArticleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleMapper articleMapper;

    public IPage<Article> page(int page, int size, String keyword, Integer type) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getDeleted, false);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(Article::getTitle, keyword);
        }
        if (type != null) {
            wrapper.eq(Article::getType, type);
        }
        wrapper.orderByDesc(Article::getCreatedAt);
        return articleMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public Article getById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null || article.getDeleted()) {
            throw new IllegalArgumentException("文章不存在");
        }
        return article;
    }

    @Transactional(rollbackFor = Exception.class)
    public Article create(Article article) {
        articleMapper.insert(article);
        log.info("创建文章成功，id: {}", article.getId());
        return article;
    }

    @Transactional(rollbackFor = Exception.class)
    public Article update(Article article) {
        if (articleMapper.selectById(article.getId()) == null) {
            throw new IllegalArgumentException("文章不存在");
        }
        articleMapper.updateById(article);
        log.info("更新文章成功，id: {}", article.getId());
        return article;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (articleMapper.selectById(id) == null) {
            throw new IllegalArgumentException("文章不存在");
        }
        articleMapper.deleteById(id);
        log.info("删除文章成功，id: {}", id);
    }
}

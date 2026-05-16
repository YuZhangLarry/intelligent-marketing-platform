package com.zy.aiIntelligent.domain.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.product.entities.Product;
import com.zy.aiIntelligent.domain.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;

    public IPage<Product> page(int page, int size, String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getDeleted, false);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(Product::getName, keyword);
        }
        wrapper.orderByDesc(Product::getSortOrder).orderByDesc(Product::getCreatedAt);
        return productMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public List<Product> listAll() {
        return productMapper.selectList(
            new LambdaQueryWrapper<Product>().eq(Product::getDeleted, false)
                .orderByDesc(Product::getSortOrder)
        );
    }

    public Product getById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || product.getDeleted()) {
            throw new IllegalArgumentException("商品不存在");
        }
        return product;
    }

    @Transactional(rollbackFor = Exception.class)
    public Product create(Product product) {
        productMapper.insert(product);
        log.info("创建商品成功，id: {}", product.getId());
        return product;
    }

    @Transactional(rollbackFor = Exception.class)
    public Product update(Product product) {
        Product exist = productMapper.selectById(product.getId());
        if (exist == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        productMapper.updateById(product);
        log.info("更新商品成功，id: {}", product.getId());
        return product;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (productMapper.selectById(id) == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        productMapper.deleteById(id);
        log.info("删除商品成功，id: {}", id);
    }
}

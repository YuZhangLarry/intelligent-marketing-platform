package com.zy.aiIntelligent.shared.result;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 分页结果封装类
 *
 * @param <T> 数据类型
 * @author AI Assistant
 * @since 2026-02-22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> {

    /**
     * 数据列表
     */
    private List<T> records;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 当前页码
     */
    private Integer page;

    /**
     * 每页大小
     */
    private Integer size;

    /**
     * 总页数
     */
    public Integer getTotalPages() {
        return size != null && size > 0 ? (int) Math.ceil((double) total / size) : 0;
    }

    /**
     * 创建分页结果
     *
     * @param records 数据列表
     * @param total   总记录数
     * @param page    当前页码
     * @param size    每页大小
     * @param <T>     数据类型
     * @return 分页结果
     */
    public static <T> PageResult<T> of(List<T> records, Long total, Integer page, Integer size) {
        return new PageResult<>(records, total, page, size);
    }

    /**
     * 创建空的分页结果
     *
     * @param page 当前页码
     * @param size 每页大小
     * @param <T>  数据类型
     * @return 空的分页结果
     */
    public static <T> PageResult<T> empty(Integer page, Integer size) {
        return new PageResult<>(new ArrayList<>(), 0L, page, size);
    }

    /**
     * 从MyBatis-Plus的IPage创建分页结果
     *
     * @param iPage MyBatis-Plus分页结果
     * @param <T>   数据类型
     * @return 分页结果
     */
    public static <T> PageResult<T> of(IPage<T> iPage) {
        return new PageResult<>(iPage.getRecords(), iPage.getTotal(), (int) iPage.getCurrent(), (int) iPage.getSize());
    }
}

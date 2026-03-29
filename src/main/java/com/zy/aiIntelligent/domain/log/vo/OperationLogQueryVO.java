package com.zy.aiIntelligent.domain.log.vo;

import lombok.Data;

@Data
public class OperationLogQueryVO {
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 用户名
     */
    private String username;
    /**
     * 模块
     */
    private String module;
    /**
     * 操作类型
     */
    private String operationType;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 开始时间
     */
    private String startTime;
    /**
     * 结束时间
     */
    private String endTime;
    /**
     * 页码
     */
    private Integer pageNum = 1;
    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}

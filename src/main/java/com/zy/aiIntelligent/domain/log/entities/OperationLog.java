package com.zy.aiIntelligent.domain.log.entities;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体
 */
@Data
@TableName("operation_log")
public class OperationLog {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 操作用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 操作用户名
     */
    @TableField(value = "username")
    private String username;

    /**
     * 操作类型: LOGIN/LOGOUT/CREATE/UPDATE/DELETE
     */
    @TableField("operation_type")
    private String operationType;

    /**
     * 模块名
     */
    @TableField("module")
    private String module;

    /**
     * 操作描述
     */
    @TableField("description")
    private String description;

    /**
     * 请求方法: POST/PUT/DELETE
     */
    @TableField("request_method")
    private String requestMethod;

    /**
     * 请求URL
     */
    @TableField("request_url")
    private String requestUrl;

    /**
     * 请求参数(JSON,已脱敏)
     */
    @TableField("request_params")
    private String requestParams;

    /**
     * 返回数据(JSON,已脱敏)
     */
    @TableField("response_data")
    private String responseData;

    /**
     * 操作IP
     */
    @TableField("ip_address")
    private String ipAddress;

    /**
     * 用户代理
     */
    @TableField("user_agent")
    private String userAgent;

    /**
     * 状态: 1成功 0失败
     */
    @TableField("status")
    private Integer status;

    /**
     * 错误信息
     */
    @TableField("error_msg")
    private String errorMsg;

    /**
     * 执行时长(毫秒)
     */
    @TableField("execute_time")
    private Long executeTime;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}

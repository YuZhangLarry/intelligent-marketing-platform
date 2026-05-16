package com.zy.aiIntelligent.domain.log.entities;

import com.baomidou.mybatisplus.annotation.*;
import com.zy.aiIntelligent.domain.log.enums.LogType;
import com.zy.aiIntelligent.domain.log.enums.OperationType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统日志实体（统一登录日志和操作日志）
 */
@Data
@TableName("log")
public class Log {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 用户名
     */
    @TableField("username")
    private String username;

    /**
     * 日志类型: LOGIN/OPERATION
     */
    @TableField("log_type")
    private LogType logType;

    /**
     * 操作类型: LOGIN/LOGOUT/CREATE/UPDATE/DELETE
     */
    @TableField("operation_type")
    private OperationType operationType;

    /**
     * 登录类型（仅登录日志）: PASSWORD/SMS/EMAIL/WECHAT/SOCIAL
     */
    @TableField("login_type")
    private String loginType;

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
     * 请求方法
     */
    @TableField("request_method")
    private String requestMethod;

    /**
     * 请求URL
     */
    @TableField("request_url")
    private String requestUrl;

    /**
     * 请求参数（JSON）
     */
    @TableField("request_params")
    private String requestParams;

    /**
     * 响应数据（JSON）
     */
    @TableField("response_data")
    private String responseData;

    /**
     * IP地址
     */
    @TableField("ip_address")
    private String ipAddress;

    /**
     * 地理位置
     */
    @TableField("location")
    private String location;

    /**
     * 浏览器
     */
    @TableField("browser")
    private String browser;

    /**
     * 操作系统
     */
    @TableField("os")
    private String os;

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

    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}

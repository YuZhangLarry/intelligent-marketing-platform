package com.zy.aiIntelligent.domain.points.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.zy.aiIntelligent.domain.points.enums.PointsSource;
import com.zy.aiIntelligent.domain.points.enums.PointsType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分变动记录VO
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointsHistoryVO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 积分类型：1-收入，2-支出
     */
    private Integer type;

    /**
     * 积分类型描述
     */
    private String typeDesc;

    /**
     * 积分来源
     */
    private Integer source;

    /**
     * 积分来源描述
     */
    private String sourceDesc;

    /**
     * 变动积分数量
     */
    private BigDecimal amount;

    /**
     * 变动前余额
     */
    private BigDecimal beforeBalance;

    /**
     * 变动后余额
     */
    private BigDecimal afterBalance;

    /**
     * 关联业务ID
     */
    private String refId;

    /**
     * 关联业务类型
     */
    private String refType;

    /**
     * 备注说明
     */
    private String remark;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}

package com.zy.aiIntelligent.domain.content.entities;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("article")
public class Article {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("title")
    private String title;

    @TableField("content")
    private String content;

    @TableField("excerpt")
    private String excerpt;

    /** 类型：1-文章，2-教程，3-公告 */
    @TableField("type")
    private Integer type;

    @TableField("cover_image")
    private String coverImage;

    @TableField("views")
    @Builder.Default
    private Integer views = 0;

    @TableField("likes")
    @Builder.Default
    private Integer likes = 0;

    @TableField("comments")
    @Builder.Default
    private Integer comments = 0;

    @TableField("status")
    @Builder.Default
    private Integer status = 1;

    @Builder.Default
    @TableLogic
    private Boolean deleted = false;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}

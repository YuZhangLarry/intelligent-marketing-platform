-- AI资产管理模块数据库表结构
-- @author AI Assistant
-- @since 2026-02-22

-- ===========================
-- AI资产表
-- ===========================
DROP TABLE IF EXISTS `asset`;
CREATE TABLE `asset` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '资产ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `type` TINYINT NOT NULL COMMENT '资产类型：1-文本，2-图片，3-视频，4-音频',
    `title` VARCHAR(200) DEFAULT NULL COMMENT '资产标题',
    `content` TEXT COMMENT '资产内容/描述',
    `url` VARCHAR(500) DEFAULT NULL COMMENT '资产URL',
    `thumbnail_url` VARCHAR(500) DEFAULT NULL COMMENT '缩略图URL',
    `file_size` BIGINT DEFAULT NULL COMMENT '文件大小（字节）',
    `width` INT DEFAULT NULL COMMENT '宽度（图片/视频）',
    `height` INT DEFAULT NULL COMMENT '高度（图片/视频）',
    `duration` INT DEFAULT NULL COMMENT '时长（视频/音频，秒）',
    `generate_params` TEXT COMMENT '生成参数（JSON格式）',
    `model` VARCHAR(100) DEFAULT NULL COMMENT '使用的模型',
    `tokens_used` INT DEFAULT NULL COMMENT 'Token消耗量',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-生成中，1-已完成，2-失败，-1-已删除',
    `error_message` VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
    `task_id` VARCHAR(100) DEFAULT NULL COMMENT '任务ID',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_type` (`type`),
    KEY `idx_status` (`status`),
    KEY `idx_task_id` (`task_id`),
    KEY `idx_user_type` (`user_id`, `type`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI资产表';

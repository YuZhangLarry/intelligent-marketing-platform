-- 积分管理模块数据库表结构
-- @author AI Assistant
-- @since 2026-02-22

-- ===========================
-- 积分账户表
-- ===========================
DROP TABLE IF EXISTS `points`;
CREATE TABLE `points` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '积分ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `balance` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '当前积分余额',
    `total_income` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '累计获得积分',
    `total_expense` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '累计消费积分',
    `level` INT NOT NULL DEFAULT 1 COMMENT '当前等级',
    `experience` INT NOT NULL DEFAULT 0 COMMENT '当前经验值',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_balance` (`balance`),
    KEY `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='积分账户表';

-- ===========================
-- 积分变动记录表
-- ===========================
DROP TABLE IF EXISTS `points_history`;
CREATE TABLE `points_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `type` TINYINT NOT NULL COMMENT '积分类型：1-收入，2-支出',
    `source` INT NOT NULL COMMENT '积分来源',
    `amount` DECIMAL(10, 2) NOT NULL COMMENT '变动积分数量',
    `before_balance` DECIMAL(10, 2) NOT NULL COMMENT '变动前余额',
    `after_balance` DECIMAL(10, 2) NOT NULL COMMENT '变动后余额',
    `ref_id` VARCHAR(50) DEFAULT NULL COMMENT '关联业务ID',
    `ref_type` VARCHAR(50) DEFAULT NULL COMMENT '关联业务类型',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注说明',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_source` (`source`),
    KEY `idx_type` (`type`),
    KEY `idx_user_created` (`user_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='积分变动记录表';

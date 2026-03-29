-- ============================================
-- RBAC表结构更新脚本
-- 用于更新现有数据库表结构以匹配实体类
-- ============================================

SET NAMES utf8mb4;

-- ============================================
-- 1. 更新 permission 表结构
-- ============================================

-- 添加 component 字段（如果不存在）
ALTER TABLE `permission`
ADD COLUMN IF NOT EXISTS `component` varchar(200) NULL DEFAULT NULL COMMENT '组件路径'
AFTER `path`;

-- 添加 status 字段（如果不存在）
ALTER TABLE `permission`
ADD COLUMN IF NOT EXISTS `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用'
AFTER `sort_order`;

-- 添加 deleted_at 字段（如果不存在）
ALTER TABLE `permission`
ADD COLUMN IF NOT EXISTS `deleted_at` datetime(6) NULL DEFAULT NULL COMMENT '删除时间'
AFTER `updated_at`;


-- ============================================
-- 4. 检查并更新 deleted 字段类型为 tinyint(1)
-- ============================================

-- permission 表
ALTER TABLE `permission` MODIFY COLUMN `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除';

-- role 表
ALTER TABLE `role` MODIFY COLUMN `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除';

-- user 表
ALTER TABLE `user` MODIFY COLUMN `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除';

-- ============================================
-- 5. 添加必要的索引
-- ============================================

-- permission 表索引
ALTER TABLE `permission` ADD INDEX IF NOT EXISTS `idx_parent_id`(`parent_id` ASC) USING BTREE;
ALTER TABLE `permission` ADD INDEX IF NOT EXISTS `idx_permission_code`(`permission_code` ASC) USING BTREE;

-- role 表索引
ALTER TABLE `role` ADD INDEX IF NOT EXISTS `idx_role_code`(`role_code` ASC) USING BTREE;

-- user 表索引
ALTER TABLE `user` ADD INDEX IF NOT EXISTS `idx_email`(`email` ASC) USING BTREE;
ALTER TABLE `user` ADD INDEX IF NOT EXISTS `idx_phone`(`phone` ASC) USING BTREE;

SELECT 'RBAC表结构更新完成！' AS message;

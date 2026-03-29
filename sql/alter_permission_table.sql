-- ============================================
-- 更新 permission 表结构
-- 添加缺失的 component 和 status 字段
-- ============================================

ALTER TABLE `permission`
ADD COLUMN `component` varchar(200) NULL DEFAULT NULL COMMENT '组件路径'
AFTER `path`,
ADD COLUMN `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用'
AFTER `sort_order`;

SELECT 'permission 表结构更新完成！' AS message;

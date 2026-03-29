-- ========================================
-- RBAC权限管理系统数据库表结构 (精简版)
-- 作者: AI Assistant
-- 日期: 2026-01-30
-- 描述: 包含核心的用户、角色、权限管理及关联表结构
-- ========================================

-- ----------------------------------------
-- 用户表
-- ----------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `avatar` VARCHAR(500) COMMENT '头像URL',
    `status` INT NOT NULL DEFAULT 1 COMMENT '用户状态：1-正常，0-禁用，-1-锁定，-2-已删除',
    `dept_id` BIGINT COMMENT '部门ID',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    `last_login_at` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
    `remark` VARCHAR(500) COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_email` (`email`),
    KEY `idx_phone` (`phone`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_status` (`status`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ----------------------------------------
-- 角色表
-- ----------------------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `description` VARCHAR(200) COMMENT '角色描述',
    `sort_order` INT COMMENT '排序号',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    `remark` VARCHAR(500) COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`),
    KEY `idx_role_name` (`role_name`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- ----------------------------------------
-- 权限表
-- ----------------------------------------
DROP TABLE IF EXISTS `permission`;
CREATE TABLE `permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    `parent_id` BIGINT NOT NULL DEFAULT 0 COMMENT '父权限ID，0表示根节点',
    `permission_code` VARCHAR(100) NOT NULL COMMENT '权限编码',
    `permission_name` VARCHAR(50) NOT NULL COMMENT '权限名称',
    `permission_type` INT NOT NULL COMMENT '权限类型：1-菜单，2-按钮，3-接口，4-数据',
    `path` VARCHAR(200) COMMENT '权限路径（接口路径或菜单路径）',
    `perms` VARCHAR(100) COMMENT '权限标识（用于权限校验）',
    `icon` VARCHAR(100) COMMENT '图标',
    `sort_order` INT COMMENT '排序号',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    `remark` VARCHAR(500) COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_permission_type` (`permission_type`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- ----------------------------------------
-- 用户角色关联表
-- ----------------------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- ----------------------------------------
-- 角色权限关联表
-- ----------------------------------------
DROP TABLE IF EXISTS `role_permission`;
CREATE TABLE `role_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- ----------------------------------------
-- 初始化数据
-- ----------------------------------------

-- 插入默认管理员用户（密码：admin123，使用BCrypt加密）
INSERT INTO `user` (`username`, `password`, `nickname`, `real_name`, `email`, `phone`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', '管理员', 'admin@example.com', '13800138000', 1);

-- 插入测试用户（密码：123456，使用BCrypt加密）
INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `phone`, `status`) VALUES
('test', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '测试用户', 'test@example.com', '13800138001', 1);

-- 插入角色
INSERT INTO `role` (`role_code`, `role_name`, `description`, `sort_order`) VALUES
('ROLE_ADMIN', '超级管理员', '拥有系统所有权限', 1),
('ROLE_USER', '普通用户', '拥有基础权限', 2);

-- 插入权限
INSERT INTO `permission` (`parent_id`, `permission_code`, `permission_name`, `permission_type`, `path`, `perms`, `sort_order`) VALUES
(0, 'system', '系统管理', 1, '/system', NULL, 1),
(0, 'user', '用户管理', 1, '/user', NULL, 2),
(0, 'role', '角色管理', 1, '/role', NULL, 3),
(0, 'permission', '权限管理', 1, '/permission', NULL, 4),
(1, 'system:user', '用户管理', 2, '/system/user', 'system:user:list', 1),
(1, 'system:role', '角色管理', 2, '/system/role', 'system:role:list', 2),
(1, 'system:permission', '权限管理', 2, '/system/permission', 'system:permission:list', 3);

-- 分配用户角色
INSERT INTO `user_role` (`user_id`, `role_id`) VALUES
(1, 1), -- admin用户拥有超级管理员角色
(2, 2); -- test用户拥有普通用户角色

-- 分配角色权限
INSERT INTO `role_permission` (`role_id`, `permission_id`) VALUES
-- 超级管理员拥有所有权限
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7),
-- 普通用户拥有基础权限
(2, 1);

-- 输出创建完成信息
SELECT '精简版RBAC数据库表结构创建完成！' AS 'INFO';
SELECT '共创建了5张核心表：user, role, permission, user_role, role_permission' AS 'CORE_TABLES';
-- ========================================
-- RBAC权限管理系统数据库表结构 (增强版)
-- 作者: AI Assistant
-- 日期: 2026-01-30
-- 描述: 包含完整的用户、角色、权限管理及关联表结构
-- ========================================

-- ----------------------------------------
-- 角色表
-- ----------------------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `description` VARCHAR(200) COMMENT '角色描述',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    `remark` VARCHAR(500) COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`),
    KEY `idx_role_name` (`role_name`),
    KEY `idx_status` (`status`),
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
    `component` VARCHAR(200) COMMENT '前端组件路径',
    `redirect` VARCHAR(200) COMMENT '重定向路径',
    `is_external` TINYINT DEFAULT 0 COMMENT '是否外链：0-否，1-是',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    `remark` VARCHAR(500) COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_permission_type` (`permission_type`),
    KEY `idx_status` (`status`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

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
    `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    `birthday` DATE COMMENT '生日',
    `status` INT NOT NULL DEFAULT 1 COMMENT '用户状态：1-正常，0-禁用，-1-锁定，-2-已删除',
    `dept_id` BIGINT COMMENT '部门ID',
    `post_id` BIGINT COMMENT '岗位ID',
    `login_count` INT DEFAULT 0 COMMENT '登录次数',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
    `pwd_update_time` DATETIME DEFAULT NULL COMMENT '密码最后更新时间',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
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
-- 用户角色关联表
-- ----------------------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `assigned_by` BIGINT COMMENT '分配人ID',
    `assigned_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '分配时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_assigned_by` (`assigned_by`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- ----------------------------------------
-- 角色权限关联表
-- ----------------------------------------
DROP TABLE IF EXISTS `role_permission`;
CREATE TABLE `role_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    `assigned_by` BIGINT COMMENT '分配人ID',
    `assigned_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '分配时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_permission_id` (`permission_id`),
    KEY `idx_assigned_by` (`assigned_by`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- ----------------------------------------
-- 部门表 (用于组织架构)
-- ----------------------------------------
DROP TABLE IF EXISTS `department`;
CREATE TABLE `department` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    `parent_id` BIGINT NOT NULL DEFAULT 0 COMMENT '父部门ID，0表示根节点',
    `dept_code` VARCHAR(50) NOT NULL COMMENT '部门编码',
    `dept_name` VARCHAR(100) NOT NULL COMMENT '部门名称',
    `leader_id` BIGINT COMMENT '负责人ID',
    `contact_info` VARCHAR(200) COMMENT '联系方式',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    `remark` VARCHAR(500) COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dept_code` (`dept_code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_leader_id` (`leader_id`),
    KEY `idx_status` (`status`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';

-- ----------------------------------------
-- 岗位表 (用于组织架构)
-- ----------------------------------------
DROP TABLE IF EXISTS `position`;
CREATE TABLE `position` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
    `pos_code` VARCHAR(50) NOT NULL COMMENT '岗位编码',
    `pos_name` VARCHAR(100) NOT NULL COMMENT '岗位名称',
    `dept_id` BIGINT COMMENT '所属部门ID',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    `remark` VARCHAR(500) COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pos_code` (`pos_code`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_status` (`status`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='岗位表';

-- ----------------------------------------
-- 菜单表 (前端路由)
-- ----------------------------------------
DROP TABLE IF EXISTS `menu`;
CREATE TABLE `menu` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    `parent_id` BIGINT NOT NULL DEFAULT 0 COMMENT '父菜单ID，0表示根节点',
    `menu_code` VARCHAR(50) NOT NULL COMMENT '菜单编码',
    `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
    `path` VARCHAR(200) COMMENT '路由路径',
    `component` VARCHAR(200) COMMENT '组件路径',
    `redirect` VARCHAR(200) COMMENT '重定向路径',
    `icon` VARCHAR(100) COMMENT '菜单图标',
    `is_external` TINYINT DEFAULT 0 COMMENT '是否外链：0-否，1-是',
    `is_cache` TINYINT DEFAULT 0 COMMENT '是否缓存：0-否，1-是',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-显示，0-隐藏',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间',
    `remark` VARCHAR(500) COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_menu_code` (`menu_code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜单表';

-- ----------------------------------------
-- 初始化数据
-- ----------------------------------------

-- 插入默认管理员用户（密码：admin123，使用BCrypt加密）
INSERT INTO `user` (`username`, `password`, `nickname`, `real_name`, `email`, `phone`, `status`, `login_count`, `last_login_time`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', '管理员', 'admin@example.com', '13800138000', 1, 0, NULL);

-- 插入测试用户（密码：123456，使用BCrypt加密）
INSERT INTO `user` (`username`, `password`, `nickname`, `real_name`, `email`, `phone`, `status`, `login_count`, `last_login_time`) VALUES
('test', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '测试用户', '测试', 'test@example.com', '13800138001', 1, 0, NULL);

-- 插入角色
INSERT INTO `role` (`role_code`, `role_name`, `description`, `sort_order`, `status`) VALUES
('ROLE_ADMIN', '超级管理员', '拥有系统所有权限', 1, 1),
('ROLE_USER', '普通用户', '拥有基础权限', 2, 1),
('ROLE_OPERATOR', '运营人员', '拥有运营管理权限', 3, 1),
('ROLE_AUDITOR', '审计员', '拥有审计权限', 4, 1);

-- 插入权限
-- 系统管理模块
INSERT INTO `permission` (`parent_id`, `permission_code`, `permission_name`, `permission_type`, `path`, `perms`, `sort_order`, `status`) VALUES
(0, 'sys', '系统管理', 1, '/system', NULL, 1, 1),
(0, 'user', '用户管理', 1, '/user', NULL, 2, 1),
(0, 'role', '角色管理', 1, '/role', NULL, 3, 1),
(0, 'permission', '权限管理', 1, '/permission', NULL, 4, 1),
(0, 'dept', '部门管理', 1, '/dept', NULL, 5, 1),
(0, 'post', '岗位管理', 1, '/post', NULL, 6, 1),
(0, 'menu', '菜单管理', 1, '/menu', NULL, 7, 1),

-- 系统管理子权限
(1, 'system:user', '用户管理', 2, '/system/user', 'system:user:list', 1, 1),
(1, 'system:role', '角色管理', 2, '/system/role', 'system:role:list', 2, 1),
(1, 'system:permission', '权限管理', 2, '/system/permission', 'system:permission:list', 3, 1),
(1, 'system:dept', '部门管理', 2, '/system/dept', 'system:dept:list', 4, 1),
(1, 'system:post', '岗位管理', 2, '/system/post', 'system:post:list', 5, 1),
(1, 'system:menu', '菜单管理', 2, '/system/menu', 'system:menu:list', 6, 1),

-- 用户管理子权限
(2, 'user:view', '查看用户', 3, '/api/user/**', 'user:view', 1, 1),
(2, 'user:add', '新增用户', 3, '/api/user', 'user:add', 2, 1),
(2, 'user:edit', '编辑用户', 3, '/api/user/*', 'user:edit', 3, 1),
(2, 'user:delete', '删除用户', 3, '/api/user/*', 'user:delete', 4, 1),

-- 角色管理子权限
(3, 'role:view', '查看角色', 3, '/api/role/**', 'role:view', 1, 1),
(3, 'role:add', '新增角色', 3, '/api/role', 'role:add', 2, 1),
(3, 'role:edit', '编辑角色', 3, '/api/role/*', 'role:edit', 3, 1),
(3, 'role:delete', '删除角色', 3, '/api/role/*', 'role:delete', 4, 1),

-- 权限管理子权限
(4, 'permission:view', '查看权限', 3, '/api/permission/**', 'permission:view', 1, 1),
(4, 'permission:add', '新增权限', 3, '/api/permission', 'permission:add', 2, 1),
(4, 'permission:edit', '编辑权限', 3, '/api/permission/*', 'permission:edit', 3, 1),
(4, 'permission:delete', '删除权限', 3, '/api/permission/*', 'permission:delete', 4, 1);

-- 插入部门
INSERT INTO `department` (`dept_code`, `dept_name`, `sort_order`, `status`) VALUES
('ROOT', '总部', 1, 1),
('IT', '信息技术部', 2, 1),
('HR', '人力资源部', 3, 1),
('FINANCE', '财务部', 4, 1),
('MARKETING', '市场部', 5, 1);

-- 插入岗位
INSERT INTO `position` (`pos_code`, `pos_name`, `dept_id`, `sort_order`, `status`) VALUES
('ADMIN', '系统管理员', 1, 1, 1),
('DEV', '软件开发工程师', 2, 1, 1),
('HRMGR', '人事经理', 3, 1, 1),
('ACCT', '会计', 4, 1, 1);

-- 插入菜单
INSERT INTO `menu` (`parent_id`, `menu_code`, `menu_name`, `path`, `component`, `sort_order`, `status`) VALUES
(0, 'dashboard', '首页', '/', 'Layout', 1, 1),
(0, 'system', '系统管理', '/system', 'Layout', 2, 1),
(0, 'user', '用户管理', '/user', 'Layout', 3, 1),
(0, 'role', '角色管理', '/role', 'Layout', 4, 1),
(0, 'permission', '权限管理', '/permission', 'Layout', 5, 1),
(0, 'dept', '部门管理', '/dept', 'Layout', 6, 1),
(0, 'post', '岗位管理', '/post', 'Layout', 7, 1),

-- 系统管理子菜单
(2, 'system-user', '用户管理', 'user/index', 'system/user/index', 1, 1),
(2, 'system-role', '角色管理', 'role/index', 'system/role/index', 2, 1),
(2, 'system-permission', '权限管理', 'permission/index', 'system/permission/index', 3, 1),
(2, 'system-dept', '部门管理', 'dept/index', 'system/dept/index', 4, 1),
(2, 'system-post', '岗位管理', 'post/index', 'system/post/index', 5, 1);

-- 分配用户角色
INSERT INTO `user_role` (`user_id`, `role_id`, `assigned_by`) VALUES
(1, 1, 1), -- admin用户拥有超级管理员角色
(2, 2, 1); -- test用户拥有普通用户角色

-- 分配角色权限
-- 超级管理员拥有所有权限
INSERT INTO `role_permission` (`role_id`, `permission_id`, `assigned_by`) VALUES
-- 超级管理员拥有所有权限
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7),
(1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13),
(1, 14), (1, 15), (1, 16), (1, 17), (1, 18),
(1, 19), (1, 20), (1, 21), (1, 22), (1, 23),
(1, 24), (1, 25), (1, 26), (1, 27), (1, 28);

-- 普通用户只拥有基础权限
INSERT INTO `role_permission` (`role_id`, `permission_id`, `assigned_by`) VALUES
(2, 1), (2, 14); -- 普通用户只拥有系统管理和用户查看权限

-- ----------------------------------------
-- 创建索引以提高查询性能
-- ----------------------------------------
CREATE INDEX idx_user_username_password_status ON `user` (`username`, `password`, `status`);
CREATE INDEX idx_user_role_user_id_role_id ON `user_role` (`user_id`, `role_id`);
CREATE INDEX idx_role_permission_role_id_permission_id ON `role_permission` (`role_id`, `permission_id`);

-- ----------------------------------------
-- 触发器：更新用户登录信息
-- ----------------------------------------
DELIMITER $$

-- 更新用户登录次数和登录时间的触发器
DROP TRIGGER IF EXISTS update_user_login_info$$
CREATE TRIGGER update_user_login_info 
AFTER UPDATE ON `user`
FOR EACH ROW
BEGIN
    IF NEW.last_login_time IS NOT NULL AND NEW.last_login_time != OLD.last_login_time THEN
        UPDATE `user` SET login_count = login_count + 1 WHERE id = NEW.id;
    END IF;
END$$

DELIMITER ;

-- ----------------------------------------
-- 存储过程：批量分配权限给角色
-- ----------------------------------------
DELIMITER $$

DROP PROCEDURE IF EXISTS assign_permissions_to_role$$
CREATE PROCEDURE assign_permissions_to_role(
    IN role_id_param BIGINT,
    IN permission_ids TEXT,
    IN assigned_by_param BIGINT
)
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE perm_id BIGINT;
    DECLARE cur CURSOR FOR 
        SELECT CAST(TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(permission_ids, ',', numbers.n), ',', -1)) AS UNSIGNED) AS perm_id
        FROM (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 
              UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10
              UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15
              UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20
              UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25
              UNION SELECT 26 UNION SELECT 27 UNION SELECT 28) numbers
        WHERE CHAR_LENGTH(permission_ids) - CHAR_LENGTH(REPLACE(permission_ids, ',', '')) >= numbers.n - 1;
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    OPEN cur;
    read_loop: LOOP
        FETCH cur INTO perm_id;
        IF done THEN
            LEAVE read_loop;
        END IF;
        
        INSERT IGNORE INTO role_permission (role_id, permission_id, assigned_by) 
        VALUES (role_id_param, perm_id, assigned_by_param);
    END LOOP;
    
    CLOSE cur;
END$$

DELIMITER ;

-- ----------------------------------------
-- 视图：用户角色权限汇总
-- ----------------------------------------
CREATE OR REPLACE VIEW view_user_permissions AS
SELECT 
    u.id AS user_id,
    u.username,
    u.nickname,
    r.role_code,
    r.role_name,
    p.permission_code,
    p.permission_name,
    p.permission_type,
    p.path,
    p.perms
FROM user u
JOIN user_role ur ON u.id = ur.user_id
JOIN role r ON ur.role_id = r.id
JOIN role_permission rp ON r.id = rp.role_id
JOIN permission p ON rp.permission_id = p.id
WHERE u.deleted = 0 AND r.deleted = 0 AND p.deleted = 0;

-- ----------------------------------------
-- 视图：角色权限树
-- ----------------------------------------
CREATE OR REPLACE VIEW view_role_permission_tree AS
SELECT 
    r.id AS role_id,
    r.role_code,
    r.role_name,
    p.id AS permission_id,
    p.parent_id,
    p.permission_code,
    p.permission_name,
    p.permission_type,
    p.path
FROM role r
JOIN role_permission rp ON r.id = rp.role_id
JOIN permission p ON rp.permission_id = p.id
WHERE r.deleted = 0 AND p.deleted = 0;

-- 输出创建完成信息
SELECT 'RBAC数据库表结构创建完成！' AS 'INFO';
SELECT '共创建了8张表：user, role, permission, user_role, role_permission, department, position, menu' AS 'TABLES_CREATED';
SELECT '创建了2个视图：view_user_permissions, view_role_permission_tree' AS 'VIEWS_CREATED';
SELECT '创建了1个存储过程：assign_permissions_to_role' AS 'PROCEDURES_CREATED';
SELECT '创建了1个触发器：update_user_login_info' AS 'TRIGGERS_CREATED';
-- ============================================
-- RBAC系统初始化数据脚本
-- 包含：角色、权限、角色权限关联、管理员用户
-- ============================================

-- ============================================
-- 1. 角色数据
-- ============================================
INSERT INTO role (id, role_code, role_name, description, sort_order, deleted, created_at, updated_at) VALUES
(1, 'ROLE_ADMIN', '系统管理员', '拥有系统所有权限的管理员角色', 1, b'0', NOW(6), NOW(6)),
(2, 'ROLE_USER', '普通用户', '系统默认用户角色，拥有基本权限', 2, b'0', NOW(6), NOW(6)),
(3, 'ROLE_MANAGER', '运营管理员', '拥有内容管理和数据查看权限', 3, b'0', NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE updated_at = NOW(6);

-- ============================================
-- 2. 权限数据（树形结构）
-- ============================================

-- 用户管理模块 (parent_id = 0 表示顶级权限)
INSERT INTO permission (id, parent_id, permission_code, permission_name, permission_type, perms, path, icon, sort_order, deleted, created_at, updated_at) VALUES
-- 用户管理
(1, 0, 'user', '用户管理', 1, 'user', '/user', 'User', 1, 0, NOW(6), NOW(6)),
(2, 1, 'user:list', '用户列表', 2, 'user:list', '/user/list', NULL, 1, 0, NOW(6), NOW(6)),
(3, 1, 'user:add', '添加用户', 2, 'user:add', NULL, NULL, 2, 0, NOW(6), NOW(6)),
(4, 1, 'user:edit', '编辑用户', 2, 'user:edit', NULL, NULL, 3, 0, NOW(6), NOW(6)),
(5, 1, 'user:delete', '删除用户', 2, 'user:delete', NULL, NULL, 4, 0, NOW(6), NOW(6)),
(6, 1, 'user:reset:pwd', '重置密码', 2, 'user:reset:pwd', NULL, NULL, 5, 0, NOW(6), NOW(6)),

-- 角色管理
(10, 0, 'role', '角色管理', 1, 'role', '/role', 'Key', 2, 0, NOW(6), NOW(6)),
(11, 10, 'role:list', '角色列表', 2, 'role:list', '/role/list', NULL, 1, 0, NOW(6), NOW(6)),
(12, 10, 'role:add', '添加角色', 2, 'role:add', NULL, NULL, 2, 0, NOW(6), NOW(6)),
(13, 10, 'role:edit', '编辑角色', 2, 'role:edit', NULL, NULL, 3, 0, NOW(6), NOW(6)),
(14, 10, 'role:delete', '删除角色', 2, 'role:delete', NULL, NULL, 4, 0, NOW(6), NOW(6)),
(15, 10, 'role:assign:permission', '分配权限', 2, 'role:assign:permission', NULL, NULL, 5, 0, NOW(6), NOW(6)),

-- 权限管理
(20, 0, 'permission', '权限管理', 1, 'permission', '/permission', 'Lock', 3, 0, NOW(6), NOW(6)),
(21, 20, 'permission:list', '权限列表', 2, 'permission:list', '/permission/list', NULL, 1, 0, NOW(6), NOW(6)),
(22, 20, 'permission:add', '添加权限', 2, 'permission:add', NULL, NULL, 2, 0, NOW(6), NOW(6)),
(23, 20, 'permission:edit', '编辑权限', 2, 'permission:edit', NULL, NULL, 3, 0, NOW(6), NOW(6)),
(24, 20, 'permission:delete', '删除权限', 2, 'permission:delete', NULL, NULL, 4, 0, NOW(6), NOW(6)),

-- AI工具管理
(30, 0, 'tool', 'AI工具管理', 1, 'tool', '/tool', 'Tool', 4, 0, NOW(6), NOW(6)),
(31, 30, 'tool:list', '工具列表', 2, 'tool:list', '/tool/list', NULL, 1, 0, NOW(6), NOW(6)),
(32, 30, 'tool:add', '添加工具', 2, 'tool:add', NULL, NULL, 2, 0, NOW(6), NOW(6)),
(33, 30, 'tool:edit', '编辑工具', 2, 'tool:edit', NULL, NULL, 3, 0, NOW(6), NOW(6)),
(34, 30, 'tool:delete', '删除工具', 2, 'tool:delete', NULL, NULL, 4, 0, NOW(6), NOW(6)),
(35, 30, 'tool:use', '使用工具', 3, 'tool:use', NULL, NULL, 5, 0, NOW(6), NOW(6)),

-- 营销管理
(40, 0, 'marketing', '营销管理', 1, 'marketing', '/marketing', 'TrendingUp', 5, 0, NOW(6), NOW(6)),
(41, 40, 'marketing:list', '营销活动列表', 2, 'marketing:list', '/marketing/list', NULL, 1, 0, NOW(6), NOW(6)),
(42, 40, 'marketing:create', '创建活动', 2, 'marketing:create', NULL, NULL, 2, 0, NOW(6), NOW(6)),
(43, 40, 'marketing:edit', '编辑活动', 2, 'marketing:edit', NULL, NULL, 3, 0, NOW(6), NOW(6)),
(44, 40, 'marketing:delete', '删除活动', 2, 'marketing:delete', NULL, NULL, 4, 0, NOW(6), NOW(6)),

-- 资产管理
(50, 0, 'asset', '资产管理', 1, 'asset', '/asset', 'Wallet', 6, 0, NOW(6), NOW(6)),
(51, 50, 'asset:list', '资产列表', 2, 'asset:list', '/asset/list', NULL, 1, 0, NOW(6), NOW(6)),
(52, 50, 'asset:recharge', '充值', 2, 'asset:recharge', NULL, NULL, 2, 0, NOW(6), NOW(6)),
(53, 50, 'asset:withdraw', '提现', 2, 'asset:withdraw', NULL, NULL, 3, 0, NOW(6), NOW(6)),
(54, 50, 'asset:transfer', '转账', 2, 'asset:transfer', NULL, NULL, 4, 0, NOW(6), NOW(6)),

-- 积分管理
(60, 0, 'points', '积分管理', 1, 'points', '/points', 'Coins', 7, 0, NOW(6), NOW(6)),
(61, 60, 'points:list', '积分记录', 2, 'points:list', '/points/list', NULL, 1, 0, NOW(6), NOW(6)),
(62, 60, 'points:adjust', '积分调整', 2, 'points:adjust', NULL, NULL, 2, 0, NOW(6), NOW(6)),

-- 系统设置
(70, 0, 'system', '系统设置', 1, 'system', '/system', 'Settings', 8, 0, NOW(6), NOW(6)),
(71, 70, 'system:config', '系统配置', 2, 'system:config', '/system/config', NULL, 1, 0, NOW(6), NOW(6)),
(72, 70, 'system:log', '操作日志', 2, 'system:log', '/system/log', NULL, 2, 0, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE updated_at = NOW();

-- ============================================
-- 3. 角色权限关联数据
-- ============================================

-- 系统管理员拥有所有权限
INSERT INTO role_permission (role_id, permission_id, created_at)
SELECT 1, id, NOW(6) FROM permission
ON DUPLICATE KEY UPDATE role_id = role_id;

-- 普通用户拥有基本权限
INSERT INTO role_permission (role_id, permission_id, created_at) VALUES
-- AI工具使用权限
(2, 35, NOW(6)),
-- 资产查看权限
(2, 50, NOW(6)),
(2, 51, NOW(6)),
-- 积分查看权限
(2, 60, NOW(6)),
(2, 61, NOW(6))
ON DUPLICATE KEY UPDATE role_id = role_id;

-- 运营管理员权限
INSERT INTO role_permission (role_id, permission_id, created_at) VALUES
-- 营销管理
(3, 40, NOW(6)),
(3, 41, NOW(6)),
(3, 42, NOW(6)),
(3, 43, NOW(6)),
(3, 44, NOW(6)),
-- AI工具管理（查看和使用）
(3, 30, NOW(6)),
(3, 31, NOW(6)),
(3, 35, NOW(6)),
-- 资产管理
(3, 50, NOW(6)),
(3, 51, NOW(6)),
-- 积分管理（查看）
(3, 60, NOW(6)),
(3, 61, NOW(6))
ON DUPLICATE KEY UPDATE role_id = role_id;

-- ============================================
-- 4. 默认管理员用户
-- 密码: admin123 (BCrypt加密后的值)
-- 请在生产环境中修改此密码！
-- ============================================
INSERT INTO user (id, username, password, nickname, real_name, email, phone, avatar, status, deleted, created_at, updated_at) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 'Admin', 'admin@example.com', '13800138000', NULL, 1, b'0', NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE updated_at = NOW(6);

-- 为管理员分配角色
INSERT INTO user_role (user_id, role_id, created_at) VALUES
(1, 1, NOW(6))
ON DUPLICATE KEY UPDATE user_id = user_id;

-- ============================================
-- 初始化完成提示
-- ============================================
SELECT 'RBAC系统初始化数据完成！' AS message;
SELECT '默认管理员账号: admin' AS admin_account;
SELECT '默认管理员密码: admin123' AS admin_password;
SELECT '警告: 请在生产环境中立即修改默认密码！' AS warning;

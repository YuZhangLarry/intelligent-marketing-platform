-- ==================== Log Permissions Initialization ====================

-- Operation log permissions
INSERT INTO permission (permission_code, permission_name, permission_type, perms, remark, created_at, updated_at)
VALUES
    ('log:operation:query', 'Operation Log Query', 1, 'log:operation:query', 'Query operation logs', NOW(), NOW()),
    ('log:operation:delete', 'Operation Log Delete', 2, 'log:operation:delete', 'Delete operation logs', NOW(), NOW())
ON DUPLICATE KEY UPDATE permission_name = VALUES(permission_name);

-- Login log permissions
INSERT INTO permission (permission_code, permission_name, permission_type, perms, remark, created_at, updated_at)
VALUES
    ('log:login:query', 'Login Log Query', 1, 'log:login:query', 'Query login logs', NOW(), NOW())
ON DUPLICATE KEY UPDATE permission_name = VALUES(permission_name);

-- Assign log permissions to admin role (assuming admin role ID is 1)
INSERT INTO role_permission (role_id, permission_id, created_at)
SELECT 1, id, NOW()
FROM permission
WHERE permission_code IN ('log:operation:query', 'log:operation:delete', 'log:login:query')
ON DUPLICATE KEY UPDATE role_id = role_id;

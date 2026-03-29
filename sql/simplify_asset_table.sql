-- ==================== 简化asset表结构 ====================

-- 删除不需要的字段
ALTER TABLE asset
    DROP COLUMN content,
    DROP COLUMN file_id,
    DROP COLUMN thumbnail_url,
    DROP COLUMN file_size,
    DROP COLUMN duration,
    DROP COLUMN generate_params,
    DROP COLUMN tokens_used,
    DROP COLUMN status,
    DROP COLUMN error_message,
    DROP COLUMN task_id,
    DROP COLUMN deleted,
    DROP COLUMN updated_at,
    DROP COLUMN deleted_at;

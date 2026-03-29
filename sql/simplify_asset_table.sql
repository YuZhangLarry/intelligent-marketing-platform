-- ==================== 简化asset表结构 ====================

-- 删除旧表
DROP TABLE IF EXISTS asset;

-- 创建新表
CREATE TABLE asset (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '资产ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    type TINYINT NOT NULL COMMENT '资产类型：1-文本，2-图片，3-视频',
    title VARCHAR(200) COMMENT '资产标题',
    url VARCHAR(500) COMMENT '资产URL',
    width INT COMMENT '宽度（图片/视频）',
    height INT COMMENT '高度（图片/视频）',
    model VARCHAR(100) COMMENT 'AI模型',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI资产表';

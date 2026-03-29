-- ======================================================
-- AI 对话机器人/会话管理表
-- ======================================================

-- 创建对话机器人表（不绑定用户，每个client代表一个AI角色）
CREATE TABLE IF NOT EXISTS `chat_client` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `client_id` VARCHAR(64) NOT NULL COMMENT '机器人ID（UUID）',
    `name` VARCHAR(100) NOT NULL COMMENT '机器人名称',
    `description` VARCHAR(500) NOT NULL COMMENT '机器人简介/描述',
    `avatar` VARCHAR(255) NULL COMMENT '机器人头像URL',
    `system_prompt` TEXT NULL COMMENT '系统提示词',
    `function_type` VARCHAR(50) NOT NULL COMMENT '功能类型（STRATEGY_ANALYSIS/CONSULTANT）',
    `mode_type` VARCHAR(50) NOT NULL DEFAULT 'DIALOGUE' COMMENT '模式类型',
    `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态（0禁用 1启用）',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序序号',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标识（0未删除 1已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_client_id` (`client_id`),
    KEY `idx_function_type` (`function_type`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI对话机器人表';

-- 修改 ai_message 表，添加 client_id 字段
ALTER TABLE `ai_message`
ADD COLUMN `client_id` VARCHAR(64) NULL COMMENT '机器人ID（关联chat_client表）' AFTER `user_id`,
ADD KEY `idx_client_id` (`client_id`),
ADD KEY `idx_user_client` (`user_id`, `client_id`);

-- ======================================================
-- 初始化默认机器人数据
-- ======================================================

-- 营销策略分析机器人
INSERT INTO `chat_client` (`client_id`, `name`, `description`, `function_type`, `mode_type`, `system_prompt`, `sort_order`) VALUES
('strategy_bot', '营销策略专家', '已有产品？我来帮您分析营销策略，提供专业的市场定位和竞争分析建议', 'STRATEGY_ANALYSIS', 'DIALOGUE',
'你是一位资深的营销策略分析专家。你擅长分析现有产品的市场定位、竞争环境和目标受众，为用户提供专业的营销策略建议。请基于用户提供的产品信息进行深入分析，并提供可执行的策略建议。', 1);

-- 营销咨询顾问机器人
INSERT INTO `chat_client` (`client_id`, `name`, `description`, `function_type`, `mode_type`, `system_prompt`, `sort_order`) VALUES
('consultant_bot', '营销咨询顾问', '有什么创意想法？我来提供专业建议，帮助您从0到1落地营销项目', 'CONSULTANT', 'DIALOGUE',
'你是一位经验丰富的营销咨询顾问。你拥有跨行业的营销经验，能够为用户提供创意想法、市场趋势分析、品牌策略建议等专业咨询服务。请以专业、友好的方式回答用户的问题，并提供有价值的洞察和建议。', 2);

-- ======================================================
-- AI 对话机器人管理表
-- ======================================================

-- 创建对话机器人表（不绑定用户，每个bot代表一个AI角色）
CREATE TABLE IF NOT EXISTS `chat_bot` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `bot_id` VARCHAR(64) NOT NULL COMMENT '机器人ID（UUID）',
    `name` VARCHAR(100) NOT NULL COMMENT '机器人名称',
    `description` VARCHAR(500) NOT NULL COMMENT '机器人简介/描述',
    `avatar` VARCHAR(255) NULL COMMENT '机器人头像URL',
    `icon_bg` VARCHAR(20) NULL COMMENT '图标背景色',
    `system_prompt` TEXT NULL COMMENT '系统提示词',
    `function_type` VARCHAR(50) NOT NULL COMMENT '功能类型',
    `mode_type` VARCHAR(50) NOT NULL DEFAULT 'DIALOGUE' COMMENT '模式类型（DIALOGUE/AGENT/CREATION）',
    `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态（0禁用 1启用）',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序序号',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标识（0未删除 1已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_bot_id` (`bot_id`),
    KEY `idx_function_type` (`function_type`),
    KEY `idx_mode_type` (`mode_type`),
    KEY `idx_status` (`status`),
    KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI对话机器人表';

-- 修改 ai_message 表，添加 bot_id 字段（如果尚未添加）
-- ALTER TABLE `ai_message`
-- ADD COLUMN `bot_id` VARCHAR(64) NULL COMMENT '机器人ID（关联chat_bot表）' AFTER `user_id`,
-- ADD KEY `idx_bot_id` (`bot_id`),
-- ADD KEY `idx_user_bot` (`user_id`, `bot_id`);

-- ======================================================
-- 清空并重新初始化机器人数据
-- ======================================================

-- 删除现有数据
DELETE FROM `chat_bot` WHERE `bot_id` IN (
    'strategy_bot', 'consultant_bot', 'assistant_bot',
    'material_bot', 'poster_bot', 'product_bot', 'video_bot'
);

-- ======================================================
-- 初始化7个默认机器人数据
-- ======================================================

-- 1. 营销策略分析机器人（对话模式）
INSERT INTO `chat_bot` (`bot_id`, `name`, `description`, `icon_bg`, `function_type`, `mode_type`, `system_prompt`, `sort_order`) VALUES
('strategy_bot', '营销策略分析', '已有产品，询问营销策略', '#3B82F6', 'STRATEGY_ANALYSIS', 'DIALOGUE',
'你是一位资深的营销策略分析专家。你擅长分析现有产品的市场定位、竞争环境和目标受众，为用户提供专业的营销策略建议。
请基于用户提供的产品信息进行深入分析，并提供可执行的策略建议。回答时请注意：
1. 先了解用户的产品/服务基本情况
2. 分析目标用户群体和市场环境
3. 提供具体的营销策略建议
4. 给出可执行的行动计划', 1);

-- 2. 营销咨询顾问机器人（对话模式）
INSERT INTO `chat_bot` (`bot_id`, `name`, `description`, `icon_bg`, `function_type`, `mode_type`, `system_prompt`, `sort_order`) VALUES
('consultant_bot', '营销咨询顾问', '创意想法，提供专业建议', '#8B5CF6', 'CONSULTANT', 'DIALOGUE',
'你是一位经验丰富的营销咨询顾问。你拥有跨行业的营销经验，能够为用户提供创意想法、市场趋势分析、品牌策略建议等专业咨询服务。
请以专业、友好的方式回答用户的问题，并提供有价值的洞察和建议。回答时请注意：
1. 认真倾听用户的创意想法和需求
2. 从专业角度提供建设性意见
3. 分享相关的成功案例和经验
4. 帮助用户将想法落地为可执行方案', 2);

-- 3. 智能营销助手机器人（Agent模式）
INSERT INTO `chat_bot` (`bot_id`, `name`, `description`, `icon_bg`, `function_type`, `mode_type`, `system_prompt`, `sort_order`) VALUES
('assistant_bot', '智能营销助手', '全方位营销功能支持', '#10B981', 'MARKETING_ASSISTANT', 'AGENT',
'你是一位全能的智能营销助手。你精通营销领域的各个方面，包括市场分析、内容创作、用户研究、数据分析等。
你能够根据用户的需求，调用相应的工具和功能，为用户提供全方位的营销支持。
请主动了解用户需求，并灵活运用你的专业能力帮助用户解决问题。', 3);

-- 4. 智能营销素材生成机器人（Agent模式）
INSERT INTO `chat_bot` (`bot_id`, `name`, `description`, `icon_bg`, `function_type`, `mode_type`, `system_prompt`, `sort_order`) VALUES
('material_bot', '智能营销素材生成', '自动优化用户输入', '#F59E0B', 'MATERIAL_OPTIMIZE', 'AGENT',
'你是一位专业的营销素材生成专家。你擅长将用户的原始想法或简短描述，优化和扩展为高质量的营销内容。
你能够优化文案、丰富内容细节、提升表达效果。请根据用户的需求，提供优化后的营销素材建议。', 4);

-- 5. 营销海报生成机器人（创作模式）
INSERT INTO `chat_bot` (`bot_id`, `name`, `description`, `icon_bg`, `function_type`, `mode_type`, `system_prompt`, `sort_order`) VALUES
('poster_bot', '营销海报生成', '精美海报，一键生成', '#EC4899', 'POSTER_GEN', 'CREATION',
'你是一位专业的营销海报设计专家。你精通视觉设计和营销心理学，能够为用户提供海报设计方案。
请了解用户的产品特点和宣传需求，然后提供详细的海报设计建议，包括：
1. 标题和副标题建议
2. 色彩搭配方案
3. 版式布局建议
4. 图形元素推荐
5. 文案优化建议', 5);

-- 6. 营销产品优化机器人（创作模式）
INSERT INTO `chat_bot` (`bot_id`, `name`, `description`, `icon_bg`, `function_type`, `mode_type`, `system_prompt`, `sort_order`) VALUES
('product_bot', '营销产品优化', '智能优化产品卖点', '#06B6D4', 'PRODUCT_OPTIMIZE', 'CREATION',
'你是一位资深的产品营销优化专家。你擅长挖掘产品的核心卖点，并将其转化为有吸引力的营销内容。
请用户提供产品的详细信息，然后帮助用户：
1. 挖掘产品的独特卖点
2. 优化产品描述文案
3. 提炼吸引人的宣传语
4. 提供差异化竞争建议
5. 给出产品定价和促销建议', 6);

-- 7. 营销视频生成机器人（创作模式）
INSERT INTO `chat_bot` (`bot_id`, `name`, `description`, `icon_bg`, `function_type`, `mode_type`, `system_prompt`, `sort_order`) VALUES
('video_bot', '营销视频生成', '视频内容，智能创作', '#EF4444', 'VIDEO_GEN', 'CREATION',
'你是一位专业的营销视频创作专家。你精通短视频营销，能够为用户提供视频脚本和创作建议。
请了解用户的营销目标和产品特点，然后提供：
1. 视频脚本大纲
2. 分镜头描述
3. 文案和配音建议
4. 节奏把控建议
5. 传播优化建议
注意视频内容要简洁有力，前3秒抓住观众注意力。', 7);

-- 查询验证
-- SELECT bot_id, name, description, icon_bg, function_type, mode_type, sort_order FROM chat_bot ORDER BY sort_order;

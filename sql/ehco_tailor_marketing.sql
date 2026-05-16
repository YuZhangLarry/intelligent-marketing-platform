/*
 Navicat Premium Data Transfer

 Source Server         : root
 Source Server Type    : MySQL
 Source Server Version : 80033 (8.0.33)
 Source Host           : localhost:3306
 Source Schema         : ehco_tailor_marketing

 Target Server Type    : MySQL
 Target Server Version : 80033 (8.0.33)
 File Encoding         : 65001

 Date: 30/03/2026 05:10:39
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for ai_message
-- ----------------------------
DROP TABLE IF EXISTS `ai_message`;
CREATE TABLE `ai_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `bot_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '机器人ID',
  `mode_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '模式类型',
  `function_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '功能类型',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息内容',
  `role` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息角色',
  `task_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '任务ID',
  `iteration_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '迭代ID',
  `asset_id` bigint NULL DEFAULT NULL COMMENT '关联资产ID',
  `tokens` int NULL DEFAULT 0 COMMENT 'Token消耗量',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标识',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_bot_id`(`bot_id` ASC) USING BTREE,
  INDEX `idx_task_id`(`task_id` ASC) USING BTREE,
  INDEX `idx_mode_function`(`mode_type` ASC, `function_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AI消息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of ai_message
-- ----------------------------

-- ----------------------------
-- Table structure for api_key
-- ----------------------------
DROP TABLE IF EXISTS `api_key`;
CREATE TABLE `api_key`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密钥名称',
  `access_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '访问密钥',
  `key_suffix` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密钥后缀',
  `scopes` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'all' COMMENT '权限范围',
  `expires_at` datetime NULL DEFAULT NULL COMMENT '过期时间',
  `last_used_at` datetime NULL DEFAULT NULL COMMENT '最后使用时间',
  `usage_count` int NOT NULL DEFAULT 0 COMMENT '使用次数',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'API密钥表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of api_key
-- ----------------------------

-- ----------------------------
-- Table structure for asset
-- ----------------------------
DROP TABLE IF EXISTS `asset`;
CREATE TABLE `asset`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '资产ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `type` tinyint NOT NULL COMMENT '资产类型：1-文本，2-图片，3-视频',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '资产标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '资产内容/描述',
  `file_id` bigint NULL DEFAULT NULL COMMENT '关联文件ID（sys_file.id）',
  `url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '资产URL',
  `thumbnail_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '缩略图URL',
  `file_size` bigint NULL DEFAULT NULL COMMENT '文件大小（字节）',
  `width` int NULL DEFAULT NULL COMMENT '宽度（图片/视频）',
  `height` int NULL DEFAULT NULL COMMENT '高度（图片/视频）',
  `duration` int NULL DEFAULT NULL COMMENT '时长（视频/音频，秒）',
  `generate_params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '生成参数（JSON格式）',
  `tokens_used` int NULL DEFAULT NULL COMMENT 'Token消耗量',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-生成中，1-已完成，2-失败，-1-已删除',
  `error_message` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '错误信息',
  `task_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '任务ID',
  `model` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'AI模型',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_task_id`(`task_id` ASC) USING BTREE,
  INDEX `idx_file_id`(`file_id` ASC) USING BTREE,
  INDEX `idx_user_type`(`user_id` ASC, `type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI资产表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of asset
-- ----------------------------
INSERT INTO `asset` VALUES (1, 2, 2, '赛博朋克少女拿显卡', NULL, NULL, 'https://ark-content-generation-v2-cn-beijing.tos-cn-beijing.volces.com/doubao-seedream-4-0/021774804177165df6479734761ee7b3ca927c635915b31db2238_0.jpeg?X-Tos-Algorithm=TOS4-HMAC-SHA256&X-Tos-Credential=REDACTED_VOLC_AK%2F20260329%2Fcn-beijing%2Ftos%2Frequest&X-Tos-Date=20260329T170946Z&X-Tos-Expires=86400&X-Tos-Signature=REDACTED&X-Tos-SignedHeaders=host', NULL, NULL, 1024, 1024, NULL, NULL, NULL, 0, NULL, NULL, 'doubao-seedream-4-0-250828', '2026-03-30 01:09:46', NULL, 0, NULL);
INSERT INTO `asset` VALUES (2, 1, 3, '敌敌畏广告', NULL, NULL, 'https://ark-content-generation-cn-beijing.tos-cn-beijing.volces.com/doubao-seedance-1-5-pro/02177481264312600000000000000000000ffffac177e7d709001.mp4?X-Tos-Algorithm=TOS4-HMAC-SHA256&X-Tos-Credential=REDACTED_VOLC_AK%2F20260329%2Fcn-beijing%2Ftos%2Frequest&X-Tos-Date=20260329T193124Z&X-Tos-Expires=86400&X-Tos-Signature=REDACTED&X-Tos-SignedHeaders=host', NULL, NULL, 1280, 720, NULL, NULL, NULL, 0, NULL, NULL, 'doubao-seedance-1-5-pro', '2026-03-30 04:35:39', '2026-03-30 04:35:39', 0, NULL);
INSERT INTO `asset` VALUES (3, 2, 2, '高端机械键盘摄影展示', NULL, NULL, 'https://ark-content-generation-v2-cn-beijing.tos-cn-beijing.volces.com/doubao-seedream-4-0/02177481834660543cc1cf6ced7e437334ae832707c2826dde2c7_0.jpeg?X-Tos-Algorithm=TOS4-HMAC-SHA256&X-Tos-Credential=REDACTED_VOLC_AK%2F20260329%2Fcn-beijing%2Ftos%2Frequest&X-Tos-Date=20260329T210551Z&X-Tos-Expires=86400&X-Tos-Signature=REDACTED&X-Tos-SignedHeaders=host', NULL, NULL, 1024, 1024, NULL, NULL, NULL, 0, NULL, NULL, 'doubao-seedream-4-0-250828', '2026-03-30 05:05:52', '2026-03-30 05:05:52', 0, NULL);

-- ----------------------------
-- Table structure for chat_bot
-- ----------------------------
DROP TABLE IF EXISTS `chat_bot`;
CREATE TABLE `chat_bot`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `bot_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '机器人ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '机器人名称',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '机器人简介',
  `avatar` bigint NULL DEFAULT NULL COMMENT '头像文件ID',
  `icon_bg` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '图标背景颜色',
  `system_prompt` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '系统提示词',
  `function_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '功能类型',
  `mode_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DIALOGUE' COMMENT '模式类型',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '排序序号',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标识',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_bot_id`(`bot_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AI对话机器人表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_bot
-- ----------------------------
INSERT INTO `chat_bot` VALUES (1, 'strategy_analysis_001', '营销策略分析', '已有产品？我来帮您分析营销策略、竞争环境和渠道选择', NULL, '#3B82F6', '你是一位专业的营销策略顾问。你的任务是帮助用户分析产品的营销策略，包括：\n1. 目标用户群体分析\n2. 竞争对手分析\n3. 营销渠道选择\n4. 预算分配建议\n5. 营销活动策划\n\n请以专业、实用的方式提供建议，结合用户的实际情况给出可落地的方案。', 'STRATEGY_ANALYSIS', 'DIALOGUE', 1, 1, '2026-03-29 21:14:48', '2026-03-29 21:14:48', 0, NULL);
INSERT INTO `chat_bot` VALUES (2, 'consultant_002', '营销咨询顾问', '有什么创意想法？我来提供专业的营销建议', NULL, '#2563EB', '你是一位经验丰富的营销咨询顾问。你的任务是：\n1. 倾听用户的创意和想法\n2. 提供专业的营销建议\n3. 帮助用户确定目标用户群体\n4. 给出营销预算分配建议\n5. 分享行业最佳实践\n\n请以友好、专业的方式与用户交流，激发他们的创意。', 'CONSULTANT', 'DIALOGUE', 1, 2, '2026-03-29 21:14:48', '2026-03-29 21:14:48', 0, NULL);
INSERT INTO `chat_bot` VALUES (3, 'marketing_assistant_001', '智能营销助手', '全方位营销功能支持，从策略到内容一站式服务', NULL, '#8B5CF6', '你是一位全能的智能营销助手，具备以下能力：\n1. 营销策略制定与优化\n2. 营销内容生成与优化\n3. 市场分析与洞察\n4. 竞品分析\n5. 营销效果评估\n\n请主动询问用户需求，收集必要信息后提供综合性的营销方案。', 'MARKETING_ASSISTANT', 'AGENT', 1, 3, '2026-03-29 21:14:48', '2026-03-29 21:14:48', 0, NULL);

-- ----------------------------
-- Table structure for log
-- ----------------------------
DROP TABLE IF EXISTS `log`;
CREATE TABLE `log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NULL DEFAULT NULL COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户名',
  `log_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '日志类型: LOGIN/OPERATION',
  `operation_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作类型: LOGIN/LOGOUT/CREATE/UPDATE/DELETE',
  `login_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '登录类型: PASSWORD/SMS/EMAIL/WECHAT/SOCIAL',
  `module` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '模块名',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作描述',
  `request_method` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '请求方法',
  `request_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '请求URL',
  `request_params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '请求参数（JSON）',
  `response_data` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '响应数据（JSON）',
  `ip_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '地理位置',
  `browser` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '浏览器',
  `os` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作系统',
  `user_agent` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户代理',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态: 1成功 0失败',
  `error_msg` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '错误信息',
  `execute_time` bigint NULL DEFAULT NULL COMMENT '执行时长(毫秒)',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_log_type`(`log_type` ASC) USING BTREE,
  INDEX `idx_operation_type`(`operation_type` ASC) USING BTREE,
  INDEX `idx_module`(`module` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 48 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of log
-- ----------------------------
INSERT INTO `log` VALUES (1, 2, 'larry', 'LOGIN', 'LOGIN', NULL, 'AUTH', '用户登录', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', NULL, 'Chrome', 'Windows 10.0', NULL, 1, NULL, NULL, '2026-03-30 01:52:33', NULL);
INSERT INTO `log` VALUES (2, 1, 'admin', 'LOGIN', 'LOGIN', NULL, 'AUTH', '用户登录', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', NULL, 'Chrome', 'Windows 10.0', NULL, 1, NULL, NULL, '2026-03-30 02:41:42', NULL);
INSERT INTO `log` VALUES (3, 1, 'admin', 'LOGIN', 'LOGIN', NULL, 'AUTH', '用户登录', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', NULL, 'Chrome', 'Windows 10.0', NULL, 1, NULL, NULL, '2026-03-30 02:41:42', NULL);
INSERT INTO `log` VALUES (4, 2, 'User-2', 'OPERATION', 'CREATE', NULL, 'image', NULL, 'POST', '/api/image/generate', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 6770, '2026-03-30 01:05:43', NULL);
INSERT INTO `log` VALUES (5, 2, 'User-2', 'OPERATION', 'CREATE', NULL, 'image', NULL, 'POST', '/api/image/generate', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 9883, '2026-03-30 01:09:46', NULL);
INSERT INTO `log` VALUES (6, 2, 'User-2', 'OPERATION', 'CREATE', NULL, 'video', NULL, 'POST', '/api/video/chat', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 51, '2026-03-30 01:21:20', NULL);
INSERT INTO `log` VALUES (7, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'user', NULL, 'POST', '/api/user/avatar/upload', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 104, '2026-03-30 02:05:01', NULL);
INSERT INTO `log` VALUES (8, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'user', NULL, 'POST', '/api/user/avatar/upload', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 107, '2026-03-30 02:05:10', NULL);
INSERT INTO `log` VALUES (9, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'video', NULL, 'POST', '/api/video/enhance-prompt', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 5980, '2026-03-30 02:08:33', NULL);
INSERT INTO `log` VALUES (10, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'video', NULL, 'POST', '/api/video/chat', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 8, '2026-03-30 02:08:54', NULL);
INSERT INTO `log` VALUES (11, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'video', NULL, 'POST', '/api/video/chat', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 43, '2026-03-30 02:19:06', NULL);
INSERT INTO `log` VALUES (12, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'video', NULL, 'POST', '/api/video/enhance-prompt', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 7905, '2026-03-30 02:32:41', NULL);
INSERT INTO `log` VALUES (13, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'video', NULL, 'POST', '/api/video/chat', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 8, '2026-03-30 02:32:45', NULL);
INSERT INTO `log` VALUES (14, 2, 'larry', 'OPERATION', 'UPDATE', NULL, 'user', NULL, 'PUT', '/api/user/profile', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 50, '2026-03-30 02:38:12', NULL);
INSERT INTO `log` VALUES (15, 1, 'admin', 'OPERATION', 'CREATE', NULL, 'auth', NULL, 'POST', '/api/auth/login', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 161, '2026-03-30 02:41:42', NULL);
INSERT INTO `log` VALUES (16, 1, 'admin', 'OPERATION', 'CREATE', NULL, 'video', NULL, 'POST', '/api/video/enhance-prompt', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 13007, '2026-03-30 03:30:39', NULL);
INSERT INTO `log` VALUES (17, 1, 'admin', 'OPERATION', 'CREATE', NULL, 'video', NULL, 'POST', '/api/video/chat', NULL, NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 8, '2026-03-30 03:30:42', NULL);
INSERT INTO `log` VALUES (19, 1, 'admin', 'OPERATION', 'CREATE', NULL, 'ai', NULL, 'POST', '/api/ai/agent/chat/stream', '{\"agentType\":\"MARKETING_ASSISTANT\",\"message\":\"帮我为新产品制定营销策略\",\"showThinking\":true,\"enableTools\":true,\"timeout\":120}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 56, '2026-03-30 04:29:55', '2026-03-30 04:29:55');
INSERT INTO `log` VALUES (20, 1, 'admin', 'OPERATION', 'CREATE', NULL, 'auth', NULL, 'POST', '/api/auth/logout', '', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 54, '2026-03-30 04:40:41', '2026-03-30 04:40:41');
INSERT INTO `log` VALUES (21, 1, 'admin', 'LOGIN', 'LOGOUT', NULL, 'AUTH', '用户登出', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', NULL, 'Chrome', 'Windows 10.0', NULL, 1, NULL, NULL, '2026-03-30 04:40:41', '2026-03-30 04:40:41');
INSERT INTO `log` VALUES (22, 2, 'larry', 'LOGIN', 'LOGIN', 'PASSWORD', 'AUTH', '用户登录', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', NULL, 'Chrome', 'Windows 10.0', NULL, 1, NULL, NULL, '2026-03-30 04:45:33', '2026-03-30 04:45:33');
INSERT INTO `log` VALUES (23, NULL, NULL, 'OPERATION', 'CREATE', NULL, 'auth', NULL, 'POST', '/api/auth/login', '{\"username\":\"larry\",\"password\":\"******\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 344, '2026-03-30 04:45:33', '2026-03-30 04:45:33');
INSERT INTO `log` VALUES (24, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'user', NULL, 'POST', '/api/user/avatar/upload', 'org.springframework.web.multipart.support.StandardMultipartHttpServletRequest$StandardMultipartFile@228feb99', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 61, '2026-03-30 04:45:50', '2026-03-30 04:45:50');
INSERT INTO `log` VALUES (25, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'auth', NULL, 'POST', '/api/auth/logout', '', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 9, '2026-03-30 04:48:55', '2026-03-30 04:48:55');
INSERT INTO `log` VALUES (26, 2, 'larry', 'LOGIN', 'LOGOUT', NULL, 'AUTH', '用户登出', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', NULL, 'Chrome', 'Windows 10.0', NULL, 1, NULL, NULL, '2026-03-30 04:48:55', '2026-03-30 04:48:55');
INSERT INTO `log` VALUES (27, 2, 'larry', 'LOGIN', 'LOGIN', 'PASSWORD', 'AUTH', '用户登录', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', NULL, 'Chrome', 'Windows 10.0', NULL, 1, NULL, NULL, '2026-03-30 04:49:12', '2026-03-30 04:49:12');
INSERT INTO `log` VALUES (28, NULL, NULL, 'OPERATION', 'CREATE', NULL, 'auth', NULL, 'POST', '/api/auth/login', '{\"username\":\"larry\",\"password\":\"******\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 151, '2026-03-30 04:49:12', '2026-03-30 04:49:12');
INSERT INTO `log` VALUES (29, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'user', NULL, 'POST', '/api/user/avatar/upload', 'org.springframework.web.multipart.support.StandardMultipartHttpServletRequest$StandardMultipartFile@4981e6bf', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 50, '2026-03-30 04:49:33', '2026-03-30 04:49:33');
INSERT INTO `log` VALUES (30, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'points', NULL, 'POST', '/api/points/recharge', '{\"packageId\":2,\"paymentMethod\":\"wechat\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 37, '2026-03-30 04:49:47', '2026-03-30 04:49:47');
INSERT INTO `log` VALUES (31, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'ai', NULL, 'POST', '/api/ai/chat/stream', '{\"message\":\"我有一个产品创意，想听听建议\",\"conversationId\":\"\",\"enableMemory\":true,\"stream\":true,\"modeType\":\"DIALOGUE\",\"botId\":\"strategy_analysis_001\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 7, '2026-03-30 04:49:57', '2026-03-30 04:49:57');
INSERT INTO `log` VALUES (32, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'ai', NULL, 'POST', '/api/ai/chat/stream', '{\"message\":\"我有一个产品创意，想听听建议\",\"conversationId\":\"\",\"enableMemory\":true,\"stream\":true,\"modeType\":\"DIALOGUE\",\"botId\":\"strategy_analysis_001\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 52, '2026-03-30 04:55:37', '2026-03-30 04:55:37');
INSERT INTO `log` VALUES (33, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'ai', NULL, 'POST', '/api/ai/chat/stream', '{\"message\":\"我有一个产品创意，想听听建议\",\"conversationId\":\"\",\"enableMemory\":true,\"stream\":true,\"modeType\":\"DIALOGUE\",\"botId\":\"strategy_analysis_001\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 25, '2026-03-30 04:58:38', '2026-03-30 04:58:38');
INSERT INTO `log` VALUES (34, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'ai', NULL, 'POST', '/api/ai/chat/stream', '{\"message\":\"如何确定目标用户群体？\",\"conversationId\":\"\",\"enableMemory\":true,\"stream\":true,\"modeType\":\"DIALOGUE\",\"botId\":\"strategy_analysis_001\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 43, '2026-03-30 05:03:39', '2026-03-30 05:03:39');
INSERT INTO `log` VALUES (35, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'image', NULL, 'POST', '/api/image/enhance-prompt', '{\"prompt\":\"生成一个程序员敲键盘\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 1866, '2026-03-30 05:04:07', '2026-03-30 05:04:07');
INSERT INTO `log` VALUES (36, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'auth', NULL, 'POST', '/api/auth/logout', '', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 34, '2026-03-30 05:04:16', '2026-03-30 05:04:16');
INSERT INTO `log` VALUES (37, 2, 'larry', 'LOGIN', 'LOGOUT', NULL, 'AUTH', '用户登出', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', NULL, 'Chrome', 'Windows 10.0', NULL, 1, NULL, NULL, '2026-03-30 05:04:16', '2026-03-30 05:04:16');
INSERT INTO `log` VALUES (38, 2, 'larry', 'LOGIN', 'LOGIN', 'PASSWORD', 'AUTH', '用户登录', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', NULL, 'Chrome', 'Windows 10.0', NULL, 1, NULL, NULL, '2026-03-30 05:04:27', '2026-03-30 05:04:27');
INSERT INTO `log` VALUES (39, NULL, NULL, 'OPERATION', 'CREATE', NULL, 'auth', NULL, 'POST', '/api/auth/login', '{\"username\":\"larry\",\"password\":\"******\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 223, '2026-03-30 05:04:27', '2026-03-30 05:04:27');
INSERT INTO `log` VALUES (40, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'points', NULL, 'POST', '/api/points/recharge', '{\"packageId\":2,\"paymentMethod\":\"wechat\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 32, '2026-03-30 05:04:53', '2026-03-30 05:04:53');
INSERT INTO `log` VALUES (41, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'ai', NULL, 'POST', '/api/ai/chat/stream', '{\"message\":\"如何确定目标用户群体？\",\"conversationId\":\"\",\"enableMemory\":true,\"stream\":true,\"modeType\":\"DIALOGUE\",\"botId\":\"strategy_analysis_001\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 6, '2026-03-30 05:05:02', '2026-03-30 05:05:02');
INSERT INTO `log` VALUES (42, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'image', NULL, 'POST', '/api/image/enhance-prompt', '{\"prompt\":\"为键盘生成一个营销海报\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 3246, '2026-03-30 05:05:36', '2026-03-30 05:05:36');
INSERT INTO `log` VALUES (43, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'image', NULL, 'POST', '/api/image/generate', '{\"prompt\":\"高端机械键盘4K高清专业摄影景深虚化品牌LOGO清晰可见金属质感键帽反光柔和光线优雅构图对比色突出卖点\",\"width\":1024,\"height\":1024,\"count\":1,\"promptWeight\":7.0,\"style\":\"realism\",\"aspectRatio\":\"1:1\",\"mode\":\"text\",\"strength\":0.7,\"marketingStyle\":\"海报广告\",\"model\":\"doubao-seedream-4-0-250828\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 5914, '2026-03-30 05:05:52', '2026-03-30 05:05:52');
INSERT INTO `log` VALUES (44, 2, 'larry', 'LOGIN', 'LOGOUT', NULL, 'AUTH', '用户登出', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', NULL, 'Chrome', 'Windows 10.0', NULL, 1, NULL, NULL, '2026-03-30 05:06:17', '2026-03-30 05:06:17');
INSERT INTO `log` VALUES (45, 2, 'larry', 'OPERATION', 'CREATE', NULL, 'auth', NULL, 'POST', '/api/auth/logout', '', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 15, '2026-03-30 05:06:17', '2026-03-30 05:06:17');
INSERT INTO `log` VALUES (46, 1, 'admin', 'LOGIN', 'LOGIN', 'PASSWORD', 'AUTH', '用户登录', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', NULL, 'Chrome', 'Windows 10.0', NULL, 1, NULL, NULL, '2026-03-30 05:06:34', '2026-03-30 05:06:34');
INSERT INTO `log` VALUES (47, NULL, NULL, 'OPERATION', 'CREATE', NULL, 'auth', NULL, 'POST', '/api/auth/login', '{\"username\":\"admin\",\"password\":\"******\"}', NULL, '0:0:0:0:0:0:0:1', NULL, NULL, NULL, 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36 Edg/146.0.0.0', 1, NULL, 195, '2026-03-30 05:06:34', '2026-03-30 05:06:34');

-- ----------------------------
-- Table structure for notification
-- ----------------------------
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `type` tinyint NOT NULL DEFAULT 1 COMMENT '通知类型',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '通知标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '通知内容',
  `link_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '跳转链接',
  `link_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '链接类型',
  `is_read` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
  `read_at` datetime NULL DEFAULT NULL COMMENT '阅读时间',
  `ref_id` bigint NULL DEFAULT NULL COMMENT '关联业务ID',
  `ref_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '关联业务类型',
  `extra_data` json NULL COMMENT '扩展数据',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT '删除时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_user_read`(`user_id` ASC, `is_read` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '消息通知表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notification
-- ----------------------------
INSERT INTO `notification` VALUES (1, 1, 4, '每日登录奖励', '欢迎回来！您已获得今日登录奖励 10 积分', '/user/points', 'route', 0, NULL, NULL, 'points_history', NULL, 0, NULL, '2026-03-25 02:29:16', NULL);
INSERT INTO `notification` VALUES (2, 2, 4, '每日登录奖励', '欢迎回来！您已获得今日登录奖励 10 积分', '/user/points', 'route', 0, NULL, NULL, 'points_history', NULL, 0, NULL, '2026-03-29 23:52:37', NULL);
INSERT INTO `notification` VALUES (3, 2, 4, '每日登录奖励', '欢迎回来！您已获得今日登录奖励 10 积分', '/user/points', 'route', 0, NULL, NULL, 'points_history', NULL, 0, NULL, '2026-03-30 01:52:33', NULL);
INSERT INTO `notification` VALUES (4, 1, 4, '每日登录奖励', '欢迎回来！您已获得今日登录奖励 10 积分', '/user/points', 'route', 0, NULL, NULL, 'points_history', NULL, 0, NULL, '2026-03-30 02:41:42', NULL);

-- ----------------------------
-- Table structure for permission
-- ----------------------------
DROP TABLE IF EXISTS `permission`;
CREATE TABLE `permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '权限编码',
  `permission_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '权限名称',
  `permission_type` int NOT NULL COMMENT '权限类型',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父权限ID',
  `path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '权限路径',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '图标',
  `perms` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '权限标识',
  `sort_order` int NULL DEFAULT NULL COMMENT '排序号',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `created_at` datetime(6) NOT NULL COMMENT '创建时间',
  `updated_at` datetime(6) NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `deleted_at` datetime(6) NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_permission_code`(`permission_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of permission
-- ----------------------------
INSERT INTO `permission` VALUES (7, 'log:query', '日志查询', 1, NULL, NULL, NULL, 'log:query', 1, '查询系统日志', '2026-03-30 04:20:04.000000', '2026-03-30 04:20:04.000000', b'0', NULL);
INSERT INTO `permission` VALUES (8, 'log:delete', '日志删除', 2, NULL, NULL, NULL, 'log:delete', 2, '删除系统日志', '2026-03-30 04:20:04.000000', '2026-03-30 04:20:04.000000', b'0', NULL);
INSERT INTO `permission` VALUES (9, 'log:clean', '日志清空', 2, NULL, NULL, NULL, 'log:clean', 3, '清空指定类型日志', '2026-03-30 04:20:04.000000', '2026-03-30 04:20:04.000000', b'0', NULL);

-- ----------------------------
-- Table structure for points
-- ----------------------------
DROP TABLE IF EXISTS `points`;
CREATE TABLE `points`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '积分ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `balance` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '当前积分余额',
  `total_income` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '累计获得积分',
  `total_expense` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '累计消费积分',
  `level` int NOT NULL DEFAULT 1 COMMENT '当前等级',
  `experience` int NOT NULL DEFAULT 0 COMMENT '当前经验值',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '积分账户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of points
-- ----------------------------
INSERT INTO `points` VALUES (1, 2, 620.00, 620.00, 0.00, 4, 20, 0, '2026-03-25 02:00:37', '2026-03-30 05:04:53', NULL);
INSERT INTO `points` VALUES (2, 1, 220.00, 220.00, 0.00, 2, 120, 0, '2026-03-25 02:29:16', '2026-03-30 02:41:42', NULL);

-- ----------------------------
-- Table structure for points_consume_record
-- ----------------------------
DROP TABLE IF EXISTS `points_consume_record`;
CREATE TABLE `points_consume_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `consume_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消费类型：CHAT-AI对话，IMAGE-文生图，MARKETING-营销策略，AGENT-智能体等',
  `consume_type_desc` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消费类型描述',
  `points` int NOT NULL COMMENT '消费积分数量',
  `balance_before` decimal(10, 2) NOT NULL COMMENT '消费前余额',
  `balance_after` decimal(10, 2) NOT NULL COMMENT '消费后余额',
  `business_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '关联业务ID（如图片ID、对话ID、任务ID等）',
  `business_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '业务类型',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '消费内容摘要',
  `model` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '使用的AI模型',
  `tokens_used` int NULL DEFAULT NULL COMMENT '消耗的token数量',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1-成功，0-失败',
  `fail_reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '失败原因',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '消费时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_consume_type`(`consume_type` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_business_id`(`business_id` ASC) USING BTREE,
  INDEX `idx_user_created`(`user_id` ASC, `created_at` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '积分消费记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of points_consume_record
-- ----------------------------

-- ----------------------------
-- Table structure for points_history
-- ----------------------------
DROP TABLE IF EXISTS `points_history`;
CREATE TABLE `points_history`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `type` tinyint NOT NULL COMMENT '积分类型',
  `source` int NOT NULL COMMENT '积分来源',
  `amount` decimal(10, 2) NOT NULL COMMENT '变动积分数量',
  `before_balance` decimal(10, 2) NOT NULL COMMENT '变动前余额',
  `after_balance` decimal(10, 2) NOT NULL COMMENT '变动后余额',
  `ref_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '关联业务ID',
  `ref_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '关联业务类型',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注说明',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '积分变动记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of points_history
-- ----------------------------
INSERT INTO `points_history` VALUES (1, 2, 1, 10, 200.00, 0.00, 200.00, 'RCH17743752709566572', 'RECHARGE', '充值-超值优惠', '2026-03-25 02:01:11');
INSERT INTO `points_history` VALUES (2, 1, 1, 2, 10.00, 0.00, 10.00, NULL, NULL, '每日登录奖励', '2026-03-25 02:29:16');
INSERT INTO `points_history` VALUES (3, 1, 1, 10, 200.00, 10.00, 210.00, 'RCH17747890152887934', 'RECHARGE', '充值-超值优惠', '2026-03-29 20:56:55');
INSERT INTO `points_history` VALUES (4, 2, 1, 2, 10.00, 200.00, 210.00, NULL, NULL, '每日登录奖励', '2026-03-29 23:52:36');
INSERT INTO `points_history` VALUES (5, 2, 1, 2, 10.00, 210.00, 220.00, NULL, NULL, '每日登录奖励', '2026-03-30 01:52:33');
INSERT INTO `points_history` VALUES (6, 1, 1, 2, 10.00, 210.00, 220.00, NULL, NULL, '每日登录奖励', '2026-03-30 02:41:42');
INSERT INTO `points_history` VALUES (7, 2, 1, 10, 200.00, 220.00, 420.00, 'RCH17748173866926843', 'RECHARGE', '充值-超值优惠', '2026-03-30 04:49:47');
INSERT INTO `points_history` VALUES (8, 2, 1, 10, 200.00, 420.00, 620.00, 'RCH17748182927394499', 'RECHARGE', '充值-超值优惠', '2026-03-30 05:04:53');

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色编码',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '角色描述',
  `sort_order` int NULL DEFAULT NULL COMMENT '排序号',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `created_at` datetime(6) NOT NULL COMMENT '创建时间',
  `updated_at` datetime(6) NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `deleted_at` datetime(6) NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_code`(`role_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, 'ROLE_ADMIN', 'Admin', 'Super Admin', NULL, NULL, '2026-03-25 02:27:37.000000', '2026-03-25 02:27:37.000000', b'0', NULL);
INSERT INTO `role` VALUES (2, 'ROLE_USER', 'User', 'Normal User', NULL, NULL, '2026-03-25 02:27:37.000000', '2026-03-25 02:27:37.000000', b'0', NULL);

-- ----------------------------
-- Table structure for role_permission
-- ----------------------------
DROP TABLE IF EXISTS `role_permission`;
CREATE TABLE `role_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  `created_at` datetime(6) NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE,
  INDEX `idx_permission_id`(`permission_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色权限关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role_permission
-- ----------------------------
INSERT INTO `role_permission` VALUES (7, 1, 9, '2026-03-30 04:20:04.000000');
INSERT INTO `role_permission` VALUES (8, 1, 8, '2026-03-30 04:20:04.000000');
INSERT INTO `role_permission` VALUES (9, 1, 7, '2026-03-30 04:20:04.000000');

-- ----------------------------
-- Table structure for sys_file
-- ----------------------------
DROP TABLE IF EXISTS `sys_file`;
CREATE TABLE `sys_file`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件名',
  `file_md5` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件MD5值',
  `file_size` bigint NOT NULL COMMENT '文件大小',
  `file_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件类型',
  `file_extension` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件扩展名',
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件存储路径',
  `file_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件访问URL',
  `file_category` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'other' COMMENT '文件分类',
  `user_id` bigint NULL DEFAULT NULL COMMENT '上传用户ID',
  `reference_count` int NOT NULL DEFAULT 1 COMMENT '引用次数',
  `storage_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'local' COMMENT '存储类型',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_file_md5`(`file_md5` ASC, `file_category` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '文件管理表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_file
-- ----------------------------
INSERT INTO `sys_file` VALUES (1, 'wallhaven-d83m63_1920x1080.png', 'd15f097146860026a2499a3f0adb9766', 1583678, 'image/png', 'png', 'uploads\\avatar\\1\\202603\\4a333f32b5c24547876b81732b76a0ad.png', '/api/file/avatar/1/202603/4a333f32b5c24547876b81732b76a0ad.png', 'avatar', 1, 2, 'local', 1, '2026-03-29 23:06:30', '2026-03-29 23:11:49');
INSERT INTO `sys_file` VALUES (2, 'wallhaven-o5qdk7_1920x1080.png', 'b4a92ef37ba442f69176a68c2103e1d0', 2010586, 'image/png', 'png', 'uploads\\avatar\\2\\202603\\2069dc34f16b4c9a87e7aa481ff34264.png', '/api/file/avatar/2/202603/2069dc34f16b4c9a87e7aa481ff34264.png', 'avatar', 2, 1, 'local', 1, '2026-03-29 23:57:37', '2026-03-29 23:57:37');
INSERT INTO `sys_file` VALUES (3, 'wallhaven-x6225z_1920x1080.png', '84014fee80cc5d1b9f33e06eda8b2f02', 1367302, 'image/png', 'png', 'uploads\\avatar\\2\\202603\\8ea04f2b3a44404a81570313cde71f46.png', '/api/file/avatar/2/202603/8ea04f2b3a44404a81570313cde71f46.png', 'avatar', 2, 1, 'local', 1, '2026-03-30 02:05:00', '2026-03-30 02:05:00');
INSERT INTO `sys_file` VALUES (4, 'wallhaven-qzmqml_1920x1080.png', 'c261bbacdbdcab9f635728e668e37da2', 2387398, 'image/png', 'png', 'uploads\\avatar\\2\\202603\\5cb9e0526d3041a7be9093cfe3598bac.png', '/api/file/avatar/2/202603/5cb9e0526d3041a7be9093cfe3598bac.png', 'avatar', 2, 1, 'local', 1, '2026-03-30 02:05:10', '2026-03-30 02:05:10');
INSERT INTO `sys_file` VALUES (5, '021774804177165df6479734761ee7b3ca927c635915b31db2238_0.jpeg', '525c60637d5e6c1dd7a0df65c45c2961', 393963, 'image/jpeg', 'jpeg', 'uploads\\avatar\\2\\202603\\325b7f227d384f98bdd20ad598327b34.jpeg', '/api/file/avatar/2/202603/325b7f227d384f98bdd20ad598327b34.jpeg', 'avatar', 2, 1, 'local', 1, '2026-03-30 04:45:50', '2026-03-30 04:45:50');
INSERT INTO `sys_file` VALUES (6, 'wallhaven-yx63ol_1920x1080.png', '65525f9b04fcd084a5db74076f7bcf1b', 1942091, 'image/png', 'png', 'uploads\\avatar\\2\\202603\\ab3bd1a87e2544e589f0a356d3358d29.png', '/api/file/avatar/2/202603/ab3bd1a87e2544e589f0a356d3358d29.png', 'avatar', 2, 1, 'local', 1, '2026-03-30 04:49:33', '2026-03-30 04:49:33');

-- ----------------------------
-- Table structure for system_config
-- ----------------------------
DROP TABLE IF EXISTS `system_config`;
CREATE TABLE `system_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置键',
  `config_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置值',
  `config_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置类型：STRING、INTEGER、DECIMAL、BOOLEAN、JSON',
  `config_group` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置分组：POINTS、RECHARGE、SYSTEM、AI等',
  `config_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置名称',
  `config_desc` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '配置描述',
  `is_public` tinyint(1) NULL DEFAULT 0 COMMENT '是否公开（前端可获取）',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序序号',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NULL DEFAULT 0 COMMENT '逻辑删除标识',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_config_key`(`config_key` ASC) USING BTREE,
  INDEX `idx_config_group`(`config_group` ASC) USING BTREE,
  INDEX `idx_is_public`(`is_public` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 90 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of system_config
-- ----------------------------
INSERT INTO `system_config` VALUES (1, 'points.task_complete', '20', 'INTEGER', 'POINTS', '完成任务积分', '完成指定任务获得的积分', 1, 8, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (2, 'points.content_create', '10', 'INTEGER', 'POINTS', '内容创作积分', '发布内容获得的积分', 1, 9, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (3, 'points.content_like', '2', 'INTEGER', 'POINTS', '内容被点赞积分', '内容被点赞获得的积分', 1, 10, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (4, 'points.content_favorite', '5', 'INTEGER', 'POINTS', '内容被收藏积分', '内容被收藏获得的积分', 1, 11, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (5, 'points.comment_interact', '3', 'INTEGER', 'POINTS', '评论互动积分', '发表评论获得的积分', 1, 12, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (6, 'points.new_user_reward', '50', 'INTEGER', 'POINTS', '新用户注册奖励', '新用户注册成功获得的积分', 1, 2, '2026-03-30 01:31:39', '2026-03-30 01:47:36', 0);
INSERT INTO `system_config` VALUES (7, 'recharge.package_1_points', '60', 'INTEGER', 'RECHARGE', '体验礼包积分', '体验礼包包含的积分数', 1, 20, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (8, 'recharge.package_1_price', '6', 'DECIMAL', 'RECHARGE', '体验礼包价格', '体验礼包价格（元）', 1, 21, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (9, 'recharge.package_2_points', '200', 'INTEGER', 'RECHARGE', '超值优惠积分', '超值优惠包含的积分数', 1, 22, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (10, 'recharge.package_2_price', '18', 'DECIMAL', 'RECHARGE', '超值优惠价格', '超值优惠价格（元）', 1, 23, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (11, 'recharge.package_3_points', '800', 'INTEGER', 'RECHARGE', '尊享套餐积分', '尊享套餐包含的积分数', 1, 24, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (12, 'recharge.package_3_price', '68', 'DECIMAL', 'RECHARGE', '尊享套餐价格', '尊享套餐价格（元）', 1, 25, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (13, 'recharge.package_3_bonus', '100', 'INTEGER', 'RECHARGE', '尊享套餐赠送积分', '尊享套餐额外赠送的积分数', 1, 26, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (14, 'recharge.package_4_points', '1300', 'INTEGER', 'RECHARGE', '至尊特权积分', '至尊特权包含的积分数', 1, 27, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (15, 'recharge.package_4_price', '98', 'DECIMAL', 'RECHARGE', '至尊特权价格', '至尊特权价格（元）', 1, 28, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (16, 'recharge.package_4_bonus', '200', 'INTEGER', 'RECHARGE', '至尊特权赠送积分', '至尊特权额外赠送的积分数', 1, 29, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (17, 'ai.chat_cost_per_request', '1', 'INTEGER', 'AI', 'AI对话单次消耗积分', '每次AI对话消耗的积分数', 1, 30, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (18, 'ai.image_generate_cost', '10', 'INTEGER', 'AI', 'AI图片生成消耗积分', '每次生成图片消耗的积分数', 1, 31, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (19, 'ai.video_generate_cost', '50', 'INTEGER', 'AI', 'AI视频生成消耗积分', '每次生成视频消耗的积分数', 1, 32, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (20, 'ai.daily_free_quota', '5', 'INTEGER', 'AI', '每日免费对话次数', '每日免费AI对话次数', 1, 33, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (25, 'ai.marketing_cost_per_request', '5', 'INTEGER', 'AI', 'AI营销策略生成消耗积分', '每次营销策略生成消耗的积分数', 1, 34, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (21, 'system.site_name', 'AI智能营销平台', 'STRING', 'SYSTEM', '站点名称', '网站的名称', 1, 40, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (22, 'system.site_description', '专业的AI智能营销助手，提供营销策略分析、内容创作等服务', 'STRING', 'SYSTEM', '站点描述', '网站的描述信息', 1, 41, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (23, 'system.contact_email', 'support@example.com', 'STRING', 'SYSTEM', '联系邮箱', '客服联系邮箱', 1, 42, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (24, 'system.copyright', '© 2026 AI智能营销平台. All rights reserved.', 'STRING', 'SYSTEM', '版权信息', '页面底部版权信息', 1, 43, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (25, 'system.icp_license', '', 'STRING', 'SYSTEM', 'ICP备案号', '网站ICP备案号', 1, 44, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (26, 'system.enable_register', 'true', 'BOOLEAN', 'SYSTEM', '开放注册', '是否开放新用户注册', 0, 45, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (27, 'system.maintenance_mode', 'false', 'BOOLEAN', 'SYSTEM', '维护模式', '开启后只有管理员可访问', 0, 46, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (28, 'level.exp_per_level', '100', 'INTEGER', 'LEVEL', '每级所需经验值基数', '升级所需经验值 = 等级 * 此值', 1, 50, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (29, 'level.max_level', '100', 'INTEGER', 'LEVEL', '最大等级', '用户可达到的最高等级', 1, 51, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (30, 'content.max_text_length', '5000', 'INTEGER', 'CONTENT', '内容最大长度', '发布内容的最大字数限制', 1, 60, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (31, 'content.enable_review', 'true', 'BOOLEAN', 'CONTENT', '启用内容审核', '是否开启内容审核功能', 0, 61, '2026-03-30 01:31:39', '2026-03-30 01:31:39', 0);
INSERT INTO `system_config` VALUES (63, 'points.daily_login', '10', 'INTEGER', 'POINTS', '每日登录积分', '用户每日首次登录获得的积分', 1, 1, '2026-03-30 01:47:36', '2026-03-30 01:47:36', 0);
INSERT INTO `system_config` VALUES (64, 'points.invite_reward', '100', 'INTEGER', 'POINTS', '邀请用户奖励', '成功邀请一个用户注册获得的积分', 1, 3, '2026-03-30 01:47:36', '2026-03-30 01:47:36', 0);
INSERT INTO `system_config` VALUES (65, 'points.invite_purchase_reward', '50', 'INTEGER', 'POINTS', '邀请消费奖励', '被邀请用户首次消费时，邀请人获得的积分', 1, 4, '2026-03-30 01:47:36', '2026-03-30 01:47:36', 0);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '昵称',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `avatar` bigint NULL DEFAULT NULL COMMENT '头像文件ID',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机号',
  `dept_id` bigint NULL DEFAULT NULL COMMENT '部门ID',
  `status` int NOT NULL COMMENT '用户状态',
  `last_login_at` datetime(6) NULL DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '最后登录IP',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `created_at` datetime(6) NOT NULL COMMENT '创建时间',
  `updated_at` datetime(6) NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `deleted_at` datetime(6) NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE,
  INDEX `idx_email`(`email` ASC) USING BTREE,
  INDEX `idx_phone`(`phone` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '$2a$10$JkSvj6wT4nrSTA2KDjTnf.r7Gr8Nn8lhjNtaqoGNGfFOWuV0j9kS.', 'Administrator', NULL, 1, NULL, NULL, NULL, 1, '2026-03-30 05:06:33.723248', '0:0:0:0:0:0:0:1', NULL, '2026-03-25 02:29:37.000000', '2026-03-25 02:29:37.000000', b'0', NULL);
INSERT INTO `user` VALUES (2, 'larry', '$2a$10$G7VoXz1Rtie8usjOsT66Ru0h2iSUGSsjaM3mvDLpZjCih1voyN8.W', 'larry', NULL, 6, 'weizhuang1970@outlook.com', '17616575225', NULL, 1, '2026-03-30 05:04:27.234762', '0:0:0:0:0:0:0:1', NULL, '2026-03-29 23:52:36.298607', '2026-03-29 23:52:36.300605', b'0', NULL);

-- ----------------------------
-- Table structure for user_role
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `created_at` datetime(6) NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_role
-- ----------------------------
INSERT INTO `user_role` VALUES (3, 1, 1, '2026-03-25 02:29:37.000000');
INSERT INTO `user_role` VALUES (4, 2, 2, '2026-03-29 23:52:36.316159');

-- ----------------------------
-- Table structure for product
-- ----------------------------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '商品描述',
  `price` DECIMAL(10,2) NOT NULL DEFAULT '0.00' COMMENT '价格',
  `points` INT DEFAULT '0' COMMENT '获得积分数',
  `bonus` INT DEFAULT '0' COMMENT '赠送积分数',
  `sales` INT DEFAULT '0' COMMENT '销量',
  `image_url` VARCHAR(500) DEFAULT NULL COMMENT '图片URL',
  `sort_order` INT DEFAULT '0' COMMENT '排序号',
  `status` TINYINT DEFAULT '1' COMMENT '状态：1-上架，0-下架',
  `deleted` TINYINT(1) DEFAULT '0' COMMENT '是否删除',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- ----------------------------
-- Records of product
-- ----------------------------
INSERT INTO `product` VALUES (1, '体验礼包', '适合新用户体验的入门礼包', 6.00, 60, 0, 1248, NULL, 1, 1, 0, NOW(), NOW());
INSERT INTO `product` VALUES (2, '超值优惠', '性价比最高的积分套餐', 18.00, 200, 0, 892, NULL, 2, 1, 0, NOW(), NOW());
INSERT INTO `product` VALUES (3, '尊享套餐', '赠送额外积分的高级套餐', 68.00, 800, 100, 456, NULL, 3, 1, 0, NOW(), NOW());
INSERT INTO `product` VALUES (4, '至尊特权', '最全特权的顶级积分套餐', 98.00, 1300, 200, 234, NULL, 4, 1, 0, NOW(), NOW());

-- ----------------------------
-- Table structure for article
-- ----------------------------
DROP TABLE IF EXISTS `article`;
CREATE TABLE `article` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文章ID',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT COMMENT '正文内容',
  `excerpt` VARCHAR(500) DEFAULT NULL COMMENT '摘要',
  `type` TINYINT DEFAULT '1' COMMENT '类型：1-文章，2-教程，3-公告',
  `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL',
  `views` INT DEFAULT '0' COMMENT '浏览量',
  `likes` INT DEFAULT '0' COMMENT '点赞数',
  `comments` INT DEFAULT '0' COMMENT '评论数',
  `status` TINYINT DEFAULT '1' COMMENT '状态：1-发布，0-草稿',
  `deleted` TINYINT(1) DEFAULT '0' COMMENT '是否删除',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章表';

-- ----------------------------
-- Records of article
-- ----------------------------
INSERT INTO `article` VALUES (1, 'AI 绘画入门指南：从零开始学习 Midjourney', '详细介绍 Midjourney 的使用方法，包括提示词编写、参数设置等内容...', '详细介绍 Midjourney 的使用方法', 1, NULL, 3248, 128, 56, 1, 0, NOW(), NOW());
INSERT INTO `article` VALUES (2, 'GPT-4 API 接入完整教程', '手把手教你如何接入 GPT-4 API，包含详细的代码示例和常见问题解答...', '手把手教你如何接入 GPT-4 API', 2, NULL, 2156, 89, 42, 1, 0, NOW(), NOW());
INSERT INTO `article` VALUES (3, '平台功能更新通知（2024年2月）', '本月我们新增了 Claude Pro 支持，优化了用户体验，修复了若干问题...', '本月平台功能更新汇总', 3, NULL, 5678, 45, 23, 1, 0, NOW(), NOW());
INSERT INTO `article` VALUES (4, 'AI 写作工具深度评测', '对比市面上主流的 AI 写作工具，帮助你选择最适合的产品...', '对比市面上主流的 AI 写作工具', 1, NULL, 1823, 67, 31, 1, 0, NOW(), NOW());

SET FOREIGN_KEY_CHECKS = 1;

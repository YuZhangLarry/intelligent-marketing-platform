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

 Date: 22/02/2026
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for ai_message
-- ----------------------------
DROP TABLE IF EXISTS `ai_message`;
CREATE TABLE `ai_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',

  -- 消息分类
  `mode_type` varchar(20) NOT NULL COMMENT '模式类型: DIALOGUE/AGENT/CREATION',
  `function_type` varchar(30) NOT NULL COMMENT '功能类型: STRATEGY_ANALYSIS/CONSULTANT/POSTER_GEN/VIDEO_GEN/PRODUCT_OPTIMIZE等',

  -- 消息内容
  `content` text NOT NULL COMMENT '消息内容',
  `role` varchar(32) NOT NULL COMMENT '消息角色: USER/ASSISTANT/SYSTEM',

  -- Agent模式专用
  `task_id` varchar(64) DEFAULT NULL COMMENT '任务ID（Agent模式异步任务追踪）',

  -- 创作模式专用
  `iteration_id` varchar(64) DEFAULT NULL COMMENT '迭代ID（创作模式关联前次生成结果）',
  `asset_id` bigint DEFAULT NULL COMMENT '关联资产ID（生成的图片/视频等）',

  `tokens` int DEFAULT 0 COMMENT 'Token消耗量',

  -- 时间字段
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标识（0=未删，1=已删）',

  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id` (`user_id`) USING BTREE,
  INDEX `idx_mode_function` (`mode_type`, `function_type`) USING BTREE,
  INDEX `idx_task_id` (`task_id`) USING BTREE,
  INDEX `idx_created_at` (`created_at`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI消息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Function Type 枚举说明
-- ----------------------------
-- 对话模式 (DIALOGUE):
--   STRATEGY_ANALYSIS   - 营销策略分析
--   CONSULTANT          - 营销咨询顾问
--
-- Agent模式 (AGENT):
--   MARKETING_ASSISTANT - 智能营销助手
--   MATERIAL_OPTIMIZE   - 智能营销素材生成
--
-- 创作模式 (CREATION):
--   POSTER_GEN          - 营销海报生成
--   PRODUCT_OPTIMIZE    - 营销产品优化
--   VIDEO_GEN           - 营销视频生成

SET FOREIGN_KEY_CHECKS = 1;

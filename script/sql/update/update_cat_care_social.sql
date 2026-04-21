-- =============================================================================
-- 喵友圈增量脚本
-- =============================================================================
-- 完整 DDL 已包含在 update_cat_care_ygm_core.sql（ygm_moment / ygm_topic / ygm_like /
-- ygm_comment / ygm_follow）。若目标库已执行 core 脚本，则无需再执行本文件。
-- 此处保留占位，供后续仅社交表结构变更（ALTER）时使用。
-- =============================================================================

ALTER TABLE `ygm_moment`
  ADD COLUMN `media_oss_ids` JSON DEFAULT NULL COMMENT '资源服务 ossId 列表（JSON 数组）' AFTER `media_urls`;

ALTER TABLE `ygm_moment`
  ADD COLUMN `cover_oss_id` VARCHAR(64) DEFAULT NULL COMMENT '视频封面 ossId（首帧/系统缩略图）' AFTER `media_oss_ids`;

CREATE TABLE IF NOT EXISTS `ygm_moment_collect` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`    BIGINT UNSIGNED NOT NULL,
  `moment_id`  BIGINT UNSIGNED NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_moment` (`user_id`, `moment_id`),
  KEY `idx_moment_id` (`moment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='动态收藏关系表';

SELECT 1;

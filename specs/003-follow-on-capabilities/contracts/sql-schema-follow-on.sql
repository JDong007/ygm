-- =============================================================================
-- 003-follow-on-capabilities — 增量 DDL（在 001 sql-schema.sql 基线之上执行）
-- 执行前请确认已初始化 ygm_* 基线表（见 script/sql/update/update_cat_care_ygm_core.sql）
-- =============================================================================

SET NAMES utf8mb4;

-- ---------------------------------------------------------------------------
-- 订单诉求（纠纷）
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `ygm_order_dispute` (
  `id`                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_id`           BIGINT UNSIGNED NOT NULL,
  `initiator_user_id`  BIGINT UNSIGNED NOT NULL COMMENT '发起人用户ID',
  `respondent_user_id`   BIGINT UNSIGNED NOT NULL COMMENT '相对方用户ID',
  `dispute_type`       TINYINT NOT NULL DEFAULT 1 COMMENT '1服务质量 2费用 3其他',
  `title`              VARCHAR(128) NOT NULL,
  `description`        TEXT,
  `status`             TINYINT NOT NULL DEFAULT 0 COMMENT '0已提交 1处理中 2待对方 3已解决 4已驳回 5已撤销',
  `resolution_summary` VARCHAR(512) DEFAULT NULL COMMENT '对双方可见的处理结论摘要',
  `refund_amount`      DECIMAL(10, 2) DEFAULT NULL COMMENT '裁定或协商一致的退款金额',
  `refund_status`      TINYINT NOT NULL DEFAULT 0 COMMENT '0无 1待发起 2处理中 3已完成 4失败',
  `tenant_id`          VARCHAR(16) DEFAULT NULL,
  `created_at`         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `closed_at`          DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`),
  KEY `idx_initiator` (`initiator_user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务订单诉求/纠纷';

CREATE TABLE IF NOT EXISTS `ygm_order_dispute_event` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `dispute_id`   BIGINT UNSIGNED NOT NULL,
  `actor_type`   TINYINT NOT NULL COMMENT '1用户 2系统 3运营',
  `actor_user_id` BIGINT UNSIGNED DEFAULT NULL,
  `event_type`   TINYINT NOT NULL COMMENT '1补充说明 2阶段变更 3退款状态更新',
  `content`      TEXT,
  `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_dispute` (`dispute_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单诉求流转记录';

-- ---------------------------------------------------------------------------
-- 寻猫候选匹配（AI/人工确认）
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `ygm_lost_cat_match_candidate` (
  `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `lost_cat_id`     BIGINT UNSIGNED NOT NULL,
  `clue_id`         BIGINT UNSIGNED NOT NULL,
  `score`           DECIMAL(5, 4) DEFAULT NULL COMMENT '0~1 相似度或模型分',
  `confidence_label` TINYINT NOT NULL DEFAULT 0 COMMENT '0低 1中 2高',
  `human_status`    TINYINT NOT NULL DEFAULT 0 COMMENT '0待处理 1疑似 2排除',
  `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_lost` (`lost_cat_id`),
  KEY `idx_clue` (`clue_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='寻猫线索匹配候选';

-- ---------------------------------------------------------------------------
-- TNR 活动与报名（意向可见）
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `ygm_tnr_activity` (
  `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `feeding_point_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '可为空：全城活动',
  `title`           VARCHAR(128) NOT NULL,
  `description`     VARCHAR(512) DEFAULT NULL,
  `start_time`      DATETIME DEFAULT NULL,
  `end_time`        DATETIME DEFAULT NULL,
  `max_participants` INT DEFAULT NULL,
  `status`          TINYINT NOT NULL DEFAULT 1 COMMENT '0草稿 1报名中 2已满 3结束',
  `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_point` (`feeding_point_id`),
  KEY `idx_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='TNR/救助活动';

CREATE TABLE IF NOT EXISTS `ygm_tnr_signup` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `activity_id`  BIGINT UNSIGNED NOT NULL,
  `user_id`      BIGINT UNSIGNED NOT NULL,
  `status`       TINYINT NOT NULL DEFAULT 0 COMMENT '0待审核 1已确认 2已取消',
  `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_act_user` (`activity_id`, `user_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='TNR活动报名';

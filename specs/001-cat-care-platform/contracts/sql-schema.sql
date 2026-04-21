-- ===================================================================
-- 约个喵平台 · MySQL 数据库脚本（与设计文档 v1.0 2026-04-08 对齐）
-- ===================================================================
-- 表数量：44（13 个业务模块）
-- 业务表前缀：ygm_（与工程 ygm 命名一致）。列名 mjs_id / mjs_no、配置键 mjs_* 等为喵洁士相关语义，非表前缀。
-- 数据库：MySQL 8.0+　字符集：utf8mb4　排序规则：utf8mb4_unicode_ci　引擎：InnoDB
--
-- 相对旧版合约的调整（摘要）：
-- 1. 补全设计文档中的全部表；统一使用 ygm_* 前缀。
-- 2. 新增 ygm_sys_config 的 CREATE，再执行初始化 INSERT（修复原脚本缺表即插入的问题）。
-- 3. ygm_cleaner_profile 与文档一致：去掉 first_aid_img（证书可走 OSS 扩展字段或后续迭代再加）。
-- 4. ygm_order_record / ygm_order_video / ygm_ai_report 字段与文档 v1.0 一致（含 photos、expire_at、喵星云统计字段等）。
-- 5. ygm_cat_relative 使用 (cat_id, target_cat_id) 与 status，与「猫亲家」流程一致。
-- 6. 本仓库仅服务「前端/App 调用的业务 API」；不包含管理端元数据表（如 sys_menu/sys_role）类数据。
-- ===================================================================

CREATE DATABASE IF NOT EXISTS `ygm_cat_care`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `ygm_cat_care`;

SET NAMES utf8mb4;

-- ===================================================================
-- 三、用户中心模块
-- ===================================================================

CREATE TABLE `ygm_user` (
  `id`                       BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `user_no`                  VARCHAR(32) NOT NULL COMMENT '用户编号，如 U202604070001',
  `username`                 VARCHAR(64) NOT NULL COMMENT '用户名（登录用）',
  `password`                 VARCHAR(128) NOT NULL COMMENT '密码（BCrypt加密）',
  `phone`                    VARCHAR(20) NOT NULL COMMENT '手机号',
  `nickname`                 VARCHAR(64) DEFAULT NULL COMMENT '昵称',
  `avatar`                   VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
  `gender`                   TINYINT NOT NULL DEFAULT 0 COMMENT '性别：0未知 1男 2女',
  `birthday`                 DATE DEFAULT NULL COMMENT '生日',
  `email`                    VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  `user_type`                VARCHAR(8) NOT NULL DEFAULT 'user' COMMENT '用户类型：user-铲屎官 mjs-喵洁士 all-两者皆是',
  `status`                   TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1正常 2黑名单',
  `emergency_contact_name`   VARCHAR(32) DEFAULT NULL COMMENT '紧急联系人姓名',
  `emergency_contact_phone`  VARCHAR(20) DEFAULT NULL COMMENT '紧急联系人电话',
  `point_balance`            INT NOT NULL DEFAULT 0 COMMENT '积分余额',
  `open_id`                  VARCHAR(128) DEFAULT NULL COMMENT '微信openid',
  `union_id`                 VARCHAR(128) DEFAULT NULL COMMENT '微信unionid',
  `last_login_time`          DATETIME DEFAULT NULL COMMENT '最近登录时间',
  `last_login_ip`            VARCHAR(64) DEFAULT NULL COMMENT '最近登录IP',
  `tenant_id`                VARCHAR(16) NOT NULL DEFAULT '000000' COMMENT '租户ID',
  `created_at`               DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`               DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at`               DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_no` (`user_no`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_open_id` (`open_id`),
  KEY `idx_status` (`status`),
  KEY `idx_user_type` (`user_type`),
  KEY `idx_user_status` (`status`, `created_at`),
  KEY `idx_user_type_ct` (`user_type`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户主表';

-- ===================================================================
-- 兼容迁移：将旧版 TINYINT user_type 改为字符串（若字段已是 VARCHAR 可忽略）
-- 约定：1->user，2->mjs，3->all
-- ===================================================================
-- 注意：执行前请确认表名为 ygm_user（非 user）。若你实际表名不同，请自行调整。
-- ALTER TABLE `ygm_user` MODIFY COLUMN `user_type` VARCHAR(8) NOT NULL DEFAULT 'user' COMMENT '用户类型：user-铲屎官 mjs-喵洁士 all-两者皆是';
-- UPDATE `ygm_user` SET `user_type` = CASE `user_type` WHEN 1 THEN 'user' WHEN 2 THEN 'mjs' WHEN 3 THEN 'all' ELSE 'user' END;

CREATE TABLE `ygm_user_auth` (
  `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`          BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `real_name`        VARCHAR(32) NOT NULL COMMENT '真实姓名',
  `id_card`          VARCHAR(256) NOT NULL COMMENT '身份证号（AES加密）',
  `id_card_front`    VARCHAR(512) DEFAULT NULL COMMENT '身份证正面URL',
  `id_card_back`     VARCHAR(512) DEFAULT NULL COMMENT '身份证反面URL',
  `face_photo`       VARCHAR(512) DEFAULT NULL COMMENT '人脸识别照片URL',
  `face_pass`        TINYINT NOT NULL DEFAULT 0 COMMENT '人脸识别：0未过 1已过',
  `no_crime_cert`    VARCHAR(512) DEFAULT NULL COMMENT '无犯罪证明URL',
  `no_crime_status`  TINYINT NOT NULL DEFAULT 0 COMMENT '无犯罪核查：0待核查 1核查中 2已通过 3不通过',
  `auth_status`      TINYINT NOT NULL DEFAULT 0 COMMENT '认证状态：0待审核 1审核中 2已通过 3拒绝',
  `reject_reason`    VARCHAR(256) DEFAULT NULL,
  `auth_time`        DATETIME DEFAULT NULL COMMENT '认证通过时间',
  `reviewer_id`      BIGINT UNSIGNED DEFAULT NULL COMMENT '审核人ID',
  `created_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_auth_status` (`auth_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='实名认证表';

CREATE TABLE `ygm_user_address` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`        BIGINT UNSIGNED NOT NULL,
  `contact_name`   VARCHAR(32) NOT NULL COMMENT '联系人姓名',
  `contact_phone`  VARCHAR(20) NOT NULL COMMENT '联系人电话',
  `province`       VARCHAR(32) NOT NULL,
  `city`           VARCHAR(32) NOT NULL,
  `district`       VARCHAR(32) NOT NULL,
  `address`        VARCHAR(256) NOT NULL COMMENT '详细地址',
  `longitude`      DECIMAL(10,6) DEFAULT NULL COMMENT '经度',
  `latitude`       DECIMAL(10,6) DEFAULT NULL COMMENT '纬度',
  `house_type`     TINYINT DEFAULT NULL COMMENT '1公寓 2别墅 3平房',
  `door_pwd`       VARCHAR(256) DEFAULT NULL COMMENT '门锁密码（AES加密）',
  `has_pet`        TINYINT NOT NULL DEFAULT 0 COMMENT '是否有宠物',
  `pet_count`      TINYINT NOT NULL DEFAULT 0,
  `remark`         VARCHAR(512) DEFAULT NULL COMMENT '备注（如：猫怕生）',
  `is_default`     TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认：0否 1是',
  `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at`     DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_location` (`longitude`, `latitude`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户地址表';

-- ===================================================================
-- 四、喵洁士模块
-- ===================================================================

CREATE TABLE `ygm_cleaner_profile` (
  `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`          BIGINT UNSIGNED NOT NULL COMMENT '关联用户ID',
  `mjs_no`           VARCHAR(32) NOT NULL COMMENT '喵洁士编号',
  `service_years`    TINYINT NOT NULL DEFAULT 0 COMMENT '养猫年限',
  `cat_types`        VARCHAR(64) DEFAULT NULL COMMENT '擅长类型，逗号分隔',
  `has_first_aid`    TINYINT NOT NULL DEFAULT 0 COMMENT '是否有急救证书',
  `id_card_front_oss_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '身份证正面资源 OSS 主键（sys_oss.oss_id）',
  `id_card_back_oss_id`  BIGINT UNSIGNED DEFAULT NULL COMMENT '身份证反面资源 OSS 主键（sys_oss.oss_id）',
  `intro`            TEXT DEFAULT NULL COMMENT '个人简介',
  `level`            TINYINT NOT NULL DEFAULT 1 COMMENT '等级 Lv1-Lv6',
  `level_name`       VARCHAR(32) DEFAULT NULL COMMENT '等级名称',
  `total_orders`     INT NOT NULL DEFAULT 0 COMMENT '总接单数',
  `completed_orders` INT NOT NULL DEFAULT 0 COMMENT '已完成订单数',
  `rating`           DECIMAL(3,1) NOT NULL DEFAULT 5.0 COMMENT '综合评分',
  `good_rate`        DECIMAL(5,2) NOT NULL DEFAULT 100.00 COMMENT '好评率（%）',
  `repurchase_rate`  DECIMAL(5,2) NOT NULL DEFAULT 0.00 COMMENT '复购率（%）',
  `deposit_amount`   DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '保证金金额',
  `deposit_status`   TINYINT NOT NULL DEFAULT 0 COMMENT '0未缴 1已缴',
  `insurance_status` TINYINT NOT NULL DEFAULT 0 COMMENT '0未购 1已购',
  `apply_status`     TINYINT NOT NULL DEFAULT 0 COMMENT '0未申请 1待审核 2培训中 3已通过 4拒绝',
  `status`           TINYINT NOT NULL DEFAULT 1 COMMENT '在线状态：0休息 1接单中',
  `created_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at`       DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  UNIQUE KEY `uk_mjs_no` (`mjs_no`),
  KEY `idx_level` (`level`),
  KEY `idx_rating` (`rating`),
  KEY `idx_apply_status` (`apply_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='喵洁士资料表';

CREATE TABLE `ygm_cleaner_area` (
  `id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `cleaner_id`        BIGINT UNSIGNED NOT NULL COMMENT '喵洁士ID（ygm_cleaner_profile.id）',
  `province`          VARCHAR(32) NOT NULL,
  `city`              VARCHAR(32) NOT NULL,
  `district`          VARCHAR(32) NOT NULL,
  `street`            VARCHAR(64) DEFAULT NULL,
  `center_longitude`  DECIMAL(10,6) NOT NULL COMMENT '区域中心经度',
  `center_latitude`   DECIMAL(10,6) NOT NULL COMMENT '区域中心纬度',
  `service_radius`    INT NOT NULL DEFAULT 5000 COMMENT '服务半径（米）',
  `created_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_cleaner_id` (`cleaner_id`),
  KEY `idx_location` (`center_longitude`, `center_latitude`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='喵洁士服务区域表';

CREATE TABLE `ygm_service_note` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `cleaner_id`   BIGINT UNSIGNED NOT NULL COMMENT '填写的喵洁士ID',
  `address_id`   BIGINT UNSIGNED NOT NULL COMMENT '关联地址ID',
  `note_type`    TINYINT NOT NULL COMMENT '1猫咪特性 2环境注意 3风险提示',
  `content`      VARCHAR(512) NOT NULL COMMENT '备注内容',
  `is_anonymous` TINYINT NOT NULL DEFAULT 1 COMMENT '0实名 1匿名',
  `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_address_id` (`address_id`),
  KEY `idx_cleaner_id` (`cleaner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务备注表（避雷针）';

CREATE TABLE `ygm_cleaner_schedule` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `cleaner_id`   BIGINT UNSIGNED NOT NULL,
  `week_day`     TINYINT NOT NULL COMMENT '星期：1-7',
  `start_time`   TIME NOT NULL COMMENT '可接单开始时间',
  `end_time`     TIME NOT NULL COMMENT '可接单结束时间',
  `max_orders`   TINYINT NOT NULL DEFAULT 3 COMMENT '当日最大接单量',
  `is_available` TINYINT NOT NULL DEFAULT 1 COMMENT '0不接单 1接单',
  `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cleaner_weekday` (`cleaner_id`, `week_day`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='喵洁士排班表';

CREATE TABLE `ygm_cleaner_income` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `cleaner_id`  BIGINT UNSIGNED NOT NULL,
  `order_id`    BIGINT UNSIGNED DEFAULT NULL COMMENT '关联订单ID',
  `income_type` TINYINT NOT NULL COMMENT '1订单收入 2奖励 3提现 4退款扣除',
  `amount`      DECIMAL(10,2) NOT NULL COMMENT '金额（正=收入，负=支出）',
  `balance`     DECIMAL(10,2) NOT NULL COMMENT '变动后余额',
  `remark`      VARCHAR(256) DEFAULT NULL,
  `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_cleaner_id` (`cleaner_id`),
  KEY `idx_income_type` (`income_type`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='喵洁士收入明细表';

CREATE TABLE `ygm_withdraw` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `cleaner_id`     BIGINT UNSIGNED NOT NULL,
  `amount`         DECIMAL(10,2) NOT NULL COMMENT '提现金额',
  `account_type`   TINYINT NOT NULL COMMENT '1微信 2支付宝 3银行卡',
  `account_info`   VARCHAR(256) NOT NULL COMMENT '账户信息（加密）',
  `status`         TINYINT NOT NULL DEFAULT 0 COMMENT '0处理中 1已打款 2已拒绝',
  `reject_reason`  VARCHAR(256) DEFAULT NULL,
  `pay_time`       DATETIME DEFAULT NULL,
  `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_cleaner_id` (`cleaner_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='提现申请表';

-- ===================================================================
-- 五、订单模块
-- ===================================================================

CREATE TABLE `ygm_order` (
  `id`                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_no`              VARCHAR(32) NOT NULL COMMENT '订单号',
  `order_type`            TINYINT NOT NULL COMMENT '1铲屎 2喂猫 3陪玩 4综合托管 5医疗陪护',
  `user_id`               BIGINT UNSIGNED NOT NULL COMMENT '铲屎官用户ID',
  `mjs_id`                BIGINT UNSIGNED DEFAULT NULL COMMENT '喵洁士ID',
  `address_id`            BIGINT UNSIGNED DEFAULT NULL COMMENT '服务地址ID（可由 address_info.id 冗余）',
  `address_info`          JSON DEFAULT NULL COMMENT '服务地址快照JSON',
  `cat_count`             TINYINT NOT NULL DEFAULT 1,
  `cat_info`              JSON DEFAULT NULL COMMENT '猫咪信息JSON',
  `service_start_time`    DATETIME NOT NULL,
  `service_end_time`      DATETIME NOT NULL,
  `service_duration`      INT DEFAULT NULL COMMENT '服务时长（分钟）',
  `service_days`          TINYINT NOT NULL DEFAULT 1,
  `special_requirements`  VARCHAR(512) DEFAULT NULL,
  `original_price`        DECIMAL(10,2) NOT NULL COMMENT '原价',
  `discount_amount`       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `pay_amount`            DECIMAL(10,2) NOT NULL COMMENT '实付金额',
  `pay_way`               TINYINT DEFAULT NULL COMMENT '1微信 2支付宝',
  `pay_time`              DATETIME DEFAULT NULL,
  `pay_status`            TINYINT NOT NULL DEFAULT 0 COMMENT '0未支付 1已支付',
  `status`                TINYINT NOT NULL DEFAULT 0 COMMENT '0待分配 1待服务 2服务中 3待确认 4已完成 5已取消',
  `cancel_reason`         VARCHAR(256) DEFAULT NULL,
  `assign_time`           DATETIME DEFAULT NULL COMMENT '分配喵洁士时间',
  `start_time`            DATETIME DEFAULT NULL COMMENT '实际开始时间',
  `complete_time`         DATETIME DEFAULT NULL,
  `emergency_contact_id`  BIGINT UNSIGNED DEFAULT NULL,
  `platform_commission`   DECIMAL(10,2) DEFAULT NULL COMMENT '平台佣金',
  `cleaner_income`        DECIMAL(10,2) DEFAULT NULL COMMENT '喵洁士实得',
  `settle_status`         TINYINT NOT NULL DEFAULT 0 COMMENT '0未结算 1已结算',
  `settle_time`           DATETIME DEFAULT NULL,
  `created_at`            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at`            DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_mjs_id` (`mjs_id`),
  KEY `idx_status` (`status`),
  KEY `idx_service_time` (`service_start_time`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_order_status` (`status`, `service_start_time`),
  KEY `idx_order_user` (`user_id`, `created_at`),
  KEY `idx_order_mjs` (`mjs_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务订单主表';

CREATE TABLE `ygm_order_record` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_id`      BIGINT UNSIGNED NOT NULL,
  `record_type`   TINYINT NOT NULL COMMENT '1到达 2开始 3喂食 4铲屎 5陪玩 6异常 7离开',
  `content`       VARCHAR(512) DEFAULT NULL,
  `photos`        JSON DEFAULT NULL COMMENT '照片URL数组',
  `longitude`     DECIMAL(10,6) DEFAULT NULL COMMENT '打卡经度',
  `latitude`      DECIMAL(10,6) DEFAULT NULL COMMENT '打卡纬度',
  `is_abnormal`   TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1异常',
  `abnormal_type` TINYINT DEFAULT NULL COMMENT '1门窗未关 2呕吐物 3水碗干涸 4其他',
  `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_record_type` (`record_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务记录表';

CREATE TABLE `ygm_order_video` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_id`     BIGINT UNSIGNED NOT NULL,
  `video_url`    VARCHAR(512) NOT NULL COMMENT '视频URL（OSS）',
  `start_time`   DATETIME NOT NULL COMMENT '录制开始时间',
  `end_time`     DATETIME NOT NULL COMMENT '录制结束时间',
  `duration`     INT NOT NULL COMMENT '时长（秒）',
  `file_size`    BIGINT DEFAULT NULL COMMENT '文件大小（字节）',
  `expire_at`    DATETIME DEFAULT NULL COMMENT '视频过期时间（默认7天）',
  `ai_processed` TINYINT NOT NULL DEFAULT 0 COMMENT '0待处理 1处理中 2已完成',
  `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务视频表';

CREATE TABLE `ygm_ai_report` (
  `id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_id`          BIGINT UNSIGNED NOT NULL,
  `generate_time`     DATETIME NOT NULL COMMENT '报告生成时间',
  `highlight_moments` JSON DEFAULT NULL COMMENT '高光时刻数组',
  `abnormal_alerts`   JSON DEFAULT NULL COMMENT '异常警报数组',
  `feeding_times`     TINYINT NOT NULL DEFAULT 0 COMMENT '喂食次数',
  `water_times`       TINYINT NOT NULL DEFAULT 0 COMMENT '换水次数',
  `litter_times`      TINYINT NOT NULL DEFAULT 0 COMMENT '清砂次数',
  `play_duration`     SMALLINT NOT NULL DEFAULT 0 COMMENT '陪玩时长（分钟）',
  `cat_mood`          VARCHAR(16) DEFAULT NULL COMMENT 'happy/normal/anxious',
  `created_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI巡检报告表（喵星云）';

-- ===================================================================
-- 六、猫咪档案模块
-- ===================================================================

CREATE TABLE `ygm_cat_profile` (
  `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `cat_no`          VARCHAR(32) NOT NULL COMMENT '猫咪编号',
  `user_id`         BIGINT UNSIGNED NOT NULL,
  `cat_name`        VARCHAR(64) NOT NULL,
  `avatar`          VARCHAR(512) DEFAULT NULL,
  `avatar_oss_id`   BIGINT UNSIGNED DEFAULT NULL COMMENT '头像资源 OSS 主键（sys_oss.oss_id）',
  `breed`           VARCHAR(64) DEFAULT NULL,
  `birthday`        DATE DEFAULT NULL,
  `gender`          TINYINT NOT NULL DEFAULT 0 COMMENT '0未知 1公 2母',
  `weight`          DECIMAL(4,2) DEFAULT NULL COMMENT '体重kg',
  `color`           VARCHAR(64) DEFAULT NULL COMMENT '毛色',
  `character_tags`  JSON DEFAULT NULL,
  `is_neutered`     TINYINT NOT NULL DEFAULT 0,
  `neuter_date`     DATE DEFAULT NULL,
  `health_status`   TINYINT NOT NULL DEFAULT 1 COMMENT '1健康 2亚健康 3生病',
  `medical_history` TEXT DEFAULT NULL,
  `diet_habits`     VARCHAR(512) DEFAULT NULL,
  `emergency_notes` TEXT DEFAULT NULL,
  `card_style`      TINYINT NOT NULL DEFAULT 1 COMMENT '名片样式1-5',
  `is_public`       TINYINT NOT NULL DEFAULT 1 COMMENT '0私密 1公开',
  `view_count`      INT NOT NULL DEFAULT 0,
  `rub_count`       INT NOT NULL DEFAULT 0 COMMENT '被蹭次数',
  `relative_cat_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '猫亲家快捷关联（可选）',
  `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at`      DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cat_no` (`cat_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_is_public` (`is_public`),
  KEY `idx_cat_public` (`is_public`, `view_count`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='猫咪档案主表';

CREATE TABLE `ygm_cat_vaccine` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `cat_id`       BIGINT UNSIGNED NOT NULL,
  `vaccine_name` VARCHAR(64) NOT NULL,
  `vaccine_date` DATE NOT NULL,
  `next_date`    DATE DEFAULT NULL,
  `hospital`     VARCHAR(128) DEFAULT NULL,
  `remind_sent`  TINYINT NOT NULL DEFAULT 0,
  `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_cat_id` (`cat_id`),
  KEY `idx_next_date` (`next_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='疫苗记录表';

CREATE TABLE `ygm_cat_relative` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `cat_id`        BIGINT UNSIGNED NOT NULL,
  `target_cat_id` BIGINT UNSIGNED NOT NULL,
  `status`        TINYINT NOT NULL DEFAULT 0 COMMENT '0待确认 1已接受 2已拒绝',
  `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cat_pair` (`cat_id`, `target_cat_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='猫亲家关系表';

-- ===================================================================
-- 七、喵友圈（社交）模块
-- ===================================================================

CREATE TABLE `ygm_moment` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`       BIGINT UNSIGNED NOT NULL,
  `content`       TEXT DEFAULT NULL,
  `content_type`  TINYINT NOT NULL DEFAULT 1 COMMENT '1图文 2视频',
  `media_urls`    JSON DEFAULT NULL,
  `media_oss_ids` JSON DEFAULT NULL COMMENT '资源服务 ossId 列表（JSON 数组）',
  `cover_oss_id`  VARCHAR(64) DEFAULT NULL COMMENT '视频封面 ossId（首帧/系统缩略图）',
  `topic_id`      BIGINT UNSIGNED DEFAULT NULL,
  `cat_id`        BIGINT UNSIGNED DEFAULT NULL,
  `location`      VARCHAR(128) DEFAULT NULL,
  `longitude`     DECIMAL(10,6) DEFAULT NULL,
  `latitude`      DECIMAL(10,6) DEFAULT NULL,
  `like_count`    INT NOT NULL DEFAULT 0,
  `comment_count` INT NOT NULL DEFAULT 0,
  `collect_count` INT NOT NULL DEFAULT 0,
  `view_count`    INT NOT NULL DEFAULT 0,
  `content_level` TINYINT NOT NULL DEFAULT 1 COMMENT '1普通 2优质 3官方推荐',
  `audit_status`  TINYINT NOT NULL DEFAULT 0 COMMENT '0待审核 1通过 2拒绝',
  `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at`    DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_topic_id` (`topic_id`),
  KEY `idx_location` (`longitude`, `latitude`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_content_level` (`content_level`),
  KEY `idx_moment_created` (`created_at`, `content_level`),
  KEY `idx_moment_location` (`longitude`, `latitude`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='喵友圈动态表';

CREATE TABLE `ygm_topic` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `topic_name`  VARCHAR(50) NOT NULL,
  `topic_icon`  VARCHAR(512) DEFAULT NULL,
  `description` VARCHAR(200) DEFAULT NULL,
  `is_hot`      TINYINT NOT NULL DEFAULT 0,
  `post_count`  INT NOT NULL DEFAULT 0,
  `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_is_hot` (`is_hot`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='话题表';

CREATE TABLE `ygm_comment` (
  `id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `moment_id`         BIGINT UNSIGNED NOT NULL,
  `user_id`           BIGINT UNSIGNED NOT NULL,
  `parent_id`         BIGINT UNSIGNED DEFAULT NULL,
  `reply_to_user_id`  BIGINT UNSIGNED DEFAULT NULL,
  `content`           VARCHAR(500) NOT NULL,
  `created_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_moment_id` (`moment_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

CREATE TABLE `ygm_like` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT UNSIGNED NOT NULL,
  `target_type` TINYINT NOT NULL COMMENT '1动态 2评论 3猫咪',
  `target_id`   BIGINT UNSIGNED NOT NULL,
  `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_target` (`user_id`, `target_type`, `target_id`),
  KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='点赞表';

CREATE TABLE `ygm_moment_collect` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`    BIGINT UNSIGNED NOT NULL,
  `moment_id`  BIGINT UNSIGNED NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_moment` (`user_id`, `moment_id`),
  KEY `idx_moment_id` (`moment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='动态收藏关系表';

CREATE TABLE `ygm_follow` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT UNSIGNED NOT NULL COMMENT '关注者',
  `follow_type` TINYINT NOT NULL COMMENT '1用户 2猫咪',
  `target_id`   BIGINT UNSIGNED NOT NULL,
  `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_follow` (`user_id`, `follow_type`, `target_id`),
  KEY `idx_target` (`follow_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='关注表';

CREATE TABLE `ygm_voice_analysis` (
  `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`         BIGINT UNSIGNED NOT NULL,
  `cat_id`          BIGINT UNSIGNED DEFAULT NULL,
  `voice_url`       VARCHAR(512) NOT NULL,
  `analysis_result` VARCHAR(512) DEFAULT NULL,
  `confidence`      VARCHAR(16) DEFAULT NULL,
  `emotion_tag`     VARCHAR(32) DEFAULT NULL,
  `share_card_url`  VARCHAR(512) DEFAULT NULL,
  `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_cat_id` (`cat_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='声音翻译记录表';

-- ===================================================================
-- 八、领养模块
-- ===================================================================

CREATE TABLE `ygm_adoption` (
  `id`                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`               BIGINT UNSIGNED NOT NULL COMMENT '送养用户',
  `cat_name`              VARCHAR(64) NOT NULL,
  `breed`                 VARCHAR(64) DEFAULT NULL,
  `age_month`             SMALLINT DEFAULT NULL COMMENT '年龄（月）',
  `gender`                TINYINT DEFAULT NULL,
  `health_status`         TINYINT DEFAULT NULL,
  `neuter_status`         TINYINT DEFAULT NULL,
  `photos`                JSON DEFAULT NULL,
  `description`           TEXT,
  `adoption_requirements` VARCHAR(500) DEFAULT NULL,
  `reward_amount`         DECIMAL(10,2) DEFAULT NULL,
  `status`                TINYINT NOT NULL DEFAULT 1 COMMENT '1待领养 2已领养 3下架',
  `audit_status`          TINYINT NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2拒绝',
  `created_at`            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at`            DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='送养信息表';

CREATE TABLE `ygm_adoption_apply` (
  `id`                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `adoption_id`         BIGINT UNSIGNED NOT NULL,
  `applicant_user_id`   BIGINT UNSIGNED NOT NULL,
  `housing_type`        TINYINT DEFAULT NULL COMMENT '住宅类型',
  `has_screen_windows`  TINYINT NOT NULL DEFAULT 0 COMMENT '是否有纱窗',
  `home_visit_video`    VARCHAR(512) DEFAULT NULL COMMENT '家访视频URL',
  `extra_info`          JSON DEFAULT NULL COMMENT '问卷扩展',
  `status`              TINYINT NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2拒绝',
  `created_at`          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_adoption` (`adoption_id`),
  KEY `idx_applicant` (`applicant_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='领养申请表';

CREATE TABLE `ygm_adoption_followup` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `adoption_id`   BIGINT UNSIGNED NOT NULL,
  `apply_id`      BIGINT UNSIGNED DEFAULT NULL,
  `followup_day`  SMALLINT NOT NULL COMMENT '30/90/180',
  `due_date`      DATE NOT NULL,
  `remind_sent`   TINYINT NOT NULL DEFAULT 0,
  `content`       TEXT,
  `completed_at`  DATETIME DEFAULT NULL,
  `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_adoption` (`adoption_id`),
  KEY `idx_due` (`due_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='领养回访记录';

-- ===================================================================
-- 九、商城模块
-- ===================================================================

CREATE TABLE `ygm_mall_category` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `parent_id`     BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `category_name` VARCHAR(50) NOT NULL,
  `category_icon` VARCHAR(512) DEFAULT NULL,
  `sort_order`    INT NOT NULL DEFAULT 0,
  `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类';

CREATE TABLE `ygm_mall_product` (
  `id`                      BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `category_id`             BIGINT UNSIGNED NOT NULL,
  `product_name`            VARCHAR(100) NOT NULL,
  `product_desc`            TEXT,
  `main_image`              VARCHAR(512) DEFAULT NULL,
  `merchant_type`           TINYINT NOT NULL DEFAULT 1 COMMENT '1自营 2POP',
  `is_subscription`         TINYINT NOT NULL DEFAULT 0,
  `subscription_discount`   DECIMAL(3,2) DEFAULT NULL,
  `is_group_buy`            TINYINT NOT NULL DEFAULT 0,
  `sale_price`              DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '展示价（明细价以SKU为准）',
  `stock`                   INT NOT NULL DEFAULT 0 COMMENT '总库存汇总或主仓',
  `sales_count`             INT NOT NULL DEFAULT 0,
  `is_hot`                  TINYINT NOT NULL DEFAULT 0,
  `status`                  TINYINT NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  `created_at`              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at`              DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_name` (`product_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

CREATE TABLE `ygm_mall_sku` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `product_id`  BIGINT UNSIGNED NOT NULL,
  `sku_name`    VARCHAR(50) NOT NULL,
  `sale_price`  DECIMAL(10,2) NOT NULL,
  `cost_price`  DECIMAL(10,2) DEFAULT NULL,
  `stock`       INT NOT NULL DEFAULT 0,
  `sku_attrs`   JSON DEFAULT NULL,
  `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='SKU表';

CREATE TABLE `ygm_mall_cart` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT UNSIGNED NOT NULL,
  `sku_id`      BIGINT UNSIGNED NOT NULL,
  `quantity`    INT NOT NULL DEFAULT 1,
  `is_selected` TINYINT NOT NULL DEFAULT 1,
  `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_sku` (`user_id`, `sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车';

CREATE TABLE `ygm_mall_order` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`        BIGINT UNSIGNED NOT NULL,
  `order_no`       VARCHAR(32) NOT NULL,
  `order_type`     TINYINT NOT NULL DEFAULT 1 COMMENT '1普通 2团购 3订阅',
  `total_amount`   DECIMAL(10,2) NOT NULL,
  `charity_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '公益捐赠金额',
  `status`         TINYINT NOT NULL DEFAULT 0 COMMENT '0待支付 1待发货 2待收货 3已完成 4已取消',
  `address_id`     BIGINT UNSIGNED DEFAULT NULL,
  `pay_status`     TINYINT NOT NULL DEFAULT 0,
  `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at`     DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商城订单';

CREATE TABLE `ygm_mall_order_item` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_id`     BIGINT UNSIGNED NOT NULL,
  `sku_id`       BIGINT UNSIGNED NOT NULL,
  `product_name` VARCHAR(128) NOT NULL,
  `sku_name`     VARCHAR(128) NOT NULL,
  `main_image`   VARCHAR(512) NOT NULL,
  `unit_price`   DECIMAL(10,2) NOT NULL,
  `quantity`     SMALLINT NOT NULL,
  `subtotal`     DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商城订单明细（快照）';

CREATE TABLE `ygm_mall_subscription` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`        BIGINT UNSIGNED NOT NULL,
  `sku_id`         BIGINT UNSIGNED NOT NULL,
  `cycle_type`     TINYINT NOT NULL COMMENT '1周 2月',
  `next_ship_date` DATE DEFAULT NULL,
  `status`         TINYINT NOT NULL DEFAULT 1 COMMENT '0暂停 1有效',
  `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订阅计划';

-- ===================================================================
-- 十、寻猫模块
-- ===================================================================

CREATE TABLE `ygm_lost_cat` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`        BIGINT UNSIGNED NOT NULL,
  `title`          VARCHAR(128) NOT NULL,
  `description`    TEXT,
  `photos`         JSON DEFAULT NULL,
  `longitude`      DECIMAL(10,6) DEFAULT NULL,
  `latitude`       DECIMAL(10,6) DEFAULT NULL,
  `reward_amount`  DECIMAL(10,2) DEFAULT NULL,
  `status`         TINYINT NOT NULL DEFAULT 0 COMMENT '0寻找中 1已找回 2已放弃',
  `winner_clue_id` BIGINT UNSIGNED DEFAULT NULL,
  `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at`     DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_loc` (`longitude`, `latitude`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='寻猫启示';

CREATE TABLE `ygm_lost_cat_clue` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `lost_cat_id`  BIGINT UNSIGNED NOT NULL,
  `user_id`      BIGINT UNSIGNED NOT NULL COMMENT '线索提供者',
  `content`      VARCHAR(512) NOT NULL,
  `photos`       JSON DEFAULT NULL,
  `reward_paid`  TINYINT NOT NULL DEFAULT 0,
  `status`       TINYINT NOT NULL DEFAULT 0 COMMENT '0待确认 1有效 2无效',
  `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_lost` (`lost_cat_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='寻猫线索';

-- ===================================================================
-- 十一、评价模块
-- ===================================================================

CREATE TABLE `ygm_evaluation` (
  `id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_id`          BIGINT UNSIGNED NOT NULL,
  `evaluator_id`      BIGINT UNSIGNED NOT NULL,
  `evaluatee_id`      BIGINT UNSIGNED NOT NULL,
  `evaluator_type`    TINYINT NOT NULL COMMENT '1铲屎官评喵洁士 2喵洁士评铲屎官',
  `service_quality`   TINYINT DEFAULT NULL,
  `punctuality`       TINYINT DEFAULT NULL,
  `professionalism`   TINYINT DEFAULT NULL,
  `care_attitude`     TINYINT DEFAULT NULL,
  `video_record`      TINYINT DEFAULT NULL,
  `communication`     TINYINT DEFAULT NULL,
  `environment`       TINYINT DEFAULT NULL,
  `description_match` TINYINT DEFAULT NULL,
  `friendliness`      TINYINT DEFAULT NULL,
  `overall_rating`    DECIMAL(2,1) NOT NULL,
  `content`           TEXT,
  `tags`              JSON DEFAULT NULL,
  `photos`            JSON DEFAULT NULL,
  `is_anonymous`      TINYINT NOT NULL DEFAULT 0,
  `reply_content`     TEXT,
  `reply_time`        DATETIME DEFAULT NULL,
  `appeal_reason`     TEXT,
  `appeal_status`     TINYINT DEFAULT NULL,
  `created_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at`        DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_evaluator` (`order_id`, `evaluator_type`),
  KEY `idx_evaluatee_id` (`evaluatee_id`),
  KEY `idx_overall_rating` (`overall_rating`),
  KEY `idx_eval_created` (`created_at`, `overall_rating`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- ===================================================================
-- 十二、AI 功能模块
-- ===================================================================

CREATE TABLE `ygm_ai_score` (
  `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`          BIGINT UNSIGNED NOT NULL,
  `cat_id`           BIGINT UNSIGNED DEFAULT NULL,
  `photo_url`        VARCHAR(512) NOT NULL,
  `appearance_score` TINYINT DEFAULT NULL,
  `cuteness_score`   TINYINT DEFAULT NULL,
  `health_score`     TINYINT DEFAULT NULL,
  `activity_score`   TINYINT DEFAULT NULL,
  `overall_score`    TINYINT DEFAULT NULL,
  `breed_rank_hint`  VARCHAR(64) DEFAULT NULL COMMENT '品种内排名提示',
  `report_card_url`  VARCHAR(512) DEFAULT NULL,
  `compare_result`   VARCHAR(200) DEFAULT NULL,
  `created_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_cat` (`cat_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI猫咪评分记录';

CREATE TABLE `ygm_ai_session` (
  `id`           VARCHAR(64) NOT NULL COMMENT '会话ID',
  `user_id`      BIGINT UNSIGNED NOT NULL,
  `cat_id`       BIGINT UNSIGNED DEFAULT NULL,
  `consult_type` TINYINT NOT NULL DEFAULT 1 COMMENT '1问答 2症状自查 3饮食 4选品 5紧急',
  `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI咨询会话';

CREATE TABLE `ygm_ai_message` (
  `id`                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `session_id`            VARCHAR(64) NOT NULL,
  `role`                  TINYINT NOT NULL COMMENT '1用户 2AI',
  `content`               TEXT,
  `visit_level`           TINYINT DEFAULT NULL COMMENT '1居家 2建议就诊 3立即就医',
  `related_hospital_id`   BIGINT UNSIGNED DEFAULT NULL,
  `related_product_ids`   JSON DEFAULT NULL,
  `created_at`            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_session` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI咨询消息';

-- ===================================================================
-- 十三、公益模块
-- ===================================================================

CREATE TABLE `ygm_hospital` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `name`        VARCHAR(128) NOT NULL,
  `address`     VARCHAR(256) DEFAULT NULL,
  `phone`       VARCHAR(32) DEFAULT NULL,
  `longitude`   DECIMAL(10,6) DEFAULT NULL,
  `latitude`    DECIMAL(10,6) DEFAULT NULL,
  `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_loc` (`longitude`, `latitude`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='合作医院';

CREATE TABLE `ygm_feeding_point` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`        BIGINT UNSIGNED NOT NULL COMMENT '上报用户',
  `location_name`  VARCHAR(100) DEFAULT NULL,
  `address`        VARCHAR(200) DEFAULT NULL,
  `longitude`      DECIMAL(10,6) NOT NULL,
  `latitude`       DECIMAL(10,6) NOT NULL,
  `service_radius` INT DEFAULT NULL,
  `photos`         JSON DEFAULT NULL,
  `cat_count`      INT DEFAULT NULL,
  `is_neutered`    TINYINT DEFAULT NULL,
  `urgency_level`  TINYINT NOT NULL DEFAULT 1 COMMENT '1一般 2较急 3紧急',
  `heat_value`     INT NOT NULL DEFAULT 0,
  `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at`     DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_loc` (`longitude`, `latitude`),
  KEY `idx_heat` (`heat_value`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='投喂点';

CREATE TABLE `ygm_tnr_donation` (
  `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`         BIGINT UNSIGNED NOT NULL,
  `donation_type`   TINYINT NOT NULL COMMENT '1积分 2现金',
  `points_amount`   INT DEFAULT NULL,
  `cash_amount`     DECIMAL(10,2) DEFAULT NULL,
  `target_point_id` BIGINT UNSIGNED DEFAULT NULL,
  `coupon_type`     TINYINT DEFAULT NULL,
  `status`          TINYINT NOT NULL DEFAULT 0 COMMENT '0待核销 1已核销',
  `hospital_id`     BIGINT UNSIGNED DEFAULT NULL,
  `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_point` (`target_point_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='TNR捐赠记录';

-- ===================================================================
-- 十四、消息通知模块
-- ===================================================================

CREATE TABLE `ygm_notification` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT UNSIGNED NOT NULL,
  `type`        TINYINT NOT NULL COMMENT '1系统 2订单 3社交 4活动 5公益',
  `title`       VARCHAR(128) NOT NULL,
  `body`        VARCHAR(512) DEFAULT NULL,
  `source_type` VARCHAR(32) DEFAULT NULL,
  `source_id`   BIGINT UNSIGNED DEFAULT NULL,
  `extra`       JSON DEFAULT NULL,
  `is_read`     TINYINT NOT NULL DEFAULT 0,
  `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_read` (`user_id`, `is_read`),
  KEY `idx_source` (`source_type`, `source_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知表';

CREATE TABLE `ygm_push_setting` (
  `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`          BIGINT UNSIGNED NOT NULL,
  `order_notify`     TINYINT NOT NULL DEFAULT 1,
  `social_notify`    TINYINT NOT NULL DEFAULT 1,
  `marketing_notify` TINYINT NOT NULL DEFAULT 0,
  `created_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='推送开关';

-- ===================================================================
-- 十五、系统配置模块
-- ===================================================================

CREATE TABLE `ygm_sys_config` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `config_key`    VARCHAR(64) NOT NULL,
  `config_value`  TEXT NOT NULL,
  `description`   VARCHAR(256) DEFAULT NULL,
  `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='约个喵业务配置';

INSERT INTO `ygm_sys_config` (`config_key`, `config_value`, `description`) VALUES
('mjs_deposit_amount', '500.00', '喵洁士保证金金额（元）'),
('order_commission_rate', '0.20', '平台服务佣金比例（20%）'),
('order_auto_confirm_hours', '48', '超时自动确认完成（小时）'),
('video_expire_days', '7', '服务视频保存天数'),
('ai_score_free_daily', '1', '每日免费AI评分次数'),
('lost_cat_notify_radius', '3000', '寻猫通知推送半径（米）'),
('charity_food_per_order', '50', '每笔订单捐赠猫粮（克）'),
('mjs_level_thresholds', '[0,10,30,60,100,150]', '喵洁士各等级订单门槛JSON'),
('platform_name', '约个喵', '平台名称'),
('customer_service_phone', '400-000-0000', '客服电话');

-- 管理端菜单/角色等元数据不在本脚本范围内。

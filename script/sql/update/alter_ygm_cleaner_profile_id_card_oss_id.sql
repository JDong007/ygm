-- 已有库增量：喵洁士申请资料补充身份证正反面 OSS 主键
-- 对应前端字段：idCardFrontOssId / idCardBackOssId
-- 执行前请确认库名；若列已存在可跳过。

ALTER TABLE `ygm_cleaner_profile`
  ADD COLUMN `id_card_front_oss_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '身份证正面资源 OSS 主键（sys_oss.oss_id）' AFTER `has_first_aid`,
  ADD COLUMN `id_card_back_oss_id`  BIGINT UNSIGNED DEFAULT NULL COMMENT '身份证反面资源 OSS 主键（sys_oss.oss_id）' AFTER `id_card_front_oss_id`;

-- 若你在生产库里仍沿用旧状态注释，可同步更新注释（不影响数据）
-- ALTER TABLE `ygm_cleaner_profile`
--   MODIFY COLUMN `apply_status` TINYINT NOT NULL DEFAULT 0 COMMENT '0未申请 1待审核 2培训中 3已通过 4拒绝';


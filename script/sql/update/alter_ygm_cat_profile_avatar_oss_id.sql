-- 已有库增量：猫咪档案头像关联资源 OSS 主键（与 ygm_cat_profile.avatar URL 可并存）
-- 执行前请确认库名；若列已存在可跳过。

ALTER TABLE `ygm_cat_profile`
  ADD COLUMN `avatar_oss_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '头像资源 OSS 主键（sys_oss.oss_id）' AFTER `avatar`;

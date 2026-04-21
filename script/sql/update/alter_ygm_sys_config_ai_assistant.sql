-- 猫咪助手每日用户发言上限（可按运营调整）
INSERT INTO `ygm_sys_config` (`config_key`, `config_value`, `description`)
VALUES ('ai_assistant_daily_cap', '30', '猫咪助手每日用户消息条数上限')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`);

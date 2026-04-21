-- 订单服务地址改为 JSON 快照存储；address_id 改为可空（可由快照 id 冗余）
ALTER TABLE `ygm_order`
    ADD COLUMN `address_info` JSON NULL COMMENT '服务地址快照JSON' AFTER `address_id`;

ALTER TABLE `ygm_order`
    MODIFY COLUMN `address_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '服务地址ID（可由 address_info.id 冗余，兼容旧数据）';

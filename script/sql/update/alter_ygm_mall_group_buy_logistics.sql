-- 003 US5：团购截止时间与商城订单物流展示字段（在 cat-care 核心库执行）
SET NAMES utf8mb4;

ALTER TABLE `ygm_mall_product`
  ADD COLUMN `group_buy_end_at` DATETIME DEFAULT NULL COMMENT '团购截止时间（仅 is_group_buy=1 时有效）' AFTER `is_group_buy`;

ALTER TABLE `ygm_mall_order`
  ADD COLUMN `logistics_carrier` VARCHAR(64) DEFAULT NULL COMMENT '承运方' AFTER `pay_status`,
  ADD COLUMN `logistics_tracking_no` VARCHAR(128) DEFAULT NULL COMMENT '运单号' AFTER `logistics_carrier`,
  ADD COLUMN `logistics_nodes` JSON DEFAULT NULL COMMENT '物流节点（可选）' AFTER `logistics_tracking_no`;

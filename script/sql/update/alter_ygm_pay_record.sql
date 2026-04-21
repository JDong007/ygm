-- 支付流水：与订单一对多可扩展；当前预下单写一条待支付，回调成功置成功。
CREATE TABLE IF NOT EXISTS `ygm_pay_record` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT,
  `order_id`     BIGINT       NOT NULL COMMENT 'ygm_order.id',
  `order_no`     VARCHAR(64)  NOT NULL COMMENT '业务订单号',
  `out_trade_no` VARCHAR(128) NOT NULL COMMENT '商户支付单号（渠道 out_trade_no）',
  `pay_channel`  TINYINT      NOT NULL COMMENT '1微信 2支付宝',
  `amount`       DECIMAL(10, 2) NOT NULL,
  `status`       TINYINT      NOT NULL DEFAULT 0 COMMENT '0待支付 1成功 2关闭',
  `third_trade_no` VARCHAR(128) DEFAULT NULL COMMENT '渠道交易号',
  `created_at`   DATETIME     DEFAULT NULL,
  `updated_at`   DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_out_trade_no` (`out_trade_no`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='约个喵支付流水';

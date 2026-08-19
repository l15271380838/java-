ALTER TABLE `pms_product`
  ADD COLUMN `stock` INT NOT NULL DEFAULT 100 AFTER `price`;

CREATE TABLE `oms_payment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `payment_no` VARCHAR(64) NOT NULL,
  `order_id` BIGINT NOT NULL,
  `order_no` VARCHAR(64) NOT NULL,
  `user_id` BIGINT NOT NULL,
  `amount` DECIMAL(10, 2) NOT NULL,
  `channel` VARCHAR(32) NOT NULL,
  `status` VARCHAR(32) NOT NULL,
  `inventory_deducted` TINYINT NOT NULL DEFAULT 0,
  `callback_trade_no` VARCHAR(64) DEFAULT NULL,
  `callback_payload` VARCHAR(500) DEFAULT NULL,
  `paid_at` DATETIME DEFAULT NULL,
  `failed_at` DATETIME DEFAULT NULL,
  `failure_reason` VARCHAR(255) DEFAULT NULL,
  `closed_at` DATETIME DEFAULT NULL,
  `closed_reason` VARCHAR(255) DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  `created_by` BIGINT DEFAULT NULL,
  `updated_by` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL,
  `updated_at` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_oms_payment_payment_no` (`payment_no`),
  UNIQUE KEY `uk_oms_payment_order_id` (`order_id`),
  KEY `idx_oms_payment_order_id_id` (`order_id`, `id`),
  KEY `idx_oms_payment_user_id_id` (`user_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

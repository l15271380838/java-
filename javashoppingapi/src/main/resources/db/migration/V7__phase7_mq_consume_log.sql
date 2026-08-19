CREATE TABLE `mq_consume_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `message_id` VARCHAR(128) NOT NULL,
  `message_type` VARCHAR(64) NOT NULL,
  `business_key` VARCHAR(128) NOT NULL,
  `consumer` VARCHAR(64) NOT NULL,
  `consumed_at` DATETIME NOT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  `created_by` BIGINT DEFAULT NULL,
  `updated_by` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL,
  `updated_at` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_mq_consume_log_message_id` (`message_id`),
  KEY `idx_mq_consume_log_business_key` (`business_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

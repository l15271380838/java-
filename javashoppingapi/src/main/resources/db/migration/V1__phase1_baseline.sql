CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(64) NOT NULL,
  `nickname` VARCHAR(64) NOT NULL,
  `password_hash` VARCHAR(64) NOT NULL,
  `salt` VARCHAR(32) NOT NULL,
  `status` VARCHAR(16) NOT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  `created_by` BIGINT DEFAULT NULL,
  `updated_by` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL,
  `updated_at` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `role_code` VARCHAR(64) NOT NULL,
  `role_name` VARCHAR(64) NOT NULL,
  `remark` VARCHAR(255) DEFAULT NULL,
  `status` VARCHAR(16) NOT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  `created_by` BIGINT DEFAULT NULL,
  `updated_by` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL,
  `updated_at` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_role_code` (`role_code`),
  UNIQUE KEY `uk_sys_role_name` (`role_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `sys_user_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `role_id` BIGINT NOT NULL,
  `created_by` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_role_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `sys_role`
(`id`, `role_code`, `role_name`, `remark`, `status`, `deleted`, `created_by`, `updated_by`, `created_at`, `updated_at`)
VALUES
(1, 'ADMIN', '超级管理员', 'Seeded phase 1 administrator role', 'ENABLE', 0, 1, 1, NOW(), NOW());

INSERT INTO `sys_user`
(`id`, `username`, `nickname`, `password_hash`, `salt`, `status`, `deleted`, `created_by`, `updated_by`, `created_at`, `updated_at`)
VALUES
(1, 'admin', '超级管理员', '33dcda35e2ea0f6b5a6a9f1a76ce9f6e', '2e5b1c9d4a6f8b0c', 'ENABLE', 0, 1, 1, NOW(), NOW());

INSERT INTO `sys_user_role`
(`id`, `user_id`, `role_id`, `created_by`, `created_at`)
VALUES
(1, 1, 1, 1, NOW());

# 一期数据库结构

## 数据表

### `sys_user`
- `id` bigint，主键，自增
- `username` varchar(64)，非空，唯一
- `nickname` varchar(64)，非空
- `password_hash` varchar(64)，非空
- `salt` varchar(32)，非空
- `status` varchar(16)，非空
- `deleted` tinyint，非空，默认 0
- `created_by` bigint，可空
- `updated_by` bigint，可空
- `created_at` datetime，非空
- `updated_at` datetime，非空

### `sys_role`
- `id` bigint，主键，自增
- `role_code` varchar(64)，非空，唯一
- `role_name` varchar(64)，非空，唯一
- `remark` varchar(255)，可空
- `status` varchar(16)，非空
- `deleted` tinyint，非空，默认 0
- `created_by` bigint，可空
- `updated_by` bigint，可空
- `created_at` datetime，非空
- `updated_at` datetime，非空

### `sys_user_role`
- `id` bigint，主键，自增
- `user_id` bigint，非空
- `role_id` bigint，非空
- `created_by` bigint，可空
- `created_at` datetime，非空
- 在 (`user_id`, `role_id`) 上建立唯一索引

## 初始化数据
- 创建一个角色编码为 `ADMIN` 的 `ADMIN` 角色。
- 创建一个用户名为 `admin` 的超级管理员用户。
- 将超级管理员用户绑定到 `ADMIN` 角色。

## 删除策略
- `sys_user` 与 `sys_role` 使用逻辑删除。
- `sys_user_role` 在重新分配时使用物理删除。

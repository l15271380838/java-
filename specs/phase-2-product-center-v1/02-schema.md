# 二期商品中心 V1 数据结构

## `pms_category`
- `id` bigint，主键
- `name` varchar(64)，唯一
- `status` varchar(16)
- `sort` int，默认 0
- 审计字段与逻辑删除字段与一期数据表保持一致

## `pms_product`
- `id` bigint，主键
- `category_id` bigint，非空
- `name` varchar(128)，非空
- `product_sn` varchar(64)，唯一
- `price` decimal(10,2)，非空
- `description` varchar(500)，可空
- `status` varchar(16)
- 审计字段与逻辑删除字段与一期数据表保持一致

## 规则
- 分类仅支持单级结构。
- 每个商品必须且只能属于一个分类。
- 正在被商品使用的分类不能删除。

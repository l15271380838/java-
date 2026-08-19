# 四期订单中心 V1 数据结构

## 表职责概览
- `oms_order`：订单主表，保存一笔订单的头信息、收货地址快照、金额汇总和订单状态。
- `oms_order_item`：订单明细表，保存一笔订单里买了哪些商品、每个商品买了几件、成交时商品快照是什么。
- `oms_order_submit_token`：订单防重表，保存确认下单时生成的一次性提交令牌，防止用户重复点击或重复请求生成多张订单。

## `oms_order`
- 建表目的：这张表表示“一笔订单”本身，主要承载订单级别的信息，适合做订单列表、订单详情、状态流转和金额汇总。
- 为什么要单独建这张表：因为订单和订单商品是 1 对多关系，订单公共信息如果和商品行混在一起，会产生大量重复字段，也不利于后续做取消、支付、发货等状态管理。
- `id` bigint，主键
- `order_no` varchar(64)，唯一订单号
- `user_id` bigint，当前下单用户
- `status` varchar(32)，订单状态
- `receiver_name` varchar(64)，收货人快照
- `receiver_phone` varchar(32)，手机号快照
- `receiver_province` varchar(64)，省份快照
- `receiver_city` varchar(64)，城市快照
- `receiver_district` varchar(64)，区县快照
- `receiver_detail_address` varchar(255)，详细地址快照
- `item_count` int，商品行数
- `total_quantity` int，商品总件数
- `total_amount` decimal(10,2)，订单总金额
- `pay_amount` decimal(10,2)，应付金额
- `cancelled_at` datetime，可空，取消时间
- `cancelled_reason` varchar(255)，可空，取消原因
- 审计字段与逻辑删除字段与前几期保持一致

## `oms_order_item`
- 建表目的：这张表表示“订单里的每一行商品”，一条记录对应本次下单中的一个商品快照和购买数量。
- 为什么要单独建这张表：因为一笔订单通常会有多个商品，必须拆成明细表来保存商品行数据，这样才能清楚表达一个订单买了什么、每个商品多少钱、买了多少件。
- `id` bigint，主键
- `order_id` bigint，所属订单
- `user_id` bigint，下单用户
- `product_id` bigint，原商品 ID
- `category_id` bigint，可空，原分类 ID
- `product_name` varchar(128)，商品名称快照
- `product_sn` varchar(64)，商品编码快照
- `category_name` varchar(64)，分类名称快照
- `product_price` decimal(10,2)，成交单价快照
- `quantity` int，购买数量
- `subtotal_amount` decimal(10,2)，小计金额
- 审计字段与逻辑删除字段与前几期保持一致

## `oms_order_submit_token`
- 建表目的：这是一张“辅助表”，不是订单核心业务数据，而是专门用来做提交防重，保证同一次结算动作只能成功创建一张订单。
- 为什么要单独建这张表：前端按钮防连点不可靠，用户刷新页面、重复提交、网络重试都可能让后端收到多次下单请求，所以要由服务端记录并消费一次性令牌。
- `id` bigint，主键
- `submit_token` varchar(64)，唯一提交令牌
- `user_id` bigint，令牌所属用户
- `consumed` tinyint，是否已消费
- `order_id` bigint，可空，消费后关联的订单 ID
- `consumed_at` datetime，可空，消费时间
- 审计字段与逻辑删除字段与前几期保持一致

## 表之间的关系
- `oms_order` 和 `oms_order_item` 是 1 对多关系：一笔订单可以有多条商品明细。
- `oms_order_submit_token` 和 `oms_order` 是“消费后关联”关系：令牌消费成功后，会记录本次创建出来的订单 ID。
- 查询订单列表时，通常先查 `oms_order`；查询订单详情时，再结合 `oms_order_item` 读取商品明细。

## 规则
- 四期订单只允许从“当前登录用户已勾选购物车”生成。
- 订单必须保存地址快照和商品快照，后续商品改名、改价、地址变更都不能污染历史订单。
- 一个 `submit_token` 只能成功消费一次。
- 订单状态四期只落地 `PENDING_PAYMENT`、`CANCELLED`、`PAID` 三个值，其中 `PAID` 仅为后续兼容预留。

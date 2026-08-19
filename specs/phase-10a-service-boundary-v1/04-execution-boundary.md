# 十期 A：执行边界

## 本期允许做的事
- 拆分第 10 期文档为 10A 和 10B。
- 新增 `shopping-gateway`、`shopping-product-service` 和 `shopping-legacy-api` 的最小运行样例。
- 通过商品查询读链路验证服务注册、网关转发和独立部署。
- 保留共享 MySQL、Redis、RabbitMQ 和 JWT secret 作为过渡方案。

## 本期明确不做
- 全量业务服务拆分。
- 分库分表、数据迁移和独立数据源治理。
- 分布式事务、Saga、TCC、本地消息表升级。
- 链路追踪、熔断、限流、灰度发布、服务网格。
- 订单提交、支付回调、库存扣减的跨服务拆分。
- 前端业务页面重构。

## 10B 的固定边界
- 只拆 `/api/shop/products`
- 只拆 `/api/shop/products/categories`
- 只拆 `/api/shop/products/{id}`
- 其他 `/api/**` 继续走 `shopping-legacy-api`

## 边界控制原则
- 只要出现“需要再拆第二条业务链路才能证明可用”，就已经超出本期范围。
- 只要出现“需要引入一致性治理组件才能推进”，就应该暂停并回退范围。

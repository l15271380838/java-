# 十期 B：最小服务化验证

## 阶段目标
- 在不扩大业务范围的前提下，跑通一个最小微服务样例。
- 重点验证网关、服务注册发现、配置管理和独立部署入口，而不是追求大而全的服务化改造。

## 这一阶段要做的事
- 新增 `shopping-gateway`
- 引入 `Nacos` 作为注册发现和最小配置中心
- 保留现有后端作为 `shopping-legacy-api`
- 新增 `shopping-product-service`
- 通过商品查询读链路验证服务拆分后的入口是否可运行

## 这一阶段只做哪条链路
- `GET /api/shop/products`
- `GET /api/shop/products/categories`
- `GET /api/shop/products/{id}`

## 路由策略
- `/api/shop/products/**` 走 `shopping-product-service`
- 其他 `/api/**` 继续走 `shopping-legacy-api`

## 这一阶段不做什么
- 不拆订单、支付、库存
- 不引入 OpenFeign 作为验收前提
- 不新增服务间聚合接口
- 不做分布式事务和治理组件全家桶

## 成功标准
- 网关、Nacos、`shopping-legacy-api`、`shopping-product-service` 能启动并注册。
- 前端仍通过 `/api/**` 访问，不改业务页面。
- 商品查询链路经网关访问时响应结构与当前前端兼容。
- 未拆接口仍由 `shopping-legacy-api` 正常承接。

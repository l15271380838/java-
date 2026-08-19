# 十期 B：验收场景

## 运行
- `shopping-gateway`、`shopping-legacy-api`、`shopping-product-service` 和 `nacos` 能成功启动。
- 服务能完成注册，且可以从 Nacos 控制台看到。

## 链路
- 通过网关访问 `/api/shop/products` 时，由 `shopping-product-service` 返回兼容当前前端的结果。
- 通过网关访问 `/api/shop/products/categories` 和 `/api/shop/products/{id}` 时，由 `shopping-product-service` 返回兼容当前前端的结果。
- 通过网关访问登录、订单、地址等未拆接口时，仍由 `shopping-legacy-api` 正常返回。

## 边界
- 停掉 `shopping-product-service` 后，商品查询链路不可用，但其他未拆接口仍由 `shopping-legacy-api` 正常承接。
- 本期实现中没有引入订单、支付、库存的跨服务拆分。

## 文档与验证
- `specs/phase-10a-service-boundary-v1` 与 `specs/phase-10b-microservice-validation-v1` 已补齐文档。
- `scripts/phase-10-smoke.sh` 能覆盖登录、商品链路和未拆接口回归。

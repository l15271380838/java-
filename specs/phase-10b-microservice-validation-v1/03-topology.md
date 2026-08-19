# 十期 B：最小样例拓扑

## 服务组成
- `shopping-gateway`：统一 API 入口
- `shopping-legacy-api`：承接除商品查询外的全部现有接口
- `shopping-product-service`：承接商品查询读链路
- `nacos`：注册发现与最小配置中心
- `mysql`、`redis`、`rabbitmq`：继续复用当前基础依赖
- `web`：前端静态站点，由 Nginx 代理 `/api` 到网关

## 请求流向
- 浏览器 -> `web`
- `web` -> `shopping-gateway`
- `shopping-gateway` -> `shopping-product-service` 或 `shopping-legacy-api`

## 本期数据边界
- `shopping-product-service` 与 `shopping-legacy-api` 暂时共享现有 MySQL。
- 本期不做表拆分和数据迁移。
- Redis、RabbitMQ 继续由 `shopping-legacy-api` 使用，`shopping-product-service` 不依赖它们完成功能闭环。

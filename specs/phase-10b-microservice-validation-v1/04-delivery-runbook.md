# 十期 B：交付运行手册

## 交付边界

本期只做单机、单套最小微服务验证样例：

- `shopping-gateway` 作为统一 API 入口
- `nacos` 提供注册发现和最小配置中心入口
- `shopping-legacy-api` 保留现有大部分接口
- `shopping-product-service` 承接商品查询读链路
- `web` 仍由 Nginx 托管前端静态资源，并将 `/api` 代理到网关

本期不做分库、分布式事务、OpenFeign 必选验证、链路追踪、熔断限流、Kubernetes、灰度发布、CI/CD 和多地域部署。

## 启动

在仓库根目录执行：

~~~
cp .env.phase9.example .env.phase10
~~~

按需要修改数据库密码、Redis 密码、RabbitMQ 密码和 `JWT_SECRET` 后启动：

~~~
docker compose --env-file .env.phase10 -f docker-compose.phase10.yml up -d --build
~~~

查看服务状态：

~~~
docker compose --env-file .env.phase10 -f docker-compose.phase10.yml ps
~~~

## 验证

基础链路：

~~~
curl http://localhost:8088/nginx-health
curl http://localhost:8088/api/health
curl http://localhost:8088/api/shop/products
~~~

执行最小冒烟验证：

~~~
./scripts/phase-10-smoke.sh
~~~

## 日志与排障

优先排查顺序：

1. 看 `nacos`、`gateway`、`legacy-api`、`product-service` 是否都已启动。
2. 看 `gateway` 是否成功注册并加载路由。
3. 看 `product-service` 是否成功注册并连上数据库。
4. 再区分是商品查询链路失败，还是其他未拆接口失败。

常用日志命令：

~~~
docker compose --env-file .env.phase10 -f docker-compose.phase10.yml logs -f gateway
docker compose --env-file .env.phase10 -f docker-compose.phase10.yml logs -f legacy-api
docker compose --env-file .env.phase10 -f docker-compose.phase10.yml logs -f product-service
~~~

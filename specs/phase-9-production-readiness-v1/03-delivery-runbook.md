# 九期交付运行手册

## 交付边界

本期只做单机、单实例、可复现的生产化样例：

- 后端打包为 Spring Boot fat jar，并提供 `prod` profile。
- 前端构建为静态 `dist`，由 Nginx 托管。
- Nginx 将 `/api` 反向代理到 API 容器。
- Compose 编排 API、前端、MySQL、Redis 和 RabbitMQ。
- Actuator 提供健康探针和基础指标。
- 日志输出到标准输出，由 Docker 负责收集。

本期不做 Kubernetes、服务注册发现、Prometheus/Grafana 全套、ELK、链路追踪、集群高可用、灰度发布、自动回滚、CI/CD 和备份恢复平台。

## 启动

在仓库根目录执行：

~~~
cp .env.phase9.example .env.phase9
~~~

修改数据库密码、Redis 密码、RabbitMQ 密码和 `JWT_SECRET` 后启动：

~~~
docker compose --env-file .env.phase9 -f docker-compose.phase9.yml up -d --build
~~~

查看容器状态：

~~~
docker compose --env-file .env.phase9 -f docker-compose.phase9.yml ps
~~~

## 验证

Nginx 和 API 基础链路：

~~~
curl http://localhost:8088/nginx-health
curl http://localhost:8088/api/health
~~~

完整检查：

~~~
./scripts/phase-9-smoke.sh
~~~

后端的 readiness 会检查数据库、Redis 和 RabbitMQ：

~~~
docker compose --env-file .env.phase9 -f docker-compose.phase9.yml exec api curl http://127.0.0.1:8080/actuator/health/readiness
~~~

`/actuator/metrics` 需要管理员 JWT，不对公网匿名开放。

## 日志和排障

应用日志不写入应用容器文件，而是输出到标准输出：

~~~
docker compose --env-file .env.phase9 -f docker-compose.phase9.yml logs -f api
docker compose --env-file .env.phase9 -f docker-compose.phase9.yml logs -f web
docker compose --env-file .env.phase9 -f docker-compose.phase9.yml logs mysql
~~~

排障顺序：

1. 查看 `ps`，确认容器是否处于 `healthy`。
2. 查看 API 启动日志，确认 Flyway 和 Spring Boot 是否启动完成。
3. 查看 API readiness，区分应用进程问题和依赖服务问题。
4. 查看 Nginx 日志，确认静态资源和 `/api` 代理是否命中。
5. 再查看具体业务接口响应和异常堆栈。

## 简单压测

压测脚本只请求无副作用的 `/api/health`：

~~~
REQUESTS=200 CONCURRENCY=10 ./scripts/phase-9-load-test.sh
~~~

结果重点观察失败请求、平均响应时间和并发提升后的变化，不以单次数字作为生产容量承诺。

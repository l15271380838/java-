# 十一期 B：交付运行手册

## 交付边界

本期只做单机、单套、最小发现链路样例：

- `shopping-gateway`
- `shopping-nacos-lab`
- `nacos`

本期不接业务服务和前端站点。

## 启动

在仓库根目录执行：

~~~
cp .env.phase11.example .env.phase11
docker compose --env-file .env.phase11 -f docker-compose.phase11b.yml up -d --build
~~~

查看服务状态：

~~~
docker compose --env-file .env.phase11 -f docker-compose.phase11b.yml ps
~~~

## 验证

默认访问地址：

- `Nacos` 控制台：`http://localhost:8858/nacos`
- `Gateway`：`http://localhost:8089`

基础检查：

~~~
curl http://localhost:8089/actuator/health/readiness
curl http://localhost:8089/learn/nacos/ping
~~~

完整检查：

~~~
./scripts/phase-11b-smoke.sh
~~~

## 日志与排障

优先排查顺序：

1. 先看 `nacos` 是否启动完成。
2. 看 `shopping-gateway` 和 `shopping-nacos-lab` 是否都已注册。
3. 看教学路由是网关没命中，还是目标服务不可达。
4. 再看负向场景下为什么是路由失败而不是网关进程失败。

常用命令：

~~~
docker compose --env-file .env.phase11 -f docker-compose.phase11b.yml logs -f gateway
docker compose --env-file .env.phase11 -f docker-compose.phase11b.yml logs -f nacos-lab
docker compose --env-file .env.phase11 -f docker-compose.phase11b.yml logs -f nacos
~~~

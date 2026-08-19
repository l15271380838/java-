# 十一期 A：交付运行手册

## 交付边界

本期只做最小基础样例：

- `nacos`
- `shopping-nacos-lab`

本期不接数据库、不接缓存、不接消息队列、不接业务接口。

## 启动

在仓库根目录执行：

~~~
cp .env.phase11.example .env.phase11
docker compose --env-file .env.phase11 -f docker-compose.phase11a.yml up -d --build
~~~

写入教学配置并重启教学服务：

~~~
./scripts/phase-11-bootstrap-nacos.sh
~~~

查看容器状态：

~~~
docker compose --env-file .env.phase11 -f docker-compose.phase11a.yml ps
~~~

## 验证

默认访问地址：

- `Nacos` 控制台：`http://localhost:8858/nacos`
- 教学服务：`http://localhost:8081`

基础检查：

~~~
curl http://localhost:8081/actuator/health/readiness
curl http://localhost:8081/learn/nacos/ping
curl http://localhost:8081/learn/nacos/config
~~~

完整检查：

~~~
./scripts/phase-11a-smoke.sh
~~~

## 日志与排障

优先排查顺序：

1. 先看 `nacos` 是否启动完成。
2. 再看 `shopping-nacos-lab` 是否已启动并健康。
3. 再看 bootstrap 脚本是否成功发布了 `shopping-nacos-lab.yaml`。
4. 最后区分是“服务注册失败”还是“配置读取失败”。

常用命令：

~~~
docker compose --env-file .env.phase11 -f docker-compose.phase11a.yml logs -f nacos
docker compose --env-file .env.phase11 -f docker-compose.phase11a.yml logs -f nacos-lab
~~~

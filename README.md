# JavaShopping

当前项目已完成一期用户中心、二期商品中心 v1、三期购物车与收货地址 v1、四期订单中心 v1，并补上了五期支付库存、六期缓存、七期消息异步和八期搜索报表能力。
数据库版本现已改由 Flyway 管理。

## 已实现
- `javashoppingapi`：Spring Boot 3.2 + Spring Security + JWT + MyBatis-Plus + Flyway + MySQL 8
- `javashoppingweb`：React + Vite + React Router + Ant Design
- 功能：管理员登录、用户 CRUD、角色 CRUD、用户分配角色、商品分类 CRUD、商品 CRUD、用户侧商品浏览、收货地址、购物车、订单中心
- `specs/phase-1-user-center`：一期 spec 文档
- `specs/phase-2-product-center-v1`：二期第一步 spec 文档
- `specs/phase-3-cart-address-v1`：三期 spec 文档
- `specs/phase-4-order-center-v1`：四期 spec 文档
- `specs/phase-9-production-readiness-v1`：九期生产化、部署与稳定性文档
- `specs/phase-10a-service-boundary-v1`：十期 A 服务边界与执行边界文档
- `specs/phase-10b-microservice-validation-v1`：十期 B 最小服务化验证文档
- `specs/phase-11-nacos-foundation-v1`：十一期 Nacos 基础补课导航
- `specs/phase-11a-nacos-basics-v1`：十一期 A Nacos 最小基础文档
- `specs/phase-11b-gateway-discovery-v1`：十一期 B Gateway + Nacos 最小发现链路文档

## 本地启动

### 1. 启动低内存 MySQL 容器
- 需要先启动 Docker Desktop
- 在 [javashoppingapi](/Users/mlamp/Desktop/work/java/javashopping/javashoppingapi) 目录执行：

```bash
cd javashoppingapi
docker compose up -d mysql
```

- 这个容器默认用于学习流程，特点是：
  - 只启动一个 `mysql:8.0` 服务
  - 只暴露 `3306`
  - 默认账号密码是 `root/root`
  - 只负责准备一个空的 `javashopping` 数据库
  - 不挂载持久化卷，`docker compose down` 后可直接释放资源
  - 通过较小的 InnoDB 缓冲区和连接数限制来降低学习场景下的内存占用

- 查看数据库是否就绪：

```bash
cd javashoppingapi
docker compose ps
```

- 学完后关闭数据库：

```bash
cd javashoppingapi
docker compose down
```

### 2. 启动后端
- 需要 JDK 17 及以上版本
- 在 [javashoppingapi](/Users/mlamp/Desktop/work/java/javashopping/javashoppingapi) 下执行：

```bash
export JAVA_HOME="/usr/local/opt/openjdk@21"
./mvnw spring-boot:run
```

- 可选环境变量：
  - `DB_URL`
  - `DB_USERNAME`
  - `DB_PASSWORD`
  - `JWT_SECRET`
  - `JWT_EXPIRES_IN_SECONDS`
- 默认会连接 `jdbc:mysql://localhost:3306/javashopping`
- 应用启动时会自动执行 [javashoppingapi/src/main/resources/db/migration](/Users/mlamp/Desktop/work/java/javashopping/javashoppingapi/src/main/resources/db/migration) 下的 Flyway 迁移脚本

### 3. 启动前端
- 在 [javashoppingweb](/Users/mlamp/Desktop/work/java/javashopping/javashoppingweb) 下执行：

```bash
npm install
npm run dev
```

- 前端会把 `/api` 代理到 `http://localhost:8080`

## 默认管理员
- 用户名：`admin`
- 密码：`Admin@123`

## 数据库迁移
- Flyway 迁移脚本位于 [javashoppingapi/src/main/resources/db/migration](/Users/mlamp/Desktop/work/java/javashopping/javashoppingapi/src/main/resources/db/migration)
- 新库启动方式：先起 MySQL，再启动后端，应用会自动执行 `V1`、`V2` 等迁移
- 已有一期库第一次纳管 Flyway 时，先执行显式 baseline：

```bash
cd javashoppingapi
./mvnw \
  -Dflyway.url='jdbc:mysql://localhost:3306/javashopping?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai' \
  -Dflyway.user=root \
  -Dflyway.password=root \
  flyway:baseline
```

- baseline 完成后，再正常启动后端，Flyway 会继续执行后续增量迁移

## 当前范围
- 管理员登录
- 用户列表、新增、编辑、删除、启停用、重置密码、分配角色
- 角色列表、新增、编辑、删除、启停用
- 商品分类列表、新增、编辑、删除、启停用
- 商品列表、新增、编辑、删除、上下架
- 用户侧商品浏览与加购
- 收货地址 CRUD 与默认地址切换
- 购物车增删改查、勾选结算
- 订单预览、提交订单、订单列表、订单详情、取消订单
- 商品多条件筛选、分页排序、管理员商品统计报表、CSV 导出

## 第九期：生产化部署与稳定性

第九期不改变前八期业务功能，只增加接近生产的交付和排障能力：

- 后端支持 `local`、`test`、`prod` profile。
- 后端提供 Actuator 健康探针和基础指标。
- 前端构建为静态 `dist`，由 Nginx 托管并代理 `/api`。
- Docker Compose 编排前端、后端、MySQL、Redis 和 RabbitMQ。
- 日志默认输出到容器标准输出，不在应用容器内维护日志文件。

### 第九期一键启动

在仓库根目录执行：

~~~
cp .env.phase9.example .env.phase9
# 修改 .env.phase9 中的密码和 JWT_SECRET
docker compose --env-file .env.phase9 -f docker-compose.phase9.yml up -d --build
~~~

默认访问地址为 `http://localhost:8088`。验证部署：

~~~
./scripts/phase-9-smoke.sh
~~~

查看日志：

~~~
docker compose --env-file .env.phase9 -f docker-compose.phase9.yml logs -f api
docker compose --env-file .env.phase9 -f docker-compose.phase9.yml logs -f web
~~~

执行只读健康接口压测：

~~~
./scripts/phase-9-load-test.sh
~~~

第九期明确不包含 Kubernetes、服务注册发现、Prometheus/Grafana 全套监控、ELK、集群高可用、灰度发布、自动回滚和 CI/CD。

## 第十期：10A 边界认知 / 10B 最小验证

第十期已拆成两个连续子阶段：

- `10A`：只做服务边界与执行边界文档
- `10B`：只做 `Gateway + Nacos + 商品查询读链路` 的最小运行样例

### 第十期文档入口

- [phase-10-microservice-split-v1](/Users/mlamp/Desktop/work/java/javashopping/specs/phase-10-microservice-split-v1)
- [phase-10a-service-boundary-v1](/Users/mlamp/Desktop/work/java/javashopping/specs/phase-10a-service-boundary-v1)
- [phase-10b-microservice-validation-v1](/Users/mlamp/Desktop/work/java/javashopping/specs/phase-10b-microservice-validation-v1)

`10B` 默认假设你已经理解第十一期里关于 `Nacos` 注册发现和最小配置读取的基础概念。

### 第十期一键启动

在仓库根目录执行：

~~~
cp .env.phase10.example .env.phase10
# 修改 .env.phase10 中的密码和 JWT_SECRET
docker compose --env-file .env.phase10 -f docker-compose.phase10.yml up -d --build
~~~

默认访问地址为 `http://localhost:8088`，Nacos 控制台为 `http://localhost:8848/nacos`。

最小冒烟验证：

~~~
./scripts/phase-10-smoke.sh
~~~

## 第十一期：11A Nacos 基础 / 11B Gateway 发现链路

第十一期单独补 `Nacos` 基础，并作为 `10B` 的前置回补：

- `11A`：只做 `nacos + shopping-nacos-lab`
- `11B`：只做 `nacos + shopping-gateway + shopping-nacos-lab`

### 第十一期文档入口

- [phase-11-nacos-foundation-v1](/Users/mlamp/Desktop/work/java/javashopping/specs/phase-11-nacos-foundation-v1)
- [phase-11a-nacos-basics-v1](/Users/mlamp/Desktop/work/java/javashopping/specs/phase-11a-nacos-basics-v1)
- [phase-11b-gateway-discovery-v1](/Users/mlamp/Desktop/work/java/javashopping/specs/phase-11b-gateway-discovery-v1)

### 第十一期一键启动

在仓库根目录执行：

~~~
cp .env.phase11.example .env.phase11
docker compose --env-file .env.phase11 -f docker-compose.phase11a.yml up -d --build
./scripts/phase-11-bootstrap-nacos.sh
~~~

如果要看 `Gateway + Nacos` 的最小发现链路：

~~~
docker compose --env-file .env.phase11 -f docker-compose.phase11b.yml up -d --build
./scripts/phase-11b-smoke.sh
~~~

默认访问地址为 `http://localhost:8081`，第十一期 `Gateway` 为 `http://localhost:8089`，Nacos 控制台为 `http://localhost:8858/nacos`。

## 暂不包含
- 用户注册
- 细粒度权限点
- 支付、库存扣减、发货、售后、优惠券
- 全量业务微服务拆分和生产级治理体系
- 搜索引擎、BI 大屏、离线数仓和海量导出

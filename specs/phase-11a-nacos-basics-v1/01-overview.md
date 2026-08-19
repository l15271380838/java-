# 十一期 A：Nacos 最小基础

## 阶段目标
- 用一个完全脱离业务系统的教学服务，先学会 `Nacos` 最基础的两个能力。
- 只验证 `注册发现` 和 `最小配置读取`，不让数据库、认证和业务代码干扰理解。

## 这一阶段要做什么
- 新增 `shopping-nacos-lab` 教学服务。
- 启动 `nacos` 和 `shopping-nacos-lab`。
- 通过 `GET /learn/nacos/ping` 看服务自身信息。
- 通过 `GET /learn/nacos/config` 看最小配置是否从 `Nacos` 读取成功。

## 为什么先做这一阶段
- 先把 `Nacos` 的职责看明白，再回到真实微服务样例时就不会只剩“照着配置抄”。
- 用最小服务学习，能把“服务注册成功”和“接口返回成功”拆开理解。

## 这一阶段不做什么
- 不接数据库、Redis、RabbitMQ。
- 不加登录和 JWT。
- 不做业务接口和前端页面。
- 不做配置热刷新。

## 成功标准
- `shopping-nacos-lab` 能注册到 `Nacos`。
- `shopping-nacos-lab.yaml` 能被教学服务读取。
- 你能说清 `serviceName`、`dataId` 和教学接口返回内容分别代表什么。

# 十一期 A：Nacos 基础说明

## 这一步只看两个基础能力

### 1. 注册发现
- 教学服务启动后，会以 `shopping-nacos-lab` 这个服务名注册到 `Nacos`。
- 这一步解决的是“别人怎么找到我”的问题，不解决业务逻辑本身。
- `GET /learn/nacos/ping` 的 `registeredServiceName` 就是本期想让你盯住的最小结果。

### 2. 最小配置读取
- 教学服务会尝试读取 `shopping-nacos-lab.yaml`。
- 本期默认使用 `public` 命名空间和 `DEFAULT_GROUP`。
- `GET /learn/nacos/config` 的 `dataId` 和 `demoMessage` 就是本期最小读取结果。

## 这一步故意不学什么
- 不学 namespace、group 的多环境治理策略。
- 不学配置热刷新。
- 不学灰度、权限、集群高可用。
- 不学把业务配置整套搬进 `Nacos`。

## 你现在只需要抓住一句话
- `注册发现` 让服务被找到。
- `配置中心` 让配置被统一读取。

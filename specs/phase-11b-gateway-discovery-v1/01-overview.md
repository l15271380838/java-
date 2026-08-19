# 十一期 B：Gateway + Nacos 最小发现链路

## 阶段目标
- 在已经理解 `Nacos` 基础后，再看 `Gateway` 如何通过服务名找到目标服务。
- 只验证一条教学路由，不把学习重点重新拉回业务系统。

## 这一阶段要做什么
- 复用 `shopping-gateway`。
- 只保留一条教学路由：`/learn/nacos/** -> lb://shopping-nacos-lab`。
- 启动 `nacos`、`shopping-nacos-lab` 和 `shopping-gateway`。
- 通过网关访问教学服务，验证发现与转发链路成立。

## 为什么还要单独做 11B
- `11A` 解决的是“服务为什么能被注册和读取配置”。
- `11B` 解决的是“网关拿到服务名后，如何把请求转过去”。
- 这样回到 `10B` 时，你会更容易看懂 `Gateway + Nacos + 商品服务` 的组合关系。

## 这一阶段不做什么
- 不引入 `shopping-product-service`。
- 不引入 `javashoppingapi`、前端站点和登录流程。
- 不把 `/api/**` 业务路由搬进来。

## 成功标准
- `shopping-gateway` 和 `shopping-nacos-lab` 都能注册到 `Nacos`。
- 通过网关访问 `/learn/nacos/ping` 时，实际返回的是 `shopping-nacos-lab` 的响应。
- 停掉 `shopping-nacos-lab` 后，网关自身仍健康，但教学路由访问失败。

# 十一期 B：Gateway + Nacos 学习清单

## 必会知识点清单
- `lb://service-name` 表示让网关按服务名做负载转发。
- 网关能启动，不代表目标服务一定可达。
- 教学路由通了，说明“发现 + 转发”链路通了，但不代表业务微服务改造已经完成。

## 必做操作清单
- 启动 `nacos`、`shopping-nacos-lab` 和 `shopping-gateway`。
- 通过 `Nacos` 确认两个服务都已注册。
- 通过网关访问 `/learn/nacos/ping`。
- 执行 `./scripts/phase-11b-smoke.sh`，观察负向场景。

## 自测问题
- 为什么 `Gateway` 里写的是 `lb://shopping-nacos-lab`，不是固定 IP。
- 为什么停掉教学服务后，网关健康检查还能通过。
- 为什么这一阶段依然不需要把商品查询链路带进来。

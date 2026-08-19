# 十一期 B：验收场景

## 运行
- `shopping-gateway`、`shopping-nacos-lab` 和 `nacos` 能成功启动。
- `shopping-gateway` 和 `shopping-nacos-lab` 都能在 `Nacos` 中看到注册信息。

## 链路
- 通过网关访问 `/learn/nacos/ping` 时，返回内容中的 `applicationName` 是 `shopping-nacos-lab`。
- 教学路由只走 `/learn/nacos/**`，不进入现有 `/api/**` 业务路由体系。

## 负向场景
- 停掉 `shopping-nacos-lab` 后，`shopping-gateway` 的健康检查仍通过。
- 停掉 `shopping-nacos-lab` 后，通过网关访问 `/learn/nacos/ping` 会失败。

## 文档与脚本
- `./scripts/phase-11b-smoke.sh` 能覆盖注册检查、网关转发和最小负向场景。

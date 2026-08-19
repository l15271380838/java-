# 十一期 A：验收场景

## 运行
- `nacos` 和 `shopping-nacos-lab` 能成功启动。
- `shopping-nacos-lab` 能在 `Nacos` 中看到注册信息。

## 链路
- 访问 `/learn/nacos/ping` 时，返回 `applicationName`、`serverPort`、`activeProfiles`、`registeredServiceName`。
- 访问 `/learn/nacos/config` 时，返回 `applicationName`、`dataId`、`demoMessage`。
- `demoMessage` 来自 `shopping-nacos-lab.yaml`，而不是写死在接口里。

## 边界
- 本期没有数据库、Redis、RabbitMQ、JWT、前端页面和业务接口。
- 本期没有引入 `@RefreshScope`，只验证最小配置读取。

## 文档与脚本
- `./scripts/phase-11-bootstrap-nacos.sh` 能成功发布教学配置。
- `./scripts/phase-11a-smoke.sh` 能覆盖健康检查、注册验证和配置读取验证。

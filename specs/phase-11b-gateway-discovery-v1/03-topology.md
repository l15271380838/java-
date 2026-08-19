# 十一期 B：最小样例拓扑

## 服务组成
- `shopping-gateway`：统一教学入口
- `shopping-nacos-lab`：被发现、被转发的教学服务
- `nacos`：注册发现与最小配置入口

## 请求流向
- 浏览器或 `curl` -> `shopping-gateway`
- `shopping-gateway` -> `shopping-nacos-lab`

## 本期数据边界
- 本期没有数据库、缓存和消息队列。
- 本期没有 `/api/**` 业务接口。
- 本期唯一要关注的是服务名发现和网关转发。

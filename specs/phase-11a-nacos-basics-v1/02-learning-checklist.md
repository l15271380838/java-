# 十一期 A：Nacos 最小基础学习清单

## 必会知识点清单
- `注册中心` 解决的是服务地址管理问题。
- `配置中心` 解决的是配置统一存放与读取问题。
- `serviceName` 和 `dataId` 是两套不同概念，不能混着理解。
- 本期只验证“读到配置”，不验证“改完自动刷新”。

## 必做操作清单
- 启动 `nacos` 和 `shopping-nacos-lab`。
- 运行 bootstrap 脚本写入 `shopping-nacos-lab.yaml`。
- 访问 `/learn/nacos/ping`。
- 访问 `/learn/nacos/config`。
- 运行 `./scripts/phase-11a-smoke.sh`。

## 自测问题
- 为什么 `shopping-nacos-lab` 在没接数据库时也能注册到 `Nacos`。
- 为什么 `shopping-nacos-lab.yaml` 的名字要和应用名对应。
- 为什么本期加了配置中心依赖，却没有做热刷新。

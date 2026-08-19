# 十期 B：任务拆解

1. 新增 `shopping-gateway` 服务。
2. 新增 `shopping-product-service` 服务。
3. 为现有后端增加第 10 期最小服务注册能力，并在运行样例中命名为 `shopping-legacy-api`。
4. 增加第 10 期 Compose 编排，纳入 `nacos`、`gateway`、`legacy-api`、`product-service`、`web` 和基础依赖。
5. 调整前端静态站点代理入口，让 `/api` 先进入网关。
6. 补齐 10B 的 overview、checklist、topology、delivery-runbook、tasks、acceptance 和最小 smoke 脚本。

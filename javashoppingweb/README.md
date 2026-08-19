# javashoppingweb

这是项目管理端前端，基于 React + Vite 构建。

## 主要技术栈
- React
- Vite
- React Router
- Ant Design
- Axios

## 本地开发
在当前目录执行：

```bash
npm install
npm run dev
```

默认开发服务会启动在本地端口，并通过 Vite 代理把 `/api` 请求转发到后端服务。

## 生产构建

生产环境执行 `npm run build` 生成 `dist`，第九期由 Nginx 容器托管静态文件，并将 `/api` 请求转发到后端容器。生产部署请使用仓库根目录的 `docker-compose.phase9.yml`，不要使用 `npm run dev` 作为生产服务。

## 说明
- 这是项目实际使用的前端工程，不再保留默认的 Vite 模板说明。
- 如果需要调整接口地址，请查看 `vite.config.js` 与 `src/api/request.js`。

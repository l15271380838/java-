# 一期接口约定

## 通用响应
```json
{
  "code": "SUCCESS",
  "message": "OK",
  "data": {}
}
```

## 分页响应
```json
{
  "code": "SUCCESS",
  "message": "OK",
  "data": {
    "list": [],
    "total": 0,
    "pageNum": 1,
    "pageSize": 10
  }
}
```

## 错误码
- `SUCCESS`
- `UNAUTHORIZED`
- `FORBIDDEN`
- `VALIDATION_ERROR`
- `USER_NOT_FOUND`
- `ROLE_NOT_FOUND`
- `USERNAME_EXISTS`
- `ROLE_CODE_EXISTS`
- `ROLE_IN_USE`
- `INVALID_CREDENTIALS`
- `USER_DISABLED`
- `SYSTEM_USER_PROTECTED`

## 认证接口
- `POST /api/auth/login`
  - 请求参数：`username`、`password`
  - 响应字段：`accessToken`、`tokenType`、`expiresIn`、`user`
- `GET /api/auth/me`
  - 响应内容：当前登录用户信息与角色列表

## 用户接口
- `POST /api/users`
- `GET /api/users`
- `GET /api/users/{id}`
- `PUT /api/users/{id}`
- `DELETE /api/users/{id}`
- `PUT /api/users/{id}/status`
- `PUT /api/users/{id}/password`
- `PUT /api/users/{id}/roles`

## 角色接口
- `POST /api/roles`
- `GET /api/roles`
- `GET /api/roles/{id}`
- `PUT /api/roles/{id}`
- `DELETE /api/roles/{id}`
- `PUT /api/roles/{id}/status`

## 安全要求
- 通过 `Authorization: Bearer <token>` 传递 JWT。
- 未认证请求返回 HTTP `401`。
- 已认证但非管理员的请求返回 HTTP `403`。

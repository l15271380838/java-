# 四期订单中心 V1 接口

## 用户侧订单接口
- `GET /api/orders/preview`
- `POST /api/orders`
- `GET /api/orders`
- `GET /api/orders/{id}`
- `PUT /api/orders/{id}/cancel`

## 关键请求约定
- `POST /api/orders` 请求体固定为：
  - `addressId`
  - `submitToken`
- `GET /api/orders/preview` 返回固定包含：
  - 已勾选购物车商品预览列表
  - 金额汇总
  - 一次性 `submitToken`

## 关键返回约定
- 订单列表与订单详情统一返回：
  - `orderId`
  - `orderNo`
  - `status`
  - `address`
  - `items`
  - `summary`
  - `createdAt`
  - `updatedAt`
  - `cancelledAt`
  - `cancelledReason`

## 关键错误码
- `ORDER_NOT_FOUND`
- `ORDER_STATUS_INVALID`
- `ORDER_SUBMIT_TOKEN_INVALID`
- `CART_SETTLEMENT_INVALID`
- `ADDRESS_NOT_FOUND`

# 二期商品中心 V1 接口

## 分类接口
- `POST /api/categories`
- `GET /api/categories`
- `GET /api/categories/{id}`
- `PUT /api/categories/{id}`
- `PUT /api/categories/{id}/status`
- `DELETE /api/categories/{id}`

## 商品接口
- `POST /api/products`
- `GET /api/products`
- `GET /api/products/{id}`
- `PUT /api/products/{id}`
- `PUT /api/products/{id}/status`
- `DELETE /api/products/{id}`

## 关键错误码
- `CATEGORY_NOT_FOUND`
- `CATEGORY_NAME_EXISTS`
- `CATEGORY_IN_USE`
- `CATEGORY_DISABLED`
- `PRODUCT_NOT_FOUND`
- `PRODUCT_SN_EXISTS`
- `PRODUCT_STATUS_INVALID`

import request from './request'

export function fetchShopProducts(params) {
  return request.get('/shop/products', { params })
}

export function fetchShopProduct(id) {
  return request.get(`/shop/products/${id}`)
}

export function fetchShopCategories() {
  return request.get('/shop/products/categories')
}

import request from './request'

export function fetchCart() {
  return request.get('/cart')
}

export function addCartItem(payload) {
  return request.post('/cart/items', payload)
}

export function updateCartItemQuantity(id, payload) {
  return request.put(`/cart/items/${id}/quantity`, payload)
}

export function updateCartItemChecked(id, payload) {
  return request.put(`/cart/items/${id}/checked`, payload)
}

export function deleteCartItem(id) {
  return request.delete(`/cart/items/${id}`)
}

export function fetchCartSettlement() {
  return request.get('/cart/settlement')
}

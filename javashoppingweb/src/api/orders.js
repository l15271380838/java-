import request from './request'

export function fetchOrderPreview() {
  return request.get('/orders/preview')
}

export function createOrder(payload) {
  return request.post('/orders', payload)
}

export function fetchOrders() {
  return request.get('/orders')
}

export function fetchOrderDetail(id) {
  return request.get(`/orders/${id}`)
}

export function cancelOrder(id) {
  return request.put(`/orders/${id}/cancel`)
}

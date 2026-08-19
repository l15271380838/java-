import request from './request'

export function fetchProducts(params) {
  return request.get('/products', { params })
}

export function createProduct(payload) {
  return request.post('/products', payload)
}

export function updateProduct(id, payload) {
  return request.put(`/products/${id}`, payload)
}

export function updateProductStatus(id, payload) {
  return request.put(`/products/${id}/status`, payload)
}

export function deleteProduct(id) {
  return request.delete(`/products/${id}`)
}

export function exportProducts(params) {
  return request.get('/products/export', { params, responseType: 'blob' })
}

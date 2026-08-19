import request from './request'

export function fetchProductReport() {
  return request.get('/reports/products')
}

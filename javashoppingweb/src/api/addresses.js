import request from './request'

export function fetchAddresses() {
  return request.get('/addresses')
}

export function createAddress(payload) {
  return request.post('/addresses', payload)
}

export function updateAddress(id, payload) {
  return request.put(`/addresses/${id}`, payload)
}

export function setDefaultAddress(id) {
  return request.put(`/addresses/${id}/default`)
}

export function deleteAddress(id) {
  return request.delete(`/addresses/${id}`)
}

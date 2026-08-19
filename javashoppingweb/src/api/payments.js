import request from './request'

export function createPayment(payload) {
  return request.post('/payments', payload)
}

export function callbackPayment(payload) {
  return request.post('/payments/callback', payload)
}

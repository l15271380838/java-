import request from './request'

export function fetchCaptcha() {
  return request.get('/auth/captcha')
}

export function login(payload) {
  return request.post('/auth/login', payload)
}

export function fetchMe() {
  return request.get('/auth/me')
}

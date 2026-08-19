import request from './request'

export function fetchUsers(params) {
  return request.get('/users', { params })
}

export function createUser(payload) {
  return request.post('/users', payload)
}

export function updateUser(id, payload) {
  return request.put(`/users/${id}`, payload)
}

export function deleteUser(id) {
  return request.delete(`/users/${id}`)
}

export function updateUserStatus(id, payload) {
  return request.put(`/users/${id}/status`, payload)
}

export function resetUserPassword(id, payload) {
  return request.put(`/users/${id}/password`, payload)
}

export function assignUserRoles(id, payload) {
  return request.put(`/users/${id}/roles`, payload)
}

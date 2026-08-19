import request from './request'

export function fetchRoles(params) {
  return request.get('/roles', { params })
}

export function createRole(payload) {
  return request.post('/roles', payload)
}

export function updateRole(id, payload) {
  return request.put(`/roles/${id}`, payload)
}

export function updateRoleStatus(id, payload) {
  return request.put(`/roles/${id}/status`, payload)
}

export function deleteRole(id) {
  return request.delete(`/roles/${id}`)
}

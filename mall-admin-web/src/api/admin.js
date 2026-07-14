import request from './request'

export function getAdminList(params) {
  return request.get('/admin/list', { params })
}

export function createAdmin(data) {
  return request.post('/admin/register', data)
}

export function updateAdmin(id, data) {
  return request.post(`/admin/update/${id}`, data)
}

export function deleteAdmin(id) {
  return request.post(`/admin/delete/${id}`)
}

export function updateAdminRole(params) {
  return request.post('/admin/role/update', params)
}

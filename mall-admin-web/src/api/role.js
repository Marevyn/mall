import request from './request'

export function getRoleList(params) {
  return request.get('/role/list', { params })
}

export function getAllRole() {
  return request.get('/role/listAll')
}

export function createRole(data) {
  return request.post('/role/create', data)
}

export function updateRole(id, data) {
  return request.post(`/role/update/${id}`, data)
}

export function deleteRole(id) {
  return request.post('/role/delete', null, { params: { ids: [id] } })
}

export function getRoleMenus(roleId) {
  return request.get(`/role/listMenu/${roleId}`)
}

export function allocMenus(data) {
  return request.post('/role/allocMenu', data)
}

import request from './request'

export function getMenuList(parentId, params) {
  return request.get(`/menu/list/${parentId}`, { params })
}

export function getMenuTree() {
  return request.get('/menu/treeList')
}

export function createMenu(data) {
  return request.post('/menu/create', data)
}

export function updateMenu(id, data) {
  return request.post(`/menu/update/${id}`, data)
}

export function deleteMenu(id) {
  return request.post(`/menu/delete/${id}`)
}

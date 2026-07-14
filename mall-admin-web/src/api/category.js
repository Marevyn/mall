import request from './request'

export function getCategoryList(parentId, params) {
  return request.get(`/productCategory/list/${parentId}`, { params })
}

export function getCategoryWithChildren() {
  return request.get('/productCategory/list/withChildren')
}

export function createCategory(data) {
  return request.post('/productCategory/create', data)
}

export function updateCategory(id, data) {
  return request.post(`/productCategory/update/${id}`, data)
}

export function deleteCategory(id) {
  return request.post(`/productCategory/delete/${id}`)
}

import request from './request'

export function getAttributeList(params) {
  return request.get(`/productAttribute/list/${params.cid}`, { params })
}

export function getAttribute(id) {
  return request.get(`/productAttribute/${id}`)
}

export function createAttribute(data) {
  return request.post('/productAttribute/create', data)
}

export function updateAttribute(id, data) {
  return request.post(`/productAttribute/update/${id}`, data)
}

export function deleteAttribute(id) {
  return request.post(`/productAttribute/delete/${id}`)
}

export function getAttrCategoryWithAttrs() {
  return request.get('/productAttribute/category/list/withAttr')
}

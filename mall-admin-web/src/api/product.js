import request from './request'

export function getProductList(params) {
  return request.get('/product/list', { params })
}

export function getProduct(id) {
  return request.get(`/product/updateInfo/${id}`)
}

export function createProduct(data) {
  return request.post('/product/create', data)
}

export function updateProduct(id, data) {
  return request.post(`/product/update/${id}`, data)
}

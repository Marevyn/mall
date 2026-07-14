import request from './request'

export function getBrandList(params) {
  return request.get('/brand/list', { params })
}

export function getBrand(id) {
  return request.get(`/brand/${id}`)
}

export function createBrand(data) {
  return request.post('/brand/create', data)
}

export function updateBrand(id, data) {
  return request.post(`/brand/update/${id}`, data)
}

export function deleteBrand(id) {
  return request.get(`/brand/delete/${id}`)
}

import request from './request'

export function getMemberList(params) {
  return request.get('/memberLevel/list', { params })
}

export function getMember(id) {
  return request.get(`/memberLevel/${id}`)
}

export function createMember(data) {
  return request.post('/memberLevel/create', data)
}

export function updateMember(id, data) {
  return request.post(`/memberLevel/update/${id}`, data)
}

export function deleteMember(id) {
  return request.post(`/memberLevel/delete/${id}`)
}

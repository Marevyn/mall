import request from './request'

export function getMemberList(params) {
  return request.get('/memberLevel/list', { params })
}

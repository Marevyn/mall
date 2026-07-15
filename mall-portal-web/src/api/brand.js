import request from './request'

export function getBrandDetail(id) {
  return request({
    url: '/brand/detail/' + id,
    method: 'get',
  })
}

export function getRecommendBrandList() {
  return request({
    url: '/brand/recommendList',
    method: 'get',
  })
}

import request from './request'

export function getProductDetail(id) {
  return request({
    url: '/product/detail/' + id,
    method: 'get',
  })
}

export function searchProducts(params) {
  return request({
    url: '/product/search',
    method: 'get',
    params,
  })
}

export function getCategoryTree() {
  return request({
    url: '/product/categoryTreeList',
    method: 'get',
  })
}

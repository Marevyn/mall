import request from './request'

export function createOrder(data) {
  return request({
    url: '/order/generateOrder',
    method: 'post',
    data,
  })
}

export function getOrderList(params) {
  return request({
    url: '/order/list',
    method: 'get',
    params,
  })
}

export function getOrderDetail(id) {
  return request({
    url: '/order/detail/' + id,
    method: 'get',
  })
}

export function cancelOrder(id) {
  return request({
    url: '/order/cancelOrder',
    method: 'post',
    params: { orderId: id },
  })
}

export function payOrder(orderId, payType) {
  return request({
    url: '/order/paySuccess',
    method: 'post',
    params: { orderId, payType: payType || 0 },
  })
}

import request from './request'

export function getOrderList(params) {
  return request.get('/order/list', { params })
}

export function getOrderDetail(id) {
  return request.get(`/order/${id}`)
}

export function closeOrder(ids) {
  return request.post('/order/update/close', { ids })
}

export function deliveryOrder(data) {
  return request.post('/order/update/delivery', data)
}

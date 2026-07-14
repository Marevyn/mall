import request from './request'

export function getCartList() {
  return request({
    url: '/cart/list',
    method: 'get',
  })
}

export function addToCart(data) {
  return request({
    url: '/cart/add',
    method: 'post',
    data,
  })
}

export function updateCartQuantity(id, quantity) {
  return request({
    url: '/cart/update/quantity/' + id,
    method: 'post',
    params: { quantity },
  })
}

export function deleteCartItem(id) {
  return request({
    url: '/cart/delete/' + id,
    method: 'post',
  })
}

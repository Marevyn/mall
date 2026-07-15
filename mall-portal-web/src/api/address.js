import request from './request'

export function getAddressList() {
  return request({
    url: '/member/address/list',
    method: 'get',
  })
}

export function addAddress(data) {
  return request({
    url: '/member/address/add',
    method: 'post',
    data,
  })
}

export function updateAddress(data) {
  return request({
    url: '/member/address/update/' + data.id,
    method: 'post',
    data,
  })
}

export function deleteAddress(id) {
  return request({
    url: '/member/address/delete/' + id,
    method: 'post',
  })
}

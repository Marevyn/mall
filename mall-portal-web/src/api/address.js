import request from './request'

export function getAddressList() {
  return request({
    url: '/address/list',
    method: 'get',
  })
}

export function addAddress(data) {
  return request({
    url: '/address/add',
    method: 'post',
    data,
  })
}

export function updateAddress(data) {
  return request({
    url: '/address/update/' + data.id,
    method: 'post',
    data,
  })
}

export function deleteAddress(id) {
  return request({
    url: '/address/delete/' + id,
    method: 'post',
  })
}

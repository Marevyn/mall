import request from './request'

export function login(data) {
  return request({
    url: '/sso/login',
    method: 'post',
    data,
  })
}

export function register(data) {
  return request({
    url: '/sso/register',
    method: 'post',
    data,
  })
}

export function getMemberInfo() {
  return request({
    url: '/member/info',
    method: 'get',
  })
}

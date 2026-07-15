import request from './request'

export function login(data) {
  return request({
    url: '/sso/login',
    method: 'post',
    params: { username: data.username, password: data.password },
  })
}

export function register(data) {
  return request({
    url: '/sso/register',
    method: 'post',
    params: { username: data.username, password: data.password, telephone: data.telephone, authCode: data.authCode },
  })
}

export function getMemberInfo() {
  return request({
    url: '/sso/info',
    method: 'get',
  })
}

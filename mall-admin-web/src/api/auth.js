import request from './request'

export function login(username, password) {
  return request.post('/admin/login', { username, password })
}

export function getUserInfo() {
  return request.get('/admin/info')
}

export function logout() {
  return request.post('/admin/logout')
}

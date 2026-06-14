import request from '@/api/request'

export function login(data) {
  return request({
    url: '/api/auth/login',
    method: 'post',
    data
  })
}

export function getInfo() {
  return request({
    url: '/api/auth/me',
    method: 'get'
  })
}

export function logout() {
  return request({
    url: '/api/auth/logout',
    method: 'post'
  })
}

export function register(data) {
  return request({
    url: '/api/auth/register',
    method: 'post',
    data
  })
}

export function getUserList(params) {
  return request({
    url: '/api/users',
    method: 'get',
    params
  })
}

export function getAnnotatorList(params) {
  return request({
    url: '/api/users/annotators',
    method: 'get',
    params
  })
}

export function getCurrentUser() {
  return request({
    url: '/api/users/me',
    method: 'get'
  })
}

export function updateCurrentUser(data) {
  return request({
    url: '/api/users',
    method: 'put',
    data
  })
}

export function getUserById(id) {
  return request({
    url: `/api/users/${id}`,
    method: 'get'
  })
}

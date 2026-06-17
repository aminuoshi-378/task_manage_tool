import request from './index'

export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}
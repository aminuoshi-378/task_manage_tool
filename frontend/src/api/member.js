import request from './index'

export function getMemberList(params) {
  return request({
    url: '/member/list',
    method: 'get',
    params
  })
}

export function getMemberById(id) {
  return request({
    url: `/member/${id}`,
    method: 'get'
  })
}

export function createMember(data) {
  return request({
    url: '/member/create',
    method: 'post',
    data
  })
}

export function updateMember(data) {
  return request({
    url: '/member/update',
    method: 'put',
    data
  })
}

export function deleteMember(id) {
  return request({
    url: `/member/delete/${id}`,
    method: 'delete'
  })
}
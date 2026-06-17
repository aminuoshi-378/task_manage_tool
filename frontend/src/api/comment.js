import request from './index'

export function getCommentsByTaskId(taskId) {
  return request({
    url: `/comment/task/${taskId}`,
    method: 'get'
  })
}

export function getCommentById(id) {
  return request({
    url: `/comment/${id}`,
    method: 'get'
  })
}

export function createComment(data) {
  return request({
    url: '/comment/create',
    method: 'post',
    data
  })
}

export function deleteComment(id) {
  return request({
    url: `/comment/delete/${id}`,
    method: 'delete'
  })
}
import request from './index'

export function getTaskList(params) {
  return request({
    url: '/task/list',
    method: 'get',
    params
  })
}

export function getKanban(date) {
  return request({
    url: '/task/kanban',
    method: 'get',
    params: date ? { date } : {}
  })
}

export function getTaskById(id) {
  return request({
    url: `/task/${id}`,
    method: 'get'
  })
}

export function createTask(data) {
  return request({
    url: '/task/create',
    method: 'post',
    data
  })
}

export function updateTask(data) {
  return request({
    url: '/task/update',
    method: 'put',
    data
  })
}

export function updateTaskStatus(id, status) {
  return request({
    url: `/task/status/${id}`,
    method: 'put',
    params: { status }
  })
}

export function deleteTask(id) {
  return request({
    url: `/task/delete/${id}`,
    method: 'delete'
  })
}
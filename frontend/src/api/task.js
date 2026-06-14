import request from '@/api/request'

export function getTaskList(params) {
  return request({
    url: '/api/tasks',
    method: 'get',
    params
  })
}

export function getTask(id) {
  return request({
    url: `/api/tasks/${id}`,
    method: 'get'
  })
}

export function assignTasks(data) {
  return request({
    url: '/api/tasks/assign',
    method: 'post',
    data
  })
}

export function smartAssignTasks(projectId, count) {
  return request({
    url: '/api/tasks/smart-assign',
    method: 'post',
    data: {
      projectId,
      count
    }
  })
}

export function claimTask(id) {
  return request({
    url: `/api/tasks/${id}/claim`,
    method: 'post'
  })
}

export function submitAnnotation(data) {
  return request({
    url: '/api/tasks/submit',
    method: 'post',
    data
  })
}

export function getMyTasks(params) {
  return request({
    url: '/api/tasks/mine',
    method: 'get',
    params
  })
}

export function getAuditTasks(params) {
  return request({
    url: '/api/tasks/audit',
    method: 'get',
    params
  })
}

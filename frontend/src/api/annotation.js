import request from '@/api/request'

export function getAnnotationTaskList(params) {
  return request({
    url: '/annotation/task/list',
    method: 'get',
    params
  })
}

export function getAnnotationTaskDetail(id) {
  return request({
    url: `/annotation/task/${id}`,
    method: 'get'
  })
}

export function submitAnnotation(data) {
  return request({
    url: '/annotation/submit',
    method: 'post',
    data
  })
}

export function getAuditTaskList(params) {
  return request({
    url: '/audit/task/list',
    method: 'get',
    params
  })
}

export function auditTask(id, data) {
  return request({
    url: `/audit/task/${id}`,
    method: 'post',
    data
  })
}

export function getAnnotationStats(params) {
  return request({
    url: '/annotation/stats',
    method: 'get',
    params
  })
}

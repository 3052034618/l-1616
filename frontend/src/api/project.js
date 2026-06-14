import request from '@/api/request'

export function getProjectList(params) {
  return request({
    url: '/api/projects',
    method: 'get',
    params
  })
}

export function getProject(id) {
  return request({
    url: `/api/projects/${id}`,
    method: 'get'
  })
}

export function createProject(data) {
  return request({
    url: '/api/projects',
    method: 'post',
    data
  })
}

export function updateProject(id, data) {
  return request({
    url: `/api/projects/${id}`,
    method: 'put',
    data
  })
}

export function deleteProject(id) {
  return request({
    url: `/api/projects/${id}`,
    method: 'delete'
  })
}

export function publishProject(id) {
  return request({
    url: `/api/projects/${id}/publish`,
    method: 'post'
  })
}

export function completeProject(id) {
  return request({
    url: `/api/projects/${id}/complete`,
    method: 'post'
  })
}

export function getMyProjects() {
  return request({
    url: '/api/projects/mine',
    method: 'get'
  })
}

export function getRecommendTemplates(params) {
  return request({
    url: '/api/templates/recommend',
    method: 'get',
    params
  })
}

export function getProjectAccuracy(projectId) {
  return request({
    url: `/api/projects/${projectId}/accuracy`,
    method: 'get'
  })
}

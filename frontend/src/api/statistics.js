import request from '@/api/request'

export function getOverviewStatistics() {
  return request({
    url: '/api/statistics/overview',
    method: 'get'
  })
}

export function getProjectStatistics(projectId) {
  return request({
    url: `/api/statistics/project/${projectId}`,
    method: 'get'
  })
}

export function getDailyStatistics(params) {
  return request({
    url: '/api/statistics/daily',
    method: 'get',
    params
  })
}

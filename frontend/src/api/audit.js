import request from '@/api/request'

export function getAuditRecordList(params) {
  return request({
    url: '/api/audits',
    method: 'get',
    params
  })
}

export function submitAudit(data) {
  return request({
    url: '/api/audits',
    method: 'post',
    data
  })
}

export function getMyAuditRecords() {
  return request({
    url: '/api/audits/mine',
    method: 'get'
  })
}

export function randomSampling(projectId, sampleCount) {
  return request({
    url: `/api/projects/${projectId}/sampling`,
    method: 'post',
    data: {
      sampleCount
    }
  })
}

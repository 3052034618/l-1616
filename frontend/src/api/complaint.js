import request from '@/api/request'

export function getComplaintList(params) {
  return request({
    url: '/api/complaints',
    method: 'get',
    params
  })
}

export function createComplaint(data) {
  return request({
    url: '/api/complaints',
    method: 'post',
    data
  })
}

export function handleComplaint(id, handleResult, uphold) {
  return request({
    url: `/api/complaints/${id}/handle`,
    method: 'put',
    data: {
      handleResult,
      uphold
    }
  })
}

export function getMyComplaints() {
  return request({
    url: '/api/complaints/mine',
    method: 'get'
  })
}

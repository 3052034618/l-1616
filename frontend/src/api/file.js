import request from '@/api/request'

export function uploadFile(file, dataType) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('dataType', dataType)
  return request({
    url: '/api/files/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function batchUploadFiles(projectId, files, dataType) {
  const formData = new FormData()
  formData.append('projectId', projectId)
  files.forEach(file => {
    formData.append('files', file)
  })
  formData.append('dataType', dataType)
  return request({
    url: '/api/files/batch-upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function downloadDataset(projectId) {
  return request({
    url: `/api/projects/${projectId}/dataset/download`,
    method: 'get',
    responseType: 'blob'
  })
}

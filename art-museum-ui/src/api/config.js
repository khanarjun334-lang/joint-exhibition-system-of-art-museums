import request from '@/utils/request'

export function getConfigList(params) {
  return request.get('/configs', { params })
}

export function getConfigByKey(key) {
  return request.get(`/configs/${key}`)
}

export function createConfig(data) {
  return request.post('/configs', data)
}

export function updateConfig(key, data) {
  return request.put(`/configs/${key}`, data)
}

export function deleteConfig(key) {
  return request.delete(`/configs/${key}`)
}

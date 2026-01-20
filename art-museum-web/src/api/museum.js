import request from '@/utils/request'

export function getMuseumList(params) {
  return request.get('/museums', { params })
}

export function getAllMuseums() {
  return request.get('/museums/all')
}

export function getMuseumById(id) {
  return request.get(`/museums/${id}`)
}

export function createMuseum(data) {
  return request.post('/museums', data)
}

export function updateMuseum(id, data) {
  return request.put(`/museums/${id}`, data)
}

export function deleteMuseum(id) {
  return request.delete(`/museums/${id}`)
}

// 展厅管理
export function getMuseumHalls(museumId) {
  return request.get(`/museums/${museumId}/halls`)
}

export function createMuseumHall(museumId, data) {
  return request.post(`/museums/${museumId}/halls`, data)
}

export function updateMuseumHall(id, data) {
  return request.put(`/halls/${id}`, data)
}

export function deleteMuseumHall(id) {
  return request.delete(`/halls/${id}`)
}

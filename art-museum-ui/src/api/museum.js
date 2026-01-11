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

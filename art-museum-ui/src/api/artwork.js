import request from '@/utils/request'

export function getArtworkList(params) {
  return request.get('/artworks', { params })
}

export function getArtworkById(id) {
  return request.get(`/artworks/${id}`)
}

export function createArtwork(data) {
  return request.post('/artworks', data)
}

export function updateArtwork(id, data) {
  return request.put(`/artworks/${id}`, data)
}

export function deleteArtwork(id) {
  return request.delete(`/artworks/${id}`)
}

export function searchArtworks(params) {
  return request.get('/artworks/search', { params })
}

export function getArtworkRanking(limit = 10) {
  return request.get('/artworks/ranking', { params: { limit } })
}

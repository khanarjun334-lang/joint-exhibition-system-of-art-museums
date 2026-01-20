import request from '@/utils/request'

export function getExhibitionList(params) {
  return request.get('/exhibitions', { params })
}

export function getPublishedExhibitions(params) {
  return request.get('/exhibitions/published', { params })
}

export function getExhibitionById(id) {
  return request.get(`/exhibitions/${id}`)
}

export function createExhibition(data) {
  return request.post('/exhibitions', data)
}

export function updateExhibition(id, data) {
  return request.put(`/exhibitions/${id}`, data)
}

export function deleteExhibition(id) {
  return request.delete(`/exhibitions/${id}`)
}

export function publishExhibition(id) {
  return request.put(`/exhibitions/${id}/publish`)
}

export function getExhibitionArtworks(id) {
  return request.get(`/exhibitions/${id}/artworks`)
}

export function addArtworkToExhibition(id, artworkId) {
  return request.post(`/exhibitions/${id}/artworks`, null, { params: { artworkId } })
}

export function removeArtworkFromExhibition(id, artworkId) {
  return request.delete(`/exhibitions/${id}/artworks/${artworkId}`)
}

export function submitExhibitionForAudit(id) {
  return request.post(`/exhibitions/${id}/submit`)
}

export function auditExhibition(id, approved, rejectReason) {
  return request.put(`/exhibitions/${id}/audit`, null, { 
    params: { approved, rejectReason } 
  })
}

// 用户端API - 获取所有展览列表
export function getExhibitions(params) {
  return request.get('/exhibitions/published', { params })
}

// 用户端API - 获取展览详情
export function getExhibitionDetail(id) {
  return request.get(`/exhibitions/${id}`)
}

// 用户端API - 获取可用时段
export function getAvailableTimeSlots(exhibitionId, visitDate) {
  return request.get(`/exhibitions/${exhibitionId}/time-slots`, {
    params: { visitDate }
  })
}

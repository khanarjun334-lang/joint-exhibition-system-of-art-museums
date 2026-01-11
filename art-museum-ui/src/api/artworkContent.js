import request from '@/utils/request'

// 分页查询艺术品内容
export function getArtworkContentList(params) {
  return request.get('/artwork-contents', { params })
}

// 获取艺术品内容详情
export function getArtworkContentById(id) {
  return request.get(`/artwork-contents/${id}`)
}

// 根据艺术品ID获取内容
export function getContentByArtworkId(artworkId) {
  return request.get(`/artwork-contents/artwork/${artworkId}`)
}

// 创建艺术品内容
export function createArtworkContent(data) {
  return request.post('/artwork-contents', data)
}

// 更新艺术品内容
export function updateArtworkContent(data) {
  return request.put('/artwork-contents', data)
}

// 删除艺术品内容
export function deleteArtworkContent(id) {
  return request.delete(`/artwork-contents/${id}`)
}

// 发布
export function publishArtworkContent(id) {
  return request.put(`/artwork-contents/${id}/publish`)
}

// 取消发布
export function unpublishArtworkContent(id) {
  return request.put(`/artwork-contents/${id}/unpublish`)
}

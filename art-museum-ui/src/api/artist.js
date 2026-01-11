import request from '@/utils/request'

// 分页查询艺术家
export function getArtistList(params) {
  return request.get('/artists', { params })
}

// 获取所有艺术家(下拉选择用)
export function getAllArtists() {
  return request.get('/artists/list')
}

// 获取艺术家详情
export function getArtistById(id) {
  return request.get(`/artists/${id}`)
}

// 创建艺术家
export function createArtist(data) {
  return request.post('/artists', data)
}

// 更新艺术家
export function updateArtist(data) {
  return request.put('/artists', data)
}

// 删除艺术家
export function deleteArtist(id) {
  return request.delete(`/artists/${id}`)
}

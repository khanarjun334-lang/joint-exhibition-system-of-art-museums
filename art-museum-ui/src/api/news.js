import request from '@/utils/request'

/**
 * 分页查询新闻（管理后台）
 */
export function getNewsList(params) {
  return request({
    url: '/news/page',
    method: 'get',
    params
  })
}

/**
 * 获取已发布的新闻列表（前台）
 */
export function getPublishedNews(params) {
  return request({
    url: '/news/published',
    method: 'get',
    params
  })
}

/**
 * 获取精选新闻
 */
export function getFeaturedNews(limit = 4) {
  return request({
    url: '/news/featured',
    method: 'get',
    params: { limit }
  })
}

/**
 * 根据ID查询新闻
 */
export function getNewsById(id) {
  return request({
    url: `/news/${id}`,
    method: 'get'
  })
}

/**
 * 创建新闻
 */
export function createNews(data) {
  return request({
    url: '/news',
    method: 'post',
    data
  })
}

/**
 * 更新新闻
 */
export function updateNews(id, data) {
  return request({
    url: `/news/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除新闻
 */
export function deleteNews(id) {
  return request({
    url: `/news/${id}`,
    method: 'delete'
  })
}

/**
 * 发布新闻
 */
export function publishNews(id) {
  return request({
    url: `/news/${id}/publish`,
    method: 'put'
  })
}

/**
 * 取消发布新闻
 */
export function unpublishNews(id) {
  return request({
    url: `/news/${id}/unpublish`,
    method: 'put'
  })
}

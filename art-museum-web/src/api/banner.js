import request from '@/utils/request'

/**
 * 分页查询轮播图（管理后台）
 */
export function getBannerList(params) {
  return request({
    url: '/banners/page',
    method: 'get',
    params
  })
}

/**
 * 获取有效的轮播图列表（前台）
 */
export function getActiveBanners(position = 'home') {
  return request({
    url: '/banners/active',
    method: 'get',
    params: { position }
  })
}

/**
 * 根据ID查询轮播图
 */
export function getBannerById(id) {
  return request({
    url: `/banners/${id}`,
    method: 'get'
  })
}

/**
 * 创建轮播图
 */
export function createBanner(data) {
  return request({
    url: '/banners',
    method: 'post',
    data
  })
}

/**
 * 更新轮播图
 */
export function updateBanner(id, data) {
  return request({
    url: `/banners/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除轮播图
 */
export function deleteBanner(id) {
  return request({
    url: `/banners/${id}`,
    method: 'delete'
  })
}

/**
 * 记录点击
 */
export function recordBannerClick(id) {
  return request({
    url: `/banners/${id}/click`,
    method: 'post'
  })
}

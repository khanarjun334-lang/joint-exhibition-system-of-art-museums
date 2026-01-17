// 数据验证和格式化工具

import dayjs from 'dayjs'

/**
 * 验证Exhibition数据结构
 * @param {Object} exhibition - 展览对象
 * @returns {boolean} - 是否有效
 */
export function validateExhibition(exhibition) {
  if (!exhibition || typeof exhibition !== 'object') {
    return false
  }

  const requiredFields = ['id', 'title', 'subtitle', 'description', 'museums', 'startDate', 'endDate', 'imageUrl', 'tags']
  
  for (const field of requiredFields) {
    if (!(field in exhibition)) {
      console.warn(`Exhibition missing required field: ${field}`)
      return false
    }
  }

  // 验证museums是数组
  if (!Array.isArray(exhibition.museums)) {
    console.warn('Exhibition museums must be an array')
    return false
  }

  // 验证tags是数组
  if (!Array.isArray(exhibition.tags)) {
    console.warn('Exhibition tags must be an array')
    return false
  }

  return true
}

/**
 * 验证Artwork数据结构
 * @param {Object} artwork - 艺术作品对象
 * @returns {boolean} - 是否有效
 */
export function validateArtwork(artwork) {
  if (!artwork || typeof artwork !== 'object') {
    return false
  }

  const requiredFields = ['id', 'title', 'artist', 'year', 'medium', 'description', 'imageUrl']
  
  for (const field of requiredFields) {
    if (!(field in artwork)) {
      console.warn(`Artwork missing required field: ${field}`)
      return false
    }
  }

  return true
}

/**
 * 格式化日期为统一格式
 * @param {string} date - 日期字符串
 * @param {string} format - 目标格式，默认为 'YYYY年MM月DD日'
 * @returns {string} - 格式化后的日期
 */
export function formatDate(date, format = 'YYYY年MM月DD日') {
  if (!date) return ''
  
  try {
    return dayjs(date).format(format)
  } catch (error) {
    console.error('Date formatting error:', error)
    return date
  }
}

/**
 * 统一化展览对象的日期格式
 * @param {Object} exhibition - 展览对象
 * @returns {Object} - 格式化后的展览对象
 */
export function normalizeExhibitionDates(exhibition) {
  if (!exhibition) return exhibition

  return {
    ...exhibition,
    startDate: formatDate(exhibition.startDate),
    endDate: formatDate(exhibition.endDate)
  }
}

/**
 * 验证邮箱格式
 * @param {string} email - 邮箱地址
 * @returns {boolean} - 是否有效
 */
export function validateEmail(email) {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  return emailRegex.test(email)
}

/**
 * 批量验证展览列表
 * @param {Array} exhibitions - 展览列表
 * @returns {Array} - 有效的展览列表
 */
export function validateExhibitionList(exhibitions) {
  if (!Array.isArray(exhibitions)) {
    console.warn('Exhibitions must be an array')
    return []
  }

  return exhibitions.filter(exhibition => {
    const isValid = validateExhibition(exhibition)
    if (!isValid) {
      console.warn('Invalid exhibition:', exhibition)
    }
    return isValid
  })
}

/**
 * 批量验证艺术作品列表
 * @param {Array} artworks - 艺术作品列表
 * @returns {Array} - 有效的艺术作品列表
 */
export function validateArtworkList(artworks) {
  if (!Array.isArray(artworks)) {
    console.warn('Artworks must be an array')
    return []
  }

  return artworks.filter(artwork => {
    const isValid = validateArtwork(artwork)
    if (!isValid) {
      console.warn('Invalid artwork:', artwork)
    }
    return isValid
  })
}

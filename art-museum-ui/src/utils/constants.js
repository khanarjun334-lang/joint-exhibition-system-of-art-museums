// 博物馆展览用户端常量定义

// 视图类型
export const VIEW_TYPES = {
  HOME: 'HOME',
  EXHIBITIONS: 'EXHIBITIONS',
  DETAIL: 'DETAIL'
}

// 日期格式
export const DATE_FORMAT = 'YYYY年MM月DD日'

// API端点
export const API_ENDPOINTS = {
  EXHIBITIONS: '/api/exhibitions',
  EXHIBITION_DETAIL: '/api/exhibitions/:id',
  EXHIBITION_ARTWORKS: '/api/exhibitions/:id/artworks',
  NEWSLETTER_SUBSCRIBE: '/api/newsletter/subscribe'
}

// 响应式断点
export const BREAKPOINTS = {
  MOBILE: 768,
  TABLET: 1024
}

// 加载状态
export const LOADING_STATES = {
  IDLE: 'idle',
  LOADING: 'loading',
  SUCCESS: 'success',
  ERROR: 'error'
}

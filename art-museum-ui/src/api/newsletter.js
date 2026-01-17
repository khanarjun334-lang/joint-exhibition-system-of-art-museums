import request from '@/utils/request'

// 提交会员订阅
export function subscribe(data) {
  return request.post('/newsletter/subscribe', data)
}

// 取消订阅
export function unsubscribe(email) {
  return request.post('/newsletter/unsubscribe', { email })
}

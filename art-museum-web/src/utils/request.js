import axios from 'axios'
import { getToken, removeToken } from './auth'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 标记是否正在处理401错误，避免重复处理
let isHandling401 = false

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 处理401错误的统一函数
async function handle401Error() {
  if (isHandling401) {
    console.log('Already handling 401, skipping...')
    return
  }
  
  isHandling401 = true
  console.log('=== Handling 401 Error ===')
  
  // 1. 清理token
  console.log('1. Clearing token...')
  removeToken()
  
  // 2. 动态导入 toast 避免循环依赖
  console.log('2. Showing toast...')
  try {
    const { toast } = await import('./dialog')
    toast.warning('登录已过期，请重新登录', 2000)
  } catch (e) {
    console.error('Toast import error:', e)
  }
  
  // 3. 跳转到登录页
  console.log('3. Redirecting to login...')
  setTimeout(() => {
    router.push('/login').then(() => {
      console.log('Successfully redirected to /login')
      isHandling401 = false
    }).catch(err => {
      console.error('Router.push failed:', err)
      // 降级方案：使用 window.location
      window.location.href = '/login'
      isHandling401 = false
    })
  }, 2000) // 等待 toast 显示完成
}

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    
    console.log('Response received:', { code: res.code, message: res.message })
    
    // 检查业务状态码
    if (res.code !== 200) {
      console.error('API Error:', res.message || '请求失败')
      console.log('Response code:', res.code)
      
      // Token过期或无效（业务层返回401或1005）
      if (res.code === 401 || res.code === 1005) {
        console.log('!!! Detected token expiration (code:', res.code, ') !!!')
        handle401Error()
        return Promise.reject(new Error(res.message || '未授权'))
      }
      
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    console.error('=== Network Error ===')
    console.error('Error:', error.message)
    
    // 处理HTTP 401未授权错误
    if (error.response) {
      console.log('Response status:', error.response.status)
      
      if (error.response.status === 401) {
        console.log('!!! Detected 401 from HTTP status !!!')
        handle401Error()
        return Promise.reject(new Error('未授权'))
      }
      
      // 处理其他HTTP错误
      const message = error.response.data?.message || error.message || '网络错误'
      return Promise.reject(new Error(message))
    }
    
    // 网络错误或请求超时
    return Promise.reject(error)
  }
)

export default request

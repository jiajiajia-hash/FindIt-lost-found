import axios from 'axios'
import { ElMessage } from 'element-plus'
import { clearStoredAuth, getStoredToken } from './authStorage'

const http = axios.create({
  baseURL: '/api',
  timeout: 20000
})

http.interceptors.request.use((config) => {
  const token = getStoredToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const payload = response.data
    if (payload && typeof payload === 'object' && 'code' in payload) {
      if (payload.code === 200) {
        return payload.data
      }
      const error = new Error(payload.message || '请求失败')
      error.status = payload.code
      if (!response.config?.silentError) {
        ElMessage.error(error.message)
      }
      return Promise.reject(error)
    }
    return payload
  },
  (error) => {
    const config = error.config || {}
    const status = error.response?.status
    let message = error.response?.data?.message

    if (!message) {
      if (error.code === 'ECONNABORTED') {
        message = '请求超时，请稍后重试'
      } else if (!error.response) {
        message = '无法连接服务器，请确认后端服务已启动'
      } else if (status === 401) {
        message = '请先登录后再操作'
      } else if (status === 403) {
        message = '没有权限执行该操作'
      } else if (status === 404) {
        message = '请求的资源不存在'
      } else {
        message = '服务暂时不可用，请稍后重试'
      }
    }

    const hadToken = Boolean(getStoredToken())
    const isLoginRequest = config.url?.includes('/auth/login')
    if (status === 401 && hadToken && !isLoginRequest) {
      clearStoredAuth()
      window.dispatchEvent(new CustomEvent('findit:unauthorized'))
      if (!config.silentError) {
        // 由全局事件统一提示，避免重复消息。
      }
    } else if (!config.silentError) {
      ElMessage.error(message)
    }

    const wrapped = new Error(message)
    wrapped.status = status
    wrapped.original = error
    return Promise.reject(wrapped)
  }
)

export default http

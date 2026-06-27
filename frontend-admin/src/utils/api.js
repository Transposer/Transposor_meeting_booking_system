import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('admin_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    // Normalize error response: extract meaningful message
    let normalizedError

    if (error.response) {
      // Server responded with error status
      const status = error.response.status
      const data = error.response.data

      normalizedError = {
        status,
        message: data?.message || data?.msg || getStatusText(status),
        data: data
      }

      if (status === 401) {
        localStorage.removeItem('admin_token')
        localStorage.removeItem('admin_user')
        window.location.href = '/login'
        return Promise.reject(normalizedError)
      }

      // Show toast for common errors (skip 401 since we redirect)
      if (status >= 500) {
        ElMessage.error(normalizedError.message || '服务器错误，请稍后重试')
      }
    } else if (error.request) {
      // Request made but no response received
      normalizedError = {
        status: 0,
        message: '网络连接失败，请检查网络后重试',
        data: null
      }
      ElMessage.error(normalizedError.message)
    } else {
      // Something happened in setting up the request
      normalizedError = {
        status: -1,
        message: error.message || '请求异常',
        data: null
      }
    }

    return Promise.reject(normalizedError)
  }
)

/**
 * Get a human-readable HTTP status text
 */
function getStatusText(status) {
  const statusMap = {
    400: '请求参数错误',
    401: '登录已过期，请重新登录',
    403: '暂无权限访问',
    404: '请求的资源不存在',
    405: '请求方法不允许',
    408: '请求超时',
    409: '资源冲突',
    422: '请求参数验证失败',
    429: '请求过于频繁，请稍后重试',
    500: '服务器内部错误',
    502: '网关错误',
    503: '服务暂不可用',
    504: '网关超时',
  }
  return statusMap[status] || `请求失败 (${status})`
}

export default api

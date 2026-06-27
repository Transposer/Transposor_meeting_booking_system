import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

/**
 * Normalize error into a consistent shape
 */
function normalizeError(error) {
  if (error.response) {
    return {
      code: error.response.status,
      message: error.response.data?.message || error.response.statusText || '请求失败',
      data: error.response.data || null,
    }
  }
  if (error.request) {
    return {
      code: 0,
      message: '网络连接失败，请检查网络后重试',
      data: null,
    }
  }
  return {
    code: -1,
    message: error.message || '未知错误',
    data: null,
  }
}

/**
 * Check that the response data has a valid structure.
 * Returns the data payload if valid, otherwise throws.
 */
function checkResponse(response) {
  const data = response.data

  // Backend wraps responses in { code, message, data }
  if (data && typeof data === 'object' && 'code' in data) {
    if (data.code !== 0 && data.code !== 200) {
      const err = new Error(data.message || '请求失败')
      err.code = data.code
      err.data = data.data
      throw err
    }
    return data.data
  }

  // Plain response — pass through
  return data
}

// 请求拦截器
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(normalizeError(error))
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    try {
      return checkResponse(response)
    } catch (err) {
      return Promise.reject(err)
    }
  },
  error => {
    const normalized = normalizeError(error)

    if (normalized.code === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }

    // Show toast for common errors
    if (normalized.code !== 401) {
      ElMessage.error(normalized.message)
    }

    return Promise.reject(normalized)
  }
)

export default api

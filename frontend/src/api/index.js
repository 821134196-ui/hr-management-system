import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 错误码映射
const ERROR_MESSAGES = {
  400: '请求参数错误',
  401: '未授权，请重新登录',
  403: '拒绝访问',
  404: '请求的资源不存在',
  408: '请求超时',
  500: '服务器内部错误',
  502: '网关错误',
  503: '服务不可用',
  504: '网关超时'
}

// 统一错误处理函数
const handleError = (error, showMessage = true) => {
  let message = '未知错误'
  let errorCode = null
  
  if (error.response) {
    // HTTP 错误响应
    const { status, data } = error.response
    errorCode = status
    message = data?.message || ERROR_MESSAGES[status] || `请求失败 (${status})`
    
    // 401 未授权，跳转登录
    if (status === 401) {
      localStorage.removeItem('user')
      router.push('/login')
    }
  } else if (error.code === 'ECONNABORTED') {
    message = '请求超时，请检查网络连接'
  } else if (error.message?.includes('Network Error')) {
    message = '网络连接失败，请检查网络'
  } else {
    message = error.message || '请求失败'
  }
  
  if (showMessage) {
    ElMessage.error(message)
  }
  
  // 返回标准化错误对象
  const err = new Error(message)
  err.code = errorCode
  err.originalError = error
  return err
}

const api = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    const user = localStorage.getItem('user')
    if (user) {
      try {
        const userData = JSON.parse(user)
        config.headers['X-User-Id'] = userData.id
      } catch (e) {
        console.error('解析用户信息失败:', e)
        localStorage.removeItem('user')
      }
    }
    return config
  },
  error => {
    return Promise.reject(handleError(error))
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    const res = response.data
    
    // 业务逻辑错误处理
    if (res.code !== 200) {
      const message = res.message || '请求失败'
      ElMessage.error(message)
      
      if (res.code === 401) {
        localStorage.removeItem('user')
        router.push('/login')
      }
      
      const err = new Error(message)
      err.code = res.code
      err.data = res.data
      return Promise.reject(err)
    }
    
    return res
  },
  error => {
    return Promise.reject(handleError(error))
  }
)

// Auth API
export const authApi = {
  login: (data) => api.post('/auth/login', data),
  logout: () => api.post('/auth/logout'),
  getInfo: (userId) => api.get('/auth/info', { params: { userId } })
}

// Employee API
export const employeeApi = {
  list: () => api.get('/employees'),
  page: (params) => api.get('/employees/page', { params }),
  getById: (id) => api.get(`/employees/${id}`),
  create: (data) => api.post('/employees', data),
  update: (id, data) => api.put(`/employees/${id}`, data),
  delete: (id) => api.delete(`/employees/${id}`),
  statistics: () => api.get('/employees/statistics')
}

// Department API
export const departmentApi = {
  list: () => api.get('/departments'),
  listActive: () => api.get('/departments/active'),
  getById: (id) => api.get(`/departments/${id}`),
  create: (data) => api.post('/departments', data),
  update: (id, data) => api.put(`/departments/${id}`, data),
  delete: (id) => api.delete(`/departments/${id}`),
  count: () => api.get('/departments/count')
}

// Dashboard API
export const dashboardApi = {
  getStats: () => api.get('/dashboard/stats')
}

export default api

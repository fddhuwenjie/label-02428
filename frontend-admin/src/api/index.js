import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
}, error => {
  return Promise.reject(error)
})

api.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message))
    }
    return res
  },
  error => {
    const status = error.response?.status
    if (status === 401 || status === 403) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      if (router.currentRoute.value.path !== '/login') {
        ElMessage.error('登录已过期，请重新登录')
        router.push('/login')
      }
      return Promise.reject(error)
    }
    ElMessage.error(error.response?.data?.message || '网络错误，请检查服务是否正常')
    return Promise.reject(error)
  }
)

// 认证
export const login = data => api.post('/auth/login', data)

// 连接管理
export const getConnections = () => api.get('/connections')
export const saveConnection = data => api.post('/connections', data)
export const deleteConnection = id => api.delete(`/connections/${id}`)
export const testConnection = data => api.post('/connections/test', data)

// 数据库操作
export const getDatabases = connectionId => api.get(`/database/${connectionId}/databases`)
export const getTables = (connectionId, dbName) => api.get(`/database/${connectionId}/${dbName}/tables`)
export const getColumns = (connectionId, dbName, tableName) => 
  api.get(`/database/${connectionId}/${dbName}/${tableName}/columns`)

// 数据生成
export const generateData = data => api.post('/generator/generate', data)
export const getHistory = () => api.get('/generator/history')

export default api

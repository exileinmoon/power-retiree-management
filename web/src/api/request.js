import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 30000
})

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers = config.headers || {}
      config.headers.Authorization = token
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  async (response) => {
    const res = response.data
    if (res && typeof res.code !== 'undefined') {
      if (res.code === 200) {
        return res.data
      }
      if (res.code === 401) {
        localStorage.removeItem('token')
        const { default: router } = await import('../router')
        router.replace('/login')
      }
      ElMessage.error(res.msg || '请求失败')
      return Promise.reject(res)
    }
    return res
  },
  async (error) => {
    const status = error?.response?.status
    if (status === 401) {
      localStorage.removeItem('token')
      const { default: router } = await import('../router')
      router.replace('/login')
    }
    ElMessage.error(error?.message || '网络异常')
    return Promise.reject(error)
  }
)

export default request


import axios from 'axios'
import { getToken, removeToken } from '@/composables/cookie'
import router from '@/router'

const service = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

service.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (!res.success) {
      const err = new Error(res.message || '请求失败')
      err.response = response
      return Promise.reject(err)
    }
    return res
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      removeToken()
      router.push('/login')
      window.$notification?.warning({
        title: '登录过期',
        content: '请重新登录',
        duration: 3000,
      })
    }
    return Promise.reject(error)
  }
)

export default service

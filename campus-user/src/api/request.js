import axios from 'axios'
import { showToast } from 'vant'
import router from '@/router'

const service = axios.create({ baseURL: '/api', timeout: 20000 })

service.interceptors.request.use((config) => {
  const token = localStorage.getItem('campus_user_token')
  if (token) config.headers.authentication = token
  return config
})

service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 1) return res.data
    showToast(res.msg || '操作失败')
    return Promise.reject(new Error(res.msg || '操作失败'))
  },
  (error) => {
    const status = error.response && error.response.status
    if (status === 401) {
      localStorage.removeItem('campus_user_token')
      localStorage.removeItem('campus_user_info')
      showToast('请先登录')
      router.replace({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
    } else {
      showToast(error.response?.data?.msg || '网络异常，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default service

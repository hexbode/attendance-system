import axios from 'axios'
import { showToast } from 'vant'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE, // /api
  // 签退要等区块确认，3~8 秒很正常，超时不能设太短
  timeout: 20000
})

// 请求拦截器：统一带上登录凭证
request.interceptors.request.use(
  (config) => {
    const raw = localStorage.getItem('employee_h5_user')
    if (raw) {
      try {
        const data = JSON.parse(raw)
        if (data.token) config.headers.token = data.token
      } catch (e) {
        // 本地数据损坏时忽略即可，不影响本次请求
      }
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：按后端 Result 约定判断成功与否
request.interceptors.response.use(
  (response) => {
    const body = response.data
    // 后端成功返回 { code: 0, message: "ok", data: ... }
    if (body && body.code === 0) {
      return body.data
    }
    showToast((body && body.message) || '请求失败')
    return Promise.reject(new Error((body && body.message) || '请求失败'))
  },
  (error) => {
    if (error.code === 'ECONNABORTED') {
      showToast('请求超时，请稍后重试')
    } else {
      showToast('网络异常，请检查后端是否已启动')
    }
    return Promise.reject(error)
  }
)

export default request

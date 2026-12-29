// src/utils/request.js
import axios from 'axios'

const request = axios.create({
    baseURL: '/api', // vue.config.js 代理到 http://localhost:8080
    timeout: 10000,
    headers: { 'Content-Type': 'application/json' }
})

request.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token')
        if (token) config.headers.Authorization = token
        return config
    },
    (error) => Promise.reject(error)
)

request.interceptors.response.use(
    (response) => {
        // 既有约定：这里已经剥离 response.data，所以页面拿到的就是 Result 对象
        const res = response.data
        if (res && res.code === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
            window.location.href = '/login'
        }
        return res
    },
    (error) => Promise.reject(error)
)

export default request
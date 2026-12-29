import { createApp } from 'vue'
import { createPinia } from 'pinia'
import Vant from 'vant'
import 'vant/lib/index.css'

import App from './App.vue'
import router from './router'
import { useUserStore } from './store/user'
import './styles/vant-theme.css'

const app = createApp(App)

// 顺序很重要：pinia 必须先于 router 安装，
// 否则路由守卫里调用 useUserStore() 会报 "no active Pinia"
app.use(createPinia())

// 关键：在安装 router（触发首次导航）之前先恢复登录态，
// 否则刷新页面时守卫读到的 token 还是空的，会被误判未登录踢回 /login
useUserStore().restore()

app.use(router)
app.use(Vant)

app.mount('#app')

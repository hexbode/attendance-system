import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  { path: '/', redirect: '/home' },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/home',
    name: 'home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '打卡' }
  },
  {
    // 我的考勤：按月查看，底部 Tab 的第二个
    path: '/records',
    name: 'records',
    component: () => import('@/views/Records.vue'),
    meta: { title: '我的考勤' }
  },
  {
    // 考勤详情：带链上存证信息与核验入口，attId 来自列表项
    path: '/records/:attId',
    name: 'record-detail',
    component: () => import('@/views/RecordDetail.vue'),
    meta: { title: '考勤详情' }
  },
  {
    // 个人中心：底部 Tab 的第三个
    path: '/profile',
    name: 'profile',
    component: () => import('@/views/Profile.vue'),
    meta: { title: '我的' }
  },
  {
    // 修改密码：从个人中心进入，成功后强制重新登录
    path: '/password',
    name: 'password',
    component: () => import('@/views/Password.vue'),
    meta: { title: '修改密码' }
  }
]

const router = createRouter({
  // hash 模式：部署到 Nginx 子目录或直接双击打开都不会 404
  history: createWebHashHistory(),
  routes
})

// 全局前置守卫：未登录只能停在 /login
router.beforeEach((to) => {
  const userStore = useUserStore()

  if (!to.meta.public && !userStore.token) {
    return { path: '/login' }
  }
  // 已登录还去登录页，直接送回首页
  if (to.path === '/login' && userStore.token) {
    return { path: '/home' }
  }
  return true
})

// 切换页面时顺手更新浏览器标题，方便手机端多标签辨认
router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · 区块链考勤存证` : '区块链考勤存证'
})

export default router

import { defineStore } from 'pinia'

const STORAGE_KEY = 'employee_h5_user'

/**
 * 登录态仓库
 * 后端没有签发 JWT，这里用 "emp-工号-时间戳" 拼一个本地凭证，
 * 仅用于前端路由守卫判断"是否已登录"，真正的身份由后端按 empId 校验。
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: '',
    userInfo: null
  }),

  getters: {
    isLogin: (state) => !!state.token,
    empId: (state) => (state.userInfo ? state.userInfo.empId : null),
    userName: (state) => (state.userInfo ? state.userInfo.username : ''),
    userId: (state) => (state.userInfo ? state.userInfo.userId : null),
    // 个人中心 / 首页问候要用的展示字段，登录接口已经带回，缺失时降级为空串
    empName: (state) => (state.userInfo && state.userInfo.empName) || '',
    empNo: (state) => (state.userInfo && state.userInfo.empNo) || '',
    deptName: (state) => (state.userInfo && state.userInfo.deptName) || '',
    role: (state) => (state.userInfo ? state.userInfo.role : null)
  },

  actions: {
    /** 登录成功后调用，同时写入 localStorage */
    setLogin(user) {
      this.userInfo = user
      this.token = 'emp-' + user.username + '-' + Date.now()
      localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify({ token: this.token, userInfo: this.userInfo })
      )
    },

    /** 应用启动时恢复，刷新页面不掉登录 */
    restore() {
      const raw = localStorage.getItem(STORAGE_KEY)
      if (!raw) return
      try {
        const data = JSON.parse(raw)
        this.token = data.token || ''
        this.userInfo = data.userInfo || null
      } catch (e) {
        localStorage.removeItem(STORAGE_KEY)
      }
    },

    /** 退出登录，必须把内存与本地存储一起清掉 */
    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem(STORAGE_KEY)
    }
  }
})

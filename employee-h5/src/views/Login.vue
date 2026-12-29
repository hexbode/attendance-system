<template>
  <div class="login-page">
    <div class="brand">
      <div class="logo">链</div>
      <h1>区块链考勤存证</h1>
      <p>员工端 · 打卡与链上核验</p>
    </div>

    <van-form @submit="onSubmit">
      <van-cell-group inset>
        <van-field
          v-model="form.username"
          name="username"
          label="工号"
          placeholder="请输入工号"
          clearable
          :rules="[{ required: true, message: '请输入工号' }]"
        />
        <van-field
          v-model="form.password"
          type="password"
          name="password"
          label="密码"
          placeholder="请输入密码"
          :rules="[{ required: true, message: '请输入密码' }]"
        />
      </van-cell-group>

      <div class="remember">
        <span>记住工号</span>
        <van-switch v-model="remember" size="20px" />
      </div>

      <div class="submit">
        <van-button
          round
          block
          type="primary"
          native-type="submit"
          :loading="loading"
          loading-text="登录中..."
        >
          登 录
        </van-button>
      </div>
    </van-form>

    <p class="tip">默认密码 123456；账号由人事在后台创建，员工端不提供注册。</p>
    <p class="version">v1.0.0 · FISCO BCOS 3.x</p>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { login } from '@/api/auth'
import { useUserStore } from '@/store/user'

const REMEMBER_KEY = 'employee_h5_last_username'

const router = useRouter()
const userStore = useUserStore()

const form = reactive({
  username: localStorage.getItem(REMEMBER_KEY) || '',
  password: ''
})
const remember = ref(!!localStorage.getItem(REMEMBER_KEY))
const loading = ref(false)

async function onSubmit() {
  // 防重复提交：按钮 loading 期间直接返回
  if (loading.value) return
  loading.value = true
  try {
    const user = await login(form.username.trim(), form.password)
    if (remember.value) {
      localStorage.setItem(REMEMBER_KEY, form.username.trim())
    } else {
      localStorage.removeItem(REMEMBER_KEY)
    }
    userStore.setLogin(user)
    showToast('登录成功')
    // replace 而不是 push：登录页不应该留在历史记录里
    router.replace('/home')
  } catch (e) {
    // 错误提示已由 axios 响应拦截器统一弹出，这里只负责复位按钮
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100%;
  background: #fff;
  padding: 0 24px;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
}
.brand {
  text-align: center;
  padding: 66px 0 30px;
}
.logo {
  width: 72px;
  height: 72px;
  margin: 0 auto 16px;
  border-radius: 20px;
  background: linear-gradient(140deg, #3fa9ff, #1989fa 55%, #0f6fd1);
  color: #fff;
  font-size: 30px;
  font-weight: 700;
  line-height: 72px;
  box-shadow: 0 10px 22px rgba(25, 137, 250, 0.28);
}
.brand h1 {
  margin: 0;
  font-size: 19px;
  letter-spacing: 0.5px;
}
.brand p {
  margin: 6px 0 0;
  font-size: 12px;
  color: #969799;
}
.remember {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 4px 16px 22px;
  font-size: 13px;
  color: #646566;
}
.submit {
  margin: 0 16px;
}
.tip {
  margin: 18px 16px 0;
  padding: 8px 10px;
  font-size: 11px;
  line-height: 1.7;
  color: #8a97a8;
  background: #fff8e8;
  border: 1px solid #f6e2b3;
  border-radius: 6px;
}
.version {
  margin: auto 0 26px;
  text-align: center;
  font-size: 11px;
  color: #b9bec6;
}
</style>

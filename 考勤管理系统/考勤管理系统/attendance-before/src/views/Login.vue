<template>
  <div class="login-page">
    <el-card class="login-card">
      <div class="login-title">
        <h2>后台管理系统</h2>
        <p>Administration System</p>
      </div>
 
      <el-form ref="formRef" :model="form" :rules="rules" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" clearable />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码"
                    :prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
            登 录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>
 
<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '@/api/user'
 
const router = useRouter()
const formRef = ref()
const loading = ref(false)
 
const form = reactive({ username: '2026001', password: '123456' })  // 仅课堂演示用默认值
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
 
const handleLogin = async () => {
  // Element Plus 的 validate() 返回 Promise，失败时 reject；catch 兼容 resolve(false) 的版本
  const ok = await formRef.value.validate().catch(() => false)
  if (!ok) return                          // 校验不通过不发请求
  loading.value = true
  try {
    const res = await login({ username: form.username, password: form.password })
    if (res.code === 200) {
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      ElMessage.success('登录成功')
      router.push('/dashboard')
    } else {
      ElMessage.error(res.message || '用户名或密码错误')
    }
  } catch (e) {
    ElMessage.error('请求失败，请检查后端是否已启动')
  } finally {
    loading.value = false
  }
}
</script>
 
<style scoped>
.login-page { height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #1f2d3d 0%, #409eff 100%); }
.login-card { width: 400px; border-radius: 10px; padding: 10px 10px 0;
  box-shadow: 0 8px 30px rgba(0,0,0,.25); }
.login-title { text-align: center; margin-bottom: 26px; }
.login-title h2 { font-size: 22px; color: #303133; margin-bottom: 6px; }
.login-title p { font-size: 12px; color: #909399; letter-spacing: 1px; }
.login-btn { width: 100%; }
</style>
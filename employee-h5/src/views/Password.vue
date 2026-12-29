<template>
  <div class="page password">
    <van-nav-bar title="修改密码" left-arrow @click-left="goBack" />

    <van-form @submit="onSubmit">
      <van-cell-group inset class="fields">
        <van-field
          v-model="form.oldPassword"
          type="password"
          label="原密码"
          placeholder="请输入原密码"
          :border="true"
          :rules="[{ required: true, message: '请输入原密码' }]"
        />
        <van-field
          v-model="form.newPassword"
          type="password"
          label="新密码"
          placeholder="6~20 位新密码"
          :border="true"
          :rules="[{ validator: validateNew, message: '新密码需 6~20 位，且不能与原密码相同' }]"
        />
        <van-field
          v-model="form.confirmPassword"
          type="password"
          label="确认新密码"
          placeholder="请再次输入新密码"
          :rules="[{ validator: validateConfirm, message: '两次输入的新密码不一致' }]"
        />
      </van-cell-group>

      <p class="tips">新密码 6~20 位，不能与原密码相同；两次输入必须一致。</p>

      <div class="submit">
        <van-button round block type="primary" native-type="submit" :loading="loading" loading-text="提交中...">
          确认修改
        </van-button>
      </div>
    </van-form>

    <p class="help-note">修改成功后需重新登录。若忘记密码，请联系人事在后台重置为默认密码 123456。</p>

    <p class="sec-title">密码强度提示</p>
    <div class="strength">
      <div>· 仅数字<span class="tag tag--red">弱</span></div>
      <div>· 数字 + 字母<span class="tag tag--orange">中</span></div>
      <div>· 数字 + 字母 + 符号<span class="tag tag--green">强</span></div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showDialog, showToast } from 'vant'
import { changePassword } from '@/api/auth'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const form = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const loading = ref(false)

/** 新密码校验：6~20 位，且不能和原密码相同 */
function validateNew(value) {
  if (!value || value.length < 6 || value.length > 20) return false
  return value !== form.oldPassword
}

/** 两次输入必须一致 */
function validateConfirm(value) {
  return value === form.newPassword
}

async function onSubmit() {
  if (loading.value) return
  if (!userStore.userId) {
    showToast('登录信息已失效，请重新登录')
    return
  }
  loading.value = true
  try {
    // 后端用 userId + 原密码做条件更新，原密码不对会返回"原密码错误"
    await changePassword(userStore.userId, form.oldPassword, form.newPassword)
    await showDialog({
      title: '修改成功',
      message: '密码已更新，请使用新密码重新登录。',
      confirmButtonText: '去登录'
    })
    // 密码变了，本地登录态必须清掉，否则守卫还认为已登录
    userStore.logout()
    router.replace('/login')
  } catch (e) {
    // 拦截器已 toast
  } finally {
    loading.value = false
  }
}

function goBack() {
  if (window.history.length > 1) router.back()
  else router.replace('/profile')
}
</script>

<style scoped>
.password {
  background: #f7f8fa;
  min-height: 100%;
}

.fields {
  margin-top: 12px;
}

.tips {
  margin: 12px 18px 0;
  padding: 7px 9px;
  border: 1px solid #f6e2b3;
  border-radius: 6px;
  background: #fff8e8;
  font-size: 10px;
  line-height: 1.6;
  color: #8a97a8;
}

.submit {
  margin: 20px 16px 0;
}

.help-note {
  margin: 16px 18px 0;
  font-size: 10px;
  line-height: 1.7;
  color: #a5adba;
}

.sec-title {
  margin: 24px 18px 7px;
}

.strength {
  margin: 0 16px;
  padding: 12px 14px;
  border-radius: 10px;
  background: #fff;
  font-size: 12px;
  line-height: 2;
  color: #646566;
}

.strength .tag {
  margin-left: 6px;
}
</style>

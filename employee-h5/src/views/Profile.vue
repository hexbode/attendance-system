<template>
  <div class="page profile">
    <!-- 头部：头像 + 姓名 + 工号/部门/角色 -->
    <header class="me-head">
      <div class="row">
        <div class="avatar">{{ avatarText }}</div>
        <div>
          <div class="nm">{{ displayName }}</div>
          <div class="sub">{{ subline }}</div>
        </div>
      </div>
    </header>

    <!-- 本月统计（和"我的考勤"页用的是同一个统计接口） -->
    <div class="me-stat">
      <div>
        <b class="c1">{{ stats.attendDays }}</b>
        <span>本月出勤</span>
      </div>
      <div>
        <b class="c2">{{ stats.lateCount }}</b>
        <span>本月迟到</span>
      </div>
      <div>
        <b class="c3">{{ stats.absentCount }}</b>
        <span>本月缺卡</span>
      </div>
    </div>

    <p class="sec-title">账号与帮助</p>
    <van-cell-group inset>
      <van-cell title="我的考勤" is-link @click="router.push('/records')" />
      <van-cell title="修改密码" is-link @click="router.push('/password')" />
      <van-cell title="链上存证说明" is-link @click="showChainHelp" />
      <van-cell title="关于系统" value="v1.0.0" is-link @click="showAbout" />
    </van-cell-group>

    <div class="logout" @click="onLogout">退出登录</div>
    <p class="help-note">退出后本地 Token 与员工信息将被清除，再次进入需重新登录。</p>

    <TabBar />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { showConfirmDialog, showDialog, showToast } from 'vant'
import { getMonthStats } from '@/api/attendance'
import { useUserStore } from '@/store/user'
import TabBar from '@/components/TabBar.vue'

const router = useRouter()
const userStore = useUserStore()

const stats = ref({ attendDays: 0, lateCount: 0, absentCount: 0 })

const displayName = computed(() => userStore.empName || userStore.userName || '员工')
/** 头像用姓名首字，没有姓名时用工号首位，避免出现空白圆圈 */
const avatarText = computed(() => displayName.value.slice(0, 1))

const subline = computed(() => {
  const parts = []
  const empNo = userStore.empNo || userStore.userName
  if (empNo) parts.push(`工号 ${empNo}`)
  if (userStore.deptName) parts.push(userStore.deptName)
  parts.push(userStore.role === 1 ? '管理员' : '普通员工')
  return parts.join('　·　')
})

async function loadStats() {
  if (!userStore.empId) return
  try {
    stats.value = await getMonthStats(userStore.empId, dayjs().format('YYYY-MM'))
  } catch (e) {
    // 拦截器已提示
  }
}

function showChainHelp() {
  showDialog({
    title: '链上存证说明',
    message:
      '每次签退时，系统会按「工号 + 日期 + 签到 + 签退 + 状态」计算 SHA-256 明细哈希，并写入联盟链。\n核验时后端重新计算哈希与链上值比对，任一字段被篡改都会核验失败。',
    confirmButtonText: '知道了'
  })
}

function showAbout() {
  showDialog({
    title: '关于系统',
    message: '区块链考勤存证系统 · 员工端 v1.0.0\n技术栈：Vue 3 + Vite 5 + Vant 4 + FISCO BCOS',
    confirmButtonText: '知道了'
  })
}

async function onLogout() {
  try {
    await showConfirmDialog({
      title: '退出登录',
      message: '退出后需要重新输入工号和密码，确定退出吗？'
    })
  } catch (e) {
    // 点了取消
    return
  }
  userStore.logout()
  showToast('已退出登录')
  router.replace('/login')
}

onMounted(loadStats)
</script>

<style scoped>
.profile {
  background: #f7f8fa;
  padding-bottom: 76px;
}

/* ---------- 头部 ---------- */
.me-head {
  padding: 20px 16px 22px;
  color: #fff;
  background: linear-gradient(150deg, #2c8ff5, #1989fa 60%, #6bb6ff);
}

.me-head .row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar {
  width: 52px;
  height: 52px;
  border: 2px solid rgba(255, 255, 255, 0.7);
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
}

.me-head .nm {
  font-size: 17px;
  font-weight: 700;
}

.me-head .sub {
  margin-top: 3px;
  font-size: 11px;
  opacity: 0.9;
}

/* ---------- 统计卡片：上移压住头部渐变，做出"卡片浮起"的层次 ---------- */
.me-stat {
  position: relative;
  display: flex;
  margin: -12px 12px 0;
  padding: 12px 0;
  border-radius: 10px;
  background: #fff;
  box-shadow: 0 4px 12px rgba(31, 59, 99, 0.07);
}

.me-stat > div {
  flex: 1;
  text-align: center;
}

.me-stat b {
  display: block;
  font-size: 18px;
}

.me-stat span {
  font-size: 10px;
  color: #969799;
}

.me-stat .c1 {
  color: #0a9f4e;
}

.me-stat .c2 {
  color: #e4702c;
}

.me-stat .c3 {
  color: #d6132c;
}

/* ---------- 退出登录 ---------- */
.logout {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 44px;
  margin: 16px 12px;
  border: 1px solid #f3c2c8;
  border-radius: 8px;
  background: #fff;
  color: #ee0a24;
  font-size: 14px;
  font-weight: 600;
}

.help-note {
  margin: 0 14px;
  font-size: 10px;
  line-height: 1.7;
  color: #a5adba;
}
</style>

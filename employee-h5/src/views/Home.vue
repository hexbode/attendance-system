<template>
  <div class="page home">
    <!-- 顶部问候：姓名 + 日期 + 部门 -->
    <header class="home-top">
      <div class="greet">{{ greet }}，{{ displayName }}</div>
      <div class="greet-date">{{ dateText }}<template v-if="deptName">　{{ deptName }}</template></div>
    </header>

    <!-- 打卡主卡片：状态标签 + 实时时钟 + 圆形打卡按钮 -->
    <section class="punch-card">
      <div class="pc-status">
        <span class="pc-tag"><i class="dot"></i>{{ statusText }}</span>
      </div>
      <div class="pc-clock">{{ clock }}</div>
      <div class="pc-hint">{{ hintText }}</div>

      <div class="punch-btn" :class="{ 'is-loading': punching }" @click="onPunch">
        <div class="t">{{ buttonText }}</div>
        <div class="s">{{ buttonSub }}</div>
      </div>
    </section>

    <!-- 今日记录 -->
    <p class="sec-title">今日记录</p>
    <van-cell-group inset class="today-cells">
      <van-cell title="签到时间" :value="timeOf(today && today.clockInTime) || '—'" />
      <van-cell title="签退时间" :value="timeOf(today && today.clockOutTime) || '—'" />
      <van-cell title="上链状态">
        <template #value>
          <span class="tag" :class="todayChain.cls"><i class="dot"></i>{{ todayChain.text }}</span>
        </template>
      </van-cell>
    </van-cell-group>

    <!-- 快捷入口 -->
    <div class="quick-row">
      <div class="quick" @click="router.push('/records')">
        <div class="ico"><van-icon name="calendar-o" size="16" color="#1989fa" /></div>
        <div>
          我的考勤
          <small>按月查看</small>
        </div>
      </div>
      <div class="quick" @click="onVerifyQuick">
        <div class="ico"><van-icon name="shield-o" size="16" color="#1989fa" /></div>
        <div>
          链上核验
          <small>一键验真</small>
        </div>
      </div>
    </div>

    <TabBar />
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getMonthList, getToday, punch } from '@/api/attendance'
import { useUserStore } from '@/store/user'
import TabBar from '@/components/TabBar.vue'
import {
  chainTag,
  clockText,
  dateCn,
  greeting,
  humanDuration,
  minutesSince,
  shortHash,
  timeOf,
  workMinutes
} from '@/utils/format'

const router = useRouter()
const userStore = useUserStore()

/** 当前时间：每秒刷新一次，用来驱动时钟和"已工作多久" */
const now = ref(new Date())
let timer = null

/** 今天的考勤记录，null 表示今天还没签到 */
const today = ref(null)
/** 打卡请求进行中，防止连点重复提交 */
const punching = ref(false)

const empId = computed(() => userStore.empId)
const displayName = computed(() => userStore.empName || userStore.userName || '同事')
const deptName = computed(() => userStore.deptName || '')

const greet = computed(() => greeting(now.value))
const dateText = computed(() => dateCn(now.value))
const clock = computed(() => clockText(now.value))

/** 卡片顶部状态标签文案 */
const statusText = computed(() => {
  if (!today.value) return '今日未签到'
  if (!today.value.clockOutTime) return '已签到 · 待存证'
  return today.value.chainStatus === 1 ? '已签退 · 已上链' : '已签退 · 待存证'
})

/** 时钟下方的说明文案 */
const hintText = computed(() => {
  if (!today.value) return '点击下方按钮开始今日打卡'
  const inAt = timeOf(today.value.clockInTime)
  if (!today.value.clockOutTime) {
    // 还没签退：用"现在 - 签到时间"实时算在岗时长
    return `签到于 ${inAt}　已工作 ${humanDuration(minutesSince(today.value.clockInTime))}`
  }
  const duration = humanDuration(workMinutes(today.value.clockInTime, today.value.clockOutTime))
  const tx = today.value.txHash ? `　交易 ${shortHash(today.value.txHash, 10, 4)}` : ''
  return `在岗 ${duration}${tx}`
})

/** 圆形按钮的三段状态：签到 → 签退 → 已完成 */
const buttonText = computed(() => {
  if (punching.value) return '处理中'
  if (!today.value) return '签到'
  if (!today.value.clockOutTime) return '签退'
  return '已完成'
})

const buttonSub = computed(() => {
  if (punching.value) return '正在上链，请稍候'
  if (!today.value) return '签到后开始计时'
  if (!today.value.clockOutTime) return '签退后自动上链'
  return '今日打卡已完成'
})

/** 今日记录里的上链状态标签 */
const todayChain = computed(() => chainTag(today.value))

/** 拉取今天的考勤记录 */
async function loadToday() {
  if (!empId.value) return
  try {
    today.value = await getToday(empId.value)
  } catch (e) {
    // 错误提示由 axios 拦截器统一处理，这里只需要不阻塞页面渲染
  }
}

/** 点击打卡：签到 / 签退都由后端判断，前端只看返回结果刷新卡片 */
async function onPunch() {
  if (punching.value) return
  if (!empId.value) {
    showToast('登录信息已失效，请重新登录')
    return
  }
  if (today.value && today.value.clockOutTime) {
    showToast('今日打卡已完成')
    return
  }
  punching.value = true
  try {
    const result = await punch(empId.value)
    today.value = result.attendance
    showToast(result.message)
  } catch (e) {
    // 拦截器已 toast，这里只负责复位按钮
  } finally {
    punching.value = false
  }
}

/** 快捷入口"链上核验"：跳到本月第一条已上链的记录详情 */
async function onVerifyQuick() {
  if (!empId.value) return
  try {
    const list = await getMonthList(empId.value)
    const target = (list || []).find((item) => item.chainStatus === 1)
    if (!target) {
      showToast('本月暂无可核验的链上记录')
      return
    }
    router.push(`/records/${target.attId}`)
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(() => {
  // 时钟每秒走一次，页面卸载时必须清掉，否则会内存泄漏
  timer = setInterval(() => {
    now.value = new Date()
  }, 1000)
  loadToday()
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.home {
  padding-bottom: 76px;
}

/* ---------- 顶部问候 ---------- */
.home-top {
  padding: 16px 16px 0;
}

.greet {
  font-size: 16px;
  font-weight: 700;
}

.greet-date {
  margin-top: 3px;
  font-size: 11px;
  color: #969799;
}

/* ---------- 打卡卡片 ---------- */
.punch-card {
  position: relative;
  margin: 12px 16px 0;
  padding: 18px 16px 20px;
  border-radius: 14px;
  overflow: hidden;
  color: #fff;
  background: linear-gradient(150deg, #2c8ff5 0%, #1989fa 45%, #6bb6ff 100%);
  box-shadow: 0 10px 22px rgba(25, 137, 250, 0.25);
}

/* 两个半透明圆做装饰，纯装饰元素，不参与交互 */
.punch-card::before {
  content: '';
  position: absolute;
  top: -90px;
  right: -70px;
  width: 190px;
  height: 190px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.punch-card::after {
  content: '';
  position: absolute;
  bottom: -70px;
  left: -50px;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}

.pc-status {
  position: relative;
  z-index: 1;
  display: flex;
  justify-content: center;
}

.pc-tag {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 1px 8px;
  border-radius: 4px;
  font-size: 11px;
  line-height: 18px;
  background: rgba(255, 255, 255, 0.22);
}

.pc-tag .dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #fff;
}

.pc-clock {
  position: relative;
  z-index: 1;
  margin: 8px 0 2px;
  font-size: 40px;
  font-weight: 700;
  letter-spacing: 1px;
  text-align: center;
  /* 等宽数字，秒数跳动时不会左右抖 */
  font-variant-numeric: tabular-nums;
}

.pc-hint {
  position: relative;
  z-index: 1;
  margin-bottom: 14px;
  font-size: 11px;
  text-align: center;
  opacity: 0.85;
}

/* ---------- 圆形打卡按钮 ---------- */
.punch-btn {
  position: relative;
  z-index: 1;
  width: 118px;
  height: 118px;
  margin: 0 auto;
  border: 3px solid rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.16);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  transition: transform 0.12s;
}

.punch-btn:active {
  transform: scale(0.96);
}

.punch-btn.is-loading {
  opacity: 0.75;
}

.punch-btn .t {
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 2px;
}

.punch-btn .s {
  margin-top: 2px;
  font-size: 10px;
  opacity: 0.85;
}

/* ---------- 今日记录 ---------- */
.today-cells {
  margin-top: 0;
}

/* ---------- 快捷入口 ---------- */
.quick-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin: 12px 16px 0;
}

.quick {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 12px;
  border-radius: 10px;
  background: #fff;
  font-size: 13px;
}

.quick .ico {
  flex: none;
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: #e8f3fe;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quick small {
  display: block;
  margin-top: 1px;
  font-size: 10px;
  color: #a5adba;
}
</style>

<template>
  <div class="page detail">
    <van-nav-bar title="考勤详情" left-arrow @click-left="goBack" />

    <div v-if="loading" class="loading">
      <van-loading size="20" vertical>加载中...</van-loading>
    </div>

    <template v-else-if="record">
      <!-- 考勤信息 -->
      <section class="sec">
        <div class="sec-h"><b>考勤信息</b></div>
        <van-cell title="考勤日期" :value="record.attDate || '—'" :border="false" />
        <van-cell title="签到时间" :value="timeOf(record.clockInTime) || '—'" :border="false" />
        <van-cell title="签退时间" :value="timeOf(record.clockOutTime) || '—'" :border="false" />
        <van-cell title="在岗时长" :value="duration" :border="false" />
        <van-cell title="考勤状态" :border="false">
          <template #value>
            <span class="tag" :class="statusTagClass(record.attStatus)">{{ statusText(record.attStatus) }}</span>
          </template>
        </van-cell>
      </section>

      <!-- 链上存证 -->
      <section class="sec">
        <div class="sec-h">
          <b>链上存证</b>
          <span class="tag" :class="chain.cls" style="margin-left: auto">
            <i class="dot"></i>{{ chain.text }}
          </span>
        </div>
        <van-cell title="链上记录号" :value="record.recordId != null ? String(record.recordId) : '—'" :border="false" />
        <van-cell title="区块号" :value="record.blockNumber != null ? String(record.blockNumber) : '—'" :border="false" />
        <van-cell title="交易哈希" :border="false">
          <template #value>
            <span v-if="record.txHash" class="hash-text">{{ record.txHash }}</span>
            <span v-else class="empty">—</span>
            <span v-if="record.txHash" class="copy" @click="copy(record.txHash)">复制</span>
          </template>
        </van-cell>
        <van-cell title="明细哈希" :border="false">
          <template #value>
            <span v-if="record.recordHash" class="hash-text">{{ record.recordHash }}</span>
            <span v-else class="empty">—</span>
            <span v-if="record.recordHash" class="copy" @click="copy(record.recordHash)">复制</span>
          </template>
        </van-cell>
        <van-cell title="上链时间" :value="record.chainTime || '—'" :border="false" />
      </section>

      <!-- 核验 -->
      <div class="verify-box">
        <van-button
          type="primary"
          block
          :loading="verifying"
          loading-text="核验中..."
          @click="onVerify"
        >
          立即核验
        </van-button>

        <div v-if="verifyResult" class="verify-res" :class="verifyResult.verified ? 'ok' : 'bad'">
          <van-icon :name="verifyResult.verified ? 'passed' : 'warning-o'" size="15" />
          <div>
            <b>{{ verifyResult.verified ? '核验通过' : '核验失败' }}</b>
            {{ verifyResult.message }}
          </div>
        </div>
      </div>

      <p class="help-note">
        说明：明细哈希由「工号 + 日期 + 签到 + 签退 + 状态」经 SHA-256 计算，任一字段被改，核验即返回失败。
      </p>
    </template>

    <van-empty v-else description="考勤记录不存在" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getDetail, verifyAttendance } from '@/api/attendance'
import { useUserStore } from '@/store/user'
import {
  chainTag,
  humanDuration,
  statusTagClass,
  statusText,
  timeOf,
  workMinutes
} from '@/utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const attId = computed(() => Number(route.params.attId))
const empId = computed(() => userStore.empId)

const record = ref(null)
const loading = ref(true)
const verifying = ref(false)
/** 核验结果：null 表示还没点过核验 */
const verifyResult = ref(null)

const chain = computed(() => chainTag(record.value))
const duration = computed(() => {
  if (!record.value || !record.value.clockOutTime) return '—'
  return humanDuration(workMinutes(record.value.clockInTime, record.value.clockOutTime))
})

async function load() {
  loading.value = true
  try {
    record.value = await getDetail(attId.value, empId.value)
  } catch (e) {
    // 拦截器已 toast，这里保持空态
  } finally {
    loading.value = false
  }
}

async function onVerify() {
  if (verifying.value) return
  verifying.value = true
  try {
    verifyResult.value = await verifyAttendance(attId.value, empId.value)
  } catch (e) {
    // 拦截器已提示失败原因
  } finally {
    verifying.value = false
  }
}

/** 复制哈希：优先用 clipboard API，不支持时退回 textarea + execCommand */
async function copy(text) {
  if (!text) return
  try {
    await navigator.clipboard.writeText(text)
    showToast('已复制')
  } catch (e) {
    const input = document.createElement('textarea')
    input.value = text
    input.style.position = 'fixed'
    input.style.opacity = '0'
    document.body.appendChild(input)
    input.select()
    document.execCommand('copy')
    document.body.removeChild(input)
    showToast('已复制')
  }
}

function goBack() {
  if (window.history.length > 1) router.back()
  else router.replace('/records')
}

onMounted(load)
</script>

<style scoped>
.detail {
  background: #f7f8fa;
  padding-bottom: 24px;
}

.loading {
  padding: 40px 0;
  text-align: center;
}

.sec {
  margin: 12px 12px 0;
  background: #fff;
  border-radius: 10px;
  overflow: hidden;
}

.sec-h {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 14px 6px;
  font-size: 12px;
  color: #8a97a8;
}

.sec-h b {
  font-size: 12px;
  color: #1f3b63;
}

.sec :deep(.van-cell) {
  padding: 8px 14px;
  font-size: 13px;
}

.sec :deep(.van-cell__value) {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 6px;
  color: #323233;
}

.hash-text {
  max-width: 200px;
  text-align: right;
  font-family: Consolas, Menlo, monospace;
  font-size: 10.5px;
  line-height: 1.55;
  word-break: break-all;
}

.empty {
  color: #c8c9cc;
}

.copy {
  flex: none;
  padding: 0 6px;
  border: 1px solid #cfe3fa;
  border-radius: 4px;
  font-size: 11px;
  line-height: 17px;
  color: #1989fa;
}

.verify-box {
  margin: 14px 12px 0;
}

.verify-res {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  margin-top: 10px;
  padding: 11px 12px;
  border-radius: 8px;
  font-size: 12px;
  line-height: 1.6;
}

.verify-res.ok {
  background: #e7f8ee;
  color: #0a9f4e;
}

.verify-res.bad {
  background: #feecee;
  color: #d6132c;
}

.verify-res b {
  display: block;
  margin-bottom: 1px;
  font-size: 13px;
}

.help-note {
  margin: 14px 14px 0;
  font-size: 10px;
  line-height: 1.7;
  color: #a5adba;
}
</style>

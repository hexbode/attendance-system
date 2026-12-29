<template>
  <div class="page records">
    <!-- 顶部导航：从首页或"我的"进来，左上角返回 -->
    <van-nav-bar title="我的考勤" left-arrow @click-left="goBack" />

    <!-- 月份切换：只能往前翻，不允许看到未来月份 -->
    <div class="month-bar">
      <van-icon name="arrow-left" class="ar" @click="changeMonth(-1)" />
      <span>{{ monthText }}</span>
      <van-icon name="arrow" class="ar" :class="{ disabled: isCurrentMonth }" @click="changeMonth(1)" />
    </div>

    <!-- 月度统计：出勤天数 / 迟到次数 / 缺卡次数 -->
    <div class="stat-row">
      <div class="c1">
        <b>{{ stats.attendDays }}</b>
        <span>出勤（天）</span>
      </div>
      <div class="c2">
        <b>{{ stats.lateCount }}</b>
        <span>迟到（次）</span>
      </div>
      <div class="c3">
        <b>{{ stats.absentCount }}</b>
        <span>缺卡（次）</span>
      </div>
    </div>

    <!-- 状态筛选 -->
    <div class="tabs">
      <span
        v-for="(tab, index) in tabs"
        :key="tab"
        :class="{ on: activeTab === index }"
        @click="activeTab = index"
      >
        {{ tab }}
      </span>
    </div>

    <!-- 记录列表 -->
    <div class="rec-list">
      <div v-if="loading" class="loading">
        <van-loading size="20" vertical>加载中...</van-loading>
      </div>

      <template v-else>
        <div
          v-for="item in filteredList"
          :key="item.attId"
          class="rec"
          @click="openDetail(item)"
        >
          <div class="d">
            <b>{{ monthDay(item.attDate) }}</b>
            <span>{{ weekdayCn(item.attDate) }}</span>
          </div>
          <div class="mid">
            <template v-if="item.clockInTime">
              <em>{{ timeOf(item.clockInTime) }}</em> → <em>{{ timeOf(item.clockOutTime) || '—' }}</em>
              <br />
              {{ durationText(item) }}
            </template>
            <template v-else>当日无签到记录</template>
          </div>
          <div class="right">
            <span class="tag" :class="chainTag(item).cls"><i class="dot"></i>{{ chainTag(item).text }}</span>
            <span class="tag" :class="statusTagClass(item.attStatus)">{{ statusText(item.attStatus) }}</span>
          </div>
        </div>

        <van-empty v-if="filteredList.length === 0" description="本月暂无考勤记录" />

        <div v-if="filteredList.length > 0" class="list-end">没有更多了</div>
      </template>
    </div>

    <TabBar />
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { getMonthList, getMonthStats } from '@/api/attendance'
import { useUserStore } from '@/store/user'
import TabBar from '@/components/TabBar.vue'
import {
  chainTag,
  humanDuration,
  monthDay,
  statusTagClass,
  statusText,
  timeOf,
  weekdayCn,
  workMinutes
} from '@/utils/format'

const router = useRouter()
const userStore = useUserStore()

/** 当前查看的月份，格式 yyyy-MM */
const month = ref(dayjs().format('YYYY-MM'))
const monthText = computed(() => {
  const [year, mon] = month.value.split('-')
  return `${year}年${Number(mon)}月`
})
/** 已经是本月时，右箭头置灰，不允许翻到未来 */
const isCurrentMonth = computed(() => month.value === dayjs().format('YYYY-MM'))

const tabs = ['全部', '正常', '迟到', '缺卡']
const activeTab = ref(0)

const records = ref([])
const stats = ref({ attendDays: 0, lateCount: 0, absentCount: 0 })
const loading = ref(false)

const empId = computed(() => userStore.empId)

/** 按 Tab 过滤：缺卡 = 状态为旷工，或者历史记录缺签退 */
const filteredList = computed(() => {
  const list = records.value || []
  if (activeTab.value === 1) return list.filter((item) => item.attStatus === 0)
  if (activeTab.value === 2) return list.filter((item) => item.attStatus === 1)
  if (activeTab.value === 3) {
    return list.filter((item) => item.attStatus === 3 || !item.clockOutTime)
  }
  return list
})

/** 列表中间那行：在岗时长或未签退提示 */
function durationText(item) {
  if (!item.clockOutTime) return '未签退，待管理员补链'
  return `在岗 ${humanDuration(workMinutes(item.clockInTime, item.clockOutTime))}`
}

/** 一次性拉列表 + 统计，两个接口互不依赖，用 Promise.all 并行 */
async function load() {
  if (!empId.value) return
  loading.value = true
  try {
    const [list, stat] = await Promise.all([
      getMonthList(empId.value, month.value),
      getMonthStats(empId.value, month.value)
    ])
    records.value = list || []
    stats.value = stat || { attendDays: 0, lateCount: 0, absentCount: 0 }
  } catch (e) {
    // 拦截器已 toast
  } finally {
    loading.value = false
  }
}

function changeMonth(step) {
  if (step > 0 && isCurrentMonth.value) return
  month.value = dayjs(`${month.value}-01`).add(step, 'month').format('YYYY-MM')
}

function openDetail(item) {
  router.push(`/records/${item.attId}`)
}

function goBack() {
  // 直接打开页面时没有历史记录，退回首页，避免点了没反应
  if (window.history.length > 1) router.back()
  else router.replace('/home')
}

// 月份变化后重新请求
watch(month, load)

onMounted(load)
</script>

<style scoped>
.records {
  background: #fff;
  padding-bottom: 56px;
}

/* ---------- 月份栏 ---------- */
.month-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 18px;
  padding: 10px 0 8px;
  background: #fff;
  font-size: 14px;
  font-weight: 600;
}

.month-bar .ar {
  color: #969799;
  font-size: 15px;
}

.month-bar .ar.disabled {
  color: #dcdee0;
}

/* ---------- 统计 ---------- */
.stat-row {
  display: flex;
  padding: 4px 0 14px;
  background: #fff;
  border-bottom: 1px solid #ebedf0;
}

.stat-row > div {
  flex: 1;
  text-align: center;
}

.stat-row b {
  display: block;
  font-size: 20px;
  font-weight: 700;
}

.stat-row span {
  font-size: 10px;
  color: #969799;
}

.stat-row .c1 b {
  color: #0a9f4e;
}

.stat-row .c2 b {
  color: #e4702c;
}

.stat-row .c3 b {
  color: #d6132c;
}

/* ---------- Tab ---------- */
.tabs {
  display: flex;
  background: #fff;
  border-bottom: 1px solid #ebedf0;
}

.tabs span {
  position: relative;
  flex: 1;
  padding: 10px 0;
  font-size: 13px;
  text-align: center;
  color: #646566;
}

.tabs span.on {
  color: #1989fa;
  font-weight: 600;
}

.tabs span.on::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  width: 22px;
  height: 2px;
  border-radius: 2px;
  background: #1989fa;
  transform: translateX(-50%);
}

/* ---------- 记录列表 ---------- */
.rec-list {
  min-height: 300px;
}

.loading {
  padding: 40px 0;
  text-align: center;
}

.rec {
  display: flex;
  align-items: center;
  padding: 11px 14px;
  background: #fff;
  border-bottom: 1px solid #ebedf0;
}

.rec .d {
  flex: none;
  width: 58px;
}

.rec .d b {
  font-size: 15px;
  font-weight: 700;
}

.rec .d span {
  display: block;
  font-size: 10px;
  color: #a5adba;
}

.rec .mid {
  flex: 1;
  font-size: 11px;
  line-height: 1.7;
  color: #646566;
}

.rec .mid em {
  font-style: normal;
  color: #323233;
  font-variant-numeric: tabular-nums;
}

.rec .right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  text-align: right;
}

.list-end {
  padding: 12px 0;
  font-size: 11px;
  color: #b9bec6;
  text-align: center;
}
</style>

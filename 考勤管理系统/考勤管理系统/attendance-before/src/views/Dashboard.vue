<template>
  <div class="dashboard-container">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="16">
      <el-col :span="6" v-for="c in cards" :key="c.title">
        <el-card shadow="hover" class="stat-card">
          <div class="stat">
            <el-icon :size="36" :color="c.color"><component :is="c.icon" /></el-icon>
            <div>
              <div class="num">{{ c.value }}</div>
              <div class="label">{{ c.title }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 系统说明 -->
    <el-card shadow="never" class="intro">
      <template #header><b>系统说明</b></template>
      <p>
        本系统将员工考勤数据落地数据库的同时，把结构化字段与明细哈希写入
        FISCO BCOS 区块链（通过 WeBASE 部署的 <code>AttendanceRegistry</code> 合约），
        实现“可查询、可核验”的链上存证。
      </p>
      <el-steps :active="4" align-center finish-status="success">
        <el-step title="部门/员工" description="维护基础数据" />
        <el-step title="录入考勤" description="先落库" />
        <el-step title="上链存证" description="写入合约" />
        <el-step title="查链/核验" description="可验证" />
      </el-steps>
    </el-card>

    <!-- 考勤趋势图表区域 -->
    <el-card shadow="never" class="chart-section">
      <template #header>
        <div class="chart-header">
          <b>本月每日考勤趋势</b>
          <el-date-picker
            v-model="selectedMonth"
            type="month"
            placeholder="选择月份"
            format="YYYY年MM月"
            value-format="YYYY-MM"
            @change="handleMonthChange"
            style="width: 180px"
          />
        </div>
      </template>

      <!-- 加载状态 -->
      <div v-if="chartLoading" class="chart-loading">
        <el-skeleton :rows="5" animated />
      </div>

      <!-- 图表容器：有数据才渲染，避免 display:none 下初始化 -->
      <div
        v-if="!chartLoading && hasData"
        ref="chartRef"
        class="chart-container"
      ></div>

      <!-- 空状态 -->
      <el-empty
        v-if="!chartLoading && !hasData"
        description="本月暂无考勤数据"
        :image-size="100"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import { Histogram, OfficeBuilding, User, UploadFilled } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { listDepartment } from '@/api/department'
import { listEmployee } from '@/api/employee'
import { listAttendances, monthlyStats } from '@/api/attendance'

const cards = ref([
  { title: '部门数', value: 0, color: '#409eff', icon: OfficeBuilding },
  { title: '员工数', value: 0, color: '#67c23a', icon: User },
  { title: '考勤记录', value: 0, color: '#e6a23c', icon: UploadFilled },
  { title: '已上链', value: 0, color: '#909399', icon: Histogram }
])

const params = { pageNum: 1, pageSize: 100000000 }

// --- 图表相关状态 ---
const chartRef = ref(null)
let chartInstance = null
let resizeObserver = null

const chartLoading = ref(false)
const hasData = ref(false)
let chartOption = null

const getCurrentMonth = () => {
  const date = new Date()
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  return `${year}-${month}`
}

const selectedMonth = ref(getCurrentMonth())

onMounted(async () => {
  try {
    const [depts, emps, atts] = await Promise.all([
      listDepartment(params),
      listEmployee(params),
      listAttendances(params)
    ])
    cards.value[0].value = depts?.data.total || 0
    cards.value[1].value = emps?.data.total || 0
    cards.value[2].value = atts?.data.total || 0
    cards.value[3].value = (atts.data.list || []).filter((a) => a.chainStatus === 1).length
  } catch (e) {
    /* 拦截器已提示 */
  }

  fetchChartData(selectedMonth.value)
  window.addEventListener('resize', handleResize)
})

// 容器出现后（v-if 渲染），再初始化图表
watch(hasData, async (val) => {
  if (val) {
    await nextTick()
    initChart()
    renderChart()
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  resizeObserver?.disconnect()
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
})

const initChart = () => {
  if (!chartRef.value) return

  // 先销毁旧实例，防止重复初始化
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }

  const w = chartRef.value.clientWidth
  const h = chartRef.value.clientHeight

  console.log('初始化容器宽度：', w, '高度：', h)

  // 初始化时直接指定宽高，避免拿到默认 100px
  chartInstance = echarts.init(chartRef.value, null, {
    width: w,
    height: h
  })

  // 布局可能晚一帧才算完，延迟多次 resize 兜底
  setTimeout(() => chartInstance?.resize(), 50)
  setTimeout(() => chartInstance?.resize(), 200)
  setTimeout(() => chartInstance?.resize(), 500)

  // 监听容器尺寸变化，自动 resize
  resizeObserver?.disconnect()
  resizeObserver = new ResizeObserver((entries) => {
    const entry = entries[0]
    chartInstance?.resize({
      width: entry.contentRect.width,
      height: entry.contentRect.height
    })
  })
  resizeObserver.observe(chartRef.value)
}

const handleResize = () => {
  if (!chartRef.value || !chartInstance) return
  chartInstance.resize({
    width: chartRef.value.clientWidth,
    height: chartRef.value.clientHeight
  })
}

const handleMonthChange = (val) => {
  if (val) {
    fetchChartData(val)
  }
}

const fetchChartData = async (month) => {
  chartLoading.value = true
  hasData.value = false
  chartOption = null

  try {
    const res = await monthlyStats({ month })
    const list = res?.data || []

    if (list.length === 0) {
      chartInstance?.clear()
      return
    }

    const dates = list.map((item) => item.date)
    const normalData = list.map((item) => item.normal || 0)
    const lateData = list.map((item) => item.late || 0)
    const earlyData = list.map((item) => item.early || 0)
    const absentData = list.map((item) => item.absent || 0)

    const rateData = list.map((item) => {
      const total = item.normal + item.late + item.early + item.absent
      return total === 0 ? null : Number(item.rate)
    })

    chartOption = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'cross' }
      },
      legend: {
        data: ['正常', '迟到', '早退', '旷工', '出勤率'],
        bottom: 0
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '10%',
        containLabel: true
      },
      xAxis: [
        {
          type: 'category',
          data: dates,
          axisPointer: { type: 'shadow' },
          axisLabel: {
            interval: 2,
            rotate: 45
          }
        }
      ],
      yAxis: [
        {
          type: 'value',
          name: '人数',
          minInterval: 1
        },
        {
          type: 'value',
          name: '出勤率 (%)',
          min: 0,
          max: 100,
          interval: 20,
          axisLabel: { formatter: '{value} %' }
        }
      ],
      series: [
        {
          name: '正常',
          type: 'bar',
          stack: 'total',
          emphasis: { focus: 'series' },
          data: normalData,
          itemStyle: { color: '#67c23a' }
        },
        {
          name: '迟到',
          type: 'bar',
          stack: 'total',
          emphasis: { focus: 'series' },
          data: lateData,
          itemStyle: { color: '#e6a23c' }
        },
        {
          name: '早退',
          type: 'bar',
          stack: 'total',
          emphasis: { focus: 'series' },
          data: earlyData,
          itemStyle: { color: '#f56c6c' }
        },
        {
          name: '旷工',
          type: 'bar',
          stack: 'total',
          emphasis: { focus: 'series' },
          data: absentData,
          itemStyle: { color: '#909399' }
        },
        {
          name: '出勤率',
          type: 'line',
          yAxisIndex: 1,
          smooth: true,
          data: rateData,
          itemStyle: { color: '#409eff' },
          lineStyle: { width: 3 },
          connectNulls: false
        }
      ]
    }

    hasData.value = true
  } catch (error) {
    console.error('获取月度考勤统计失败:', error)
    hasData.value = false
  } finally {
    chartLoading.value = false
  }
}

const renderChart = () => {
  if (!chartInstance || !chartOption) return
  chartInstance.setOption(chartOption, true)

  // setOption 后再多次强制重算尺寸
  setTimeout(() => {
    chartInstance?.resize({
      width: chartRef.value.clientWidth,
      height: chartRef.value.clientHeight
    })
  }, 0)

  setTimeout(() => {
    chartInstance?.resize({
      width: chartRef.value.clientWidth,
      height: chartRef.value.clientHeight
    })
  }, 100)

  setTimeout(() => {
    chartInstance?.resize({
      width: chartRef.value.clientWidth,
      height: chartRef.value.clientHeight
    })
  }, 300)
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.stat-card {
  margin-bottom: 16px;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat {
  display: flex;
  align-items: center;
  gap: 16px;
}

.num {
  font-size: 26px;
  font-weight: 700;
  line-height: 1.1;
  color: #303133;
}

.label {
  color: #909399;
  font-size: 13px;
  margin-top: 4px;
}

.intro {
  margin-top: 4px;
  margin-bottom: 16px;
}

.intro code {
  background: #f4f4f5;
  padding: 1px 5px;
  border-radius: 3px;
  font-family: monospace;
}

.chart-section {
  margin-top: 16px;
  width: 100%;
}

.chart-section :deep(.el-card__body) {
  width: 100%;
  box-sizing: border-box;
}

.chart-container {
  width: 100%;
  height: 400px;
  position: relative;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-loading {
  padding: 20px;
  height: 400px;
}
</style>

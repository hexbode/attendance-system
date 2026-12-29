<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>考勤管理</span>
        <div>
          <el-button type="primary" :icon="UploadFilled" @click="handleOpenForm">新增考勤（上链）</el-button>
          <el-button :icon="Refresh" @click="loadList">刷新</el-button>
        </div>
      </div>
    </template>

    <!-- 条件查询：对应后端 selectAll 的三个 <if> 条件 -->
    <el-form :inline="true" :model="query" class="query-form" @submit.prevent>
      <el-form-item label="员工ID">
        <el-input
          v-model="query.empId"
          placeholder="请输入员工ID"
          clearable
          style="width: 160px"
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item label="考勤日期">
        <el-date-picker
          v-model="query.attDate"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="请选择考勤日期"
          clearable
          style="width: 180px"
        />
      </el-form-item>
      <el-form-item label="考勤状态">
        <el-select
          v-model="query.attStatus"
          placeholder="请选择状态"
          clearable
          style="width: 160px"
        >
          <el-option
            v-for="(item, value) in attStatusMap"
            :key="value"
            :label="item.text"
            :value="Number(value)"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 考勤列表 -->
    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="attId" label="考勤ID" width="80" align="center" />
      <el-table-column label="员工" min-width="150" show-overflow-tooltip>
        <template #default="{ row }">
          <template v-if="row.employee">
            {{ row.employee.empName }}<span v-if="row.employee.empNo">（{{ row.employee.empNo }}）</span>
          </template>
          <template v-else>{{ row.empId }}</template>
        </template>
      </el-table-column>
      <el-table-column prop="attDate" label="考勤日期" width="120" align="center" />
      <el-table-column prop="clockInTime" label="上班打卡" width="110" align="center" />
      <el-table-column prop="clockOutTime" label="下班打卡" width="110" align="center" />
      <el-table-column label="考勤状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="statusOf(attStatusMap, row.attStatus)">
            {{ textOf(attStatusMap, row.attStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="attDesc" label="考勤说明" min-width="140" show-overflow-tooltip />
      <el-table-column label="上链状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="statusOf(chainStatusMap, row.chainStatus)" effect="plain">
            {{ textOf(chainStatusMap, row.chainStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="txHash" label="交易哈希" min-width="180" show-overflow-tooltip />
      <el-table-column label="操作" width="230" align="center" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleChainDetail(row)">链上详情</el-button>
          <el-button link type="success" @click="handleVerify(row)">核验</el-button>
          <el-button link type="warning" @click="handleUpload(row)" v-show="row.chainStatus!=1">上链</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页：后端参数为 pageNum / pageSize -->
    <div class="pager">
      <el-pagination
        v-model:current-page="page.pageNum"
        v-model:page-size="page.pageSize"
        :page-sizes="[5,10, 20, 50, 100]"
        :total="page.total"
        background
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 链上存证详情：对应后端 ChainAttendance，用只读表单展示 -->
    <el-dialog v-model="chainDialog.visible" title="链上存证详情" width="640px">
      <div v-loading="chainDialog.loading">
        <el-empty v-if="!chainDialog.loading && !hasChainRecord" description="链上无该考勤记录" />
        <el-form v-else label-width="100px" class="chain-form">
          <el-form-item label="员工ID：">
            <span>{{ chainDialog.data?.empId ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="考勤日期：">
            <span>{{ chainDialog.data?.attDate }}</span>
          </el-form-item>
          <el-form-item label="签到时间：">
            <span>{{ chainDialog.data?.clockIn }}</span>
          </el-form-item>
          <el-form-item label="签退时间：">
            <span>{{ chainDialog.data?.clockOut }}</span>
          </el-form-item>
          <el-form-item label="考勤状态：">
            <span>{{  chainDialog.data?.attStatus }}</span>
          </el-form-item>
          <el-form-item label="存证哈希：">
            <span class="hash-text">{{ chainDialog.data?.dataHash || '-' }}</span>
          </el-form-item>
          <el-form-item label="存证状态：">
            <span class="hash-text">{{ chainDialog.data?.exists || '-' }}</span>
          </el-form-item>         
        </el-form>
      </div>
      <template #footer>
        <el-button @click="chainDialog.visible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 新增考勤（上链）：内联弹窗，员工下拉数据来自 /employee/list -->
    <el-dialog
      v-model="showForm"
      title="新增考勤（上链）"
      width="560px"
      :close-on-click-modal="false"
      @open="loadEmployees"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="员工" prop="empId">
          <el-select
            v-model="form.empId"
            placeholder="请选择员工（可输入姓名/工号筛选）"
            filterable
            clearable
            :loading="empLoading"
            style="width: 100%"
          >
            <el-option
              v-for="e in employees"
              :key="e.empId"
              :label="empLabel(e)"
              :value="e.empId"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="考勤日期" prop="attDate">
          <el-date-picker
            v-model="form.attDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择考勤日期"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="签到时间">
          <el-date-picker
            v-model="form.clockInTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            placeholder="留空表示无"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="签退时间">
          <el-date-picker
            v-model="form.clockOutTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            placeholder="留空表示无"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="考勤状态" prop="attStatus">
          <el-select v-model="form.attStatus" placeholder="请选择考勤状态" style="width: 100%">
            <el-option
              v-for="(item, value) in attStatusMap"
              :key="value"
              :label="item.text"
              :value="Number(value)"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="form.attDesc"
            type="textarea"
            :rows="2"
            placeholder="链下文本，不写入链上"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showForm = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">上链</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, UploadFilled } from '@element-plus/icons-vue'
import {
  listAttendances,
  uploadAttendance,
  queryChain,
  verifyOnChain,
  addAttendance
} from '@/api/attendance'
import { listEmployee } from '@/api/employee'

/** 考勤状态字典（按项目实际编码调整） */
const attStatusMap = {
  0: { text: '异常', type: 'danger' },
  1: { text: '正常', type: 'success' },
  2: { text: '迟到', type: 'warning' },
  3: { text: '早退', type: 'warning' },
  4: { text: '缺勤', type: 'danger' },
  5: { text: '请假', type: 'info' }
}

/** 上链状态字典（按项目实际编码调整） */
const chainStatusMap = {
  0: { text: '未上链', type: 'info' },
  1: { text: '已上链', type: 'success' },
  2: { text: '上链失败', type: 'danger' }
}

/**
 * ChainAttendance 链上数值格式化：
 * attDate = yyyyMMdd（如 20261104）
 * clockIn / clockOut = unix 秒，0 表示无
 * dataHash = bytes32 的 0x 十六进制字符串
 */
function formatChainDate(value) {
  if (value === null || value === undefined || Number(value) === 0) return '-'
  const s = String(value)
  if (s.length !== 8) return s
  return `${s.slice(0, 4)}-${s.slice(4, 6)}-${s.slice(6, 8)}`
}

function formatChainClock(value) {
  if (value === null || value === undefined || Number(value) === 0) return '无'
  const d = new Date(Number(value) * 1000)
  const p = (n) => String(n).padStart(2, '0')
  return `${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`
}

const loading = ref(false)
const list = ref([])
const query = reactive({ empId: '', attDate: '', attStatus: null })
const page = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const chainDialog = reactive({ visible: false, loading: false, data: null })

/* ---------- 新增考勤（上链）：内联弹窗状态 ---------- */
const showForm = ref(false)
const saving = ref(false)
const empLoading = ref(false)
const employees = ref([])
const formRef = ref(null)

const createForm = () => ({
  empId: null,
  attDate: '',
  clockInTime: '',
  clockOutTime: '',
  attStatus: 1,
  attDesc: ''
})

const form = reactive(createForm())

const rules = {
  empId: [{ required: true, message: '请选择员工', trigger: 'change' }],
  attDate: [{ required: true, message: '请选择考勤日期', trigger: 'change' }],
  attStatus: [{ required: true, message: '请选择考勤状态', trigger: 'change' }]
}

function textOf(map, value) {
  if (value === null || value === undefined || value === '') return '-'
  return map[value]?.text ?? value
}

function statusOf(map, value) {
  return map[value]?.type ?? 'info'
}

/** 链上是否存在记录：exists 缺失时按有记录处理，false / 0 视为无记录 */
const hasChainRecord = computed(() => {
  const d = chainDialog.data
  if (!d) return false
  if (d.exists === null || d.exists === undefined) return true
  return !!d.exists
})

const empLabel = (e) => `${e.empName || '未命名'}${e.empNo ? `（${e.empNo}）` : ''}`

/** 组装查询参数：空值不传，交给后端 <if> 判断 */
function buildParams() {
  const params = { pageNum: page.pageNum, pageSize: page.pageSize }
  if (query.empId?.trim()) {
    params.empId = query.empId.trim()
  }
  if (query.attDate) {
    params.attDate = query.attDate
  }
  if (query.attStatus != null && query.attStatus !== '') {
    params.attStatus = query.attStatus
  }
  return params
}


/** 查询列表（兼容 PageInfo 的 list/total 与 IPage 的 records/total） */
async function loadList() {
  loading.value = true
  try {
    const res = await listAttendances(buildParams())
    const data = res?.data ?? res ?? {}
    list.value = data.records || data.list || data.rows || []
    page.total = Number(data.total) || 0
  } catch (e) {
    list.value = []
    page.total = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.pageNum = 1
  loadList()
}

function handleReset() {
  query.empId = ''
  query.attDate = ''
  query.attStatus = null
  page.pageNum = 1
  loadList()
}

function handleSizeChange() {
  loadList()
}

function handleCurrentChange() {
  loadList()
}

/** 链上详情 */
async function handleChainDetail(row) {
  chainDialog.visible = true
  chainDialog.loading = true
  chainDialog.data = null
  try {
    const res = await queryChain(row.attId)
    if (res?.code !== undefined && res.code !== 200) {
      ElMessage.error(res.msg || '链上查询失败')
    } else {
      chainDialog.data = res?.data ?? res ?? null
    }
  } catch (e) {
    ElMessage.error('链上查询失败')
  } finally {
    chainDialog.loading = false
  }
}

/** 链上核验（重算哈希比对链上值） */
async function handleVerify(row) {
  try {
    const res = await verifyOnChain(row.attId)
    const ok = res?.code === undefined || res.code === 200
    showVerifyResult(ok, res?.msg)
  } catch (e) {
    showVerifyResult(false)
  }
}

function showVerifyResult(ok, msg) {
  ElMessageBox.alert(
    ok
      ? '链上核验通过：链上存证哈希与本地重算哈希一致。'
      : msg || '链上核验失败：哈希不一致或链上无存证记录。',
    '核验结果',
    { type: ok ? 'success' : 'error', confirmButtonText: '确定' }
  ).catch(() => {})
}

/** 单条考勤上链 */
async function handleUpload(row) {
  try {
    await ElMessageBox.confirm(
      `确认将考勤记录（考勤ID：${row.attId}）上链存证吗？`,
      '上链确认',
      { type: 'warning', confirmButtonText: '确认上链', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  try {
    const res = await addAttendance(row)
    if (res?.code === undefined || res.code === 200) {
      ElMessage.success('上链成功')
      loadList()
    } else {
      ElMessage.error(res?.msg || '上链失败')
    }
  } catch (e) {
    ElMessage.error('上链失败')
  }
}

/* ---------- 新增考勤（上链）：内联弹窗逻辑 ---------- */

/** 打开弹窗 */
function handleOpenForm() {
  showForm.value = true
}

/** 拉取员工列表，供下拉选择（打开弹窗时加载一次） */
async function loadEmployees() {
  empLoading.value = true
  try {
    const res = await listEmployee({ pageNum: 1, pageSize: 1000 })
    const payload = res?.data ?? res ?? {}
    employees.value = Array.isArray(payload)
      ? payload
      : payload.records || payload.rows || payload.list || []
  } catch (e) {
    employees.value = []
    ElMessage.error('员工列表加载失败')
  } finally {
    empLoading.value = false
  }
}

/** 关闭后重置表单 */
function resetForm() {
  Object.assign(form, createForm())
  formRef.value?.clearValidate()
}

/** 提交新增并上链 */
async function handleSubmit() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }

  saving.value = true
  try {
    const res = await uploadAttendance({ ...form })
    const ok = res?.code === undefined || res.code === 200
    if (ok) {
      ElMessage.success('考勤记录上链成功')
      showForm.value = false
      handleSearch()
    } else {
      ElMessage.error(res?.msg || '上链失败')
    }
  } catch (e) {
    ElMessage.error('上链失败：' + (e?.message || ''))
  } finally {
    saving.value = false
  }
}

onMounted(loadList)
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.query-form {
  margin-bottom: 12px;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.chain-form :deep(.el-form-item) {
  margin-bottom: 12px;
}
.hash-text {
  font-family: Consolas, Monaco, monospace;
  word-break: break-all;
  line-height: 1.4;
}
</style>

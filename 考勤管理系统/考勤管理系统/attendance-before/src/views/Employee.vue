<template>
  <div class="employee-manage-container">
    <!-- 顶部搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="员工姓名">
          <el-input
            v-model="queryParams.empName"
            placeholder="请输入姓名"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="所属部门">
          <el-select
            v-model="queryParams.deptId"
            placeholder="请选择部门"
            clearable
            style="width: 200px"
          >
            <el-option
              v-for="dept in deptList"
              :key="dept.deptId"
              :label="dept.deptName"
              :value="dept.deptId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="入职日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮区 -->
    <el-card class="table-card" shadow="never">
      <div class="table-header">
        <el-button type="primary" icon="Plus" @click="handleAdd">新增员工</el-button>
        <el-button type="danger" icon="Delete" :disabled="multipleSelection.length === 0" @click="handleBatchDelete">批量删除</el-button>
      </div>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="employeeList"
        border
        stripe
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
        <!-- 新增头像列表列 -->
        <el-table-column label="头像" width="80" align="center">
          <template #default="{ row }">
            <el-avatar
              v-if="row.avatar"
              :src="fullUrl(row.avatar)"
              :size="48"
              fit="cover"
            />
            <el-avatar v-else :size="48" :style="{ backgroundColor: '#909399' }">
              {{ row.empName?.charAt(0) }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="empNo" label="工号" width="120" />
        <el-table-column prop="empName" label="姓名" width="120" />
        <el-table-column prop="sex" label="性别" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.sex === 1 ? 'primary' : 'danger'" size="small">
              {{ row.sex === 1 ? '男' : '女' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="150" />
        <el-table-column prop="department.deptName" label="所属部门" width="120" />
        <el-table-column prop="entryDate" label="入职日期" width="120" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="300" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" icon="View" @click="handleView(row)">详情</el-button>
            <el-button link type="primary" icon="Edit" @click="handleUpdate(row)">编辑</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      append-to-body
      @close="cancelDialog"
    >
      <el-form ref="employeeFormRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="头像" prop="avatar">
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :http-request="handleUpload"
            :before-upload="beforeAvatarUpload"
            accept="image/*"
          >
            <img v-if="form.avatar" :src="fullUrl(form.avatar)" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <!-- 新增删除头像按钮 -->
          <el-button
            v-if="form.avatar"
            type="danger"
            size="small"
            text
            style="margin-left: 15px"
            @click="form.avatar = undefined"
          >
            删除头像
          </el-button>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工号" prop="empNo">
              <el-input v-model="form.empNo" placeholder="请输入工号" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="empName">
              <el-input v-model="form.empName" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" prop="sex">
              <el-radio-group v-model="form.sex">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属部门" prop="deptId">
              <el-select v-model="form.deptId" placeholder="请选择部门" style="width: 100%">
                <el-option
                  v-for="dept in deptList"
                  :key="dept.deptId"
                  :label="dept.deptName"
                  :value="dept.deptId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入职日期" prop="entryDate">
              <el-date-picker
                v-model="form.entryDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancelDialog">取 消</el-button>
          <el-button type="primary" @click="submitForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="viewDialogVisible" title="员工详情" width="500px">
      <el-descriptions :column="1" border>
        <!-- 详情页新增头像展示 -->
        <el-descriptions-item label="头像">
          <el-avatar
            v-if="viewData.avatar"
            :src="fullUrl(viewData.avatar)"
            :size="80"
            fit="cover"
          />
          <span v-else style="color: #909399">暂无头像</span>
        </el-descriptions-item>
        <el-descriptions-item label="工号">{{ viewData.empNo }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ viewData.empName }}</el-descriptions-item>
        <el-descriptions-item label="性别">
          {{ viewData.sex === 1 ? '男' : '女' }}
        </el-descriptions-item>
        <el-descriptions-item label="电话">{{ viewData.phone }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ viewData.department?.deptName }}</el-descriptions-item>
        <el-descriptions-item label="入职日期">{{ viewData.entryDate }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ viewData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="viewDialogVisible = false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  listEmployee,
  addEmployee,
  updateEmployee,
  removeEmployee,
  getEmployeeById
} from '@/api/employee'
import { listDepartment } from '@/api/department'
import { uploadFile } from '@/api/upload'
import { Plus } from '@element-plus/icons-vue'

// --- 状态定义 ---
const loading = ref(false)
const employeeList = ref([])
const total = ref(0)
const deptList = ref([])
const multipleSelection = ref([])
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const employeeFormRef = ref(null)
const dateRange = ref([])

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  empName: undefined,
  deptId: undefined,
  startDate: undefined,
  endDate: undefined
})

// 表单数据 - 补充avatar字段
const initForm = {
  empId: undefined,
  empNo: undefined,
  empName: undefined,
  sex: 1,
  phone: undefined,
  deptId: undefined,
  entryDate: undefined,
  remark: undefined,
  avatar: undefined
}
const form = reactive({ ...initForm })

// 详情数据
const viewData = ref({})

// 表单校验规则
const rules = {
  empNo: [{ required: true, message: '工号不能为空', trigger: 'blur' }],
  empName: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择部门', trigger: 'change' }],
  entryDate: [{ required: true, message: '请选择入职日期', trigger: 'change' }]
}

// --- 方法定义 ---

/** 获取部门列表 */
const getDeptList = async () => {
  try {
    const res = await listDepartment()
    deptList.value = res.data.list || []
  } catch (error) {
    console.error('获取部门列表失败', error)
  }
}

/** 获取员工列表 */
const getList = async () => {
  loading.value = true
  // 处理日期范围
  if (dateRange.value && dateRange.value.length === 2) {
    queryParams.startDate = dateRange.value[0]
    queryParams.endDate = dateRange.value[1]
  } else {
    queryParams.startDate = undefined
    queryParams.endDate = undefined
  }

  try {
    const res = await listEmployee(queryParams)
    employeeList.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    ElMessage.error('获取员工列表失败')
  } finally {
    loading.value = false
  }
}

/** 搜索按钮操作 */
const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

/** 重置按钮操作 */
const resetQuery = () => {
  dateRange.value = []
  queryParams.empName = undefined
  queryParams.deptId = undefined
  queryParams.startDate = undefined
  queryParams.endDate = undefined
  handleSearch()
}

/** 多选框选中数据 */
const handleSelectionChange = (selection) => {
  multipleSelection.value = selection
}

/** 新增按钮操作 */
const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
  dialogTitle.value = '添加员工'
  isEdit.value = false
}

/** 修改按钮操作 - 补全avatar回显 */
const handleUpdate = async (row) => {
  resetForm()
  try {
    const res = await getEmployeeById(row.empId)
    const data = res.data
    Object.assign(form, {
      empId: data.empId,
      empNo: data.empNo,
      empName: data.empName,
      sex: data.sex,
      phone: data.phone,
      deptId: data.deptId,
      entryDate: data.entryDate,
      remark: data.remark,
      avatar: data.avatar
    })
    dialogVisible.value = true
    dialogTitle.value = '修改员工'
    isEdit.value = true
  } catch (error) {
    ElMessage.error('获取员工详情失败')
  }
}

/** 查看详情 - 自动携带头像数据 */
const handleView = async (row) => {
  try {
    const res = await getEmployeeById(row.empId)
    viewData.value = res.data
    viewDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取员工详情失败')
  }
}

/** 提交表单 */
const submitForm = () => {
  employeeFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          await updateEmployee(form)
          ElMessage.success('修改成功')
        } else {
          await addEmployee(form)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        getList()
      } catch (error) {
        ElMessage.error(isEdit.value ? '修改失败' : '新增失败')
      }
    }
  })
}

/** 取消对话框 */
const cancelDialog = () => {
  dialogVisible.value = false
  resetForm()
}

/** 重置表单 - 清空头像 */
const resetForm = () => {
  form.empId = undefined
  form.empNo = undefined
  form.empName = undefined
  form.sex = 1
  form.phone = undefined
  form.deptId = undefined
  form.entryDate = undefined
  form.remark = undefined
  form.avatar = undefined
  if (employeeFormRef.value) {
    employeeFormRef.value.clearValidate()
  }
}

/** 删除按钮操作 */
const handleDelete = (row) => {
  ElMessageBox.confirm(`是否确认删除员工"${row.empName}"？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await removeEmployee(row.empId)
      ElMessage.success('删除成功')
      getList()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

/** 批量删除 */
const handleBatchDelete = () => {
  const ids = multipleSelection.value.map(item => item.empId)
  ElMessageBox.confirm(`是否确认删除选中的 ${ids.length} 名员工？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await Promise.all(ids.map(id => removeEmployee(id)))
      ElMessage.success('批量删除成功')
      getList()
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  }).catch(() => {})
}

// 拼接完整访问地址
const fullUrl = (path) => {
  if (!path) return ''
  return path.startsWith('http') ? path : `/api${path}`
}

// 上传前校验
const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

// 自定义上传
const handleUpload = async ({ file }) => {
  try {
    const res = await uploadFile(file)
    if (res.success === 1) {
      form.avatar = res.url
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (error) {
    ElMessage.error('头像上传失败')
  }
}

// --- 生命周期 ---
onMounted(() => {
  getDeptList()
  getList()
})
</script>

<style scoped>
.employee-manage-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
}

.table-card {
  margin-bottom: 20px;
}

.table-header {
  margin-bottom: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
}

.avatar-uploader {
  display: flex;
  align-items: center;
}
.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}
.avatar-uploader .el-upload:hover {
  border-color: #409eff;
}
.avatar {
  width: 100px;
  height: 100px;
  object-fit: cover;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}
</style>

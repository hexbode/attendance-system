<template>

  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>部门管理</span>
        <el-button type="primary" @click="handleAdd" >新增部门</el-button>
      </div>
    </template>
    
    <el-table :data="departmentList" v-loading="loading" border stripe style="width: 100%">
      <el-table-column prop="deptId" label="ID" width="80" align="center" />
      <el-table-column prop="deptName" label="部门名称" min-width="150" />
      <el-table-column prop="remark" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <!-- 弹窗 -->
  <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" @closed="resetForm">
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
      <el-form-item label="部门名称" prop="deptName">
        <el-input v-model="formData.deptName" placeholder="请输入部门名称" />
      </el-form-item>
      <el-form-item label="描述" prop="remark">
        <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入描述" />
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listDepartment, addDepartment, updateDepartment, removeDepartment, getDepartmentById } from '@/api/department'

const departmentList = ref([])
const loading = ref(false)

// 获取列表
const loadDepartmentList = async () => {
  loading.value = true
  try {
    const r = await listDepartment()
    // 假设请求拦截器已剥离 response.data，r.data 是接口返回的 { code, data, msg } 中的 data
    departmentList.value = r.data.list || []
  } catch (error) {
    ElMessage.error('获取部门列表失败')
  } finally {
    loading.value = false
  }
}

// 弹窗相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增部门')
const submitLoading = ref(false)
const formRef = ref(null)

const formData = reactive({
  deptId: null,
  deptName: '',
  description: ''
})

const rules = {
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
}

// 重置表单
const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  Object.assign(formData, { deptId: null, deptName: '', remark: '' })
}

// 新增按钮点击
const handleAdd = () => {
  dialogTitle.value = '新增部门'
  resetForm()
  dialogVisible.value = true
}

// 编辑按钮点击
const handleEdit = async (row) => {
  dialogTitle.value = '编辑部门'
  resetForm()
  dialogVisible.value = true
  // 如果有详情接口可以调，直接用行数据也可以
  if (row.deptId) {
    try {
      // 这里为了严谨使用了接口获取详情，如果列表已经返回了完整信息，可以直接赋值
      const r = await getDepartmentById(row.deptId)
      Object.assign(formData, r.data || row)
    } catch (e) {
      // 接口失败则降级使用行数据
      Object.assign(formData, row)
    }
  }
}

// 删除按钮点击
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该部门吗？删除后不可恢复。', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await removeDepartment(row.deptId)
      ElMessage.success('删除成功')
      loadDepartmentList()
    } catch (e) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (formData.deptId) {
          await updateDepartment(formData)
          ElMessage.success('更新成功')
        } else {
          await addDepartment(formData)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        loadDepartmentList()
      } catch (error) {
        ElMessage.error(formData.deptId ? '更新失败' : '新增失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  loadDepartmentList()
})
</script>

<style scoped>
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

</style>
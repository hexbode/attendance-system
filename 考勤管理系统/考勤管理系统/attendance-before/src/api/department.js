import request from '../utils/request'

// ==================== 部门管理 API ====================

/**
 * 获取部门列表
 */
export const listDepartment = (data) => {
  return request.get('/department/list',{params:data})
}

/**
 * 新增部门
 * @param {Object} data 部门表单数据
 */
export const addDepartment = (data) => {
  return request.post('/department/add', data)
}

/**
 * 编辑部门
 * @param {Object} data 部门表单数据（需包含 id）
 */
export const updateDepartment = (data) => {
  return request.put('/department/edit', data)
}

/**
 * 删除部门
 * @param {Number|String} id 部门ID
 */
export const removeDepartment = (id) => {
  return request.delete(`/department/remove/${id}`)
}

/**
 * 根据 ID 获取部门详情
 * @param {Number|String} id 部门ID
 */
export const getDepartmentById = (id) => {
  return request.get(`/department/${id}`)
}
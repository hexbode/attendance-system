import request from '../utils/request'

/**
 * 上传文件
 * @param {File} file 文件对象
 */
export const uploadFile = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/file', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

import request from './request'

/**
 * 登录
 * 后端 AuthController 用的是 @RequestParam，
 * 所以参数必须放在 query 上，不能放在 body 里
 */
export function login(username, password) {
  return request.post('/auth/login', null, {
    params: { username, password }
  })
}

/**
 * 修改密码
 * 同样是 @RequestParam 三个参数
 */
export function changePassword(userId, oldPassword, newPassword) {
  return request.put('/auth/password', null, {
    params: { userId, oldPassword, newPassword }
  })
}

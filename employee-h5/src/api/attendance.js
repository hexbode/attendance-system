import request from './request'

/**
 * 员工端考勤相关接口
 *
 * 说明：后端 EmployeeAttendanceController 全部使用 @RequestParam，
 * 所以参数统一放在 query 上；只有 /verify/{attId} 是路径参数。
 */

/** 今日考勤：没有记录时后端返回 null */
export function getToday(empId) {
  return request.get('/attendance/today', { params: { empId } })
}

/** 某个月份的考勤列表（month 形如 2026-12） */
export function getMonthList(empId, month) {
  return request.get('/attendance/list', { params: { empId, month } })
}

/** 某个月份的统计：出勤天数 / 迟到次数 / 缺卡次数 */
export function getMonthStats(empId, month) {
  return request.get('/attendance/stats', { params: { empId, month } })
}

/** 考勤详情：带链上记录号、交易哈希、区块号等存证信息 */
export function getDetail(attId, empId) {
  return request.get('/attendance/detail', { params: { attId, empId } })
}

/** 链上核验：后端重算明细哈希与链上值比对 */
export function verifyAttendance(attId, empId) {
  return request.get(`/attendance/verify/${attId}`, { params: { empId } })
}

/** 一键打卡：签到 / 签退由后端根据今天的记录自动判断，签退后自动上链 */
export function punch(empId) {
  return request.post('/attendance/punch', null, { params: { empId } })
}

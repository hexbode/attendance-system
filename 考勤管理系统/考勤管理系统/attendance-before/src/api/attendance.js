import request from '@/utils/request'

// 考勤列表（含链下存证字段）
export function listAttendances(data) {
    return request({ url: '/attendance/list', method: 'get', params: data })
}


// 单条考勤上链
export function uploadAttendance(data) {
    return request({ url: '/attendance/add', method: 'post', data })
}

// 补充考勤上链
export function addAttendance(data) {
    return request({ url: '/attendance/edit', method: 'put', data })
}

// 按 attId 查询链上记录
export function queryChain(attId) {
    return request({ url: `/attendance/chain/${attId}`, method: 'get' })
}

// 按 attId 做链上核验（重算哈希比对链上值）
export function verifyOnChain(attId) {
    return request({ url: `/attendance/verify/${attId}`, method: 'get' })
}


export  function monthlyStats(data){
    return request({ url: '/attendance/monthlyStats', method: 'get', params: data })
}
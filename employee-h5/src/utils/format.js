import dayjs from 'dayjs'

/**
 * 页面里反复用到的格式化函数，统一放在这里，避免各页面各写一套。
 * 后端时间字段格式：attDate = "2026-12-22"，clockInTime = "2026-12-22 08:52:13"
 */

/** 根据当前小时返回问候语 */
export function greeting(date = new Date()) {
  const h = dayjs(date).hour()
  if (h < 6) return '凌晨好'
  if (h < 12) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
}

/** 星期几中文：2026-12-22 → 星期二 */
export function weekdayCn(date) {
  return ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'][dayjs(date).day()]
}

/** 顶部日期：2026年12月28日 星期日 */
export function dateCn(date = new Date()) {
  return `${dayjs(date).format('YYYY年M月D日')}　${weekdayCn(date)}`
}

/** 时钟：18:03:41 */
export function clockText(date = new Date()) {
  return dayjs(date).format('HH:mm:ss')
}

/** 从 "2026-12-22 08:52:13" 里取出 "08:52:13"，为空时返回空串 */
export function timeOf(value) {
  if (!value) return ''
  const text = String(value)
  const index = text.indexOf(' ')
  return index >= 0 ? text.slice(index + 1) : text
}

/** 日期短格式：2026-12-22 → 12-22 */
export function monthDay(value) {
  if (!value) return ''
  return String(value).slice(5, 10)
}

/**
 * dayjs 对 "yyyy-MM-dd HH:mm:ss" 在部分浏览器里解析不稳定，
 * 统一把日期部分的分隔符换成 "/" 再解析。
 */
function parse(value) {
  return dayjs(String(value).replace(/-/g, '/'))
}

/** 在岗分钟数（签退为空时返回 0） */
export function workMinutes(clockIn, clockOut) {
  if (!clockIn || !clockOut) return 0
  const minutes = parse(clockOut).diff(parse(clockIn), 'minute')
  return minutes > 0 ? minutes : 0
}

/** 分钟 → "9 小时 11 分"；不足 1 小时显示 "35 分" */
export function humanDuration(minutes) {
  const total = minutes > 0 ? minutes : 0
  const h = Math.floor(total / 60)
  const m = total % 60
  if (h <= 0) return `${m} 分`
  return `${h} 小时 ${m} 分`
}

/** 从某个时间点到现在过去的分钟数（首页"已工作 X 小时 Y 分"实时刷新用） */
export function minutesSince(value) {
  if (!value) return 0
  const minutes = dayjs().diff(parse(value), 'minute')
  return minutes > 0 ? minutes : 0
}

/** 哈希缩略：0x53d0c886e45416a1…（详情页里点击可复制完整值） */
export function shortHash(hash, head = 18, tail = 6) {
  if (!hash) return ''
  const text = String(hash)
  if (text.length <= head + tail) return text
  return `${text.slice(0, head)}…${text.slice(-tail)}`
}

/** 考勤状态文案：0 正常 1 迟到 2 早退 3 缺卡 */
export const STATUS_TEXT = {
  0: '正常',
  1: '迟到',
  2: '早退',
  3: '缺卡'
}

export function statusText(status) {
  return STATUS_TEXT[status] || '未知'
}

/** 考勤状态对应的标签色：绿 / 橙 / 红 */
export function statusTagClass(status) {
  if (status === 3) return 'tag--red'
  if (status === 1 || status === 2) return 'tag--orange'
  return 'tag--gray'
}

/**
 * 上链状态文案与颜色
 * chainStatus：0 未上链（待存证）、1 已上链、2 上链失败
 * hasClockOut 为 false 时，即使 chainStatus=0 也只是"待存证"，不是失败
 */
export function chainTag(record) {
  if (!record) {
    return { text: '未打卡', cls: 'tag--gray' }
  }
  const status = record.chainStatus
  if (status === 1) {
    return { text: record.blockNumber ? `已上链 #${record.blockNumber}` : '已上链', cls: 'tag--green' }
  }
  if (status === 2) {
    return { text: '上链失败', cls: 'tag--red' }
  }
  return { text: '待存证', cls: 'tag--orange' }
}

/** 记录是否缺少签退时间 */
export function missingClockOut(record) {
  return !!record && !record.clockOutTime
}

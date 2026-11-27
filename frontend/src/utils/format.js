import dayjs from 'dayjs'

export function formatDate(value, format = 'YYYY.MM.DD') {
  if (!value) return '—'
  const parsed = dayjs(value)
  return parsed.isValid() ? parsed.format(format) : '—'
}

export function formatDateTime(value) {
  return formatDate(value, 'M月D日 HH:mm')
}

export function formatFullDateTime(value) {
  return formatDate(value, 'YYYY年M月D日 HH:mm')
}

export function relativeTime(value) {
  if (!value) return '—'
  const date = dayjs(value)
  if (!date.isValid()) return '—'
  const now = dayjs()
  const minutes = now.diff(date, 'minute')
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes} 分钟前`
  const hours = now.diff(date, 'hour')
  if (hours < 24) return `${hours} 小时前`
  const days = now.diff(date, 'day')
  if (days < 7) return `${days} 天前`
  return date.format('M月D日')
}

export function toInitials(name) {
  if (!name) return 'F'
  const trimmed = String(name).trim()
  if (!trimmed) return 'F'
  return trimmed.slice(0, 1).toUpperCase()
}

export const statusMap = {
  ACTIVE: { label: '进行中', tone: 'violet' },
  PENDING_HANDOVER: { label: '等待交接', tone: 'amber' },
  FOUND: { label: '已找回', tone: 'green' },
  RETURNED: { label: '已归还', tone: 'green' },
  CLOSED: { label: '已关闭', tone: 'gray' }
}

export const claimStatusMap = {
  PENDING: { label: '待审核', tone: 'amber' },
  APPROVED: { label: '待交接', tone: 'blue' },
  REJECTED: { label: '已拒绝', tone: 'red' },
  CANCELLED: { label: '已取消', tone: 'gray' },
  COMPLETED: { label: '已完成', tone: 'green' }
}

export const reportStatusMap = {
  PENDING: { label: '待处理', tone: 'amber' },
  HANDLED: { label: '已处理', tone: 'green' },
  REJECTED: { label: '未通过', tone: 'gray' }
}

export const levelMap = {
  HIGH: { label: '高度匹配', tone: 'violet', color: '#7568e8' },
  MEDIUM: { label: '较高匹配', tone: 'blue', color: '#5d94dd' },
  POSSIBLE: { label: '可能匹配', tone: 'amber', color: '#d99a52' },
  LOW: { label: '低匹配', tone: 'gray', color: '#9a9eb3' }
}

export const colorOptions = [
  { name: '白色', hex: '#f6f7fb', border: '#d8dbe8' },
  { name: '黑色', hex: '#252735', border: '#252735' },
  { name: '灰色', hex: '#aeb2c2', border: '#aeb2c2' },
  { name: '蓝色', hex: '#719de8', border: '#719de8' },
  { name: '紫色', hex: '#9d8eea', border: '#9d8eea' },
  { name: '粉色', hex: '#eea7bf', border: '#eea7bf' },
  { name: '红色', hex: '#df7e88', border: '#df7e88' },
  { name: '橙色', hex: '#eaa56a', border: '#eaa56a' },
  { name: '黄色', hex: '#e7cb69', border: '#e7cb69' },
  { name: '绿色', hex: '#72b49a', border: '#72b49a' },
  { name: '棕色', hex: '#a17b61', border: '#a17b61' },
  { name: '银色', hex: '#c3c8d6', border: '#c8ccd8' },
  { name: '金色', hex: '#d8bd70', border: '#d8bd70' },
  { name: '透明', hex: '#eef4fb', border: '#cbd4e1' },
  { name: '多色', hex: 'linear-gradient(135deg,#87a8ec,#e9a4c8,#f0cf77)', border: '#d6cbea' }
]

export function colorHex(name) {
  return colorOptions.find((item) => item.name === name)?.hex || '#c5c8d6'
}

export function statusLabel(status) {
  return statusMap[status]?.label || status || '—'
}

export function claimStatusLabel(status) {
  return claimStatusMap[status]?.label || status || '—'
}

export function fileSize(size) {
  if (!size) return ''
  if (size < 1024 * 1024) return `${Math.round(size / 1024)} KB`
  return `${(size / 1024 / 1024).toFixed(1)} MB`
}

export function truncate(value, length = 50) {
  if (!value) return ''
  return value.length > length ? `${value.slice(0, length)}…` : value
}

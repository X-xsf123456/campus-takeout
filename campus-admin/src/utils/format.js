export const ORDER_STATUS = {
  1: '待付款',
  2: '待接单',
  3: '已接单',
  4: '配送中',
  5: '已完成',
  6: '已取消'
}

export const ORDER_STATUS_TYPE = {
  1: 'info',
  2: 'warning',
  3: 'primary',
  4: 'success',
  5: 'success',
  6: 'danger'
}

export const ORDER_STATUS_COLOR = {
  1: '#9aa8a1',
  2: '#e6a23c',
  3: '#3b82f6',
  4: '#8b5cf6',
  5: '#1f8a5f',
  6: '#ef4444'
}

export const ROLE_MAP = { 1: '管理员', 2: '商家', 3: '配送员' }

export const COUPON_TYPE = { 1: '满减券', 2: '折扣券' }

export function money(value) {
  return Number(value || 0).toFixed(2)
}

export function fmtTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 16)
}

export function today(offset = 0) {
  const d = new Date()
  d.setDate(d.getDate() + offset)
  return d.toISOString().slice(0, 10)
}

export function statusText(status) {
  return ORDER_STATUS[status] || '未知'
}

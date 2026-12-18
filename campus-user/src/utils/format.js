export const ORDER_STATUS = {
  1: '待付款',
  2: '待接单',
  3: '备餐中',
  4: '配送中',
  5: '已完成',
  6: '已取消'
}

export const ORDER_TABS = [
  { name: '', label: '全部' },
  { name: '2', label: '待接单' },
  { name: '3', label: '备餐中' },
  { name: '4', label: '配送中' },
  { name: '5', label: '已完成' },
  { name: '1', label: '待付款' }
]

export function money(value) {
  return Number(value || 0).toFixed(2)
}

export function fmtTime(value, withYear = false) {
  if (!value) return '-'
  const text = String(value).replace('T', ' ')
  if (withYear) return text.slice(0, 16)
  return text.slice(5, 16)
}

export function parseImages(images) {
  if (!images) return []
  return String(images)
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean)
}

export function ratingText(rating) {
  return Number(rating || 0).toFixed(1)
}

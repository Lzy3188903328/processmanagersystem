export function formatSize(bytes) {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return (bytes / Math.pow(k, i)).toFixed(1) + ' ' + sizes[i]
}

const STATUS_MAP = {
  PENDING: { text: '待接收', type: 'warning' },
  RECEIVED: { text: '已接收', type: 'success' },
  REJECTED: { text: '已拒收', type: 'danger' },
  RECALLED: { text: '已撤回', type: 'info' }
}

export function statusText(s) {
  return STATUS_MAP[s]?.text || s
}

export function statusType(s) {
  return STATUS_MAP[s]?.type || 'info'
}

const ROLE_MAP = {
  BOSS: '老板',
  MANAGER: '部门经理',
  EMPLOYEE: '普通员工'
}

export function roleText(r) {
  return ROLE_MAP[r] || r
}

export function roleType(r) {
  if (r === 'BOSS') return 'danger'
  if (r === 'MANAGER') return 'warning'
  return ''
}

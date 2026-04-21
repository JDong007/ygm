/** 与后端 `YgmOrderType` / `YgmOrderStatus` 展示一致（契约无枚举定义时前端兜底） */

export const ORDER_TYPE_OPTIONS = [
  { code: 1, label: '铲屎' },
  { code: 2, label: '喂猫' },
  { code: 3, label: '陪玩' },
  { code: 4, label: '综合托管' },
  { code: 5, label: '医疗陪护' },
] as const

/** 预约第一步展示（参考价 v2.0 产品文档，实际以下单页/后端计价为准） */
export const BOOK_SERVICE_ITEMS = [
  { code: 1, title: '铲屎服务', sub: '清理猫砂', priceHint: '¥20–40/次', icon: 'list' as const, tint: 'orange' as const },
  { code: 2, title: '上门喂猫', sub: '喂食换水', priceHint: '¥25–45/次', icon: 'refresh' as const, tint: 'green' as const },
  { code: 3, title: '陪玩互动', sub: '陪伴玩耍', priceHint: '¥40–80/时', icon: 'loop' as const, tint: 'pink' as const },
  { code: 4, title: '综合托管', sub: '全天照护', priceHint: '¥80–150/天', icon: 'home' as const, tint: 'purple' as const },
  { code: 5, title: '医疗陪护', sub: '就医陪同', priceHint: '¥100–200/时', icon: 'star' as const, tint: 'blue' as const },
] as const

export const ORDER_STATUS_LABEL: Record<number, string> = {
  0: '待分配',
  1: '待服务',
  2: '服务中',
  3: '待确认',
  4: '已完成',
  5: '已取消',
}

export function orderStatusLabel(code: unknown): string {
  if (typeof code !== 'number' && typeof code !== 'string') return '—'
  const n = typeof code === 'string' ? Number.parseInt(code, 10) : code
  if (!Number.isFinite(n)) return '—'
  return ORDER_STATUS_LABEL[n] ?? `状态(${n})`
}

/** 服务类型 code → 文案（与 ORDER_TYPE_OPTIONS 一致） */
export function orderTypeLabel(code: unknown): string {
  if (typeof code !== 'number' && typeof code !== 'string') return '—'
  const n = typeof code === 'string' ? Number.parseInt(code, 10) : code
  if (!Number.isFinite(n)) return '—'
  const hit = ORDER_TYPE_OPTIONS.find((o) => o.code === n)
  return hit?.label ?? `类型(${n})`
}

/**
 * 支付状态：与后端约定常见值 0 未付、1 已付；其余展示为处理中/异常便于与订单状态对齐（FR-002）。
 */
export function payStatusLabel(payStatus: unknown): string {
  if (payStatus === null || payStatus === undefined) return '—'
  const n = typeof payStatus === 'string' ? Number.parseInt(payStatus, 10) : Number(payStatus)
  if (!Number.isFinite(n)) return '—'
  if (n === 0) return '待支付'
  if (n === 1) return '已支付'
  if (n === 2) return '支付处理中'
  if (n === 3) return '支付失败'
  return `支付状态(${n})`
}

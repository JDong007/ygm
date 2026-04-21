import { payStatusLabel } from '@/constants/orderUi'

/**
 * 订单展示：解析 address_info / 地址快照 JSON。
 */

export function parseOrderAddressRecord(raw: unknown): Record<string, unknown> | null {
  if (raw === null || raw === undefined) {
    return null
  }
  if (typeof raw === 'string') {
    const s = raw.trim()
    if (!s) {
      return null
    }
    try {
      const o = JSON.parse(s) as unknown
      if (o !== null && typeof o === 'object' && !Array.isArray(o)) {
        return o as Record<string, unknown>
      }
    } catch {
      return null
    }
    return null
  }
  if (typeof raw === 'object' && !Array.isArray(raw)) {
    return raw as Record<string, unknown>
  }
  return null
}

export function formatOrderAddressLine(o: Record<string, unknown>): string {
  const p = [o.province, o.city, o.district, o.address]
    .filter((x) => x != null && String(x).trim())
    .map((x) => String(x))
  const line = p.join('')
  const name = o.contactName != null ? String(o.contactName).trim() : ''
  const phone = o.contactPhone != null ? String(o.contactPhone).trim() : ''
  const head = [name, phone].filter(Boolean).join(' ')
  const parts = [head, line].filter((x) => x.length > 0)
  return parts.length ? parts.join(' · ') : '—'
}

/**
 * 金额与支付状态一句话（待支付/已支付/无需支付 + 处理中提示），避免列表与详情口径不一致。
 */
export function formatOrderPayLine(order: Record<string, unknown> | null | undefined): string {
  if (!order || typeof order !== 'object') return '—'
  const amt = Number(order.payAmount)
  if (!Number.isFinite(amt) || amt <= 0) return '无需支付'
  return payStatusLabel(order.payStatus)
}

/** 从订单或 addressInfo JSON 中取应急联系人展示（字段名以后端为准） */
export function parseEmergencyContact(rawOrder: Record<string, unknown>): {
  name: string
  phone: string
  relation?: string
} | null {
  const direct = rawOrder.emergencyContact
  if (direct !== null && typeof direct === 'object' && !Array.isArray(direct)) {
    const o = direct as Record<string, unknown>
    const name = o.name != null ? String(o.name).trim() : ''
    const phone = o.phone != null ? String(o.phone).trim() : ''
    if (name || phone) {
      const rel = o.relation != null ? String(o.relation).trim() : ''
      return { name: name || '—', phone: phone || '—', relation: rel || undefined }
    }
  }
  const addr = parseOrderAddressRecord(rawOrder.addressInfo)
  if (!addr) return null
  const ec = addr.emergencyContact
  if (ec !== null && typeof ec === 'object' && !Array.isArray(ec)) {
    const o = ec as Record<string, unknown>
    const name = o.name != null ? String(o.name).trim() : ''
    const phone = o.phone != null ? String(o.phone).trim() : ''
    if (name || phone) {
      const rel = o.relation != null ? String(o.relation).trim() : ''
      return { name: name || '—', phone: phone || '—', relation: rel || undefined }
    }
  }
  return null
}

/** 喵星云简报：后端可能返回对象或 JSON 字符串 */
export function parseServiceBriefing(raw: unknown): Record<string, unknown> | null {
  if (raw === null || raw === undefined) return null
  if (typeof raw === 'object' && !Array.isArray(raw)) {
    return raw as Record<string, unknown>
  }
  if (typeof raw === 'string') {
    const s = raw.trim()
    if (!s) return null
    try {
      const o = JSON.parse(s) as unknown
      if (o !== null && typeof o === 'object' && !Array.isArray(o)) {
        return o as Record<string, unknown>
      }
    } catch {
      return null
    }
  }
  return null
}

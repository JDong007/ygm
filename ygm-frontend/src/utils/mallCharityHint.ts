import { MALL_CHARITY_HINT_STATIC } from '@/constants/mallUi'

type CharityRow = Record<string, unknown>

/** 订单/结算等接口若返回说明字段，优先展示；否则回退到构建期/默认文案 */
export function resolveMallCharityHint(row: CharityRow | null | undefined): string {
  if (!row || typeof row !== 'object') return MALL_CHARITY_HINT_STATIC
  const keys = ['charityHint', 'charityDesc', 'charityRuleDesc', 'mallCharityDesc', 'publicWelfareDesc'] as const
  for (const k of keys) {
    const v = row[k]
    if (typeof v === 'string' && v.trim()) return v.trim()
  }
  return MALL_CHARITY_HINT_STATIC
}

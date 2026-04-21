/**
 * 与契约 `components.schemas` 对齐的手写类型（字段增减以 OpenAPI 为准）。
 */

export interface RLong {
  code: number
  msg: string
  data?: number | null
}

export interface RVoid {
  code: number
  msg: string
  data?: null
}

export interface RVoidOrList {
  code: number
  msg: string
  data?: unknown[] | null
}

export interface RString {
  code: number
  msg: string
  data?: string
}

export interface RYgmOrder {
  code: number
  msg: string
  data?: Record<string, unknown> | null
}

export interface RYgmCatProfile {
  code: number
  msg: string
  data?: Record<string, unknown> | null
}

export interface RYgmUserAddress {
  code: number
  msg: string
  data?: Record<string, unknown> | null
}

export interface RPageMoment {
  code: number
  msg: string
  data?: Record<string, unknown> | null
}

export interface RYgmAiScore {
  code: number
  msg: string
  data?: Record<string, unknown> | null
}

export interface YgmOrderCreateRequest {
  orderType: number
  /** 服务地址快照 JSON */
  addressInfo: string
  catInfo?: string | null
  serviceStartTime: string
  serviceEndTime: string
  serviceDays?: number | null
  specialRequirements?: string | null
  originalPrice: number
  discountAmount?: number | null
  payAmount: number
  /** 应急联系人（同城亲友）；后端未接字段时可忽略 */
  emergencyContactName?: string | null
  emergencyContactPhone?: string | null
  emergencyContactRelation?: string | null
}

export interface YgmOrderAcceptRequest {
  cleanerProfileId: number
}

/** `POST /order/{id}/pay/prepay` 返回 data，与支付服务一致 */
export interface PayPrepayResult {
  payWay?: number
  alipayOrderStr?: string | null
  wechatPayParams?: Record<string, string> | null
  outTradeNo?: string
}

export interface YgmScoreRequest {
  photoUrl: string
  catId?: number | null
}

import { ToastUtil } from '@/utils/toast'

/** 与后端 `R<T>` 包络一致：code / msg / data */
export interface REnvelope<T = unknown> {
  code: number
  msg: string
  data?: T | null
}

/**
 * 解析业务包络：`code === 200` 返回 `data`，否则抛错（可选 toast）。
 */
export class RResponse {
  static parse<T>(raw: unknown, successCode = 200, showToast = true): T {
    if (raw === null || raw === undefined || typeof raw !== 'object') {
      const msg = '响应格式错误'
      if (showToast) ToastUtil.error(msg)
      throw new Error(msg)
    }
    const o = raw as REnvelope<T>
    const code = Number(o.code)
    if (code !== successCode) {
      const msg = o.msg && String(o.msg).length > 0 ? String(o.msg) : `业务错误(${code})`
      if (showToast) ToastUtil.error(msg)
      throw new Error(msg)
    }
    return o.data as T
  }

  /** 不弹 toast，由调用方处理 */
  static parseQuiet<T>(raw: unknown, successCode = 200): T {
    return RResponse.parse<T>(raw, successCode, false)
  }
}

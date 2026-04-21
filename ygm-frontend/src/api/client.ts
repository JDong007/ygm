import { HttpUtil } from '@/utils/http'
import type { HttpMethod, RequestOptions } from '@/utils/http'
import { RResponse } from '@/utils/rResponse'
import { buildAuthRequestPayload } from '@/utils/apiEncryptRequest'
import { ToastUtil } from '@/utils/toast'

export interface ApiClientOptions extends RequestOptions {
  /** 是否解析 R 包络（默认 true） */
  unwrapR?: boolean
}

function toHttpOptions(opt: ApiClientOptions): RequestOptions {
  const { unwrapR: _drop, ...rest } = opt
  void _drop
  return rest
}

/**
 * 统一 API 出口：HTTP +（可选）R 包络解析 + 失败 toast。
 */
export class ApiClient {
  static async get<T>(path: string, query?: RequestOptions['query'], opt: ApiClientOptions = {}): Promise<T> {
    const unwrapR = opt.unwrapR !== false
    const raw = await HttpUtil.getJson<unknown>(path, query, { ...toHttpOptions(opt), showErrorToast: !unwrapR })
    try {
      return unwrapR ? RResponse.parseQuiet<T>(raw) : (raw as T)
    } catch (e) {
      if (unwrapR) ToastUtil.error(e instanceof Error ? e.message : '请求失败')
      throw e
    }
  }

  /**
   * 登录 / 注册等：默认按 `api-decrypt` 加密；仅 `VITE_API_ENCRYPT=false` 时发明文。
   * 默认不带 Bearer（`auth` 默认为 false）；仅当显式传入 `auth: true` 时才附加 token。
   */
  static async postAuthJson<T>(path: string, body: object, opt: ApiClientOptions = {}): Promise<T> {
    const unwrapR = opt.unwrapR !== false
    const { headers, body: payload } = buildAuthRequestPayload(body)
    const useToken = opt.auth === true
    const mergedHeaders: Record<string, string> = { ...headers, ...(opt.headers || {}) }
    if (!useToken) {
      delete mergedHeaders.Authorization
    }
    const raw = await HttpUtil.request<unknown>('POST', path, {
      ...toHttpOptions(opt),
      auth: useToken,
      body: payload,
      headers: mergedHeaders,
      showErrorToast: !unwrapR,
    })
    try {
      return unwrapR ? RResponse.parseQuiet<T>(raw) : (raw as T)
    } catch (e) {
      if (unwrapR) ToastUtil.error(e instanceof Error ? e.message : '请求失败')
      throw e
    }
  }

  static async post<T>(path: string, body?: unknown, opt: ApiClientOptions = {}): Promise<T> {
    const unwrapR = opt.unwrapR !== false
    const raw = await HttpUtil.postJson<unknown>(path, body, { ...toHttpOptions(opt), showErrorToast: !unwrapR })
    try {
      return unwrapR ? RResponse.parseQuiet<T>(raw) : (raw as T)
    } catch (e) {
      if (unwrapR) ToastUtil.error(e instanceof Error ? e.message : '请求失败')
      throw e
    }
  }

  static async put<T>(path: string, body?: unknown, opt: ApiClientOptions = {}): Promise<T> {
    const unwrapR = opt.unwrapR !== false
    const raw = await HttpUtil.putJson<unknown>(path, body, { ...toHttpOptions(opt), showErrorToast: !unwrapR })
    try {
      return unwrapR ? RResponse.parseQuiet<T>(raw) : (raw as T)
    } catch (e) {
      if (unwrapR) ToastUtil.error(e instanceof Error ? e.message : '请求失败')
      throw e
    }
  }

  static async delete<T>(path: string, query?: RequestOptions['query'], opt: ApiClientOptions = {}): Promise<T> {
    const unwrapR = opt.unwrapR !== false
    const raw = await HttpUtil.deleteJson<unknown>(path, query, { ...toHttpOptions(opt), showErrorToast: !unwrapR })
    try {
      return unwrapR ? RResponse.parseQuiet<T>(raw) : (raw as T)
    } catch (e) {
      if (unwrapR) ToastUtil.error(e instanceof Error ? e.message : '请求失败')
      throw e
    }
  }

  /**
   * multipart 上传后按 R 包络解析 data（需登录时默认带 Bearer）。
   */
  static async uploadFile<T>(
    path: string,
    filePath: string,
    opt: ApiClientOptions & {
      formData?: Record<string, string | number | boolean | undefined | null>
      fileFieldName?: string
      /** AI 评分等长耗时上传建议120000+ */
      timeoutMs?: number
    } = {},
  ): Promise<T> {
    const unwrapR = opt.unwrapR !== false
    const raw = await HttpUtil.uploadFile<unknown>(path, filePath, {
      ...toHttpOptions(opt),
      formData: opt.formData,
      fileFieldName: opt.fileFieldName,
      timeoutMs: opt.timeoutMs,
      showErrorToast: !unwrapR,
    })
    try {
      return unwrapR ? RResponse.parseQuiet<T>(raw) : (raw as T)
    } catch (e) {
      if (unwrapR) ToastUtil.error(e instanceof Error ? e.message : '请求失败')
      throw e
    }
  }

  static async request<T>(
    method: HttpMethod,
    path: string,
    opt: ApiClientOptions = {}
  ): Promise<T> {
    const unwrapR = opt.unwrapR !== false
    const raw = await HttpUtil.request<unknown>(method, path, {
      ...toHttpOptions(opt),
      showErrorToast: !unwrapR,
    })
    try {
      return unwrapR ? RResponse.parseQuiet<T>(raw) : (raw as T)
    } catch (e) {
      if (unwrapR) ToastUtil.error(e instanceof Error ? e.message : '请求失败')
      throw e
    }
  }

  static loading(title?: string): void {
    ToastUtil.loading(title)
  }

  static hideLoading(): void {
    ToastUtil.hideLoading()
  }
}

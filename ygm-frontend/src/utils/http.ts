import { AppConfig } from '@/constants/config'
import { redirectToLoginAfterUnauthorized } from '@/utils/authSession'
import { StorageUtil } from '@/utils/storage'
import { ToastUtil } from '@/utils/toast'

export type HttpMethod = 'GET' | 'POST' | 'PUT' | 'DELETE'

export interface UploadFileOptions extends Omit<RequestOptions, 'body'> {
  /** multipart 中文件字段名，默认 file */
  fileFieldName?: string
  /** 与文件一起提交的表单项 */
  formData?: Record<string, string | number | boolean | undefined | null>
  /** 超时毫秒；大文件 + AI 推理需更长，默认 {@link AppConfig.requestTimeoutMs} */
  timeoutMs?: number
}

export interface RequestOptions {
  /** 查询参数 */
  query?: Record<string, string | number | boolean | undefined | null>
  /** JSON 请求体（POST/PUT） */
  body?: unknown
  /** 额外 header */
  headers?: Record<string, string>
  /** 是否携带 token（从 StorageUtil 读取） */
  auth?: boolean
  /** token 存储 key */
  tokenKey?: string
  /** 失败时是否 toast */
  showErrorToast?: boolean
}

/**
 * HTTP 封装：统一 baseUrl、超时、错误提示。
 * 后端若统一返回 { code, msg, data }，可在业务里再包一层 parseR()。
 */
export class HttpUtil {
  private static buildUrl(path: string, query?: RequestOptions['query']): string {
    const base = AppConfig.baseUrl
    const p = path.startsWith('/') ? path : `/${path}`
    const url = `${base}${p}`
    if (!query || Object.keys(query).length === 0) return url
    const qs = new URLSearchParams()
    for (const [k, v] of Object.entries(query)) {
      if (v === undefined || v === null) continue
      qs.append(k, String(v))
    }
    const q = qs.toString()
    return q ? `${url}?${q}` : url
  }

  private static defaultHeaders(auth: boolean, tokenKey: string): Record<string, string> {
    const h: Record<string, string> = {
      'Content-Type': 'application/json',
    }
    if (auth) {
      const token = StorageUtil.get<string>(tokenKey)
      if (token) h.Authorization = `Bearer ${token}`
    }
    return h
  }

  static request<T = unknown>(method: HttpMethod, path: string, opt: RequestOptions = {}): Promise<T> {
    const {
      query,
      body,
      headers = {},
      auth = true,
      tokenKey = 'ygm_token',
      showErrorToast = true,
    } = opt
    const url = HttpUtil.buildUrl(path, query)
    return new Promise((resolve, reject) => {
      uni.request({
        url,
        method,
        data: body as string | Record<string, unknown> | ArrayBuffer | undefined,
        /** 默认 30s；SC-002 要求弱网下约 10s 内须有加载或结果反馈，勿长期无提示白屏 */
        timeout: AppConfig.requestTimeoutMs,
        header: { ...HttpUtil.defaultHeaders(auth, tokenKey), ...headers },
        success: (res) => {
          const status = res.statusCode ?? 0
          if (status >= 200 && status < 300) {
            resolve(res.data as T)
            return
          }
          if (status === 401 && auth) {
            redirectToLoginAfterUnauthorized()
            reject(new Error('HTTP 401'))
            return
          }
          const msg = `HTTP ${status}`
          if (showErrorToast) ToastUtil.error(msg)
          reject(new Error(msg))
        },
        fail: (err) => {
          const msg = err.errMsg || '网络错误'
          if (showErrorToast) ToastUtil.error(msg)
          reject(err)
        },
      })
    })
  }

  static getJson<T>(path: string, query?: RequestOptions['query'], opt?: Omit<RequestOptions, 'query' | 'body'>) {
    return HttpUtil.request<T>('GET', path, { ...opt, query })
  }

  static postJson<T>(path: string, body?: unknown, opt?: Omit<RequestOptions, 'body'>) {
    return HttpUtil.request<T>('POST', path, { ...opt, body })
  }

  static putJson<T>(path: string, body?: unknown, opt?: Omit<RequestOptions, 'body'>) {
    return HttpUtil.request<T>('PUT', path, { ...opt, body })
  }

  static deleteJson<T>(path: string, query?: RequestOptions['query'], opt?: Omit<RequestOptions, 'query' | 'body'>) {
    return HttpUtil.request<T>('DELETE', path, { ...opt, query })
  }

  /**
   * multipart 文件上传（不设置 Content-Type，由客户端自动生成 boundary）。
   */
  static uploadFile<T = unknown>(path: string, filePath: string, opt: UploadFileOptions = {}): Promise<T> {
    const {
      query,
      formData,
      fileFieldName = 'file',
      headers = {},
      auth = true,
      tokenKey = 'ygm_token',
      showErrorToast = true,
      timeoutMs,
    } = opt
    const url = HttpUtil.buildUrl(path, query)
    const timeout = timeoutMs ?? AppConfig.requestTimeoutMs
    const h: Record<string, string> = { ...headers }
    if (auth) {
      const token = StorageUtil.get<string>(tokenKey)
      if (token) h.Authorization = `Bearer ${token}`
    }
    const fd: Record<string, string | undefined> = {}
    if (formData) {
      for (const [k, v] of Object.entries(formData)) {
        if (v === undefined || v === null) continue
        fd[k] = String(v)
      }
    }
    return new Promise((resolve, reject) => {
      uni.uploadFile({
        url,
        filePath,
        name: fileFieldName,
        formData: fd,
        header: h,
        timeout,
        success: (res) => {
          const status = res.statusCode ?? 0
          if (status < 200 || status >= 300) {
            if (status === 401 && auth) {
              redirectToLoginAfterUnauthorized()
              reject(new Error('HTTP 401'))
              return
            }
            const msg = `HTTP ${status}`
            if (showErrorToast) ToastUtil.error(msg)
            reject(new Error(msg))
            return
          }
          let raw: unknown = res.data
          if (typeof raw === 'string') {
            try {
              raw = JSON.parse(raw) as unknown
            } catch {
              /*非 JSON 时保持字符串 */
            }
          }
          resolve(raw as T)
        },
        fail: (err) => {
          const msg = err.errMsg || '上传失败'
          if (showErrorToast) ToastUtil.error(msg)
          reject(err)
        },
      })
    })
  }
}

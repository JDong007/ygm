/**
 * 应用级常量（非敏感）。敏感配置走环境变量 / 构建注入。
 */
export const AppConfig = {
  /** 网关或 BFF 根地址，末尾不要斜杠 */
  get baseUrl(): string {
    const v = import.meta.env.VITE_APP_BASE_URL as string | undefined
    return (v && v.replace(/\/$/, '')) || ''
  },
  /** 请求超时毫秒 */
  requestTimeoutMs: 30_000,
  /**
   * 登录、注册等 `postAuthJson` 是否与后端 `api-decrypt` 一致（RSA 头 + AES 体）。
   * 默认开启；仅当 `VITE_API_ENCRYPT=false` 时发明文 JSON（本地网关未开加密时用）。
   */
  get apiEncrypt(): boolean {
    return import.meta.env.VITE_API_ENCRYPT !== 'false'
  },
  /**
   * OAuth 客户端 ID（`sys_client.client_id` UUID，默认 app 端）
   */
  get authClientId(): string {
    const v = import.meta.env.VITE_AUTH_CLIENT_ID as string | undefined
    return (v && v.trim()) || '428a8310cd442757ae699df5d894f051'
  },
} as const

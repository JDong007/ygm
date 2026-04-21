/// <reference types="@dcloudio/types" />

interface ImportMetaEnv {
  readonly VITE_APP_BASE_URL?: string
  /** 非 `false` 时登录/注册请求体按 api-decrypt 加密 */
  readonly VITE_API_ENCRYPT?: string
  /** OAuth 客户端 ID，默认内置 app 客户端 UUID */
  readonly VITE_AUTH_CLIENT_ID?: string
  /** 微信小程序 appid；小程序微信登录时传给后端，未配置则省略 */
  readonly VITE_WECHAT_MP_APPID?: string
  /** 商城公益粮仓说明文案（可选覆盖默认） */
  readonly VITE_MALL_CHARITY_HINT?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<object, object, unknown>
  export default component
}

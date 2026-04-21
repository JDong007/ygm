/**
 * 登录态清理与未授权跳转（与 mine 退出、HTTP 401 共用）
 * 注意：不得 import userProfileCache（其依赖 ApiClient → http，会循环引用）
 */
import { StorageUtil } from '@/utils/storage'
import { ToastUtil } from '@/utils/toast'

const TOKEN_KEY = 'ygm_token'
/** 与 {@link userProfileCache} 中 PROFILE_CACHE_KEY 一致 */
const PROFILE_CACHE_KEY = 'ygm_user_profile'

/** 微信登录响应中的 openid，用于订单预下单（仅小程序） */
export const WX_OPENID_STORAGE_KEY = 'ygm_wx_openid'

/** 清除 token、资料缓存及与账号相关的易敏感本地键（保留主题等全局偏好） */
export function clearAuthSession(): void {
  StorageUtil.remove(TOKEN_KEY)
  StorageUtil.remove(PROFILE_CACHE_KEY)
  StorageUtil.remove('ygm_last_order_id')
  StorageUtil.remove(WX_OPENID_STORAGE_KEY)
}

/**
 * 未授权：清会话并回登录页（登录接口请使用 auth: false，避免死循环）
 */
export function redirectToLoginAfterUnauthorized(message = '登录已过期，请重新登录'): void {
  clearAuthSession()
  ToastUtil.error(message)
  uni.reLaunch({ url: '/pages/auth/login' })
}

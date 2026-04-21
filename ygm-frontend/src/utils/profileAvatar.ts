import { AppConfig } from '@/constants/config'
import { ApiPaths } from '@/constants/apiPaths'
import { RResponse } from '@/utils/rResponse'
import { StorageUtil } from '@/utils/storage'
import { ToastUtil } from '@/utils/toast'

/**
 * 将已上传 OSS 的头像绑定到当前用户（POST `/user/profile/avatar/{ossId}`）。
 */
export async function bindUserProfileAvatar(ossId: string): Promise<void> {
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  const path = ApiPaths.userProfileAvatar(ossId)
  const p = path.startsWith('/') ? path : `/${path}`
  const url = `${base}${p}`
  const token = StorageUtil.get<string>('ygm_token')
  const headers: Record<string, string> = {}
  if (token) headers.Authorization = `Bearer ${token}`

  const res = await fetch(url, { method: 'POST', headers })
  if (!res.ok) {
    const msg = `绑定头像失败 HTTP ${res.status}`
    ToastUtil.error(msg)
    throw new Error(msg)
  }
  const raw: unknown = await res.json()
  RResponse.parse<void>(raw, 200, true)
}

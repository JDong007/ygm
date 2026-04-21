import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import type { ProfileUserVo } from '@/types/domain'
import { StorageUtil } from '@/utils/storage'

/** 与 token 配套的本地用户资料（GET /user/profile） */
const PROFILE_CACHE_KEY = 'ygm_user_profile'

export function getCachedUserProfile(): ProfileUserVo | null {
  const raw = StorageUtil.get<ProfileUserVo>(PROFILE_CACHE_KEY)
  if (!raw || typeof raw !== 'object') return null
  const id = (raw as ProfileUserVo).id
  if (id === undefined || id === null || id === '') return null
  return raw as ProfileUserVo
}

export function setCachedUserProfile(profile: ProfileUserVo): void {
  StorageUtil.set(PROFILE_CACHE_KEY, profile)
}

export function clearCachedUserProfile(): void {
  StorageUtil.remove(PROFILE_CACHE_KEY)
}

/**
 * 请求 `/user/profile` 并写入本地；失败时不抛错（返回 null），便于登录后弱依赖拉取。
 */
export async function refreshUserProfileFromServer(): Promise<ProfileUserVo | null> {
  try {
    const p = await ApiClient.get<ProfileUserVo>(ApiPaths.userProfile)
    if (p && typeof p === 'object') {
      setCachedUserProfile(p)
      return p
    }
    return null
  } catch {
    return null
  }
}

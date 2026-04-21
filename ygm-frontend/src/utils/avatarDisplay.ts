import type { ProfileUserVo } from '@/types/domain'
import { fetchOssIdToUrlMap, normalizeOssFileUrl } from '@/utils/resourceOss'

/**
 * 从头像字段解析 OSS 主键（纯数字或独立字段 `avatarOssId`）。
 */
export function extractUserAvatarOssId(
  profile: { avatar?: unknown; avatarOssId?: unknown } | null | undefined,
): string | undefined {
  if (!profile) return undefined
  const ao = profile.avatarOssId
  if (ao !== undefined && ao !== null && String(ao).trim()) {
    const s = String(ao).trim()
    if (/^\d+$/.test(s)) return s
  }
  const a = profile.avatar
  if (typeof a === 'number' && Number.isFinite(a) && a > 0) return String(Math.trunc(a))
  if (typeof a === 'string') {
    const s = a.trim()
    if (/^\d+$/.test(s)) return s
  }
  return undefined
}

/**
 * 解析「我的」头像展示地址：OSS 主键走 `/resource/oss/list`；已是 http(s) 或普通路径则直接拼 URL。
 */
export async function resolveUserAvatarDisplayUrl(profile: ProfileUserVo | null): Promise<string> {
  if (!profile) return ''
  const raw = profile.avatar
  if (typeof raw === 'string') {
    const t = raw.trim()
    if (t && (t.startsWith('http://') || t.startsWith('https://') || t.startsWith('data:'))) {
      return normalizeOssFileUrl(t)
    }
  }
  const oid = extractUserAvatarOssId(profile)
  if (oid) {
    const map = await fetchOssIdToUrlMap([oid])
    const u = map[oid]
    if (u) return u
    return ''
  }
  if (typeof raw === 'string' && raw.trim()) {
    const t = raw.trim()
    return normalizeOssFileUrl(t.startsWith('/') ? t : `/${t}`)
  }
  return ''
}

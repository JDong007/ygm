import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import { AppConfig } from '@/constants/config'

/** 将资源服务返回的路径拼成可请求的绝对地址 */
export function normalizeOssFileUrl(u: string | undefined): string {
  if (!u) return ''
  if (u.startsWith('http://') || u.startsWith('https://') || u.startsWith('data:') || u.startsWith('blob:')) return u
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  const p = u.startsWith('/') ? u : `/${u}`
  return `${base}${p}`
}

/**
 * 批量查询 OSS 元数据（GET `/resource/oss/list/{ossIds}`，逗号分隔）。
 * 返回 ossId → 可直接用于 `<image :src>` 的 URL。
 */
export async function fetchOssIdToUrlMap(ossIds: string[]): Promise<Record<string, string>> {
  const uniq = Array.from(new Set(ossIds.map((x) => String(x).trim()).filter(Boolean)))
  if (uniq.length === 0) return {}
  const data = await ApiClient.get<unknown[]>(ApiPaths.resourceOssList(uniq.join(',')))
  const map: Record<string, string> = {}
  const arr = Array.isArray(data) ? data : []
  for (const it of arr) {
    if (!it || typeof it !== 'object') continue
    const o = it as Record<string, unknown>
    const rawId = o.ossId ?? o.id ?? o.oss_id
    const rawUrl = (o.url ?? o.fileUrl ?? o.path ?? o.file_url) as string | undefined
    if (rawId === undefined || rawId === null || typeof rawUrl !== 'string' || !rawUrl) continue
    map[String(rawId)] = normalizeOssFileUrl(rawUrl)
  }
  return map
}

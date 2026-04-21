import { AppConfig } from '@/constants/config'
import { ApiPaths } from '@/constants/apiPaths'
import { RResponse } from '@/utils/rResponse'
import { StorageUtil } from '@/utils/storage'
import { ToastUtil } from '@/utils/toast'

export type OssUploadMeta = {
  ossId: string
  /** 可直接用于 `<image :src>` 的地址（若后端返回相对路径会拼上 baseUrl） */
  url?: string
}

function normalizeUrl(u: string | undefined): string | undefined {
  if (!u) return undefined
  if (u.startsWith('http://') || u.startsWith('https://') || u.startsWith('data:') || u.startsWith('blob:')) return u
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  const p = u.startsWith('/') ? u : `/${u}`
  return `${base}${p}`
}

function pickOssMeta(data: unknown): OssUploadMeta {
  if (data === null || data === undefined || typeof data !== 'object') {
    throw new Error('上传返回数据异常')
  }
  const o = data as Record<string, unknown>
  const rawId = o.ossId ?? o.id ?? o.oss_id
  if (rawId === undefined || rawId === null || String(rawId).length === 0) {
    throw new Error('上传未返回 ossId')
  }
  const rawUrl = (o.url ?? o.fileUrl ?? o.path ?? o.file_url) as string | undefined
  return {
    ossId: String(rawId),
    url: normalizeUrl(typeof rawUrl === 'string' ? rawUrl : undefined),
  }
}

/**
 * 通过网关资源服务上传单文件（multipart，字段名 {@code file}）。
 * 与若依 / RuoYi-Cloud-Plus 常见 {@code /resource/oss/upload} 对齐。
 */
export function uploadOssFile(localPath: string): Promise<OssUploadMeta> {
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  const path = ApiPaths.resourceOssUpload.startsWith('/') ? ApiPaths.resourceOssUpload : `/${ApiPaths.resourceOssUpload}`
  const url = `${base}${path}`
  const token = StorageUtil.get<string>('ygm_token')
  const header: Record<string, string> = {}
  if (token) header.Authorization = `Bearer ${token}`

  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url,
      filePath: localPath,
      name: 'file',
      header,
      success: (res) => {
        try {
          const status = res.statusCode ?? 0
          if (status < 200 || status >= 300) {
            throw new Error(`上传失败 HTTP ${status}`)
          }
          const raw = typeof res.data === 'string' ? JSON.parse(res.data) : res.data
          let data: unknown
          try {
            data = RResponse.parseQuiet<unknown>(raw, 200)
          } catch {
            data = raw
          }
          resolve(pickOssMeta(data))
        } catch (e) {
          const msg = e instanceof Error ? e.message : '上传解析失败'
          ToastUtil.error(msg)
          reject(e instanceof Error ? e : new Error(msg))
        }
      },
      fail: (err) => {
        const msg = err.errMsg || '上传失败'
        ToastUtil.error(msg)
        reject(err)
      },
    })
  })
}

/** 兼容旧调用：历史上仅用于图片上传。 */
export const uploadOssImage = uploadOssFile

/**
 * 以 multipart 上传 Blob（H5 等截帧后无本地路径时使用；字段名 {@code file}）。
 */
export async function uploadOssBlob(blob: Blob, filename = 'cover.jpg'): Promise<OssUploadMeta> {
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  const path = ApiPaths.resourceOssUpload.startsWith('/') ? ApiPaths.resourceOssUpload : `/${ApiPaths.resourceOssUpload}`
  const url = `${base}${path}`
  const token = StorageUtil.get<string>('ygm_token')
  const fd = new FormData()
  fd.append('file', blob, filename)
  const headers: Record<string, string> = {}
  if (token) headers.Authorization = `Bearer ${token}`

  try {
    const res = await fetch(url, { method: 'POST', body: fd, headers })
    if (!res.ok) {
      throw new Error(`上传失败 HTTP ${res.status}`)
    }
    const raw: unknown = await res.json()
    let data: unknown
    try {
      data = RResponse.parseQuiet<unknown>(raw, 200)
    } catch {
      data = raw
    }
    return pickOssMeta(data)
  } catch (e) {
    const msg = e instanceof Error ? e.message : '上传失败'
    ToastUtil.error(msg)
    throw e instanceof Error ? e : new Error(msg)
  }
}

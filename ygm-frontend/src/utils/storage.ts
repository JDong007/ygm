/**
 * 本地存储工具（同步 API，业务侧按需封装异步）。
 */
export class StorageUtil {
  static get<T>(key: string, defaultValue?: T): T | undefined {
    try {
      const raw = uni.getStorageSync(key) as string | T | undefined
      if (raw === '' || raw === undefined) return defaultValue
      if (typeof raw === 'string') {
        try {
          return JSON.parse(raw) as T
        } catch {
          return raw as unknown as T
        }
      }
      return raw as T
    } catch {
      return defaultValue
    }
  }

  static set(key: string, value: unknown): void {
    const payload = typeof value === 'string' ? value : JSON.stringify(value)
    uni.setStorageSync(key, payload)
  }

  static remove(key: string): void {
    try {
      uni.removeStorageSync(key)
    } catch {
      /* ignore */
    }
  }

  static clear(): void {
    try {
      uni.clearStorageSync()
    } catch {
      /* ignore */
    }
  }
}

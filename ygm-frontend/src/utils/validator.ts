/**
 * 表单/入参校验（纯函数 + 工具类混排：复杂规则可在此扩展）。
 */
export class ValidatorUtil {
  static isNonEmpty(s: unknown): s is string {
    return typeof s === 'string' && s.trim().length > 0
  }

  static isMobileCN(s: string): boolean {
    return /^1\d{10}$/.test(s)
  }

  static minLen(s: string, n: number): boolean {
    return s.length >= n
  }
}

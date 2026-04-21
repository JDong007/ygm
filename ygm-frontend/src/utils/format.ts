/**
 * 展示层格式化（与后端时区约定一致时再收紧）。
 */
export class FormatUtil {
  static pad2(n: number): string {
    return n < 10 ? `0${n}` : String(n)
  }

  /** yyyy-mm-dd */
  static dateYmd(d: Date): string {
    return `${d.getFullYear()}-${FormatUtil.pad2(d.getMonth() + 1)}-${FormatUtil.pad2(d.getDate())}`
  }

  /** 简单金额展示，固定两位小数 */
  static moneyYuan(n: number | string): string {
    const x = typeof n === 'string' ? Number.parseFloat(n) : n
    if (Number.isNaN(x)) return '0.00'
    return x.toFixed(2)
  }

  static ellipsis(str: string, maxLen: number): string {
    if (!str || str.length <= maxLen) return str
    return `${str.slice(0, maxLen)}…`
  }
}

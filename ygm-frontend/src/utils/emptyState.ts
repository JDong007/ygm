/** 与 `YgmEmptyState` 的 `variant` 一致 */
export type EmptyStateVariant = 'error' | 'empty' | 'offline'

/** uni-icons 的 type 名（各端以 uni-ui 为准） */
export function emptyStateIconType(variant: EmptyStateVariant): string {
  switch (variant) {
    case 'error':
      return 'closeempty'
    case 'empty':
      return 'list'
    case 'offline':
      return 'reload'
    default:
      return 'info'
  }
}

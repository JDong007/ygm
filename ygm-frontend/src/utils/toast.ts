/**
 * 轻提示封装，避免业务页直接散落 uni.showToast 参数。
 */
export class ToastUtil {
  static success(title: string, duration = 2000): void {
    uni.showToast({ title, icon: 'success', duration })
  }

  static error(title: string, duration = 2500): void {
    uni.showToast({ title, icon: 'none', duration })
  }

  static info(title: string, duration = 2000): void {
    uni.showToast({ title, icon: 'none', duration })
  }

  static loading(title = '加载中…', mask = true): void {
    uni.showLoading({ title, mask })
  }

  static hideLoading(): void {
    uni.hideLoading()
  }

  /** 模态「重试」（与空态卡片并列的备用入口） */
  static confirmRetry(options: { title?: string; content: string; onRetry: () => void }): void {
    uni.showModal({
      title: options.title ?? '操作失败',
      content: options.content,
      confirmText: '重试',
      cancelText: '关闭',
      success: (res) => {
        if (res.confirm) {
          options.onRetry()
        }
      },
    })
  }
}

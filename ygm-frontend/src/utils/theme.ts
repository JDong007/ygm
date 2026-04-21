import { computed, ref } from 'vue'
import { StorageUtil } from '@/utils/storage'

/** 与样式类名 theme-xxx 一致 */
export type AppTheme = 'cream-white' | 'cream-yellow' | 'dark'

const STORAGE_KEY = 'ygm_app_theme'

const themeRef = ref<AppTheme>('cream-white')

function isValid(t: unknown): t is AppTheme {
  return t === 'cream-white' || t === 'cream-yellow' || t === 'dark'
}

function applyDom(theme: AppTheme): void {
  // #ifdef H5
  if (typeof document !== 'undefined') {
    document.documentElement.setAttribute('data-theme', theme)
  }
  // #endif
}

/**
 * 全局主题：持久化 + 根节点标记（小程序依赖页面根 class，H5 额外写 html[data-theme]）。
 */
export class ThemeUtil {
  static init(): void {
    const saved = StorageUtil.get<string>(STORAGE_KEY)
    if (saved && isValid(saved)) {
      themeRef.value = saved
    }
    applyDom(themeRef.value)
    ThemeUtil.syncNavigationBar(themeRef.value)
    ThemeUtil.syncTabBar(themeRef.value)
  }

  /** 二级页 `onShow` 时再同步一次导航栏（见 tasks F083） */
  static refreshNavigationBar(): void {
    ThemeUtil.syncNavigationBar(themeRef.value)
    ThemeUtil.syncTabBar(themeRef.value)
  }

  static get current(): AppTheme {
    return themeRef.value
  }

  /** 供模板：theme-cream-white | theme-cream-yellow | theme-dark */
  static get cssClass(): string {
    return `theme-${themeRef.value}`
  }

  static set(theme: AppTheme): void {
    themeRef.value = theme
    StorageUtil.set(STORAGE_KEY, theme)
    applyDom(theme)
    ThemeUtil.syncNavigationBar(theme)
    ThemeUtil.syncTabBar(theme)
  }

  /** 导航栏与背景协调（frontColor 仅支持 #000000 / #ffffff） */
  static syncNavigationBar(theme: AppTheme): void {
    const dark = theme === 'dark'
    const backgroundColor = dark ? '#1c1c1e' : theme === 'cream-yellow' ? '#fff8e6' : '#faf9f6'
    const frontColor = dark ? '#ffffff' : '#000000'
    try {
      uni.setNavigationBarColor({ frontColor, backgroundColor })
    } catch {
      /* 非当前页或非支持端忽略 */
    }
  }

  /**
   * 原生 tabBar 颜色同步。
   * 注意：H5 不支持原生 tabBar；部分页面（如非 tabBar 页）调用也可能抛错，因此统一 try/catch。
   */
  static syncTabBar(theme: AppTheme): void {
    const dark = theme === 'dark'
    const backgroundColor = dark ? '#1c1c1e' : theme === 'cream-yellow' ? '#fff8e6' : '#faf9f6'
    const color = dark ? '#d4d4d8' : theme === 'cream-yellow' ? '#5c4f38' : '#78716c'
    const selectedColor = dark ? '#e8a55f' : theme === 'cream-yellow' ? '#c97a2e' : '#d97757'
    const borderStyle = dark ? 'white' : 'black'
    try {
      uni.setTabBarStyle({ backgroundColor, color, selectedColor, borderStyle })
    } catch {
      /* 非 tabBar 页或非支持端忽略 */
    }
  }

  /** Vue 组合式：响应式主题与切换 */
  static useTheme() {
    const themeClass = computed(() => `theme-${themeRef.value}`)
    return {
      theme: themeRef,
      themeClass,
      setTheme: ThemeUtil.set,
    }
  }
}

export { themeRef }

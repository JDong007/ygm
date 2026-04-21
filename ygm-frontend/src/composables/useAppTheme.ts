import { ThemeUtil } from '@/utils/theme'

/** 页面中推荐：`const { theme, themeClass, setTheme } = useAppTheme()` */
export function useAppTheme() {
  return ThemeUtil.useTheme()
}

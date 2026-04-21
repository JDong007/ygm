<script setup lang="ts">
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'
import { ThemeUtil } from '@/utils/theme'

onLaunch(() => {
  ThemeUtil.init()
  console.log('[ygm] App Launch')
})
onShow(() => {
  ThemeUtil.refreshNavigationBar()
  console.log('[ygm] App Show')
})
onHide(() => {
  console.log('[ygm] App Hide')
})
</script>

<style lang="scss">
@use '@/styles/themes.scss' as *;
@use '@/styles/layout.scss' as *;
@use '@/styles/ygm-button.scss' as *;
</style>

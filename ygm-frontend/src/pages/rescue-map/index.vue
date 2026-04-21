<template>
  <YgmPageShell>
    <YgmEmptyState
      variant="empty"
      title="流浪猫救助地图"
      description="投喂点、TNR 与公益粮仓展示依赖地图与运营配置；当前为占位页。"
    />
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import YgmEmptyState from '@/components/YgmEmptyState.vue'
import { ThemeUtil } from '@/utils/theme'

onShow(() => {
  ThemeUtil.refreshNavigationBar()
})
</script>

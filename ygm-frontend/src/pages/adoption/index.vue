<template>
  <YgmPageShell>
    <YgmEmptyState
      variant="empty"
      title="领养广场"
      description="能力接入后将展示待领养猫咪与审核流程；当前为占位页，无误导性下单入口。"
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

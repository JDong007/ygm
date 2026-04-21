<template>
  <YgmPageShell>
    <YgmEmptyState
      variant="empty"
      title="寻猫启事"
      description="线索与悬赏托管将以接口联调为准；当前为占位页。"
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

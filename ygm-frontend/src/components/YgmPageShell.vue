<template>
  <view :class="['ygm-page-root', themeClass]">
    <view v-if="$slots.header" class="ygm-shell-header">
      <slot name="header" />
    </view>
    <slot />
  </view>
</template>

<script setup lang="ts">
import { useAppTheme } from '@/composables/useAppTheme'

const { themeClass } = useAppTheme()
</script>

<style lang="scss" scoped>
.ygm-shell-header {
  margin-bottom: var(--ygm-space-block);
}
</style>

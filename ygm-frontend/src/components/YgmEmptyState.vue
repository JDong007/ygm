<template>
  <view class="ygm-empty-state" :class="{ 'ygm-empty-state--inline': inline, 'ygm-card': !inline }">
    <uni-icons class="ico" :type="iconType" :size="inline ? 22 : 40" :color="iconColor" />
    <view class="texts">
      <text class="title">{{ title }}</text>
      <text v-if="description" class="desc">{{ description }}</text>
    </view>
    <button
      v-if="showRetry"
      type="button"
      class="ygm-btn ygm-btn--primary ygm-btn--mini btn"
      @click="emit('retry')"
    >
      {{ retryText }}
    </button>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { EmptyStateVariant } from '@/utils/emptyState'
import { emptyStateIconType } from '@/utils/emptyState'
import { useAppTheme } from '@/composables/useAppTheme'

const props = withDefaults(
  defineProps<{
    variant?: EmptyStateVariant
    title: string
    description?: string
    showRetry?: boolean
    retryText?: string
    /** 无卡片、横向紧凑（列表内一行提示） */
    inline?: boolean
  }>(),
  {
    variant: 'empty',
    description: '',
    showRetry: false,
    retryText: '重试',
    inline: false,
  }
)

const emit = defineEmits<{
  retry: []
}>()

const iconType = computed(() => emptyStateIconType(props.variant))

const { theme } = useAppTheme()

/** 小程序端 uni-icons 需实色值；随主题响应式更新 */
const iconColor = computed(() =>
  theme.value === 'dark' ? '#d4d4d8' : theme.value === 'cream-yellow' ? '#5c4f38' : '#57534e'
)
</script>

<style lang="scss" scoped>
.ygm-empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: var(--ygm-space-block);
  padding: var(--ygm-space-block);
}

.ygm-empty-state--inline {
  flex-direction: row;
  flex-wrap: wrap;
  justify-content: center;
  padding: 16rpx 0;
  gap: 12rpx;
  text-align: left;
}

.ygm-empty-state--inline .texts {
  flex: 1;
  min-width: 200rpx;
}

.texts {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.title {
  font-size: var(--ygm-font-body);
  color: var(--ygm-text-primary);
  line-height: var(--ygm-line-body);
}

.desc {
  font-size: var(--ygm-font-caption);
  color: var(--ygm-text-muted);
  line-height: var(--ygm-line-body);
}

.btn {
  margin: 0 !important;
}
</style>

<template>
  <YgmPageShell>
    <view class="ygm-section">
      <text class="ygm-section-title">订单评价</text>
      <text class="hint ygm-text-muted">对服务满意度打分并留言（提交接口以联调为准）。</text>
      <view class="ygm-card block">
        <text class="row-label">评分</text>
        <view class="stars">
          <text v-for="n in 5" :key="n" class="star" :class="{ on: n <= score }" @click="score = n">★</text>
        </view>
        <textarea v-model="content" class="area" placeholder="说说服务体验（选填）" />
        <button
          type="button"
          class="ygm-btn ygm-btn--primary ygm-btn--block"
          :loading="submitting"
          :disabled="submitting"
          @click="submit"
        >
          提交评价
        </button>
      </view>
    </view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onLoad } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { ThemeUtil } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'

const orderId = ref<number | null>(null)
const score = ref(5)
const content = ref('')
const submitting = ref(false)

onLoad((q) => {
  const raw = q?.id
  const n = typeof raw === 'string' ? Number.parseInt(raw, 10) : Number.NaN
  orderId.value = Number.isFinite(n) ? n : null
  ThemeUtil.refreshNavigationBar()
})

function submit(): void {
  if (orderId.value == null) {
    ToastUtil.error('缺少订单')
    return
  }
  submitting.value = true
  setTimeout(() => {
    submitting.value = false
    ToastUtil.success('已记录（待接入评价接口）')
    uni.navigateBack()
  }, 400)
}
</script>

<style lang="scss" scoped>
.hint {
  display: block;
  margin-bottom: 20rpx;
  font-size: 24rpx;
}
.block {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  padding: 28rpx;
}
.row-label {
  font-size: 28rpx;
  font-weight: 700;
}
.stars {
  display: flex;
  gap: 12rpx;
}
.star {
  font-size: 48rpx;
  color: #d6d3d1;
}
.star.on {
  color: #f59e0b;
}
.area {
  min-height: 160rpx;
  padding: 16rpx;
  border: 1rpx solid var(--ygm-border);
  border-radius: 16rpx;
  font-size: 28rpx;
}
</style>

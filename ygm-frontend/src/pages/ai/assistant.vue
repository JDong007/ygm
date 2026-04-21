<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll">
      <view class="hero">
        <text class="hero-t">猫咪助手</text>
        <text class="hero-s">行为与饲养问答由服务端模型生成，仅供参考。</text>
      </view>
      <view class="warn">
        <text class="warn-t">重要提示</text>
        <text class="warn-p"
          >AI 不能替代兽医诊断。若猫咪出现急症、外伤、中毒等，请立即前往线下宠物医院就诊。</text
        >
      </view>
      <view class="ygm-card pad">
        <text class="ygm-text-muted"
          >对话能力待接入网关与 `ygm-ai` 服务；请勿将本页视为已开放医疗诊断。</text
        >
      </view>
    </scroll-view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ThemeUtil } from '@/utils/theme'

onShow(() => {
  ThemeUtil.refreshNavigationBar()
})
</script>

<style lang="scss" scoped>
.scroll {
  max-height: 100vh;
}
.hero {
  padding: 32rpx 28rpx 16rpx;
}
.hero-t {
  font-size: 40rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
}
.hero-s {
  display: block;
  margin-top: 12rpx;
  font-size: 26rpx;
  color: var(--ygm-text-muted);
  line-height: 1.5;
}
.warn {
  margin: 0 24rpx 24rpx;
  padding: 24rpx;
  border-radius: 20rpx;
  background: rgba(239, 68, 68, 0.08);
  border: 1rpx solid rgba(239, 68, 68, 0.25);
}
.warn-t {
  display: block;
  font-weight: 800;
  color: #b91c1c;
  margin-bottom: 8rpx;
}
.warn-p {
  font-size: 26rpx;
  color: var(--ygm-text);
  line-height: 1.55;
}
.pad {
  margin: 0 24rpx 40rpx;
  padding: 24rpx;
}
</style>

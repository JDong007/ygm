<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll" :show-scrollbar="false">
      <view class="hero">
        <view class="badge">猫洁士</view>
        <text class="title">安全等级</text>
        <text class="sub">安全等级由多项保障构成，用于提升用户信任与平台推荐权重。</text>
      </view>

      <view class="ygm-section">
        <YgmEmptyState
          v-if="errorMsg"
          variant="error"
          title="加载失败"
          :description="errorMsg"
          show-retry
          @retry="load"
        />
        <view v-else-if="loading" class="ygm-card">
          <text class="ygm-text-muted">加载中…</text>
        </view>

        <view v-else class="content">
          <view class="score ygm-card">
            <view class="score-row">
              <text class="score-title">当前安全等级</text>
              <view class="pill">
                <text class="pill-text">{{ levelLabel }}</text>
              </view>
            </view>
            <view class="bar">
              <view class="bar-fill" :style="{ width: pct + '%' }" />
            </view>
            <text class="ygm-text-muted score-sub">{{ levelHint }}</text>
            <view class="actions">
              <view class="btn" hover-class="btn--active" @click="go('/pages/mjs/safety-upgrade')">
                <text class="btn-text">提升安全等级</text>
              </view>
            </view>
          </view>

          <view class="list ygm-card">
            <text class="list-title">安全项</text>

            <view class="item">
              <view class="left">
                <text class="it-title">保证金</text>
                <text class="it-sub ygm-text-muted">用于服务保障与纠纷处理</text>
              </view>
              <view class="tag" :class="{ on: depositOk }">{{ depositOk ? '已完成' : '未完成' }}</view>
            </view>

            <view class="item">
              <view class="left">
                <text class="it-title">保险</text>
                <text class="it-sub ygm-text-muted">服务过程中意外保障</text>
              </view>
              <view class="tag" :class="{ on: insuranceOk }">{{ insuranceOk ? '已完成' : '未完成' }}</view>
            </view>

            <view class="item">
              <view class="left">
                <text class="it-title">急救证书</text>
                <text class="it-sub ygm-text-muted">应对突发情况的基础能力证明</text>
              </view>
              <view class="tag" :class="{ on: firstAidOk }">{{ firstAidOk ? '已完成' : '未完成' }}</view>
            </view>

            <view class="item dim">
              <view class="left">
                <text class="it-title">实名认证 / 人脸 / 无犯罪</text>
                <text class="it-sub ygm-text-muted">需求文档项，接口待接入</text>
              </view>
              <view class="tag">待接入</view>
            </view>
          </view>
        </view>
      </view>
    </scroll-view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import type { CleanerApplyVo } from '@/types/domain'
import { ThemeUtil } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'

const loading = ref(true)
const errorMsg = ref('')
const row = ref<CleanerApplyVo | null>(null)

function go(url: string): void {
  uni.navigateTo({ url }).catch(() => ToastUtil.info('页面尚未实现'))
}

const depositOk = computed(() => (row.value?.depositStatus ?? 0) === 1)
const insuranceOk = computed(() => (row.value?.insuranceStatus ?? 0) === 1)
const firstAidOk = computed(() => (row.value?.hasFirstAid ?? 0) === 1)

const score = computed(() => Number(depositOk.value) + Number(insuranceOk.value) + Number(firstAidOk.value))
const pct = computed(() => Math.round((score.value / 3) * 100))

const levelLabel = computed(() => {
  if (score.value >= 3) return 'S3 · 最高'
  if (score.value === 2) return 'S2 · 可靠'
  if (score.value === 1) return 'S1 · 基础'
  return 'S0 · 待完善'
})

const levelHint = computed(() => {
  if (score.value >= 3) return '你已完成主要安全项，系统会给予更高的展示与推荐权重。'
  if (score.value === 2) return '再完成 1 项即可达到最高安全等级。'
  if (score.value === 1) return '建议尽快补齐保证金/保险等安全项，提升信任度。'
  return '完成保证金、保险、急救证书等安全项后才能获得更高推荐。'
})

async function load(): Promise<void> {
  loading.value = true
  errorMsg.value = ''
  try {
    const data = await ApiClient.get<CleanerApplyVo | null | undefined>(ApiPaths.cleanerApplyMine)
    row.value = (data as CleanerApplyVo) || null
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
    row.value = null
  } finally {
    loading.value = false
  }
}

onShow(() => {
  ThemeUtil.refreshNavigationBar()
  void load()
})
</script>

<style lang="scss" scoped>
.scroll {
  max-height: 100vh;
}

.hero {
  padding: 48rpx 32rpx 28rpx;
  background: linear-gradient(
    165deg,
    rgba(217, 119, 87, 0.18) 0%,
    rgba(217, 119, 87, 0.05) 55%,
    transparent 100%
  );
  border-bottom-left-radius: 36rpx;
  border-bottom-right-radius: 36rpx;
}

.badge {
  display: inline-block;
  padding: 6rpx 18rpx;
  border-radius: 999rpx;
  font-size: 22rpx;
  font-weight: 700;
  color: var(--ygm-primary);
  background: rgba(217, 119, 87, 0.12);
  border: 1rpx solid rgba(217, 119, 87, 0.25);
  margin-bottom: 14rpx;
}

.title {
  display: block;
  font-size: 44rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.sub {
  display: block;
  margin-top: 10rpx;
  font-size: var(--ygm-font-caption);
  color: var(--ygm-text-muted);
  line-height: 1.5;
}

.content {
  display: flex;
  flex-direction: column;
  gap: var(--ygm-space-block);
}

.score {
  padding: 18rpx;
}

.score-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.score-title {
  font-size: 30rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
}

.pill {
  padding: 10rpx 14rpx;
  border-radius: 999rpx;
  background: rgba(217, 119, 87, 0.12);
  border: 1rpx solid rgba(217, 119, 87, 0.22);
}

.pill-text {
  font-size: 22rpx;
  font-weight: 900;
  color: var(--ygm-primary);
}

.bar {
  height: 12rpx;
  background: rgba(107, 100, 92, 0.12);
  border-radius: 999rpx;
  overflow: hidden;
  margin-top: 14rpx;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--ygm-primary), #c2410c);
  border-radius: 999rpx;
}

.score-sub {
  display: block;
  margin-top: 12rpx;
  font-size: var(--ygm-font-sm);
  line-height: 1.5;
}

.actions {
  margin-top: 16rpx;
}

.btn {
  width: 100%;
  padding: 18rpx 20rpx;
  border-radius: 20rpx;
  background: var(--ygm-bg-elevated);
  border: 1rpx solid var(--ygm-border);
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn--active {
  opacity: 0.96;
  transform: translateY(1rpx);
}

.btn-text {
  font-size: 28rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.list {
  padding: 18rpx;
}

.list-title {
  display: block;
  font-size: 30rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
  margin-bottom: 10rpx;
}

.item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  padding: 14rpx 0;
  border-bottom: 1rpx solid rgba(0, 0, 0, 0.05);
}

.item:last-child {
  border-bottom: none;
}

.left {
  flex: 1;
  min-width: 0;
}

.it-title {
  display: block;
  font-size: 28rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.it-sub {
  display: block;
  margin-top: 6rpx;
  font-size: var(--ygm-font-sm);
}

.tag {
  padding: 8rpx 12rpx;
  border-radius: 999rpx;
  font-size: 22rpx;
  font-weight: 800;
  color: var(--ygm-text-secondary);
  background: rgba(107, 100, 92, 0.10);
  border: 1rpx solid var(--ygm-border);
  flex-shrink: 0;
}

.tag.on {
  color: #16a34a;
  background: rgba(34, 197, 94, 0.10);
  border-color: rgba(34, 197, 94, 0.22);
}

.dim {
  opacity: 0.72;
}
</style>


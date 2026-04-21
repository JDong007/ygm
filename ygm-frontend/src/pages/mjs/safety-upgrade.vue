<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll" :show-scrollbar="false">
      <view class="hero">
        <view class="badge">安全提升</view>
        <text class="title">提升安全等级</text>
        <text class="sub">补齐安全项可提升信任度与平台推荐权重。</text>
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
          <view class="ygm-card pack">
            <text class="pack-title">待完成项</text>

            <view v-for="t in tasks" :key="t.key" class="task" :class="{ done: t.done }">
              <view class="task-left">
                <text class="task-title">{{ t.title }}</text>
                <text class="task-sub ygm-text-muted">{{ t.sub }}</text>
              </view>
              <view v-if="t.done" class="tag on">已完成</view>
              <view v-else class="action" hover-class="action--active" @click="t.onClick">
                <text class="action-text">{{ t.cta }}</text>
              </view>
            </view>
          </view>

          <view class="ygm-card note">
            <text class="note-title">说明</text>
            <text class="ygm-text-muted note-sub">
              本页基于资料表中的保证金/保险/急救证书计算安全等级。实名认证、人脸、无犯罪等能力接口后续接入后会同步纳入。
            </text>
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

const depositOk = computed(() => (row.value?.depositStatus ?? 0) === 1)
const insuranceOk = computed(() => (row.value?.insuranceStatus ?? 0) === 1)
const firstAidOk = computed(() => (row.value?.hasFirstAid ?? 0) === 1)

const tasks = computed(() => {
  return [
    {
      key: 'deposit',
      title: '缴纳保证金',
      sub: '用于服务保障与纠纷处理',
      done: depositOk.value,
      cta: '去缴纳',
      onClick: () => ToastUtil.info('保证金支付流程待接入'),
    },
    {
      key: 'insurance',
      title: '购买保险',
      sub: '服务过程意外保障',
      done: insuranceOk.value,
      cta: '去购买',
      onClick: () => ToastUtil.info('保险购买流程待接入'),
    },
    {
      key: 'firstAid',
      title: '提交急救证书',
      sub: '建议上传或完善证书信息',
      done: firstAidOk.value,
      cta: '去提交',
      onClick: () => ToastUtil.info('急救证书上传流程待接入'),
    },
    {
      key: 'auth',
      title: '实名认证 / 人脸 / 无犯罪',
      sub: '需求文档项，后续接入后会在此引导完成',
      done: false,
      cta: '待接入',
      onClick: () => ToastUtil.info('认证流程待接入'),
    },
  ]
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

.pack {
  padding: 18rpx;
}

.pack-title {
  display: block;
  font-size: 30rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
  margin-bottom: 10rpx;
}

.task {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  padding: 14rpx 0;
  border-bottom: 1rpx solid rgba(0, 0, 0, 0.05);
}

.task:last-child {
  border-bottom: none;
}

.task-left {
  flex: 1;
  min-width: 0;
}

.task-title {
  display: block;
  font-size: 28rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.task-sub {
  display: block;
  margin-top: 6rpx;
  font-size: var(--ygm-font-sm);
  line-height: 1.45;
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

.action {
  padding: 10rpx 14rpx;
  border-radius: 999rpx;
  background: rgba(217, 119, 87, 0.12);
  border: 1rpx solid rgba(217, 119, 87, 0.22);
  flex-shrink: 0;
}

.action--active {
  opacity: 0.96;
  transform: translateY(1rpx);
}

.action-text {
  font-size: 22rpx;
  font-weight: 900;
  color: var(--ygm-primary);
}

.note {
  padding: 18rpx;
}

.note-title {
  display: block;
  font-size: 30rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
}

.note-sub {
  display: block;
  margin-top: 10rpx;
  font-size: var(--ygm-font-sm);
  line-height: 1.5;
}
</style>


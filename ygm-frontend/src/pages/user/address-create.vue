<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll" :show-scrollbar="false">
      <view class="hero">
        <view class="hero-badge">新地址</view>
        <text class="hero-title">添加服务地址</text>
        <text class="hero-sub">用于上门服务定位与联系</text>
      </view>

      <view class="card">
        <view class="input-group">
          <view class="field">
            <view class="field-head">
              <uni-icons type="person-filled" :size="18" :color="iconMuted" />
              <text class="label">联系人</text>
            </view>
            <uni-easyinput v-model="contactName" :inputBorder="false" placeholder="如：张先生" />
          </view>
          <view class="field">
            <view class="field-head">
              <uni-icons type="phone-filled" :size="18" :color="iconMuted" />
              <text class="label">联系电话</text>
            </view>
            <uni-easyinput v-model="contactPhone" :inputBorder="false" placeholder="手机号" />
          </view>
          <view class="field">
            <view class="field-head">
              <uni-icons type="location-filled" :size="18" :color="iconMuted" />
              <text class="label">省市区</text>
              <text class="label-optional">选填</text>
            </view>
            <uni-easyinput v-model="region" :inputBorder="false" placeholder="如：北京市 朝阳区" />
          </view>
          <view class="field">
            <view class="field-head">
              <uni-icons type="home-filled" :size="18" :color="iconMuted" />
              <text class="label">详细地址</text>
            </view>
            <uni-easyinput v-model="address" :inputBorder="false" placeholder="小区/楼栋/门牌号" />
          </view>
          <view class="field">
            <view class="field-head">
              <uni-icons type="compose" :size="18" :color="iconMuted" />
              <text class="label">备注</text>
              <text class="label-optional">选填</text>
            </view>
            <uni-easyinput v-model="remark" :inputBorder="false" placeholder="如：门禁在保安处登记" />
          </view>
          <view class="field field--last">
            <view class="field-head">
              <uni-icons type="star-filled" :size="18" :color="iconMuted" />
              <text class="label">设为默认</text>
            </view>
            <switch :checked="isDefault" @change="onDefaultChange" />
          </view>
        </view>

        <view class="submit-btn" :class="{ 'submit-btn--disabled': submitting }" hover-class="submit-btn--active" @click="submit">
          <text class="submit-btn-text">{{ submitting ? '保存中…' : '保存地址' }}</text>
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
import { ThemeUtil, themeRef } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'

const contactName = ref('')
const contactPhone = ref('')
const region = ref('')
const address = ref('')
const remark = ref('')
const isDefault = ref(false)
const submitting = ref(false)

const iconMuted = computed(() => {
  const t = themeRef.value
  return t === 'dark' ? '#a1a1aa' : t === 'cream-yellow' ? '#8a7a62' : '#78716c'
})

function splitRegion(s: string): { province?: string; city?: string; district?: string } {
  const raw = s.trim().replace(/[，,]+/g, ' ')
  if (!raw) return {}
  const parts = raw.split(/\s+/).filter(Boolean)
  return { province: parts[0], city: parts[1], district: parts[2] }
}

function onDefaultChange(e: unknown): void {
  isDefault.value = Boolean((e as { detail?: { value?: boolean } }).detail?.value)
}

function isLikelyCnMobile(s: string): boolean {
  return /^1[3-9]\d{9}$/.test(s.replace(/\s+/g, ''))
}

async function submit(): Promise<void> {
  if (submitting.value) return
  const cn = contactName.value.trim()
  const ph = contactPhone.value.trim().replace(/\s+/g, '')
  const ad = address.value.trim()
  if (!cn) return ToastUtil.error('请填写联系人')
  if (!ph) return ToastUtil.error('请填写联系电话')
  if (!isLikelyCnMobile(ph)) return ToastUtil.error('请输入 11 位中国大陆手机号')
  if (!ad) return ToastUtil.error('请填写详细地址')

  submitting.value = true
  try {
    const r = splitRegion(region.value)
    const body: Record<string, unknown> = {
      contactName: cn,
      contactPhone: ph,
      address: ad,
      remark: remark.value.trim(),
      isDefault: isDefault.value ? 1 : 0,
      ...r,
    }
    await ApiClient.post<unknown>(ApiPaths.userAddresses, body)
    ToastUtil.success('已保存')
    setTimeout(() => uni.navigateBack(), 400)
  } catch (e) {
    ToastUtil.error(e instanceof Error ? e.message : '保存失败')
  } finally {
    submitting.value = false
  }
}

onShow(() => {
  ThemeUtil.refreshNavigationBar()
})
</script>

<style lang="scss" scoped>
.scroll {
  max-height: 100vh;
  min-height: 100vh;
  background: var(--ygm-bg-page);
}

.hero {
  padding: 48rpx 40rpx 40rpx;
  background: linear-gradient(165deg, rgba(217, 119, 87, 0.16) 0%, rgba(217, 119, 87, 0.04) 50%, transparent 100%);
  border-bottom-left-radius: 36rpx;
  border-bottom-right-radius: 36rpx;
}

.hero-badge {
  display: inline-block;
  padding: 6rpx 20rpx;
  border-radius: 999rpx;
  font-size: 22rpx;
  font-weight: 700;
  color: var(--ygm-primary);
  background: rgba(217, 119, 87, 0.12);
  border: 1rpx solid rgba(217, 119, 87, 0.25);
  margin-bottom: 16rpx;
}

.hero-title {
  display: block;
  font-size: 44rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.hero-sub {
  display: block;
  margin-top: 10rpx;
  font-size: var(--ygm-font-caption);
  color: var(--ygm-text-muted);
  line-height: 1.45;
}

.card {
  margin: -20rpx 28rpx 48rpx;
  padding: 32rpx 28rpx 36rpx;
  background: var(--ygm-bg-card);
  border-radius: 28rpx;
  box-shadow: 0 16rpx 48rpx var(--ygm-shadow);
  border: 1rpx solid var(--ygm-border);
}

.input-group {
  border-radius: var(--ygm-radius-card);
  background: var(--ygm-bg-elevated);
  border: 1rpx solid var(--ygm-border);
  padding: 8rpx 24rpx 4rpx;
}

.field {
  padding: 20rpx 0;
  border-bottom: 1rpx solid var(--ygm-border);
}

.field--last {
  border-bottom: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.field-head {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 10rpx;
}

.field--last .field-head {
  margin-bottom: 0;
}

.label {
  font-size: 24rpx;
  color: var(--ygm-text-secondary);
  font-weight: 600;
}

.label-optional {
  margin-left: auto;
  font-size: 22rpx;
  color: var(--ygm-text-muted);
  font-weight: 400;
}

.input-group :deep(.uni-easyinput__content) {
  background: transparent !important;
}

.submit-btn {
  margin-top: 32rpx;
  width: 100%;
  height: 92rpx;
  border-radius: 999rpx;
  background: var(--ygm-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10rpx 32rpx var(--ygm-shadow);
}

.submit-btn--active {
  opacity: 0.92;
}

.submit-btn--disabled {
  opacity: 0.55;
  pointer-events: none;
}

.submit-btn-text {
  font-size: var(--ygm-font-body);
  font-weight: 600;
  color: var(--ygm-primary-contrast);
}
</style>


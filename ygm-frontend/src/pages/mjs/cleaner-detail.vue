<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll" :show-scrollbar="false">
      <view class="hero">
        <view class="hero-top">
          <view class="avatar">
            <image v-if="avatarUrl" class="avatar-img" :src="avatarUrl" mode="aspectFill" />
            <view v-else class="avatar-ph">
              <uni-icons type="person-filled" :size="28" color="var(--ygm-text-muted)" />
            </view>
          </view>
          <view class="meta">
            <text class="name">{{ title }}</text>
            <text class="sub ygm-text-muted">Lv.{{ row?.level ?? 1 }} · ⭐ {{ fmtRating(row?.rating) }}</text>
          </view>
        </view>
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
          <view class="ygm-card card">
            <text class="card-title">概览</text>
            <view class="kv">
              <text class="k">猫洁士等级</text>
              <text class="v">{{ row?.levelName || `Lv.${row?.level ?? 1}` }}</text>
            </view>
            <view class="kv">
              <text class="k">安全等级</text>
              <text class="v">{{ safetyText }}</text>
            </view>
            <view class="kv">
              <text class="k">接单数量</text>
              <text class="v">{{ row?.completedOrders ?? 0 }}/{{ row?.totalOrders ?? 0 }}</text>
            </view>
          </view>

          <view v-if="lightningText" class="ygm-card card card--lightning">
            <text class="card-title">避雷针</text>
            <text class="lightning-sub">以下为历史服务者匿名备注，供接单前参考；无备注时不显示本区域。</text>
            <text class="lightning-body">{{ lightningText }}</text>
          </view>

          <view class="ygm-card card">
            <text class="card-title">擅长与简介</text>
            <view class="kv col">
              <text class="k">擅长类型</text>
              <text class="v">{{ row?.catTypes || '—' }}</text>
            </view>
            <view class="kv col">
              <text class="k">个人简介</text>
              <text class="v">{{ row?.intro || '—' }}</text>
            </view>
          </view>

          <view class="actions">
            <view class="btn btn--primary" hover-class="btn--hit" @click="goBook">
              <text class="btn-t">选择 Ta 下单</text>
            </view>
            <view class="btn btn--ghost" hover-class="btn--hit" @click="goSafetyLevel">
              <text class="btn-t btn-t--ghost">查看安全等级规则</text>
            </view>
          </view>
        </view>
      </view>
    </scroll-view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onLoad, onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { AppConfig } from '@/constants/config'
import { ApiPaths } from '@/constants/apiPaths'
import { fetchOssIdToUrlMap } from '@/utils/resourceOss'
import { ThemeUtil } from '@/utils/theme'

type CleanerDetail = {
  id?: number
  nickname?: string
  avatar?: string
  rating?: number
  level?: number
  levelName?: string
  totalOrders?: number
  completedOrders?: number
  depositStatus?: number
  insuranceStatus?: number
  catTypes?: string
  intro?: string
  /** 匿名服务地址风险提示（后端字段名以实际为准） */
  riskNotes?: string
  lightningNotes?: string
  addressRiskHint?: string
}

const id = ref<number | null>(null)
const loading = ref(true)
const errorMsg = ref('')
const row = ref<CleanerDetail | null>(null)

const avatarUrl = ref('')

const title = computed(() => {
  const n = row.value?.nickname
  if (typeof n === 'string' && n.trim()) return n.trim()
  return row.value?.id ? `猫洁士 #${row.value.id}` : '猫洁士'
})

function fmtRating(r: unknown): string {
  const n = Number(r)
  if (!Number.isFinite(n)) return '—'
  return n.toFixed(1)
}

const safetyText = computed(() => {
  const dep = row.value?.depositStatus ?? 0
  const ins = row.value?.insuranceStatus ?? 0
  if (dep === 1 && ins === 1) return '较高（保证金+保险）'
  if (dep === 1 || ins === 1) return '中等（已完成部分安全项）'
  return '基础（待完善安全项）'
})

const lightningText = computed(() => {
  const r = row.value
  if (!r) return ''
  const s = r.riskNotes || r.lightningNotes || r.addressRiskHint
  return typeof s === 'string' && s.trim() ? s.trim() : ''
})

function normalizeAvatar(a: string | undefined): string {
  if (!a) return ''
  const s = a.trim()
  if (!s) return ''
  if (s.startsWith('http://') || s.startsWith('https://') || s.startsWith('data:')) return s
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  return `${base}${s.startsWith('/') ? s : `/${s}`}`
}

async function loadAvatar(): Promise<void> {
  avatarUrl.value = ''
  const a = row.value?.avatar
  if (typeof a !== 'string' || !a.trim()) return
  // 兼容：头像可能是 ossId（纯数字）
  if (/^\d+$/.test(a.trim())) {
    const map = (await fetchOssIdToUrlMap([a.trim()]).catch(() => ({} as Record<string, string>))) as Record<string, string>
    if (map[a.trim()]) avatarUrl.value = map[a.trim()]
    return
  }
  avatarUrl.value = normalizeAvatar(a)
}

async function load(): Promise<void> {
  if (!id.value) return
  loading.value = true
  errorMsg.value = ''
  try {
    const data = await ApiClient.get<CleanerDetail>(ApiPaths.cleanerDetail(id.value))
    row.value = data || null
    await loadAvatar()
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
    row.value = null
  } finally {
    loading.value = false
  }
}

function goSafetyLevel(): void {
  uni.navigateTo({ url: '/pages/mjs/safety-level' })
}

function goBook(): void {
  if (!id.value) return
  uni.switchTab({ url: '/pages/order/book' })
  // 通过 storage 传递预选猫洁士（避免 tab 页 query 丢失）
  try {
    uni.setStorageSync('ygm_book_prefill_cleaner_id', String(id.value))
  } catch {
    /* ignore */
  }
}

onLoad((q) => {
  const raw = (q as any)?.id
  const n = Number.parseInt(String(raw || ''), 10)
  id.value = Number.isFinite(n) ? n : null
})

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
  padding: 44rpx 32rpx 26rpx;
  background: linear-gradient(
    165deg,
    rgba(217, 119, 87, 0.18) 0%,
    rgba(217, 119, 87, 0.05) 55%,
    transparent 100%
  );
  border-bottom-left-radius: 36rpx;
  border-bottom-right-radius: 36rpx;
}

.hero-top {
  display: flex;
  align-items: center;
  gap: 18rpx;
}

.avatar {
  width: 104rpx;
  height: 104rpx;
  border-radius: 50%;
  overflow: hidden;
  border: 1rpx solid rgba(217, 119, 87, 0.25);
  background: rgba(255, 255, 255, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
}
.avatar-img {
  width: 100%;
  height: 100%;
}

.meta {
  flex: 1;
  min-width: 0;
}

.name {
  display: block;
  font-size: 40rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sub {
  display: block;
  margin-top: 8rpx;
  font-size: var(--ygm-font-caption);
}

.content {
  display: flex;
  flex-direction: column;
  gap: var(--ygm-space-block);
}

.card {
  padding: 18rpx;
}

.card-title {
  display: block;
  font-size: 30rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
  margin-bottom: 12rpx;
}

.kv {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  padding: 12rpx 0;
  border-bottom: 1rpx solid rgba(0, 0, 0, 0.04);
}
.kv:last-child {
  border-bottom: none;
}
.kv.col {
  flex-direction: column;
  align-items: flex-start;
}

.k {
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-secondary);
}
.v {
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-primary);
  font-weight: 700;
  line-height: 1.55;
}

.actions {
  margin-top: var(--ygm-space-section);
}

.btn {
  width: 100%;
  padding: 22rpx 24rpx;
  border-radius: 24rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn--primary {
  background: linear-gradient(145deg, var(--ygm-primary), #c2410c);
  box-shadow: 0 14rpx 36rpx rgba(217, 119, 87, 0.28);
}

.btn--ghost {
  margin-top: 16rpx;
  background: var(--ygm-bg-elevated);
  border: 2rpx solid var(--ygm-border);
}

.btn--hit {
  opacity: 0.92;
  transform: translateY(1rpx);
}

.btn-t {
  color: #fffaf5;
  font-size: 30rpx;
  font-weight: 800;
}

.btn-t--ghost {
  color: var(--ygm-text-primary);
}

.card--lightning {
  border: 1rpx solid rgba(245, 158, 11, 0.35);
  background: rgba(245, 158, 11, 0.08);
}
.lightning-sub {
  display: block;
  font-size: 22rpx;
  color: var(--ygm-text-muted);
  margin-bottom: 12rpx;
  line-height: 1.45;
}
.lightning-body {
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-primary);
  line-height: 1.55;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>


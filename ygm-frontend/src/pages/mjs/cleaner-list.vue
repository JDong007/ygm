<template>
  <YgmPageShell>
    <scroll-view
      class="scroll"
      scroll-y
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
      @scrolltolower="onLower"
    >
      <view class="hero">
        <view class="badge">猫洁士</view>
        <text class="title">选择可信赖的猫洁士</text>
        <text class="sub">已通过审核 · 可接单 · 支持直接下单</text>
      </view>

      <view class="ygm-section">
        <YgmEmptyState
          v-if="errorMsg && !items.length"
          variant="error"
          title="加载失败"
          :description="errorMsg"
          show-retry
          @retry="() => loadPage(true)"
        />
        <view v-else-if="loading && !items.length" class="ygm-card">
          <text class="ygm-text-muted">加载中…</text>
        </view>
        <YgmEmptyState
          v-else-if="!items.length"
          variant="empty"
          title="暂无猫洁士"
          show-retry
          retry-text="刷新"
          @retry="() => loadPage(true)"
        />

        <view v-else class="list">
          <view v-for="c in items" :key="String(c.id)" class="card" hover-class="card--hit" @click="goDetail(c)">
            <view class="left">
              <view class="avatar">
                <image v-if="avatarUrl(c)" class="avatar-img" :src="avatarUrl(c)!" mode="aspectFill" />
                <view v-else class="avatar-ph">
                  <uni-icons type="person-filled" :size="22" color="var(--ygm-text-muted)" />
                </view>
              </view>
            </view>
            <view class="mid">
              <text class="name">{{ c.nickname || c.mjsNo || ('猫洁士 ' + String(c.id ?? '')) }}</text>
              <text class="meta ygm-text-muted">Lv.{{ c.level ?? 1 }} · ⭐ {{ fmtRating(c.rating) }}</text>
            </view>
            <view class="right">
              <text class="cta">查看</text>
            </view>
          </view>
        </view>

        <view v-if="items.length" class="more">
          <text v-if="loadingMore" class="ygm-text-muted">加载更多…</text>
          <text v-else-if="!hasMore" class="ygm-text-muted">没有更多了</text>
          <text v-else class="ygm-text-muted">上拉加载更多</text>
        </view>
      </view>
    </scroll-view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { AppConfig } from '@/constants/config'
import { ApiPaths } from '@/constants/apiPaths'
import type { CleanerBriefVo } from '@/types/domain'
import { fetchOssIdToUrlMap } from '@/utils/resourceOss'
import { ThemeUtil } from '@/utils/theme'

const PAGE_SIZE = 10

const refreshing = ref(false)
const loading = ref(false)
const loadingMore = ref(false)
const errorMsg = ref('')
const items = ref<CleanerBriefVo[]>([])
const page = ref(1)
const hasMore = ref(true)

const avatarByOssId = ref<Record<string, string>>({})

function cleanerAvatarOssId(c: CleanerBriefVo): string | undefined {
  const a = c.avatar
  if (typeof a === 'string' && /^\d+$/.test(a.trim())) return a.trim()
  if (typeof a === 'number' && Number.isFinite(a) && a > 0) return String(Math.trunc(a))
  return undefined
}

function avatarUrl(c: CleanerBriefVo): string | undefined {
  const oid = cleanerAvatarOssId(c)
  if (oid && avatarByOssId.value[oid]) return avatarByOssId.value[oid]
  const a = c.avatar
  if (typeof a === 'string' && a.trim()) {
    const s = a.trim()
    if (s.startsWith('http://') || s.startsWith('https://') || s.startsWith('data:')) return s
    const base = AppConfig.baseUrl.replace(/\/$/, '')
    return `${base}${s.startsWith('/') ? s : `/${s}`}`
  }
  return undefined
}

function fmtRating(r: unknown): string {
  const n = Number(r)
  if (!Number.isFinite(n)) return '—'
  return n.toFixed(1)
}

async function loadAvatarUrls(rows: CleanerBriefVo[]): Promise<void> {
  const ids: string[] = []
  for (const r of rows) {
    const oid = cleanerAvatarOssId(r)
    if (oid && !avatarByOssId.value[oid]) ids.push(oid)
  }
  const uniq = Array.from(new Set(ids)).slice(0, 40)
  if (!uniq.length) return
  try {
    const map = await fetchOssIdToUrlMap(uniq)
    avatarByOssId.value = { ...avatarByOssId.value, ...map }
  } catch {
    /* ignore */
  }
}

async function loadPage(reset: boolean): Promise<void> {
  if (loading.value || loadingMore.value) return
  errorMsg.value = ''
  if (reset) {
    loading.value = true
    page.value = 1
    hasMore.value = true
  } else {
    if (!hasMore.value) return
    loadingMore.value = true
  }
  try {
    const p = page.value
    const list = await ApiClient.get<CleanerBriefVo[] | null | undefined>(ApiPaths.cleanerList, {
      page: p,
      size: PAGE_SIZE,
    })
    const arr = Array.isArray(list) ? (list as CleanerBriefVo[]) : []
    if (reset) items.value = arr
    else items.value = items.value.concat(arr)
    void loadAvatarUrls(arr)
    hasMore.value = arr.length >= PAGE_SIZE
    if (hasMore.value) page.value = p + 1
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
    if (reset) items.value = []
  } finally {
    loading.value = false
    loadingMore.value = false
    refreshing.value = false
  }
}

function onRefresh(): void {
  refreshing.value = true
  void loadPage(true)
}

function onLower(): void {
  void loadPage(false)
}

function goDetail(c: CleanerBriefVo): void {
  const id = c.id
  if (!id) return
  uni.navigateTo({ url: `/pages/mjs/cleaner-detail?id=${id}` })
}

onShow(() => {
  ThemeUtil.refreshNavigationBar()
  void loadPage(true)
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

.list {
  display: flex;
  flex-direction: column;
  gap: var(--ygm-space-block);
}

.card {
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 20rpx 18rpx;
  border-radius: 28rpx;
  background: var(--ygm-bg-card);
  border: 1rpx solid var(--ygm-border);
  box-shadow: 0 16rpx 48rpx var(--ygm-shadow);
}

.card--hit {
  opacity: 0.92;
  transform: translateY(1rpx);
}

.avatar {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  overflow: hidden;
  border: 1rpx solid var(--ygm-border);
  background: var(--ygm-bg-elevated);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-img {
  width: 100%;
  height: 100%;
}

.mid {
  flex: 1;
  min-width: 0;
}

.name {
  display: block;
  font-size: 30rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta {
  display: block;
  margin-top: 6rpx;
  font-size: var(--ygm-font-caption);
}

.cta {
  font-size: 26rpx;
  font-weight: 800;
  color: var(--ygm-primary);
}

.more {
  padding: 20rpx 0 36rpx;
  text-align: center;
}
</style>


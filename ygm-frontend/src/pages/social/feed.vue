<template>
  <YgmPageShell>
    <scroll-view
      class="feed-scroll"
      scroll-y
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      @refresherrefresh="onPullDown"
      @scrolltolower="onScrollLower"
    >
      <view class="tabs">
        <view class="tab" :class="{ on: tab === 'rec' }" @click="tab = 'rec'">推荐</view>
        <view class="tab" :class="{ on: tab === 'follow' }" @click="tab = 'follow'">关注</view>
        <view class="tab" :class="{ on: tab === 'near' }" @click="tab = 'near'">附近</view>
      </view>

      <view v-if="slowHint" class="slow-banner ygm-card">
        <text class="slow-banner-t">{{ slowHint }}</text>
      </view>

      <view class="ygm-section">
        <view v-if="errorMsg && items.length" class="inline-warn ygm-card">
          <text class="inline-warn-t">部分内容未刷新：{{ errorMsg }}</text>
          <text class="inline-warn-a" @click="() => loadPage(true)">点击重试</text>
        </view>
        <YgmEmptyState
          v-if="errorMsg && !items.length"
          variant="error"
          title="加载失败"
          :description="errorMsg"
          show-retry
          @retry="() => loadPage(true)"
        />
        <view v-else-if="!items.length && loading" class="ygm-card">
          <text class="ygm-text-muted">加载中…</text>
        </view>
        <YgmEmptyState
          v-else-if="!items.length"
          variant="empty"
          title="暂无动态"
          show-retry
          retry-text="刷新"
          @retry="() => loadPage(true)"
        />
        <view v-else class="cols">
          <view class="col col-left">
            <view v-for="row in leftItems" :key="String(row.id)" class="card" @click="goDetail(row.id)">
              <view class="cover">
                <image v-if="coverUrl(row)" class="cover-img" :src="coverUrl(row)!" mode="aspectFill" />
                <view v-else class="cover-placeholder">
                  <uni-icons type="image" :size="30" color="var(--ygm-text-muted)" />
                  <text class="cover-text">{{ row.contentType === MomentContentType.VIDEO ? '视频' : '动态' }}</text>
                </view>
              </view>
              <text class="title">{{ brief(row.content) }}</text>
              <view class="card-foot">
                <view class="who">
                  <view class="avatar" aria-hidden="true">
                    <uni-icons type="person-filled" :size="18" color="var(--ygm-text-secondary)" />
                  </view>
                  <text class="name">用户 {{ str(row.userId) }}</text>
                </view>
                <view class="like">
                  <uni-icons
                    :type="row.likedMe ? 'heart-filled' : 'heart'"
                    :size="18"
                    :color="row.likedMe ? 'var(--ygm-primary)' : 'var(--ygm-text-secondary)'"
                  />
                  <text class="like-num">{{ row.likeCount ?? 0 }}</text>
                </view>
              </view>
            </view>
          </view>
          <view class="col col-right">
            <view v-for="row in rightItems" :key="String(row.id)" class="card" @click="goDetail(row.id)">
              <view class="cover">
                <image v-if="coverUrl(row)" class="cover-img" :src="coverUrl(row)!" mode="aspectFill" />
                <view v-else class="cover-placeholder">
                  <uni-icons type="image" :size="30" color="var(--ygm-text-muted)" />
                  <text class="cover-text">{{ row.contentType === MomentContentType.VIDEO ? '视频' : '动态' }}</text>
                </view>
              </view>
              <text class="title">{{ brief(row.content) }}</text>
              <view class="card-foot">
                <view class="who">
                  <view class="avatar" aria-hidden="true">
                    <uni-icons type="person-filled" :size="18" color="var(--ygm-text-secondary)" />
                  </view>
                  <text class="name">用户 {{ str(row.userId) }}</text>
                </view>
                <view class="like">
                  <uni-icons
                    :type="row.likedMe ? 'heart-filled' : 'heart'"
                    :size="18"
                    :color="row.likedMe ? 'var(--ygm-primary)' : 'var(--ygm-text-secondary)'"
                  />
                  <text class="like-num">{{ row.likeCount ?? 0 }}</text>
                </view>
              </view>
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

    <view class="fab" @click="goCreate">
      <uni-icons type="plusempty" :size="26" color="#fffaf5" />
    </view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { computed, ref, watch, onUnmounted } from 'vue'
import { ApiClient } from '@/api/client'
import { fetchMomentsFeed } from '@/api/socialMoments'
import { AppConfig } from '@/constants/config'
import { ApiPaths } from '@/constants/apiPaths'
import { MomentContentType } from '@/constants/social'
import type { MomentFeedItemVo, MomentFeedPageVo } from '@/types/domain'
import { StorageUtil } from '@/utils/storage'
import { ThemeUtil } from '@/utils/theme'

const PAGE_SIZE = 10
const FEED_REFRESH_KEY = 'ygm_social_feed_refresh'

const items = ref<MomentFeedItemVo[]>([])
const tab = ref<'rec' | 'follow' | 'near'>('rec')
const pageNum = ref(1)
const total = ref(0)
const lastBatchFull = ref(false)
const loading = ref(false)
const loadingMore = ref(false)
const refreshing = ref(false)
const errorMsg = ref('')
const slowHint = ref('')
let slowTimer: ReturnType<typeof setTimeout> | null = null

function clearSlowTimer(): void {
  if (slowTimer) {
    clearTimeout(slowTimer)
    slowTimer = null
  }
}

const lastRefreshMark = ref<number>(StorageUtil.get<number>(FEED_REFRESH_KEY, 0) ?? 0)
const coverUrlByOssId = ref<Record<string, string>>({})

const hasMore = computed(() => {
  const t = total.value
  if (typeof t === 'number' && t > 0) {
    return items.value.length < t
  }
  return lastBatchFull.value
})

const leftItems = computed(() => items.value.filter((_, i) => i % 2 === 0))
const rightItems = computed(() => items.value.filter((_, i) => i % 2 === 1))

function str(v: unknown): string {
  if (v === null || v === undefined || v === '') return '—'
  return String(v)
}

function parseJsonList(s: unknown): string[] {
  if (typeof s !== 'string' || !s.trim()) return []
  const v = s.trim()
  if (v.startsWith('[') && v.endsWith(']')) {
    try {
      const arr = JSON.parse(v) as unknown
      return Array.isArray(arr) ? arr.map((x) => String(x)).filter(Boolean) : []
    } catch {
      return []
    }
  }
  return v
    .split(',')
    .map((x) => x.trim())
    .filter(Boolean)
}

function mediaUrls(row: MomentFeedItemVo): string[] {
  const urls = parseJsonList(row.mediaUrls)
  if (urls.length) return urls
  const ids = parseJsonList(row.mediaOssIds)
  return ids.map((id) => ApiPaths.resourceOssDownload(id))
}

function normalizeUrl(u: string): string {
  if (u.startsWith('http://') || u.startsWith('https://') || u.startsWith('data:') || u.startsWith('blob:')) return u
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  const p = u.startsWith('/') ? u : `/${u}`
  return `${base}${p}`
}

function firstOssId(row: MomentFeedItemVo): string | undefined {
  const ids = parseJsonList(row.mediaOssIds)
  return ids.length ? ids[0] : undefined
}

/** 列表封面用 ossId：视频优先 {@code coverOssId}，否则首张媒体 */
function listCoverOssId(row: MomentFeedItemVo): string | undefined {
  if (row.contentType === MomentContentType.VIDEO) {
    const c = typeof row.coverOssId === 'string' ? row.coverOssId.trim() : ''
    if (c) return c
  }
  return firstOssId(row)
}

function firstMedia(row: MomentFeedItemVo): string | undefined {
  const arr = mediaUrls(row)
  return arr.length ? arr[0] : undefined
}

function coverUrl(row: MomentFeedItemVo): string | undefined {
  const id = listCoverOssId(row)
  if (id && coverUrlByOssId.value[id]) return coverUrlByOssId.value[id]
  return firstMedia(row)
}

async function loadCoverUrls(rows: MomentFeedItemVo[]): Promise<void> {
  const ids: string[] = []
  for (const r of rows) {
    const id = listCoverOssId(r)
    if (id && !coverUrlByOssId.value[id]) ids.push(id)
  }
  const uniq = Array.from(new Set(ids)).slice(0, 60)
  if (uniq.length === 0) return
  try {
    const data = await ApiClient.get<unknown[]>(ApiPaths.resourceOssList(uniq.join(',')))
    const map: Record<string, string> = { ...coverUrlByOssId.value }
    for (const it of data) {
      if (!it || typeof it !== 'object') continue
      const o = it as Record<string, unknown>
      const rawId = o.ossId ?? o.id ?? o.oss_id
      const rawUrl = (o.url ?? o.fileUrl ?? o.path ?? o.file_url) as string | undefined
      if (!rawId || typeof rawUrl !== 'string' || !rawUrl) continue
      map[String(rawId)] = normalizeUrl(rawUrl)
    }
    coverUrlByOssId.value = map
  } catch {
    // ignore: 封面加载失败不阻塞主列表
  }
}

function brief(v: unknown): string {
  const s = str(v).trim()
  if (!s || s === '—') return '分享动态'
  return s.length > 36 ? `${s.slice(0, 36)}…` : s
}

function goDetail(idValue: unknown): void {
  const id = idValue === null || idValue === undefined ? '' : String(idValue)
  if (!id) return
  uni.navigateTo({ url: `/pages/social/detail?id=${encodeURIComponent(id)}` })
}

async function loadPage(reset: boolean): Promise<void> {
  if (reset) {
    pageNum.value = 1
    errorMsg.value = ''
  }
  const p = pageNum.value
  slowHint.value = ''
  clearSlowTimer()
  if (reset) {
    loading.value = true
    slowTimer = setTimeout(() => {
      if (loading.value) slowHint.value = '网络较慢，仍在加载中…'
    }, 10_000)
  } else {
    loadingMore.value = true
  }
  try {
    const data = await fetchMomentsFeed(p, PAGE_SIZE)
    const rec = Array.isArray(data?.records) ? (data!.records as MomentFeedItemVo[]) : []
    lastBatchFull.value = rec.length >= PAGE_SIZE
    if (reset) {
      items.value = rec
    } else {
      items.value = items.value.concat(rec)
    }
    void loadCoverUrls(rec)
    const t = data?.total
    total.value = typeof t === 'number' && Number.isFinite(t) ? t : 0
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
    if (reset) items.value = []
  } finally {
    clearSlowTimer()
    slowHint.value = ''
    loading.value = false
    loadingMore.value = false
    refreshing.value = false
  }
}

watch(tab, () => {
  pageNum.value = 1
  errorMsg.value = ''
  void loadPage(true)
})

onUnmounted(() => {
  clearSlowTimer()
})

async function onPullDown(): Promise<void> {
  refreshing.value = true
  await loadPage(true)
}

function onScrollLower(): void {
  if (loading.value || loadingMore.value || !hasMore.value) return
  pageNum.value += 1
  void loadPage(false)
}

function goCreate(): void {
  uni.navigateTo({ url: '/pages/social/create' })
}

onShow(() => {
  ThemeUtil.refreshNavigationBar()
  const cur = StorageUtil.get<number>(FEED_REFRESH_KEY, 0) ?? 0
  const shouldReload = items.value.length === 0 || cur > lastRefreshMark.value
  if (shouldReload) {
    lastRefreshMark.value = cur
    void loadPage(true)
  }
})
</script>

<style lang="scss" scoped>
.feed-scroll {
  max-height: 100vh;
}

.tabs {
  position: sticky;
  top: 0;
  z-index: 20;
  display: flex;
  gap: 36rpx;
  padding: 18rpx 28rpx;
  background: var(--ygm-bg-page);
  border-bottom: 1rpx solid rgba(0, 0, 0, 0.04);
}

.ygm-section {
  padding-top: 18rpx;
}

.tab {
  position: relative;
  font-size: 30rpx;
  font-weight: 700;
  color: var(--ygm-text-muted);
  padding: 8rpx 0;
}

.tab.on {
  color: var(--ygm-text-primary);
}

.tab.on::after {
  content: '';
  position: absolute;
  left: 0;
  bottom: -10rpx;
  width: 44rpx;
  height: 6rpx;
  border-radius: 999rpx;
  background: var(--ygm-primary);
}

.cols {
  display: flex;
  gap: 18rpx;
  margin-top: 10rpx;
  padding: 0 6rpx;
  align-items: flex-start;
}

.col {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 18rpx;
  min-width: 0;
}

.col-right {
  padding-top: 28rpx;
}

.card {
  border-radius: 22rpx;
  background: var(--ygm-bg-card);
  border: 1rpx solid var(--ygm-border);
  box-shadow: 0 10rpx 24rpx var(--ygm-shadow);
  overflow: hidden;
}

.cover {
  width: 100%;
  height: 340rpx;
  background: var(--ygm-bg-elevated);
}

.cover-img {
  width: 100%;
  height: 100%;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
}

.cover-text {
  font-size: 22rpx;
  color: var(--ygm-text-muted);
}

.title {
  display: block;
  padding: 14rpx 16rpx 10rpx;
  font-size: 26rpx;
  font-weight: 600;
  color: var(--ygm-text-primary);
  line-height: 1.35;
  white-space: normal;
  word-break: break-word;
}

.card-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10rpx 16rpx 14rpx;
}

.who {
  display: flex;
  align-items: center;
  gap: 10rpx;
  min-width: 0;
}

.avatar {
  width: 42rpx;
  height: 42rpx;
  border-radius: 50%;
  background: var(--ygm-bg-elevated);
  border: 1rpx solid var(--ygm-border);
  display: flex;
  align-items: center;
  justify-content: center;
}

.name {
  font-size: 22rpx;
  color: var(--ygm-text-secondary);
  max-width: 220rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.like {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.like-num {
  font-size: 22rpx;
  color: var(--ygm-text-secondary);
}

.meta {
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-secondary);
}

.more {
  text-align: center;
  padding: 24rpx 0 48rpx;
}

.inline-warn {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12rpx 20rpx;
  margin-bottom: 16rpx;
  padding: 16rpx 20rpx;
  border-radius: 16rpx;
  border: 1rpx solid rgba(245, 158, 11, 0.35);
  background: rgba(245, 158, 11, 0.08);
}
.inline-warn-t {
  flex: 1;
  min-width: 200rpx;
  font-size: 24rpx;
  color: var(--ygm-text-primary);
  line-height: 1.45;
}
.inline-warn-a {
  font-size: 24rpx;
  font-weight: 800;
  color: var(--ygm-primary);
}

.slow-banner {
  margin: 0 28rpx 12rpx;
  padding: 16rpx 20rpx;
  border-radius: 16rpx;
  border: 1rpx solid rgba(59, 130, 246, 0.35);
  background: rgba(59, 130, 246, 0.08);
}
.slow-banner-t {
  font-size: 24rpx;
  color: var(--ygm-text-primary);
  line-height: 1.45;
}

.fab {
  position: fixed;
  right: 36rpx;
  bottom: calc(140rpx + env(safe-area-inset-bottom));
  width: 112rpx;
  height: 112rpx;
  border-radius: 50%;
  background: linear-gradient(145deg, var(--ygm-primary), #c2410c);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 12rpx 32rpx rgba(217, 119, 87, 0.35);
  z-index: 50;
}
</style>

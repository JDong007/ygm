<template>
  <YgmPageShell>
    <scroll-view scroll-y class="page-scroll" :show-scrollbar="false">
      <!-- 顶层氛围区 -->
      <view class="hero-atmos">
        <view class="hero-card">
          <view class="hero-top">
            <view class="brand">
              <text class="brand-badge">约个喵</text>
              <text class="brand-line">上门养猫 · 安心可见</text>
            </view>
            <text class="greeting">{{ greeting }}</text>
            <text class="greeting-sub">为你整理服务与社区动态</text>
          </view>

          <view class="meta-row">
            <view class="meta-chip" hover-class="meta-chip--hit" @click="pickLocation">
              <uni-icons type="location-filled" :size="18" :color="iconColor" />
              <text class="meta-chip-t">{{ locationText }}</text>
            </view>
            <view class="meta-chip meta-chip--dim">
              <uni-icons type="info-filled" :size="18" :color="iconMutedColor" />
              <text class="meta-chip-t meta-chip-t--muted">{{ weatherText }}</text>
            </view>
          </view>

          <view class="search-elevated">
            <view class="search-inner">
              <uni-icons type="search" :size="20" :color="iconMutedColor" />
              <uni-easyinput
                v-model="keyword"
                class="search-input"
                :inputBorder="false"
                placeholder="搜索喵洁士、服务类型…"
                confirm-type="search"
                @confirm="doSearch"
              />
            </view>
            <view class="search-go" hover-class="search-go--hit" @click="doSearch">
              <text class="search-go-t">搜索</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 常用服务 -->
      <view class="layer layer--services">
        <view class="layer-head">
          <view class="layer-accent" />
          <view class="layer-titles">
            <text class="layer-title">常用服务</text>
            <text class="layer-sub">一键直达预约</text>
          </view>
        </view>

        <view class="svc-grid">
          <view
            v-for="(svc, idx) in services"
            :key="svc.key"
            class="svc-tile"
            :class="'svc-tile--' + (idx % 4)"
            hover-class="svc-tile--hit"
            @click="openService(svc.key)"
          >
            <view class="svc-ico" :style="{ backgroundColor: svc.bg }">
              <uni-icons :type="svc.icon" :size="28" :color="svc.color" />
            </view>
            <view class="svc-copy">
              <text class="svc-title">{{ svc.title }}</text>
              <text class="svc-sub">{{ svc.sub }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 猫洁士推荐 -->
      <view class="layer layer--cleaners">
        <view class="layer-head layer-head--row">
          <view class="layer-head-left">
            <view class="layer-accent layer-accent--alt" />
            <view class="layer-titles">
              <text class="layer-title">猫洁士推荐</text>
              <text class="layer-sub">已通过审核 · 可接单</text>
            </view>
          </view>
          <view class="more-pill" hover-class="more-pill--hit" @click="go('/pages/mjs/cleaner-list')">
            <text class="more-pill-t">更多</text>
            <uni-icons type="right" :size="14" :color="iconMutedColor" />
          </view>
        </view>

        <view v-if="cleanersLoading" class="ygm-card muted">
          <text class="ygm-text-muted">加载中…</text>
        </view>
        <view v-else-if="!cleaners.length" class="ygm-card muted">
          <text class="ygm-text-muted">暂无推荐猫洁士</text>
        </view>
        <scroll-view v-else scroll-x class="cleaner-scroll" :show-scrollbar="false">
          <view class="cleaner-row">
            <view
              v-for="c in cleaners"
              :key="String(c.id)"
              class="cleaner-card"
              hover-class="cleaner-card--hit"
              @click="go(`/pages/mjs/cleaner-detail?id=${String(c.id ?? '')}`)"
            >
              <view class="cleaner-top">
                <view class="cleaner-avatar">
                  <image v-if="cleanerAvatarUrl(c)" class="cleaner-avatar-img" :src="cleanerAvatarUrl(c)!" mode="aspectFill" />
                  <view v-else class="cleaner-avatar-ph">
                    <uni-icons type="person-filled" :size="20" color="var(--ygm-text-muted)" />
                  </view>
                </view>
                <view class="cleaner-meta">
                  <text class="cleaner-name">{{ c.nickname || c.mjsNo || ('猫洁士 ' + String(c.id ?? '')) }}</text>
                  <text class="cleaner-sub ygm-text-muted">Lv.{{ c.level ?? 1 }} · ⭐ {{ fmtRating(c.rating) }}</text>
                </view>
              </view>
            </view>
          </view>
        </scroll-view>
      </view>

      <!-- 附近动态 -->
      <view class="layer layer--moments">
        <view class="layer-head layer-head--row">
          <view class="layer-head-left">
            <view class="layer-accent layer-accent--alt" />
            <view class="layer-titles">
              <text class="layer-title">附近动态</text>
              <text class="layer-sub">喵圈精选 · 左右滑动查看更多</text>
            </view>
          </view>
          <view class="more-pill" hover-class="more-pill--hit" @click="go('/pages/social/feed')">
            <text class="more-pill-t">全部</text>
            <uni-icons type="right" :size="14" :color="iconMutedColor" />
          </view>
        </view>

        <view v-if="momentsLoading" class="mom-skel">
          <view v-for="n in 3" :key="n" class="skel-card" />
        </view>
        <view v-else-if="!moments.length" class="mom-empty ygm-text-muted">
          <text>暂无动态，去喵圈逛逛吧</text>
        </view>
        <scroll-view v-else scroll-x class="mom-scroll" :show-scrollbar="false">
          <view class="mom-row">
            <view
              v-for="m in moments"
              :key="String(m.id)"
              class="mom-card"
              hover-class="mom-card--hit"
              @click="goMomentDetail(m)"
            >
              <view class="mom-cover">
                <image v-if="coverUrl(m)" class="mom-cover-img" :src="coverUrl(m)!" mode="aspectFill" />
                <view v-else class="mom-cover-ph">
                  <uni-icons type="image" :size="32" color="var(--ygm-text-muted)" />
                  <text class="mom-cover-ph-t">{{ m.contentType === 2 ? '视频' : '图文' }}</text>
                </view>
                <view v-if="m.likedMe" class="mom-like-badge">
                  <uni-icons type="heart-filled" :size="12" color="#fff" />
                </view>
              </view>
              <view class="mom-body">
                <text class="mom-user">用户 {{ str(m.userId) }}</text>
                <text class="mom-text">{{ brief(m.content) }}</text>
                <view class="mom-stats">
                  <text class="mom-stat">赞 {{ m.likeCount ?? 0 }}</text>
                  <text class="mom-dot">·</text>
                  <text class="mom-stat">评 {{ m.commentCount ?? 0 }}</text>
                </view>
              </view>
            </view>
          </view>
        </scroll-view>
      </view>

      <view class="scroll-pad" />
    </scroll-view>

    <view class="fab" hover-class="fab--hit" @click="goBook">
      <uni-icons type="plusempty" :size="26" color="#fffaf5" />
    </view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ThemeUtil } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'
import { StorageUtil } from '@/utils/storage'
import { ApiClient } from '@/api/client'
import { fetchMomentsFeed } from '@/api/socialMoments'
import { ApiPaths } from '@/constants/apiPaths'
import { AppConfig } from '@/constants/config'
import type { CleanerBriefVo, MomentFeedItemVo } from '@/types/domain'
import { fetchOssIdToUrlMap } from '@/utils/resourceOss'

onShow(() => {
  ThemeUtil.refreshNavigationBar()
  void loadMoments()
  void loadCleaners()
})

const keyword = ref('')
const locationText = ref('北京市朝阳区')
const weatherText = ref('24°C · 晴')

const iconColor = computed(() =>
  ThemeUtil.current === 'dark' ? '#d4d4d8' : ThemeUtil.current === 'cream-yellow' ? '#5c4f38' : '#57534e'
)
const iconMutedColor = computed(() =>
  ThemeUtil.current === 'dark' ? '#b4b4bc' : ThemeUtil.current === 'cream-yellow' ? '#6a5d42' : '#6b645c'
)

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 5) return '夜深了，注意休息'
  if (h < 11) return '早上好，喵主人'
  if (h < 14) return '中午好，喵主人'
  if (h < 18) return '下午好，喵主人'
  if (h < 22) return '晚上好，喵主人'
  return '夜深了，早点休息'
})

const PREFILL_TYPE_KEY = 'ygm_book_prefill_type'

type ServiceKey = 'litter' | 'feed' | 'play' | 'find' | 'mall'
const services: { key: ServiceKey; title: string; sub: string; icon: string; bg: string; color: string }[] = [
  { key: 'litter', title: '铲屎服务', sub: '清理猫砂', icon: 'list', bg: 'rgba(217,119,87,0.16)', color: '#d97757' },
  { key: 'feed', title: '上门喂猫', sub: '喂食换水', icon: 'refresh', bg: 'rgba(201,122,46,0.16)', color: '#c97a2e' },
  { key: 'play', title: '陪玩互动', sub: '陪伴玩耍', icon: 'loop', bg: 'rgba(232,165,95,0.18)', color: '#e8a55f' },
  { key: 'find', title: '找喵洁士', sub: '专业认证', icon: 'person', bg: 'rgba(107,100,92,0.12)', color: '#6b645c' },
  { key: 'mall', title: '猫咪商城', sub: '猫粮用品', icon: 'shop', bg: 'rgba(20,184,166,0.14)', color: '#0d9488' },
]

const moments = ref<MomentFeedItemVo[]>([])
const momentsLoading = ref(false)
const coverUrlByOssId = ref<Record<string, string>>({})

const cleaners = ref<CleanerBriefVo[]>([])
const cleanersLoading = ref(false)
const cleanerAvatarByOssId = ref<Record<string, string>>({})

function fmtRating(v: unknown): string {
  const n = Number(v)
  if (!Number.isFinite(n) || n <= 0) return '5.0'
  return n.toFixed(1)
}

function cleanerAvatarOssId(c: CleanerBriefVo): string | undefined {
  const a = c.avatar
  if (typeof a === 'string' && /^\d+$/.test(a.trim())) return a.trim()
  if (typeof a === 'number' && Number.isFinite(a) && a > 0) return String(Math.trunc(a))
  return undefined
}

function cleanerAvatarUrl(c: CleanerBriefVo): string | undefined {
  const oid = cleanerAvatarOssId(c)
  if (oid && cleanerAvatarByOssId.value[oid]) return cleanerAvatarByOssId.value[oid]
  const a = c.avatar
  if (typeof a === 'string' && a.trim()) {
    const s = a.trim()
    if (s.startsWith('http://') || s.startsWith('https://') || s.startsWith('data:')) return s
    const base = AppConfig.baseUrl.replace(/\/$/, '')
    return `${base}${s.startsWith('/') ? s : `/${s}`}`
  }
  return undefined
}

async function loadCleanerAvatarUrls(rows: CleanerBriefVo[]): Promise<void> {
  const ids: string[] = []
  for (const r of rows) {
    const oid = cleanerAvatarOssId(r)
    if (oid && !cleanerAvatarByOssId.value[oid]) ids.push(oid)
  }
  const uniq = Array.from(new Set(ids)).slice(0, 40)
  if (!uniq.length) return
  try {
    const map = await fetchOssIdToUrlMap(uniq)
    cleanerAvatarByOssId.value = { ...cleanerAvatarByOssId.value, ...map }
  } catch {
    /* ignore */
  }
}

async function loadCleaners(): Promise<void> {
  if (cleanersLoading.value) return
  cleanersLoading.value = true
  try {
    const list = await ApiClient.get<CleanerBriefVo[] | null | undefined>(ApiPaths.cleanerRecommend, { limit: 8 })
    const arr = Array.isArray(list) ? (list as CleanerBriefVo[]) : []
    cleaners.value = arr.slice(0, 8)
    void loadCleanerAvatarUrls(cleaners.value)
  } catch {
    cleaners.value = []
  } finally {
    cleanersLoading.value = false
  }
}

function requireAuth(): boolean {
  const t = StorageUtil.get<string>('ygm_token', '')
  if (typeof t === 'string' && t.trim()) return true
  uni.navigateTo({ url: '/pages/auth/login' })
  return false
}

function go(url: string): void {
  uni.switchTab({ url }).catch(() => {
    uni.navigateTo({ url }).catch(() => ToastUtil.info('页面尚未实现'))
  })
}

function pickLocation(): void {
  ToastUtil.info('定位待接入（可先用于筛选动态/喵洁士）')
}

function doSearch(): void {
  go('/pages/social/feed')
}

function openService(key: ServiceKey): void {
  if (key === 'find') {
    go('/pages/mjs/cleaner-list')
    return
  }
  if (key === 'mall') {
    go('/pages/mall/index')
    return
  }
  if (!requireAuth()) return
  const map: Record<Exclude<ServiceKey, 'find' | 'mall'>, number> = {
    litter: 1,
    feed: 2,
    play: 3,
  }
  StorageUtil.set(PREFILL_TYPE_KEY, map[key])
  uni.switchTab({ url: '/pages/order/book' })
}

function goBook(): void {
  if (!requireAuth()) return
  uni.switchTab({ url: '/pages/order/book' })
}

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

function normalizeUrl(u: string): string {
  if (u.startsWith('http://') || u.startsWith('https://') || u.startsWith('data:') || u.startsWith('blob:')) return u
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  const p = u.startsWith('/') ? u : `/${u}`
  return `${base}${p}`
}

function mediaUrls(row: MomentFeedItemVo): string[] {
  const urls = parseJsonList(row.mediaUrls)
  if (urls.length) return urls
  const ids = parseJsonList(row.mediaOssIds)
  return ids.map((id) => ApiPaths.resourceOssDownload(id))
}

function firstOssId(row: MomentFeedItemVo): string | undefined {
  const ids = parseJsonList(row.mediaOssIds)
  return ids.length ? ids[0] : undefined
}

function listCoverOssId(row: MomentFeedItemVo): string | undefined {
  if (row.contentType === 2) {
    const c = typeof row.coverOssId === 'string' ? row.coverOssId.trim() : ''
    if (c) return c
  }
  return firstOssId(row)
}

function firstMedia(row: MomentFeedItemVo): string | undefined {
  const arr = mediaUrls(row)
  return arr.length ? normalizeUrl(arr[0]) : undefined
}

function coverUrl(row: MomentFeedItemVo): string | undefined {
  const id = listCoverOssId(row)
  if (id && coverUrlByOssId.value[id]) return coverUrlByOssId.value[id]
  const fm = firstMedia(row)
  return fm ? normalizeUrl(fm) : undefined
}

function brief(v: unknown): string {
  const s = str(v).trim()
  if (!s || s === '—') return '分享动态'
  return s.length > 40 ? `${s.slice(0, 40)}…` : s
}

function goMomentDetail(m: MomentFeedItemVo): void {
  const mid = m.id
  if (mid === undefined || mid === null || mid === '') return
  uni.navigateTo({ url: `/pages/social/detail?id=${encodeURIComponent(String(mid))}` })
}

async function loadCoverUrls(rows: MomentFeedItemVo[]): Promise<void> {
  const ids: string[] = []
  for (const r of rows) {
    const id = listCoverOssId(r)
    if (id && !coverUrlByOssId.value[id]) ids.push(id)
  }
  const uniq = Array.from(new Set(ids)).slice(0, 24)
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
    /* 封面失败不阻塞首页 */
  }
}

async function loadMoments(): Promise<void> {
  if (momentsLoading.value) return
  momentsLoading.value = true
  try {
    const data = await fetchMomentsFeed(1, 10)
    const rec = Array.isArray(data?.records) ? (data!.records as MomentFeedItemVo[]) : []
    moments.value = rec.slice(0, 6)
    void loadCoverUrls(moments.value)
  } catch {
    moments.value = []
  } finally {
    momentsLoading.value = false
  }
}
</script>

<style lang="scss" scoped>
.page-scroll {
  max-height: 100vh;
  box-sizing: border-box;
}

.scroll-pad {
  height: calc(140rpx + env(safe-area-inset-bottom));
}

/* ---------- 顶部氛围 ---------- */
.hero-atmos {
  padding: 8rpx 24rpx 0;
  margin-bottom: 8rpx;
}

.hero-card {
  position: relative;
  border-radius: 40rpx;
  padding: 36rpx 28rpx 32rpx;
  overflow: hidden;
  background: linear-gradient(
    145deg,
    rgba(217, 119, 87, 0.14) 0%,
    rgba(217, 119, 87, 0.05) 42%,
    transparent 72%
  );
  border: 1rpx solid rgba(217, 119, 87, 0.18);
  box-shadow:
    0 20rpx 48rpx var(--ygm-shadow),
    inset 0 1rpx 0 rgba(255, 255, 255, 0.55);
}

.hero-card::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  pointer-events: none;
  background: radial-gradient(120% 80% at 100% 0%, rgba(255, 255, 255, 0.35) 0%, transparent 55%);
  opacity: 0.9;
}

.hero-top {
  position: relative;
  z-index: 1;
  margin-bottom: 28rpx;
}

.brand {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
  margin-bottom: 20rpx;
}

.brand-badge {
  align-self: flex-start;
  padding: 6rpx 18rpx;
  border-radius: 999rpx;
  font-size: 22rpx;
  font-weight: 800;
  color: var(--ygm-primary);
  background: var(--ygm-bg-elevated);
  border: 1rpx solid rgba(217, 119, 87, 0.28);
}

.brand-line {
  font-size: 24rpx;
  color: var(--ygm-text-secondary);
  letter-spacing: 0.04em;
}

.greeting {
  display: block;
  font-size: 44rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
  line-height: 1.2;
  letter-spacing: -0.02em;
}

.greeting-sub {
  display: block;
  margin-top: 10rpx;
  font-size: var(--ygm-font-caption);
  color: var(--ygm-text-muted);
  line-height: 1.45;
}

.meta-row {
  position: relative;
  z-index: 1;
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-bottom: 24rpx;
}

.meta-chip {
  display: flex;
  align-items: center;
  gap: 10rpx;
  padding: 12rpx 18rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.72);
  border: 1rpx solid var(--ygm-border);
  backdrop-filter: blur(8px);
}

.meta-chip--dim {
  opacity: 0.92;
}

.meta-chip--hit {
  opacity: 0.88;
  transform: scale(0.99);
}

.meta-chip-t {
  font-size: 24rpx;
  font-weight: 600;
  color: var(--ygm-text-primary);
  max-width: 280rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta-chip-t--muted {
  font-weight: 500;
  color: var(--ygm-text-secondary);
}

.search-elevated {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: stretch;
  gap: 16rpx;
  padding: 14rpx 14rpx 14rpx 18rpx;
  border-radius: 28rpx;
  background: var(--ygm-bg-card);
  border: 1rpx solid rgba(231, 229, 228, 0.95);
  box-shadow:
    0 16rpx 40rpx rgba(28, 25, 23, 0.08),
    inset 0 1rpx 0 rgba(255, 255, 255, 0.9);
}

.search-inner {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.search-input {
  flex: 1;
}

.search-go {
  align-self: center;
  padding: 16rpx 28rpx;
  border-radius: 20rpx;
  background: linear-gradient(145deg, var(--ygm-primary), #c2410c);
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-go--hit {
  opacity: 0.92;
}

.search-go-t {
  font-size: 26rpx;
  font-weight: 800;
  color: #fffaf5;
}

/* ---------- 分层内容区 ---------- */
.layer {
  margin: 0 24rpx 28rpx;
  padding: 28rpx 24rpx 32rpx;
  border-radius: 36rpx;
  background: var(--ygm-bg-card);
  border: 1rpx solid var(--ygm-border);
  box-shadow: 0 12rpx 36rpx var(--ygm-shadow);
}

.layer--moments {
  background: linear-gradient(180deg, var(--ygm-bg-card) 0%, rgba(250, 249, 246, 0.96) 100%);
}

.layer-head {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.layer-head--row {
  align-items: center;
  justify-content: space-between;
}

.layer-head-left {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  flex: 1;
  min-width: 0;
}

.layer-accent {
  width: 8rpx;
  min-height: 72rpx;
  border-radius: 999rpx;
  background: linear-gradient(180deg, var(--ygm-primary), rgba(217, 119, 87, 0.35));
  flex-shrink: 0;
  margin-top: 4rpx;
}

.layer-accent--alt {
  background: linear-gradient(180deg, #e8a55f, rgba(232, 165, 95, 0.35));
}

.layer-titles {
  flex: 1;
  min-width: 0;
}

.layer-title {
  display: block;
  font-size: 34rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
  letter-spacing: -0.02em;
}

.layer-sub {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: var(--ygm-text-muted);
  line-height: 1.45;
}

.more-pill {
  display: flex;
  align-items: center;
  gap: 4rpx;
  padding: 10rpx 18rpx 10rpx 20rpx;
  border-radius: 999rpx;
  background: var(--ygm-bg-elevated);
  border: 1rpx solid var(--ygm-border);
  flex-shrink: 0;
}

.more-pill--hit {
  opacity: 0.9;
}

.more-pill-t {
  font-size: 24rpx;
  font-weight: 700;
  color: var(--ygm-text-secondary);
}

/* ---------- 服务网格 ---------- */
.svc-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16rpx;
}

.svc-tile {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 20rpx 18rpx 20rpx 18rpx;
  border-radius: 28rpx;
  background: var(--ygm-bg-page);
  border: 1rpx solid rgba(231, 229, 228, 0.9);
  box-shadow: inset 0 1rpx 0 rgba(255, 255, 255, 0.65);
  min-width: 0;
}

.svc-tile--hit {
  transform: translateY(2rpx);
  opacity: 0.96;
}

.svc-tile--0 {
  border-left: 6rpx solid rgba(217, 119, 87, 0.55);
}
.svc-tile--1 {
  border-left: 6rpx solid rgba(201, 122, 46, 0.55);
}
.svc-tile--2 {
  border-left: 6rpx solid rgba(232, 165, 95, 0.65);
}
.svc-tile--3 {
  border-left: 6rpx solid rgba(107, 100, 92, 0.45);
}

.svc-ico {
  width: 84rpx;
  height: 84rpx;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border: 1rpx solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 8rpx 20rpx rgba(28, 25, 23, 0.06);
}

.svc-copy {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.svc-title {
  font-size: 28rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.svc-sub {
  font-size: 22rpx;
  color: var(--ygm-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 箭头移除：空间让给文案 */

/* ---------- 猫洁士推荐 ---------- */
.cleaner-scroll {
  width: 100%;
  margin: 0 -8rpx;
}

.cleaner-row {
  display: flex;
  gap: 16rpx;
  padding: 4rpx 8rpx 8rpx;
}

.cleaner-card {
  width: 320rpx;
  flex-shrink: 0;
  border-radius: 28rpx;
  padding: 18rpx 18rpx;
  background: var(--ygm-bg-card);
  border: 1rpx solid var(--ygm-border);
  box-shadow: 0 12rpx 32rpx rgba(28, 25, 23, 0.07);
}

.cleaner-card--hit {
  opacity: 0.95;
  transform: translateY(2rpx);
}

.cleaner-top {
  display: flex;
  align-items: center;
  gap: 14rpx;
}

.cleaner-avatar {
  width: 88rpx;
  height: 88rpx;
  border-radius: 999rpx;
  overflow: hidden;
  background: var(--ygm-bg-elevated);
  border: 1rpx solid var(--ygm-border);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.cleaner-avatar-img {
  width: 100%;
  height: 100%;
  display: block;
}

.cleaner-meta {
  flex: 1;
  min-width: 0;
}

.cleaner-name {
  display: block;
  font-size: 28rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cleaner-sub {
  display: block;
  margin-top: 6rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ---------- 动态横滑 ---------- */
.mom-scroll {
  width: 100%;
  margin: 0 -8rpx;
}

.mom-row {
  display: flex;
  gap: 20rpx;
  padding: 4rpx 8rpx 8rpx;
}

.mom-card {
  width: 300rpx;
  flex-shrink: 0;
  border-radius: 28rpx;
  overflow: hidden;
  background: var(--ygm-bg-card);
  border: 1rpx solid var(--ygm-border);
  box-shadow: 0 12rpx 32rpx rgba(28, 25, 23, 0.07);
}

.mom-card--hit {
  opacity: 0.95;
  transform: translateY(2rpx);
}

.mom-cover {
  position: relative;
  height: 200rpx;
  background: linear-gradient(135deg, rgba(217, 119, 87, 0.12), rgba(107, 100, 92, 0.08));
}

.mom-cover-img {
  width: 100%;
  height: 100%;
  display: block;
}

.mom-cover-ph {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
}

.mom-cover-ph-t {
  font-size: 22rpx;
  color: var(--ygm-text-muted);
}

.mom-like-badge {
  position: absolute;
  top: 12rpx;
  right: 12rpx;
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: rgba(217, 119, 87, 0.92);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.12);
}

.mom-body {
  padding: 18rpx 18rpx 20rpx;
}

.mom-user {
  display: block;
  font-size: 24rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
  margin-bottom: 8rpx;
}

.mom-text {
  display: block;
  font-size: 24rpx;
  color: var(--ygm-text-secondary);
  line-height: 1.45;
  height: 72rpx;
  overflow: hidden;
}

.mom-stats {
  display: flex;
  align-items: center;
  margin-top: 12rpx;
  gap: 8rpx;
}

.mom-stat {
  font-size: 22rpx;
  color: var(--ygm-text-muted);
}

.mom-dot {
  font-size: 22rpx;
  color: var(--ygm-border);
}

.mom-skel {
  display: flex;
  gap: 16rpx;
  padding: 4rpx 0 8rpx;
}

.skel-card {
  width: 300rpx;
  height: 340rpx;
  border-radius: 28rpx;
  background: linear-gradient(
    90deg,
    rgba(231, 229, 228, 0.55) 0%,
    rgba(250, 249, 246, 0.9) 50%,
    rgba(231, 229, 228, 0.55) 100%
  );
  background-size: 200% 100%;
  animation: skel 1.2s ease-in-out infinite;
}

@keyframes skel {
  0% {
    background-position: 100% 0;
  }
  100% {
    background-position: -100% 0;
  }
}

.mom-empty {
  padding: 40rpx 12rpx;
  text-align: center;
  font-size: 26rpx;
}

/* ---------- FAB ---------- */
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
  box-shadow:
    0 16rpx 40rpx rgba(217, 119, 87, 0.38),
    inset 0 2rpx 0 rgba(255, 255, 255, 0.25);
  z-index: 50;
}

.fab--hit {
  transform: scale(0.96);
  opacity: 0.95;
}
</style>

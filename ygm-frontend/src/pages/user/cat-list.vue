<template>
  <YgmPageShell>
    <view class="page-head ygm-section">
      <view class="head-row">
        <text class="ygm-section-title">我的猫咪</text>
        <view class="add-entry" hover-class="add-entry--active" @click="goCreate">
          <uni-icons type="plusempty" :size="20" :color="iconPrimary" />
          <text class="add-entry-text">新增</text>
        </view>
      </view>

      <YgmEmptyState
        v-if="errorMsg"
        variant="error"
        title="加载失败"
        :description="errorMsg"
        show-retry
        @retry="load"
      />
      <view v-else-if="loading" class="ygm-card state-card">
        <text class="ygm-text-muted">加载中…</text>
      </view>
      <YgmEmptyState
        v-else-if="!items.length"
        variant="empty"
        title="还没有猫咪档案"
        description="点右上角「新增」添加一只喵"
        show-retry
        retry-text="刷新"
        @retry="load"
      />
      <view v-else class="card-grid">
        <view
          v-for="row in items"
          :key="String(row.id)"
          class="cat-card ygm-card"
          hover-class="cat-card--active"
          @click="openDetail(row)"
        >
          <image v-if="coverOf(row)" class="cat-card-img" :src="coverOf(row)" mode="aspectFill" />
          <view v-else class="cat-card-ph">
            <uni-icons type="image-filled" :size="44" :color="iconMuted" />
          </view>
          <view class="cat-card-body">
            <text class="cat-card-name">{{ titleOf(row) }}</text>
            <text class="cat-card-sub">{{ noteOf(row) }}</text>
          </view>
        </view>
      </view>
    </view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import { AppConfig } from '@/constants/config'
import type { CatProfileListItemVo } from '@/types/domain'
import { ThemeUtil, themeRef } from '@/utils/theme'

const loading = ref(true)
const errorMsg = ref('')
const items = ref<CatProfileListItemVo[]>([])

const iconMuted = computed(() => {
  const t = themeRef.value
  return t === 'dark' ? '#a1a1aa' : t === 'cream-yellow' ? '#8a7a62' : '#78716c'
})

const iconPrimary = computed(() => {
  const t = themeRef.value
  return t === 'dark' ? '#e8a55f' : t === 'cream-yellow' ? '#c97a2e' : '#d97757'
})

function titleOf(row: CatProfileListItemVo): string {
  const n = row.catName
  return typeof n === 'string' && n.length > 0 ? n : `档案 #${row.id ?? ''}`
}

function noteOf(row: CatProfileListItemVo): string {
  const parts: string[] = []
  if (row.catNo) parts.push(String(row.catNo))
  if (row.breed) parts.push(String(row.breed))
  return parts.join(' · ') || '点击查看详情'
}

function coverOf(row: CatProfileListItemVo): string {
  if (row.avatar && String(row.avatar).length > 0) return String(row.avatar)
  const oid = row.avatarOssId
  if (oid !== undefined && oid !== null && String(oid).length > 0) {
    const base = AppConfig.baseUrl.replace(/\/$/, '')
    const p = ApiPaths.resourceOssDownload(oid)
    return `${base}${p.startsWith('/') ? p : `/${p}`}`
  }
  return ''
}

function openDetail(row: CatProfileListItemVo): void {
  if (row.id == null) return
  uni.navigateTo({ url: `/pages/user/cat-detail?id=${row.id}` })
}

function goCreate(): void {
  uni.navigateTo({ url: '/pages/user/cat-create' })
}

async function load(): Promise<void> {
  errorMsg.value = ''
  loading.value = true
  try {
    const data = await ApiClient.get<unknown>(ApiPaths.catProfiles)
    const list = Array.isArray(data) ? data : []
    items.value = list as CatProfileListItemVo[]
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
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
.page-head {
  padding-bottom: 24rpx;
}

.head-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24rpx;
}

.add-entry {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 24rpx;
  border-radius: 999rpx;
  background: rgba(217, 119, 87, 0.12);
  border: 1rpx solid rgba(217, 119, 87, 0.28);
}

.add-entry--active {
  opacity: 0.88;
}

.add-entry-text {
  font-size: var(--ygm-font-caption);
  font-weight: 700;
  color: var(--ygm-primary);
}

.state-card {
  padding: 28rpx;
}

.card-grid {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.cat-card {
  display: flex;
  flex-direction: row;
  overflow: hidden;
  padding: 0;
  border-radius: var(--ygm-radius-card);
}

.cat-card--active {
  opacity: 0.92;
}

.cat-card-img {
  width: 200rpx;
  height: 200rpx;
  flex-shrink: 0;
  background: var(--ygm-bg-elevated);
}

.cat-card-ph {
  width: 200rpx;
  height: 200rpx;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--ygm-bg-elevated);
}

.cat-card-body {
  flex: 1;
  padding: 24rpx 28rpx;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 12rpx;
  min-width: 0;
}

.cat-card-name {
  font-size: var(--ygm-font-body);
  font-weight: 700;
  color: var(--ygm-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cat-card-sub {
  font-size: var(--ygm-font-caption);
  color: var(--ygm-text-muted);
  line-height: 1.45;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
</style>

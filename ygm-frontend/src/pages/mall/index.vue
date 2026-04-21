<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll">
      <view class="ygm-section">
        <text class="ygm-section-title">猫咪商城</text>
        <text class="sub ygm-text-muted">上架商品来自服务端；点击进入详情加入购物车。</text>
      </view>
      <YgmEmptyState
        v-if="err"
        variant="error"
        title="加载失败"
        :description="err"
        show-retry
        @retry="load"
      />
      <view v-else-if="loading" class="ygm-card"><text class="ygm-text-muted">加载中…</text></view>
      <view v-else-if="!rows.length" class="ygm-card"><text class="ygm-text-muted">暂无商品</text></view>
      <view v-else class="grid">
        <view
          v-for="p in rows"
          :key="String(p.id)"
          class="tile ygm-card"
          hover-class="tile--hit"
          @click="openDetail(p.id)"
        >
          <image v-if="img(p.mainImage)" class="tile-img" :src="img(p.mainImage)!" mode="aspectFill" />
          <view v-else class="tile-ph"><text class="ygm-text-muted">图</text></view>
          <text class="tile-t">{{ str(p.productName) }}</text>
          <text class="tile-p">¥{{ money(p.salePrice) }}</text>
        </view>
      </view>
      <view class="ygm-section foot">
        <view class="cart-entry" hover-class="cart-entry--hit" @click="goCart">
          <uni-icons type="shop" :size="22" color="var(--ygm-primary)" />
          <text class="cart-entry-t">购物车</text>
        </view>
      </view>
    </scroll-view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import YgmEmptyState from '@/components/YgmEmptyState.vue'
import { AppConfig } from '@/constants/config'
import { ThemeUtil } from '@/utils/theme'
type Row = Record<string, unknown>

const loading = ref(true)
const err = ref('')
const rows = ref<Row[]>([])

function str(v: unknown): string {
  if (v == null) return '—'
  return String(v)
}

function money(v: unknown): string {
  const n = Number(v)
  return Number.isFinite(n) ? n.toFixed(2) : '—'
}

function img(u: unknown): string | null {
  if (typeof u !== 'string' || !u.trim()) return null
  const s = u.trim()
  if (s.startsWith('http://') || s.startsWith('https://')) return s
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  return `${base}${s.startsWith('/') ? s : `/${s}`}`
}

async function load(): Promise<void> {
  err.value = ''
  loading.value = true
  try {
    const data = await ApiClient.get<Row[] | null | undefined>(ApiPaths.mallProducts)
    rows.value = Array.isArray(data) ? data : []
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败'
    rows.value = []
  } finally {
    loading.value = false
  }
}

function openDetail(id: unknown): void {
  if (id == null) return
  uni.navigateTo({ url: `/pages/mall/detail?id=${id}` })
}

function goCart(): void {
  uni.navigateTo({ url: '/pages/mall/cart' })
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
.sub {
  display: block;
  margin-bottom: 16rpx;
  font-size: 24rpx;
}
.grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
  padding: 0 8rpx 24rpx;
}
.tile {
  width: calc(50% - 10rpx);
  box-sizing: border-box;
  padding: 16rpx;
  border-radius: 20rpx;
}
.tile--hit {
  opacity: 0.94;
}
.tile-img {
  width: 100%;
  height: 220rpx;
  border-radius: 16rpx;
  background: var(--ygm-bg-elevated);
}
.tile-ph {
  height: 220rpx;
  border-radius: 16rpx;
  background: var(--ygm-bg-elevated);
  display: flex;
  align-items: center;
  justify-content: center;
}
.tile-t {
  display: block;
  margin-top: 12rpx;
  font-size: 28rpx;
  font-weight: 700;
  color: var(--ygm-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.tile-p {
  display: block;
  margin-top: 8rpx;
  font-size: 26rpx;
  color: var(--ygm-primary);
  font-weight: 800;
}
.foot {
  padding-bottom: 48rpx;
}
.cart-entry {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 22rpx;
  border-radius: 20rpx;
  border: 1rpx solid var(--ygm-border);
  background: var(--ygm-bg-card);
}
.cart-entry--hit {
  opacity: 0.92;
}
.cart-entry-t {
  font-size: 28rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}
</style>

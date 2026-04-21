<template>
  <YgmPageShell>
    <view class="ygm-section">
      <text class="ygm-section-title">我的订单</text>
      <YgmEmptyState
        v-if="loadError"
        variant="error"
        title="加载失败"
        :description="loadError"
        show-retry
        @retry="loadList"
      />
      <view v-else-if="loading" class="ygm-card">
        <text class="ygm-text-muted">加载中…</text>
      </view>
      <YgmEmptyState
        v-else-if="!rows.length"
        variant="empty"
        title="暂无订单"
        description="可从下方入口预约服务。"
      />
      <view v-else class="list">
        <view
          v-for="r in rows"
          :key="str(r.id)"
          class="ygm-card order-row"
          hover-class="order-row--hit"
          @click="openDetail(r)"
        >
          <view class="order-top">
            <text class="order-no">订单号 {{ str(r.orderNo) }}</text>
            <text class="order-st">{{ statusText(r.status) }}</text>
          </view>
          <text class="order-sub ygm-text-muted"
            >{{ orderTypeLabel(r.orderType) }} · {{ timeRange(r) }} · {{ addressOneLine(r) }} · 实付
            {{ money(r.payAmount) }}</text
          >
        </view>
      </view>
      <view class="ygm-card actions-card">
        <view class="actions">
          <button type="button" class="ygm-btn ygm-btn--primary ygm-btn--block" @click="goBook">去预约</button>
          <button type="button" class="ygm-btn ygm-btn--default ygm-btn--block" @click="goCreate">联调：旧版创建页</button>
          <button
            v-if="lastOrderId != null"
            type="button"
            class="ygm-btn ygm-btn--default ygm-btn--block"
            @click="goDetailLast"
          >
            最近本地缓存 #{{ lastOrderId }}
          </button>
        </view>
      </view>
    </view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import YgmEmptyState from '@/components/YgmEmptyState.vue'
import { orderStatusLabel, orderTypeLabel } from '@/constants/orderUi'
import { StorageUtil } from '@/utils/storage'
import { ThemeUtil } from '@/utils/theme'
import { formatOrderAddressLine, parseOrderAddressRecord } from '@/utils/orderDisplay'

type OrderRow = Record<string, unknown>

const LAST_ORDER_KEY = 'ygm_last_order_id'
const lastOrderId = ref<number | null>(null)
const loading = ref(true)
const loadError = ref('')
const rows = ref<OrderRow[]>([])

function str(v: unknown): string {
  if (v === null || v === undefined) return '—'
  if (typeof v === 'string') return v.length ? v : '—'
  return String(v)
}

function money(n: unknown): string {
  const v = Number(n)
  if (!Number.isFinite(v)) return '—'
  return `¥${v.toFixed(2)}`
}

function statusText(s: unknown): string {
  return orderStatusLabel(s)
}

function timeRange(r: OrderRow): string {
  const st = str(r.serviceStartTime)
  const et = str(r.serviceEndTime)
  if (st === '—' && et === '—') return '—'
  if (st === '—') return et
  if (et === '—') return st
  return `${st} ~ ${et}`
}

function addressOneLine(r: OrderRow): string {
  const rec = parseOrderAddressRecord(r.addressInfo)
  if (rec) {
    return formatOrderAddressLine(rec)
  }
  const id = r.addressId
  if (id !== null && id !== undefined && String(id).trim() !== '') {
    return `地址 #${id}`
  }
  return '—'
}

function refreshLast(): void {
  const v = StorageUtil.get<number>(LAST_ORDER_KEY)
  lastOrderId.value = typeof v === 'number' && Number.isFinite(v) ? v : null
}

async function loadList(): Promise<void> {
  loadError.value = ''
  loading.value = true
  try {
    const data = await ApiClient.get<unknown>(ApiPaths.orderMine)
    const list = Array.isArray(data) ? data : []
    rows.value = list.filter((x): x is OrderRow => x !== null && typeof x === 'object')
  } catch (e) {
    loadError.value = e instanceof Error ? e.message : '加载失败'
    rows.value = []
  } finally {
    loading.value = false
  }
}

function openDetail(r: OrderRow): void {
  const id = r.id
  const n = typeof id === 'number' ? id : typeof id === 'string' ? Number.parseInt(id, 10) : Number.NaN
  if (!Number.isFinite(n)) return
  uni.navigateTo({ url: `/pages/order/detail?id=${n}` })
}

function goBook(): void {
  uni.switchTab({ url: '/pages/order/book' })
}

function goCreate(): void {
  uni.navigateTo({ url: '/pages/order/create' })
}

function goDetailLast(): void {
  if (lastOrderId.value == null) return
  uni.navigateTo({ url: `/pages/order/detail?id=${lastOrderId.value}` })
}

onShow(() => {
  ThemeUtil.refreshNavigationBar()
  refreshLast()
  void loadList()
})
</script>

<style lang="scss" scoped>
.list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.order-row {
  padding: 24rpx 28rpx;
}

.order-row--hit {
  opacity: 0.92;
}

.order-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.order-no {
  font-size: 28rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-st {
  font-size: 22rpx;
  font-weight: 700;
  color: var(--ygm-primary);
  flex-shrink: 0;
}

.order-sub {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  line-height: 1.45;
}

.actions-card {
  margin-top: 28rpx;
}

.actions {
  margin-top: var(--ygm-space-block);
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}
</style>

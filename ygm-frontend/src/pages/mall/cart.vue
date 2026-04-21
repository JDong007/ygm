<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll">
      <view class="ygm-section">
        <text class="ygm-section-title">购物车</text>
        <view class="charity-banner">
          <text class="charity-t">{{ charityHintCheckout }}</text>
        </view>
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
      <view v-else-if="!lines.length" class="ygm-card"><text class="ygm-text-muted">购物车是空的</text></view>
      <view v-else class="lines">
        <view v-for="r in lines" :key="String(r.cartId ?? r.skuId)" class="line ygm-card">
          <image v-if="lineImg(r)" class="line-img" :src="lineImg(r)!" mode="aspectFill" />
          <view class="line-body">
            <text class="line-t">{{ str(r.productName) }} · {{ str(r.skuName) }}</text>
            <text class="line-p">¥{{ money(r.unitPrice) }} × {{ str(r.quantity) }}</text>
            <view class="line-del" @click="removeLine(r)">
              <text class="line-del-t">删除</text>
            </view>
          </view>
        </view>
      </view>
      <view v-if="lines.length" class="ygm-section foot">
        <view class="sum">
          <text class="sum-k">合计（参考）</text>
          <text class="sum-v">¥{{ sumText }}</text>
        </view>
        <button
          type="button"
          class="ygm-btn ygm-btn--primary ygm-btn--block"
          :loading="submitting"
          :disabled="submitting"
          @click="checkout"
        >
          结算下单
        </button>
      </view>
    </scroll-view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import { resolveMallCharityHint } from '@/utils/mallCharityHint'
import YgmEmptyState from '@/components/YgmEmptyState.vue'
import { AppConfig } from '@/constants/config'
import { ThemeUtil } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'

type Line = Record<string, unknown>

const loading = ref(true)
const err = ref('')
const lines = ref<Line[]>([])
const submitting = ref(false)

/** 结算页无订单对象时回退默认/环境变量文案；接口若扩展购物车说明字段可传入 resolve */
const charityHintCheckout = computed(() => resolveMallCharityHint(null))

function str(v: unknown): string {
  if (v == null) return '—'
  return String(v)
}

function money(v: unknown): string {
  const n = Number(v)
  return Number.isFinite(n) ? n.toFixed(2) : '—'
}

function lineImg(r: Line): string | null {
  const u = r.mainImage
  if (typeof u !== 'string' || !u.trim()) return null
  const s = u.trim()
  if (s.startsWith('http://') || s.startsWith('https://')) return s
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  return `${base}${s.startsWith('/') ? s : `/${s}`}`
}

const sumText = computed(() => {
  let t = 0
  for (const r of lines.value) {
    const p = Number(r.unitPrice)
    const q = Number(r.quantity)
    if (Number.isFinite(p) && Number.isFinite(q)) t += p * q
  }
  return t.toFixed(2)
})

async function load(): Promise<void> {
  err.value = ''
  loading.value = true
  try {
    const data = await ApiClient.get<Line[] | null | undefined>(ApiPaths.mallCart)
    lines.value = Array.isArray(data) ? data : []
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败'
    lines.value = []
  } finally {
    loading.value = false
  }
}

async function removeLine(r: Line): Promise<void> {
  const skuId = typeof r.skuId === 'number' ? r.skuId : Number(r.skuId)
  if (!Number.isFinite(skuId)) return
  try {
    await ApiClient.delete<void>(ApiPaths.mallCartItemBySku(skuId))
    ToastUtil.success('已删除')
    await load()
  } catch {
    /* ApiClient */
  }
}

async function checkout(): Promise<void> {
  if (!lines.value.length || submitting.value) return
  const bodyLines = lines.value
    .map((x) => ({
      skuId: Number(x.skuId),
      quantity: Number(x.quantity),
    }))
    .filter((x) => Number.isFinite(x.skuId) && x.skuId > 0 && Number.isFinite(x.quantity) && x.quantity > 0)
  if (!bodyLines.length) {
    ToastUtil.error('购物车数据无效')
    return
  }
  submitting.value = true
  try {
    const oid = await ApiClient.post<number | null>(ApiPaths.mallOrders, {
      addressId: null,
      lines: bodyLines,
    })
    if (oid != null && typeof oid === 'number') {
      ToastUtil.success('下单成功')
      uni.redirectTo({ url: `/pages/mall/order-detail?id=${oid}` })
    }
  } catch {
    /* 错误已由 ApiClient / HttpUtil 统一 toast */
  } finally {
    submitting.value = false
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
  padding-bottom: 40rpx;
}
.charity-banner {
  margin-top: 12rpx;
  padding: 20rpx;
  border-radius: 16rpx;
  background: rgba(217, 119, 87, 0.08);
  border: 1rpx solid rgba(217, 119, 87, 0.2);
}
.charity-t {
  font-size: 24rpx;
  color: var(--ygm-text);
  line-height: 1.5;
}
.lines {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  padding: 0 8rpx;
}
.line {
  display: flex;
  gap: 16rpx;
  padding: 16rpx;
}
.line-img {
  width: 160rpx;
  height: 160rpx;
  border-radius: 16rpx;
  flex-shrink: 0;
  background: var(--ygm-bg-elevated);
}
.line-body {
  flex: 1;
  min-width: 0;
}
.line-t {
  font-size: 28rpx;
  font-weight: 700;
  color: var(--ygm-text-primary);
  line-height: 1.4;
}
.line-p {
  display: block;
  margin-top: 8rpx;
  font-size: 26rpx;
  color: var(--ygm-text-muted);
}
.line-del {
  margin-top: 12rpx;
}
.line-del-t {
  font-size: 24rpx;
  color: #dc2626;
}
.sum {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}
.sum-k {
  font-size: 28rpx;
}
.sum-v {
  font-size: 32rpx;
  font-weight: 900;
  color: var(--ygm-primary);
}
.foot {
  padding-bottom: 48rpx;
}
</style>

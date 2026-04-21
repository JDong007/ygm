<template>
  <YgmPageShell>
    <view v-if="err" class="ygm-section">
      <YgmEmptyState variant="error" title="加载失败" :description="err" show-retry @retry="load" />
    </view>
    <scroll-view v-else-if="row" scroll-y class="scroll">
      <view class="hero">
        <text class="no">订单 {{ str(row.orderNo) }}</text>
        <text class="amt">¥{{ money(row.totalAmount) }}</text>
        <text class="st">{{ orderStatusText }}</text>
      </view>
      <view class="ygm-section">
        <text class="ygm-section-title">公益配捐</text>
        <view class="charity-card">
          <text class="charity-amt">本单配捐 ¥{{ money(row.charityAmount) }}</text>
          <text class="charity-hint">{{ charityHintText }}</text>
        </view>
      </view>
      <view class="ygm-section">
        <text class="ygm-section-title">商品明细</text>
        <view v-for="(it, idx) in itemRows" :key="idx" class="row-line ygm-card">
          <text class="it-n">{{ str(it.productName) }}</text>
          <text class="it-p"
            >¥{{ money(it.unitPrice) }} × {{ str(it.quantity) }} = ¥{{ money(it.subtotal) }}</text
          >
        </view>
      </view>
      <view v-if="showPay" class="bottom-bar">
        <view class="btn btn--primary" :class="{ 'btn--disabled': payLoading }" @click="onPay">
          <text class="btn-t">{{ payLoading ? '拉起支付…' : '去支付' }}</text>
        </view>
      </view>
    </scroll-view>
    <view v-else class="ygm-section"><text class="ygm-text-muted">加载中…</text></view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onLoad, onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import { resolveMallCharityHint } from '@/utils/mallCharityHint'
import type { PayPrepayResult } from '@/types/openapi'
import YgmEmptyState from '@/components/YgmEmptyState.vue'
import { WX_OPENID_STORAGE_KEY } from '@/utils/authSession'
import { StorageUtil } from '@/utils/storage'
import { ThemeUtil } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'
import { requestWechatMiniProgramPay } from '@/utils/wechatPay'

type Row = Record<string, unknown>
type Item = Record<string, unknown>

const id = ref<number | null>(null)
const err = ref('')
const row = ref<Row | null>(null)
const payLoading = ref(false)

const itemRows = computed((): Item[] => {
  const items = row.value?.items
  return Array.isArray(items) ? (items as Item[]) : []
})

const charityHintText = computed(() => resolveMallCharityHint(row.value))

const payStatusVal = computed(() => {
  const p = row.value?.payStatus
  if (typeof p === 'number') return p
  if (typeof p === 'string') return Number.parseInt(p, 10)
  return NaN
})

const isPaid = computed(() => payStatusVal.value === 1)

const showPay = computed(() => {
  const amt = Number(row.value?.totalAmount)
  if (!Number.isFinite(amt) || amt <= 0) return false
  return !isPaid.value
})

const orderStatusText = computed(() => {
  const s = row.value?.status
  const n = typeof s === 'number' ? s : typeof s === 'string' ? Number.parseInt(s, 10) : NaN
  if (!Number.isFinite(n)) return '—'
  const map: Record<number, string> = {
    0: '待支付',
    1: '待发货',
    2: '已发货',
    3: '已完成',
    4: '已关闭',
  }
  return map[n] ?? `状态(${n})`
})

function str(v: unknown): string {
  if (v == null) return '—'
  return String(v)
}

function money(v: unknown): string {
  const n = Number(v)
  return Number.isFinite(n) ? n.toFixed(2) : '0.00'
}

function isMpWeixin(): boolean {
  try {
    return uni.getSystemInfoSync().uniPlatform === 'mp-weixin'
  } catch {
    return false
  }
}

async function load(): Promise<void> {
  if (id.value == null) {
    err.value = '缺少订单 id'
    return
  }
  err.value = ''
  try {
    const data = await ApiClient.get<Row | null | undefined>(ApiPaths.mallOrderById(id.value))
    row.value = data && typeof data === 'object' ? data : null
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败'
    row.value = null
  }
}

async function onPay(): Promise<void> {
  if (id.value == null || payLoading.value) return
  if (!isMpWeixin()) {
    ToastUtil.info('请在微信小程序内完成支付')
    return
  }
  const wxOpenid = String(StorageUtil.get<string>(WX_OPENID_STORAGE_KEY) ?? '').trim()
  if (!wxOpenid) {
    ToastUtil.error('请使用微信登录后再发起支付')
    return
  }
  payLoading.value = true
  try {
    const prepay = await ApiClient.post<PayPrepayResult>(ApiPaths.mallOrderPayPrepay(id.value), {
      payWay: 1,
      wxOpenid,
    })
    if (prepay.payWay !== 1 || !prepay.wechatPayParams || typeof prepay.wechatPayParams !== 'object') {
      throw new Error('未返回微信支付参数')
    }
    await requestWechatMiniProgramPay(prepay.wechatPayParams)
    await load()
    ToastUtil.success('支付完成')
  } catch (e) {
    const msg = e instanceof Error ? e.message : '支付失败'
    if (!/cancel|取消/i.test(msg)) ToastUtil.error(msg)
  } finally {
    payLoading.value = false
  }
}

onLoad((q) => {
  const raw = q?.id
  const n = typeof raw === 'string' ? Number.parseInt(raw, 10) : Number.NaN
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
  padding-bottom: 160rpx;
}
.hero {
  padding: 40rpx 28rpx;
  background: linear-gradient(165deg, rgba(217, 119, 87, 0.15), transparent);
}
.no {
  display: block;
  font-size: 24rpx;
  color: var(--ygm-text-muted);
}
.amt {
  display: block;
  margin-top: 12rpx;
  font-size: 52rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
}
.st {
  display: block;
  margin-top: 8rpx;
  font-size: 26rpx;
  color: var(--ygm-text-secondary);
}
.charity-card {
  padding: 22rpx;
  border-radius: 20rpx;
  background: rgba(34, 197, 94, 0.08);
  border: 1rpx solid rgba(34, 197, 94, 0.25);
}
.charity-amt {
  display: block;
  font-size: 32rpx;
  font-weight: 900;
  color: #15803d;
}
.charity-hint {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: var(--ygm-text);
  line-height: 1.5;
}
.row-line {
  padding: 20rpx;
  margin-bottom: 12rpx;
}
.it-n {
  display: block;
  font-size: 28rpx;
  font-weight: 700;
}
.it-p {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: var(--ygm-text-muted);
}
.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
  background: var(--ygm-bg-page);
  border-top: 1rpx solid var(--ygm-border);
}
.btn {
  padding: 22rpx;
  border-radius: 24rpx;
  text-align: center;
}
.btn--primary {
  background: linear-gradient(145deg, var(--ygm-primary), #c2410c);
}
.btn--disabled {
  opacity: 0.55;
}
.btn-t {
  color: #fffaf5;
  font-size: 30rpx;
  font-weight: 800;
}
</style>

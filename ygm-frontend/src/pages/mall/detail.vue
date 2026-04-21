<template>
  <YgmPageShell>
    <scroll-view v-if="!err && detail" scroll-y class="scroll">
      <image v-if="heroImg" class="hero" :src="heroImg" mode="aspectFill" />
      <view class="ygm-section">
        <text class="title">{{ str(detail.productName) }}</text>
        <text class="price">¥{{ money(detail.salePrice) }}</text>
        <text v-if="detail.productDesc" class="desc">{{ str(detail.productDesc) }}</text>
      </view>
      <view class="ygm-section">
        <text class="ygm-section-title">规格</text>
        <view v-if="skuList.length" class="sku-list">
          <view
            v-for="s in skuList"
            :key="String(s.id)"
            class="sku-row"
            :class="{ on: pickSkuId === s.id }"
            @click="pickSkuId = num(s.id)"
          >
            <text>{{ str(s.skuName) }}</text>
            <text class="sku-p">¥{{ money(s.salePrice) }} · 库存 {{ str(s.stock) }}</text>
          </view>
        </view>
        <text v-else class="ygm-text-muted">暂无 SKU</text>
      </view>
      <view class="ygm-section row-qty">
        <text class="k">数量</text>
        <view class="qty-ctl">
          <view class="qty-btn" @click="bump(-1)">−</view>
          <text class="qty-val">{{ qty }}</text>
          <view class="qty-btn" @click="bump(1)">+</view>
        </view>
      </view>
      <view class="foot">
        <button
          type="button"
          class="ygm-btn ygm-btn--primary ygm-btn--block"
          :loading="adding"
          :disabled="!canAdd"
          @click="addCart"
        >
          加入购物车
        </button>
        <text class="hint ygm-text-muted">{{ MALL_CHARITY_HINT_STATIC }}</text>
      </view>
    </scroll-view>
    <view v-else-if="err" class="ygm-section">
      <YgmEmptyState variant="error" title="加载失败" :description="err" show-retry @retry="load" />
    </view>
    <view v-else class="ygm-section"><text class="ygm-text-muted">加载中…</text></view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import { MALL_CHARITY_HINT_STATIC } from '@/constants/mallUi'
import YgmEmptyState from '@/components/YgmEmptyState.vue'
import { AppConfig } from '@/constants/config'
import { ThemeUtil } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'

type D = Record<string, unknown>
type Sku = { id?: unknown; skuName?: unknown; salePrice?: unknown; stock?: unknown }

const id = ref<number | null>(null)
const detail = ref<D | null>(null)
const err = ref('')
const pickSkuId = ref<number | null>(null)
const qty = ref(1)
const adding = ref(false)

const skuList = computed((): Sku[] => {
  const skus = detail.value?.skus
  if (!Array.isArray(skus)) return []
  return skus.filter((x): x is Sku => x !== null && typeof x === 'object')
})

const maxQty = computed(() => {
  const s = skuList.value.find((x) => num(x.id) === pickSkuId.value)
  const st = s?.stock
  const n = typeof st === 'number' ? st : typeof st === 'string' ? Number.parseInt(st, 10) : 0
  return Number.isFinite(n) && n > 0 ? n : 999
})

const canAdd = computed(() => pickSkuId.value != null && pickSkuId.value > 0 && qty.value >= 1)

const heroImg = computed(() => {
  const u = detail.value?.mainImage
  if (typeof u !== 'string' || !u.trim()) return ''
  const s = u.trim()
  if (s.startsWith('http://') || s.startsWith('https://')) return s
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  return `${base}${s.startsWith('/') ? s : `/${s}`}`
})

function bump(d: number): void {
  const next = qty.value + d
  if (next < 1) return
  if (next > maxQty.value) {
    ToastUtil.info('已达库存上限')
    return
  }
  qty.value = next
}

function num(v: unknown): number | null {
  if (v === null || v === undefined) return null
  const n = typeof v === 'string' ? Number.parseInt(v, 10) : Number(v)
  return Number.isFinite(n) ? n : null
}

function str(v: unknown): string {
  if (v == null) return '—'
  return String(v)
}

function money(v: unknown): string {
  const n = Number(v)
  return Number.isFinite(n) ? n.toFixed(2) : '—'
}

async function load(): Promise<void> {
  if (id.value == null) {
    err.value = '缺少商品 id'
    return
  }
  err.value = ''
  detail.value = null
  try {
    const data = await ApiClient.get<D | null | undefined>(ApiPaths.mallProductById(id.value))
    detail.value = data && typeof data === 'object' ? data : null
    pickSkuId.value = null
    qty.value = 1
    const skus = detail.value?.skus
    if (Array.isArray(skus) && skus.length) {
      const first = skus[0] as Sku
      pickSkuId.value = num(first?.id)
    }
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败'
    detail.value = null
  }
}

async function addCart(): Promise<void> {
  if (!canAdd.value || pickSkuId.value == null) {
    ToastUtil.error('请选择规格与数量')
    return
  }
  adding.value = true
  try {
    await ApiClient.post<void>(ApiPaths.mallCartItems, {
      skuId: pickSkuId.value,
      quantity: qty.value,
    })
    ToastUtil.success('已加入购物车')
  } catch {
    /* ApiClient */
  } finally {
    adding.value = false
  }
}

onLoad((q) => {
  const raw = q?.id
  const n = typeof raw === 'string' ? Number.parseInt(raw, 10) : Number.NaN
  id.value = Number.isFinite(n) ? n : null
  ThemeUtil.refreshNavigationBar()
  void load()
})
</script>

<style lang="scss" scoped>
.scroll {
  max-height: 100vh;
  padding-bottom: 40rpx;
}
.hero {
  width: 100%;
  height: 420rpx;
  background: var(--ygm-bg-elevated);
}
.title {
  display: block;
  font-size: 36rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
}
.price {
  display: block;
  margin-top: 12rpx;
  font-size: 34rpx;
  font-weight: 900;
  color: var(--ygm-primary);
}
.desc {
  display: block;
  margin-top: 16rpx;
  font-size: 26rpx;
  color: var(--ygm-text);
  line-height: 1.55;
  white-space: pre-wrap;
}
.sku-list {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}
.sku-row {
  padding: 20rpx;
  border-radius: 16rpx;
  border: 2rpx solid var(--ygm-border);
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}
.sku-row.on {
  border-color: var(--ygm-primary);
  background: rgba(217, 119, 87, 0.06);
}
.sku-p {
  font-size: 24rpx;
  color: var(--ygm-text-muted);
}
.row-qty {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.k {
  font-size: 28rpx;
}
.foot {
  padding: 24rpx;
}
.hint {
  display: block;
  margin-top: 16rpx;
  font-size: 22rpx;
  line-height: 1.45;
}
.qty-ctl {
  display: flex;
  align-items: center;
  gap: 20rpx;
}
.qty-btn {
  width: 64rpx;
  height: 64rpx;
  border-radius: 12rpx;
  border: 1rpx solid var(--ygm-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  font-weight: 800;
}
.qty-val {
  min-width: 48rpx;
  text-align: center;
  font-size: 30rpx;
  font-weight: 800;
}
</style>

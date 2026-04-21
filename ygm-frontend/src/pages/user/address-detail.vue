<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll" :show-scrollbar="false">
      <view class="hero">
        <view class="hero-badge">地址</view>
        <text class="hero-title">服务地址详情</text>
        <text class="hero-sub">用于上门服务定位与联系</text>
      </view>

      <view class="card">
        <YgmEmptyState
          v-if="errorMsg"
          variant="error"
          title="加载失败"
          :description="errorMsg"
          show-retry
          @retry="load"
        />
        <view v-else-if="loading" class="state-card ygm-card">
          <text class="ygm-text-muted">加载中…</text>
        </view>
        <YgmEmptyState
          v-else-if="!detail"
          variant="empty"
          title="暂无数据"
          show-retry
          retry-text="重新加载"
          @retry="load"
        />
        <template v-else>
          <text class="section-title">联系人</text>
          <view class="ygm-card block">
            <view v-for="line in contactLines" :key="line.k" class="kv">
              <text class="k">{{ line.label }}</text>
              <text class="v">{{ line.v }}</text>
            </view>
          </view>

          <text class="section-title">门牌与区域</text>
          <view class="ygm-card block">
            <view v-for="line in addrLines" :key="line.k" class="kv">
              <text class="k">{{ line.label }}</text>
              <text class="v multiline">{{ line.v }}</text>
            </view>
          </view>

          <text class="section-title">备注与其它</text>
          <view class="ygm-card block">
            <view v-for="line in miscLines" :key="line.k" class="kv">
              <text class="k">{{ line.label }}</text>
              <text class="v multiline">{{ line.v }}</text>
            </view>
          </view>
        </template>
      </view>
    </scroll-view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import { ThemeUtil } from '@/utils/theme'

const loading = ref(true)
const errorMsg = ref('')
const detail = ref<Record<string, unknown> | null>(null)
const addrId = ref<number | null>(null)

type Line = { k: string; label: string; v: string }

const contactLines = ref<Line[]>([])
const addrLines = ref<Line[]>([])
const miscLines = ref<Line[]>([])

function str(v: unknown): string {
  if (v === null || v === undefined) return '—'
  if (typeof v === 'string') return v.length ? v : '—'
  return String(v)
}

function formatDefaultAddr(v: unknown): string {
  if (v === 1 || v === '1' || v === true) return '是（默认地址）'
  if (v === 0 || v === '0' || v === false) return '否'
  return str(v)
}

function buildLines(d: Record<string, unknown>): { c: Line[]; a: Line[]; m: Line[] } {
  const c: Line[] = [
    { k: 'contactName', label: '联系人', v: str(d.contactName) },
    { k: 'contactPhone', label: '电话', v: str(d.contactPhone) },
  ]
  const a: Line[] = [
    { k: 'province', label: '省', v: str(d.province) },
    { k: 'city', label: '市', v: str(d.city) },
    { k: 'district', label: '区', v: str(d.district) },
    { k: 'address', label: '详细地址', v: str(d.address) },
    { k: 'doorPwd', label: '门禁/门牌', v: str(d.doorPwd) },
    { k: 'houseType', label: '房屋类型', v: str(d.houseType) },
    { k: 'longitude', label: '经度', v: str(d.longitude) },
    { k: 'latitude', label: '纬度', v: str(d.latitude) },
  ]
  const m: Line[] = [
    { k: 'remark', label: '备注', v: str(d.remark) },
    { k: 'hasPet', label: '是否有宠', v: str(d.hasPet) },
    { k: 'petCount', label: '宠物数量', v: str(d.petCount) },
    { k: 'isDefault', label: '是否默认', v: formatDefaultAddr(d.isDefault) },
  ]
  return { c, a, m }
}

async function load(): Promise<void> {
  if (addrId.value == null) {
    errorMsg.value = '缺少地址 id'
    loading.value = false
    return
  }
  errorMsg.value = ''
  loading.value = true
  try {
    const data = await ApiClient.get<Record<string, unknown> | null | undefined>(
      ApiPaths.userAddressById(addrId.value)
    )
    if (!data || typeof data !== 'object') {
      detail.value = null
      contactLines.value = []
      addrLines.value = []
      miscLines.value = []
    } else {
      detail.value = data
      const { c, a, m } = buildLines(data)
      contactLines.value = c
      addrLines.value = a
      miscLines.value = m
    }
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
    detail.value = null
  } finally {
    loading.value = false
  }
}

onLoad((q) => {
  const raw = q?.id
  const n = typeof raw === 'string' ? Number.parseInt(raw, 10) : Number.NaN
  addrId.value = Number.isFinite(n) ? n : null
})

onShow(() => {
  ThemeUtil.refreshNavigationBar()
  void load()
})
</script>

<style lang="scss" scoped>
.scroll {
  max-height: 100vh;
  min-height: 100vh;
  background: var(--ygm-bg-page);
}

.hero {
  padding: 48rpx 40rpx 40rpx;
  background: linear-gradient(
    165deg,
    rgba(217, 119, 87, 0.16) 0%,
    rgba(217, 119, 87, 0.04) 50%,
    transparent 100%
  );
  border-bottom-left-radius: 36rpx;
  border-bottom-right-radius: 36rpx;
}

.hero-badge {
  display: inline-block;
  padding: 6rpx 20rpx;
  border-radius: 999rpx;
  font-size: 22rpx;
  font-weight: 700;
  color: var(--ygm-primary);
  background: rgba(217, 119, 87, 0.12);
  border: 1rpx solid rgba(217, 119, 87, 0.25);
  margin-bottom: 16rpx;
}

.hero-title {
  display: block;
  font-size: 44rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.hero-sub {
  display: block;
  margin-top: 10rpx;
  font-size: var(--ygm-font-caption);
  color: var(--ygm-text-muted);
  line-height: 1.45;
}

.card {
  margin: -20rpx 28rpx 48rpx;
  padding: 32rpx 28rpx 36rpx;
  background: var(--ygm-bg-card);
  border-radius: 28rpx;
  box-shadow: 0 16rpx 48rpx var(--ygm-shadow);
  border: 1rpx solid var(--ygm-border);
}

.state-card {
  padding: 28rpx;
}

.section-title {
  display: block;
  margin: 24rpx 0 16rpx;
  font-size: 28rpx;
  font-weight: 700;
  color: var(--ygm-text-primary);
}

.block {
  padding: 0 24rpx;
}

.kv {
  display: flex;
  padding: 18rpx 0;
  border-bottom: 1rpx solid var(--ygm-border);
  gap: 24rpx;
}

.kv:last-child {
  border-bottom: none;
}

.k {
  flex: 0 0 200rpx;
  color: var(--ygm-text-secondary);
  font-size: var(--ygm-font-sm);
}

.v {
  flex: 1;
  color: var(--ygm-text);
  font-size: var(--ygm-font-sm);
  word-break: break-word;
}

.v.multiline {
  white-space: pre-wrap;
}
</style>

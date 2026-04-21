<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll" :show-scrollbar="false">
      <view class="hero">
        <view class="badge">等级规则</view>
        <text class="title">喵洁士等级体系</text>
        <text class="sub">
          等级由接单数量决定。阈值来自运营配置（<text class="mono">mjs_level_thresholds</text>）。
        </text>
      </view>

      <view class="ygm-section">
        <YgmEmptyState
          v-if="errorMsg"
          variant="error"
          title="加载失败"
          :description="errorMsg"
          show-retry
          @retry="load"
        />
        <view v-else-if="loading" class="ygm-card">
          <text class="ygm-text-muted">加载中…</text>
        </view>

        <view v-else class="content">
          <view class="demo ygm-card">
            <text class="demo-title">快速试算</text>
            <text class="demo-sub ygm-text-muted">输入接单数，自动计算当前等级</text>
            <view class="demo-row">
              <uni-easyinput v-model="ordersInput" :inputBorder="false" placeholder="例如：42" />
              <view class="pill">
                <text class="pill-text">Lv{{ demoLevel.level }} · {{ demoLevel.name }}</text>
              </view>
            </view>
            <view class="demo-tip ygm-text-muted">
              {{ demoLevel.hint }}
            </view>
          </view>

          <view class="levels">
            <view v-for="lv in levels" :key="lv.level" class="lv ygm-card">
              <view class="lv-head">
                <view class="lv-badge">
                  <text class="lv-badge-text">Lv{{ lv.level }}</text>
                </view>
                <view class="lv-main">
                  <text class="lv-name">{{ lv.name }}</text>
                  <text class="lv-th ygm-text-muted">订单门槛：{{ lv.threshold }}+</text>
                </view>
              </view>

              <view class="bar">
                <view class="bar-fill" :style="{ width: lv.progressPct + '%' }" />
              </view>

              <view class="benefits">
                <text class="benefit-label ygm-text-muted">权益</text>
                <text class="benefit">{{ lv.benefit }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </scroll-view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import { ThemeUtil } from '@/utils/theme'

const loading = ref(true)
const errorMsg = ref('')
const raw = ref('')
const expanded = ref(false)
const ordersInput = ref('')

const displayText = computed(() => {
  const s = raw.value
  if (!s) return '（空）'
  try {
    const o = JSON.parse(s) as unknown
    return JSON.stringify(o, null, 2)
  } catch {
    return s
  }
})

const previewText = computed(() => {
  const t = displayText.value
  if (t.length <= 280) return t
  return `${t.slice(0, 280)}…`
})

function parseThresholds(s: string): number[] {
  const v = (s || '').trim()
  if (!v) return []
  try {
    const arr = JSON.parse(v) as unknown
    if (Array.isArray(arr)) {
      return arr.map((x) => Number(x)).filter((n) => Number.isFinite(n)).sort((a, b) => a - b)
    }
  } catch {
    // ignore
  }
  const m = v.match(/-?\d+/g) || []
  return m.map((x) => Number(x)).filter((n) => Number.isFinite(n)).sort((a, b) => a - b)
}

const docLevels = [
  { level: 1, name: '新手喵洁士', benefit: '基础接单' },
  { level: 2, name: '初级喵洁士', benefit: '优先推荐' },
  { level: 3, name: '中级喵洁士', benefit: '高额意外险' },
  { level: 4, name: '高级喵洁士', benefit: '高阶服务权益' },
  { level: 5, name: '金牌喵洁士', benefit: '定制工服' },
  { level: 6, name: '铂金喵洁士', benefit: '线下培训认证' },
] as const

const thresholds = computed(() => parseThresholds(raw.value))

const levels = computed(() => {
  const th = thresholds.value
  const max = th.length ? th[th.length - 1] : 150
  const mapped = docLevels.map((d, i) => {
    const threshold = typeof th[i] === 'number' ? th[i] : i === 0 ? 0 : th[th.length - 1] || 0
    const progressPct = max > 0 ? Math.min(100, Math.max(6, Math.round((threshold / max) * 100))) : 6
    return { ...d, threshold, progressPct }
  })
  // 若配置返回比文档更多，附加为“扩展等级”
  if (th.length > docLevels.length) {
    for (let i = docLevels.length; i < th.length; i += 1) {
      const threshold = th[i]
      const progressPct = max > 0 ? Math.min(100, Math.max(6, Math.round((threshold / max) * 100))) : 6
      mapped.push({
        level: i + 1,
        name: `扩展等级`,
        benefit: '运营配置',
        threshold,
        progressPct,
      } as any)
    }
  }
  return mapped
})

function computeLevelByOrders(orderCount: number, th: number[]): number {
  if (!Number.isFinite(orderCount) || orderCount < 0) return 1
  const arr = th.length ? th : [0, 10, 30, 60, 100, 150]
  let lv = 1
  for (let i = 0; i < arr.length; i += 1) {
    if (orderCount >= arr[i]) lv = i + 1
  }
  return Math.max(1, lv)
}

const demoLevel = computed(() => {
  const n = Number(ordersInput.value)
  const lv = computeLevelByOrders(n, thresholds.value)
  const def = levels.value.find((x) => x.level === lv) || levels.value[0]
  const next = levels.value.find((x) => x.level === lv + 1)
  const hint =
    !Number.isFinite(n) || ordersInput.value.trim() === ''
      ? '提示：输入一个数字即可试算。'
      : next
        ? `距离下一等级还差 ${Math.max(0, next.threshold - n)} 单`
        : '已达到最高等级'
  return { level: def?.level ?? lv, name: def?.name ?? '喵洁士', hint }
})

async function load(): Promise<void> {
  errorMsg.value = ''
  loading.value = true
  try {
    const data = await ApiClient.get<string | null | undefined>(ApiPaths.cleanerLevelThresholds)
    raw.value = typeof data === 'string' ? data : data == null ? '' : String(data)
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
    raw.value = ''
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
.scroll {
  max-height: 100vh;
}

.mono {
  font-family: ui-monospace, monospace;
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

.content {
  display: flex;
  flex-direction: column;
  gap: var(--ygm-space-block);
}

.demo {
  padding: 22rpx 20rpx;
}

.demo-title {
  display: block;
  font-size: 30rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.demo-sub {
  display: block;
  margin-top: 8rpx;
  font-size: var(--ygm-font-sm);
}

.demo-row {
  margin-top: 16rpx;
  display: flex;
  align-items: center;
  gap: 14rpx;
}

.pill {
  padding: 12rpx 16rpx;
  border-radius: 999rpx;
  background: rgba(217, 119, 87, 0.12);
  border: 1rpx solid rgba(217, 119, 87, 0.22);
  flex-shrink: 0;
}

.pill-text {
  font-size: 22rpx;
  font-weight: 800;
  color: var(--ygm-primary);
}

.demo-tip {
  margin-top: 12rpx;
  font-size: var(--ygm-font-sm);
}

.levels {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.lv {
  padding: 18rpx 18rpx 16rpx;
}

.lv-head {
  display: flex;
  align-items: center;
  gap: 14rpx;
}

.lv-badge {
  width: 80rpx;
  height: 80rpx;
  border-radius: 20rpx;
  background: rgba(107, 100, 92, 0.10);
  border: 1rpx solid var(--ygm-border);
  display: flex;
  align-items: center;
  justify-content: center;
}

.lv-badge-text {
  font-size: 22rpx;
  font-weight: 900;
  color: var(--ygm-text-secondary);
}

.lv-main {
  flex: 1;
  min-width: 0;
}

.lv-name {
  display: block;
  font-size: 30rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.lv-th {
  display: block;
  margin-top: 6rpx;
  font-size: var(--ygm-font-sm);
}

.bar {
  height: 12rpx;
  background: rgba(107, 100, 92, 0.12);
  border-radius: 999rpx;
  overflow: hidden;
  margin-top: 14rpx;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--ygm-primary), #c2410c);
  border-radius: 999rpx;
}

.benefits {
  margin-top: 14rpx;
}

.benefit-label {
  display: block;
  font-size: var(--ygm-font-sm);
}

.benefit {
  display: block;
  margin-top: 6rpx;
  font-size: var(--ygm-font-base);
  color: var(--ygm-text);
  font-weight: 600;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  margin-bottom: 14rpx;
}

.raw {
  padding: 18rpx;
}

.raw-title {
  font-size: 28rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.json-scroll {
  max-height: 70vh;
}

.json-body {
  display: block;
  font-family: ui-monospace, Menlo, monospace;
  font-size: 22rpx;
  line-height: 1.45;
  color: var(--ygm-text);
  white-space: pre-wrap;
  word-break: break-all;
}

.preview {
  max-height: 360rpx;
  overflow: hidden;
}
</style>

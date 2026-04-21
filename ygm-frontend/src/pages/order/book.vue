<template>
  <YgmPageShell>
    <view class="book-page">
      <view class="stepper">
        <view class="stepper-inner content">
          <view
            v-for="s in steps"
            :key="s.n"
            class="step"
            :class="{
              'step--done': step > s.n,
              'step--active': step === s.n,
              'step--clickable': step >= s.n,
            }"
            @click="jumpTo(s.n)"
          >
            <view class="step-dot">
              <text v-if="step > s.n" class="step-dot-txt">✓</text>
              <text v-else class="step-dot-txt">{{ s.n }}</text>
            </view>
            <view class="step-meta">
              <text class="step-title">{{ s.title }}</text>
              <text class="step-sub">{{ s.sub }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 1 服务 -->
      <scroll-view v-show="step === 1" scroll-y class="scroll content">


        <view
          v-for="item in BOOK_SERVICE_ITEMS"
          :key="item.code"
          :class="['svc-row', selectedServiceCode === item.code && 'svc-row--on']"
          hover-class="svc-row--active"
          @click="selectService(item.code)"
        >
          <view class="svc-ico" :class="`tint-${item.tint}`">
            <uni-icons :type="item.icon" :size="22" color="#57534e" />
          </view>
          <view class="svc-meta">
            <text class="svc-title">{{ item.title }}</text>
            <text class="svc-sub">{{ item.sub }}</text>
          </view>
          <text class="svc-price">{{ item.priceHint }}</text>
        </view>

        <view class="foot-pad" />
      </scroll-view>

      <!-- 2 信息 -->
      <scroll-view v-show="step === 2" scroll-y class="scroll content">
        <view class="head">
          <text class="h1">填写服务信息</text>
          <text class="h1-sub">时间与地址将影响匹配结果</text>
        </view>

        <view class="form-card ygm-card">
          <view class="form-section">
            <text class="sec-title">服务时间</text>
            <view class="form-row">
              <text class="row-k">开始</text>
              <view class="row-v">
                <picker mode="date" :value="startDate" @change="onPickStartDate">
                  <view class="pick-input">
                    <text :class="['pick-txt', !startDate && 'pick-txt--ph']">{{ startDate || '选择日期' }}</text>
                  </view>
                </picker>
                <picker mode="time" :value="startTime" @change="onPickStartTime">
                  <view class="pick-input pick-input--sm">
                    <text :class="['pick-txt', !startTime && 'pick-txt--ph']">{{ startTime || '选择时间' }}</text>
                  </view>
                </picker>
              </view>
            </view>
            <view class="form-row">
              <text class="row-k">结束</text>
              <view class="row-v">
                <picker mode="date" :value="endDate" @change="onPickEndDate">
                  <view class="pick-input">
                    <text :class="['pick-txt', !endDate && 'pick-txt--ph']">{{ endDate || '选择日期' }}</text>
                  </view>
                </picker>
                <picker mode="time" :value="endTime" @change="onPickEndTime">
                  <view class="pick-input pick-input--sm">
                    <text :class="['pick-txt', !endTime && 'pick-txt--ph']">{{ endTime || '选择时间' }}</text>
                  </view>
                </picker>
              </view>
            </view>
          </view>

          <view class="divider" />

          <view class="form-section">
            <text class="sec-title">地址与档案</text>
            <view class="pick-row" @click="pickAddress">
              <view class="pick-left">
                <uni-icons type="location-filled" :size="18" color="#78716c" />
                <text class="row-k">服务地址</text>
              </view>
              <view class="pick-right">
                <text class="pick-v">{{ addressLine }}</text>
                <uni-icons type="right" :size="16" color="#78716c" />
              </view>
            </view>
            <view class="pick-row" @click="pickSnapshot">
              <view class="pick-left">
                <uni-icons type="person-filled" :size="18" color="#78716c" />
                <text class="row-k">猫咪档案</text>
              </view>
              <view class="pick-right">
                <text class="pick-v">{{ catLine }}</text>
                <uni-icons type="right" :size="16" color="#78716c" />
              </view>
            </view>
            <view class="form-row">
              <text class="row-k">服务天数</text>
              <view class="row-v">
                <input v-model="serviceDays" class="finp" type="number" placeholder="可空，默认 1" @input="markDirty" />
              </view>
            </view>
            <view class="form-row form-row--col">
              <text class="row-k row-k--top">特殊要求</text>
              <view class="row-v">
                <textarea v-model="specialRequirements" class="area" placeholder="可空" @input="markDirty" />
              </view>
            </view>
          </view>

          <view class="divider" />

          <view class="form-section">
            <text class="sec-title">金额（元）</text>
            <view class="form-row">
              <text class="row-k">原价</text>
              <view class="row-v">
                <input v-model="originalPrice" class="finp" type="digit" placeholder="必填" @input="markDirty" />
              </view>
            </view>
            <view class="form-row">
              <text class="row-k">优惠</text>
              <view class="row-v">
                <input v-model="discountAmount" class="finp" type="digit" placeholder="可空" @input="markDirty" />
              </view>
            </view>
            <view class="form-row">
              <text class="row-k">实付</text>
              <view class="row-v">
                <input v-model="payAmount" class="finp" type="digit" placeholder="必填" @input="markDirty" />
              </view>
            </view>
            <text class="hint-mini">价格为示意，实际以后端为准</text>
          </view>
        </view>

        <view class="foot-pad" />
      </scroll-view>

      <!-- 3 选人 -->
      <scroll-view v-show="step === 3" scroll-y class="scroll content">
        <view class="head">
          <text class="h1">选择喵洁士</text>
          <text class="h1-sub">以下为可接单候选人（待分配订单）</text>
        </view>

        <view class="filters ygm-card">
          <text class="sec-title">排序与筛选</text>
          <view class="filter-row">
            <view
              v-for="f in sortFilters"
              :key="f.key"
              :class="['chip', sortKey === f.key && 'chip--on']"
              @click="sortKey = f.key"
            >
              <text>{{ f.label }}</text>
            </view>
          </view>

          <view class="city-field">
            <text class="city-k">城市</text>
            <input v-model="cityFilter" class="city-inp" placeholder="可空，如 北京" @blur="reloadCleaners" />
          </view>
        </view>

        <view v-if="cleanersLoading" class="ygm-card muted">加载候选人…</view>
        <view v-else-if="!sortedCleaners.length" class="ygm-card muted">暂无可选喵洁士，可返回上一步调整时间/地址后重试</view>
        <view
          v-for="c in sortedCleaners"
          :key="String(c.id ?? c.mjsNo)"
          :class="['clean-card', selectedCleanerProfileId === c.id && 'clean-card--on']"
          hover-class="clean-card--active"
          @click="selectedCleanerProfileId = c.id ?? null"
        >
          <view class="clean-av">
            <uni-icons type="person-filled" :size="28" color="#78716c" />
          </view>
          <view class="clean-meta">
            <text class="clean-name">{{ c.mjsNo != null ? `喵洁士 ${c.mjsNo}` : `档案 #${c.id ?? '—'}` }}</text>
            <text class="clean-sub">评分 {{ c.rating ?? '—' }} · 等级 {{ c.level ?? '—' }}</text>
          </view>
          <view :class="['radio', selectedCleanerProfileId === c.id && 'radio--on']" />
        </view>

        <text class="legal">
          说明：这里选择喵洁士后会直接创建订单并分配给 Ta（进入待服务）。
        </text>

        <view class="foot-pad" />
      </scroll-view>

      <view class="bottom-bar">
        <view class="bottom-inner">
          <view v-if="step === 1" class="bar-row">
            <view class="btn btn--primary" hover-class="btn--active" @click="fromStep1Next">
              <text class="btn-text">下一步</text>
            </view>
          </view>

          <view v-else-if="step === 2" class="bar-row bar-row--split">
            <view class="btn btn--ghost" hover-class="btn--active" @click="fromStep2Back">
              <text class="btn-text btn-text--ghost">上一步</text>
            </view>
            <view
              class="btn btn--primary"
              :class="{ 'btn--disabled': submitting }"
              hover-class="btn--active"
              @click="fromStep2Next"
            >
              <text class="btn-text">{{ submitting ? '提交中…' : '下一步' }}</text>
            </view>
          </view>

          <view v-else class="bar-row bar-row--stack">
            <view class="bar-row bar-row--split">
              <view class="btn btn--ghost" hover-class="btn--active" @click="fromStep3Back">
                <text class="btn-text btn-text--ghost">上一步</text>
              </view>
              <view
                class="btn btn--primary"
                :class="{ 'btn--disabled': !selectedCleanerProfileId || finishing }"
                hover-class="btn--active"
                @click="submitAssignedAndGo"
              >
                <text class="btn-text">{{ finishing ? '创建中…' : '完成并查看订单' }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onLoad, onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import { BOOK_PICK_ADDR_KEY, BOOK_PICK_CAT_KEY } from '@/constants/bookingPickKeys'
import { BOOK_SERVICE_ITEMS } from '@/constants/orderUi'
import type { CatProfileSnapshotVo, CleanerBriefVo, UserAddressListItemVo } from '@/types/domain'
import type { YgmOrderCreateRequest } from '@/types/openapi'
import { StorageUtil } from '@/utils/storage'
import { ThemeUtil } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'
import { formatOrderAddressLine } from '@/utils/orderDisplay'

const LAST_ORDER_KEY = 'ygm_last_order_id'
const PREFILL_TYPE_KEY = 'ygm_book_prefill_type'
const PREFILL_CLEANER_KEY = 'ygm_book_prefill_cleaner_id'

const step = ref(1)
const selectedServiceCode = ref<number>(BOOK_SERVICE_ITEMS[0]?.code ?? 1)

const startDate = ref('')
const startTime = ref('09:00')
const endDate = ref('')
const endTime = ref('18:00')
/** 下单写入后端的地址快照 JSON */
const addressInfo = ref('')
const addressLine = ref('请选择地址')
const catSnapshots = ref<CatProfileSnapshotVo[]>([])
const catInfo = ref('')
const catLine = computed(() => {
  const n = catSnapshots.value.length
  if (!n) return '可选：选择猫咪档案（可多选）'
  if (n === 1) {
    const name = catSnapshots.value[0]?.catName
    return typeof name === 'string' && name ? name : `已选 1 只`
  }
  return `已选 ${n} 只`
})
const serviceDays = ref('')
const specialRequirements = ref('')
const originalPrice = ref('')
const discountAmount = ref('')
const payAmount = ref('')

const orderId = ref<number | null>(null)
const formDirty = ref(true)
const submitting = ref(false)
const createBodyCache = ref<YgmOrderCreateRequest | null>(null)

const cityFilter = ref('')
const cleanersLoading = ref(false)
const cleanersRaw = ref<CleanerBriefVo[]>([])
const selectedCleanerProfileId = ref<number | null>(null)
const finishing = ref(false)

const sortKey = ref<'rating' | 'level' | 'id'>('rating')
const sortFilters = [
  { key: 'rating' as const, label: '评分优先' },
  { key: 'level' as const, label: '等级优先' },
  { key: 'id' as const, label: '综合' },
]

const steps = [
  { n: 1, title: '服务', sub: '选择类型' },
  { n: 2, title: '信息', sub: '时间与地址' },
  { n: 3, title: '喵洁士', sub: '候选人' },
] as const

function jumpTo(n: number): void {
  if (n >= step.value) return
  if (n === 1) {
    if (step.value === 2) return fromStep2Back()
    step.value = 1
    orderId.value = null
    formDirty.value = true
    return
  }
  if (n === 2) {
    if (step.value === 3) return fromStep3Back()
  }
}

function onPickStartDate(e: { detail: { value: string } }): void {
  startDate.value = String(e?.detail?.value || '')
  markDirty()
}
function onPickStartTime(e: { detail: { value: string } }): void {
  startTime.value = String(e?.detail?.value || '')
  markDirty()
}
function onPickEndDate(e: { detail: { value: string } }): void {
  endDate.value = String(e?.detail?.value || '')
  markDirty()
}
function onPickEndTime(e: { detail: { value: string } }): void {
  endTime.value = String(e?.detail?.value || '')
  markDirty()
}

const sortedCleaners = computed(() => {
  const list = [...cleanersRaw.value]
  const key = sortKey.value
  list.sort((a, b) => {
    if (key === 'rating') return (Number(b.rating) || 0) - (Number(a.rating) || 0)
    if (key === 'level') return (Number(b.level) || 0) - (Number(a.level) || 0)
    return (Number(a.id) || 0) - (Number(b.id) || 0)
  })
  return list
})

function todayStr(): string {
  const d = new Date()
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

function markDirty(): void {
  formDirty.value = true
}

function selectService(code: number): void {
  selectedServiceCode.value = code
  markDirty()
}

function suggestPriceForCode(code: number): { orig: string; pay: string } {
  const map: Record<number, { orig: string; pay: string }> = {
    1: { orig: '35', pay: '35' },
    2: { orig: '40', pay: '40' },
    3: { orig: '30', pay: '30' },
    4: { orig: '200', pay: '200' },
    5: { orig: '80', pay: '80' },
  }
  return map[code] ?? { orig: '50', pay: '50' }
}

function applySuggestPriceIfEmpty(): void {
  const { orig, pay } = suggestPriceForCode(selectedServiceCode.value)
  if (!String(originalPrice.value).trim()) originalPrice.value = orig
  if (!String(payAmount.value).trim()) payAmount.value = pay
}

function padTime(t: string): string {
  const s = t.trim()
  if (!s) return '09:00'
  const m = /^(\d{1,2}):(\d{2})$/.exec(s)
  if (!m) return '09:00'
  const h = Number.parseInt(m[1], 10)
  const min = m[2]
  if (!Number.isFinite(h) || h < 0 || h > 23) return '09:00'
  return `${h < 10 ? `0${h}` : String(h)}:${min}`
}

function toLocalIso(dateStr: string, timeStr: string): string | null {
  const d = dateStr.trim()
  if (!/^\d{4}-\d{2}-\d{2}$/.test(d)) return null
  const t = padTime(timeStr)
  return `${d}T${t}:00`
}

function num(s: string, required: boolean): number | null {
  const x = String(s).trim()
  if (!x) return required ? null : 0
  const n = Number.parseFloat(x)
  return Number.isFinite(n) ? n : null
}

function fromStep1Next(): void {
  if (!BOOK_SERVICE_ITEMS.some((i) => i.code === selectedServiceCode.value)) {
    ToastUtil.error('请选择服务类型')
    return
  }
  orderId.value = null
  formDirty.value = true
  applySuggestPriceIfEmpty()
  if (!startDate.value.trim()) startDate.value = todayStr()
  if (!endDate.value.trim()) endDate.value = todayStr()
  step.value = 2
}

function fromStep2Back(): void {
  step.value = 1
  orderId.value = null
  formDirty.value = true
}

function pickAddress(): void {
  uni.navigateTo({
    url: '/pages/user/address-list?mode=pick&from=book',
    success(res) {
      const ec = res.eventChannel
      ec?.on('picked', (p: { id: number; label?: string; snapshot?: UserAddressListItemVo }) => {
        if (p?.snapshot) {
          try {
            addressInfo.value = JSON.stringify(p.snapshot)
          } catch {
            addressInfo.value = ''
          }
          addressLine.value =
            p.label && String(p.label).trim()
              ? String(p.label)
              : formatOrderAddressLine(p.snapshot as unknown as Record<string, unknown>)
        } else if (p?.id != null) {
          try {
            addressInfo.value = JSON.stringify({ id: p.id })
          } catch {
            addressInfo.value = ''
          }
          addressLine.value =
            p.label && String(p.label).trim() ? String(p.label) : `已选地址 #${p.id}`
        }
        markDirty()
      })
    },
  })
}

function pickSnapshot(): void {
  uni.navigateTo({
    url: '/pages/user/cat-snapshots?mode=pick&from=book&multi=1',
    success(res) {
      const ec = res.eventChannel
      ec?.on('picked', (p: { rows?: CatProfileSnapshotVo[]; row?: CatProfileSnapshotVo }) => {
        const rows = Array.isArray(p?.rows) ? p.rows : p?.row ? [p.row] : []
        if (!rows.length) return
        catSnapshots.value = rows
        try {
          catInfo.value = JSON.stringify(rows)
        } catch {
          catInfo.value = String(rows)
        }
        markDirty()
      })
    },
  })
}

function consumePicked(): void {
  const a = StorageUtil.get<{
    id?: number | string
    label?: string
    snapshot?: UserAddressListItemVo
  }>(BOOK_PICK_ADDR_KEY)
  if (a?.snapshot) {
    try {
      addressInfo.value = JSON.stringify(a.snapshot)
    } catch {
      addressInfo.value = ''
    }
    addressLine.value =
      a.label && String(a.label).trim()
        ? String(a.label)
        : formatOrderAddressLine(a.snapshot as unknown as Record<string, unknown>)
    markDirty()
  } else if (a && a.id != null) {
    try {
      addressInfo.value = JSON.stringify({ id: Number(a.id) })
    } catch {
      addressInfo.value = ''
    }
    addressLine.value = a.label && String(a.label).trim() ? String(a.label) : `已选地址 #${a.id}`
    markDirty()
  }
  StorageUtil.remove(BOOK_PICK_ADDR_KEY)

  const c = StorageUtil.get<{ rows?: CatProfileSnapshotVo[]; row?: CatProfileSnapshotVo }>(BOOK_PICK_CAT_KEY)
  const rows = Array.isArray(c?.rows) ? c!.rows! : c?.row ? [c.row] : []
  if (rows.length) {
    catSnapshots.value = rows
    try {
      catInfo.value = JSON.stringify(rows)
    } catch {
      catInfo.value = String(rows)
    }
    markDirty()
  }
  StorageUtil.remove(BOOK_PICK_CAT_KEY)
}

function buildCreateBody(): YgmOrderCreateRequest | null {
  const st = toLocalIso(startDate.value, startTime.value)
  const et = toLocalIso(endDate.value, endTime.value)
  if (!st || !et) {
    ToastUtil.error('请填写合法的开始/结束日期与时间')
    return null
  }
  const ai = String(addressInfo.value).trim()
  if (!ai) {
    ToastUtil.error('请选择服务地址')
    return null
  }
  try {
    const parsed = JSON.parse(ai) as unknown
    if (parsed === null || typeof parsed !== 'object' || Array.isArray(parsed)) {
      throw new Error('invalid')
    }
  } catch {
    ToastUtil.error('服务地址数据无效，请重新选择')
    return null
  }
  const catSnap = String(catInfo.value).trim()
  if (!catSnap) {
    ToastUtil.error('请选择猫咪档案')
    return null
  }
  const orig = num(originalPrice.value, true)
  const pay = num(payAmount.value, true)
  if (orig === null || pay === null) {
    ToastUtil.error('请填写原价与实付金额')
    return null
  }
  const discRaw = String(discountAmount.value).trim()
  const disc = discRaw === '' ? null : num(discRaw, false)
  const sdRaw = String(serviceDays.value).trim()
  const sd = sdRaw === '' ? null : Number.parseInt(sdRaw, 10)

  return {
    orderType: selectedServiceCode.value,
    addressInfo: ai,
    serviceStartTime: st,
    serviceEndTime: et,
    originalPrice: orig,
    payAmount: pay,
    catInfo: String(catInfo.value).trim() || null,
    serviceDays: sd !== null && Number.isFinite(sd) ? sd : null,
    specialRequirements: String(specialRequirements.value).trim() || null,
    discountAmount: disc !== null && disc > 0 ? disc : null,
  }
}

async function fromStep2Next(): Promise<void> {
  if (submitting.value) return
  const body = buildCreateBody()
  if (!body) return

  submitting.value = true
  try {
    // 若来自「猫洁士详情页」预选了猫洁士：直接创建并分配订单，不再进入第 3 步重复选择
    createBodyCache.value = body
    if (selectedCleanerProfileId.value) {
      await submitAssignedAndGo()
      return
    }
    // 先按表单参数计算候选，不创建订单
    step.value = 3
    selectedCleanerProfileId.value = null
    await loadCleaners()
  } catch {
    /* toast by client */
  } finally {
    submitting.value = false
  }
}

function fromStep3Back(): void {
  step.value = 2
}

async function loadCleaners(): Promise<void> {
  cleanersLoading.value = true
  try {
    const city = cityFilter.value.trim()
    const body = { order: createBodyCache.value, city: city || undefined }
    const list = await ApiClient.post<CleanerBriefVo[] | null | undefined>(
      ApiPaths.orderAvailableCleanersByRequest,
      body
    )
    cleanersRaw.value = Array.isArray(list) ? list : []
  } catch {
    cleanersRaw.value = []
  } finally {
    cleanersLoading.value = false
  }
}

function reloadCleaners(): void {
  void loadCleaners()
}

async function submitAssignedAndGo(): Promise<void> {
  if (finishing.value) return
  if (!selectedCleanerProfileId.value) return ToastUtil.error('请选择喵洁士')
  const body = createBodyCache.value ?? buildCreateBody()
  if (!body) return

  finishing.value = true
  try {
    const id = await ApiClient.post<number>(ApiPaths.orderSubmitAssigned, {
      order: body,
      cleanerProfileId: selectedCleanerProfileId.value,
    })
    if (typeof id !== 'number' || !Number.isFinite(id)) throw new Error('创建订单未返回 ID')
    orderId.value = id
    StorageUtil.set(LAST_ORDER_KEY, id)
    ToastUtil.success('已创建并分配')
    uni.redirectTo({ url: `/pages/order/detail?id=${id}` })
  } catch (e) {
    ToastUtil.error(e instanceof Error ? e.message : '创建失败')
  } finally {
    finishing.value = false
  }
}

function consumePrefillType(): void {
  const raw = StorageUtil.get<string | number>(PREFILL_TYPE_KEY)
  StorageUtil.remove(PREFILL_TYPE_KEY)
  const n = typeof raw === 'number' ? raw : Number.parseInt(String(raw), 10)
  if (!Number.isFinite(n)) return
  if (BOOK_SERVICE_ITEMS.some((i) => i.code === n)) {
    selectedServiceCode.value = n
    markDirty()
  }
}

function consumePrefillCleaner(): void {
  const raw = StorageUtil.get<string | number>(PREFILL_CLEANER_KEY)
  StorageUtil.remove(PREFILL_CLEANER_KEY)
  const n = typeof raw === 'number' ? raw : Number.parseInt(String(raw), 10)
  if (!Number.isFinite(n) || n <= 0) return
  selectedCleanerProfileId.value = n
}

onLoad(() => {
  if (!startDate.value) startDate.value = todayStr()
  if (!endDate.value) endDate.value = todayStr()
})

onShow(() => {
  ThemeUtil.refreshNavigationBar()
  consumePrefillType()
  consumePrefillCleaner()
  consumePicked()
})
</script>

<style lang="scss" scoped>
.book-page {
  --book-radius: 28rpx;
  /* 预留：底部操作栏 + 原生 tabBar（避免被挡住） */
  --book-tabbar-h: 110rpx;
  padding-bottom: calc(180rpx + var(--book-tabbar-h));
}

.content {
  max-width: 920rpx;
  margin: 0 auto;
  padding: 0 24rpx;
  box-sizing: border-box;
}

.stepper {
  position: sticky;
  top: 0;
  z-index: 10;
  padding: 12rpx 0 18rpx;
  background: var(--ygm-bg-page);
  border-bottom: 1rpx solid var(--ygm-border);
}

.stepper-inner {
  display: flex;
  gap: 16rpx;
}

.step {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 14rpx 14rpx;
  border-radius: 18rpx;
  border: 1rpx solid var(--ygm-border);
  background: var(--ygm-bg-card);
}

.step--clickable {
  cursor: pointer;
}

.step--active {
  border-color: var(--ygm-primary);
  box-shadow: 0 10rpx 28rpx var(--ygm-shadow);
}

.step--done {
  border-color: var(--ygm-primary);
}

.step-dot {
  width: 44rpx;
  height: 44rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--ygm-bg-elevated);
  border: 1rpx solid var(--ygm-border);
}

.step--active .step-dot {
  background: var(--ygm-primary);
  border-color: var(--ygm-primary);
}

.step--done .step-dot {
  background: var(--ygm-bg-elevated);
  border-color: var(--ygm-primary);
}

.step-dot-txt {
  font-size: 22rpx;
  font-weight: 800;
  color: var(--ygm-text-secondary);
}

.step--done .step-dot-txt {
  color: var(--ygm-primary);
}

.step--active .step-dot-txt {
  color: var(--ygm-primary-contrast);
}

.step-meta {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2rpx;
}

.step-title {
  font-size: 24rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
  line-height: 1.2;
}

.step-sub {
  font-size: 22rpx;
  color: var(--ygm-text-muted);
  line-height: 1.2;
}

.scroll {
  max-height: calc(100vh - 220rpx);
  padding: 0;
}

.head {
  padding: 18rpx 0 0;
}

.h1 {
  display: block;
  font-size: 40rpx;
  font-weight: 700;
  color: var(--ygm-text-primary);
  line-height: 1.25;
}
.h1-sub {
  display: block;
  margin-top: 8rpx;
  margin-bottom: var(--ygm-space-section);
  font-size: var(--ygm-font-caption);
  color: var(--ygm-text-muted);
}

.svc-row {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 28rpx 24rpx;
  margin-bottom: var(--ygm-space-block);
  border-radius: var(--book-radius);
  background: var(--ygm-bg-card);
  border: 2rpx solid var(--ygm-border);
  box-shadow: 0 8rpx 28rpx var(--ygm-shadow);
  transition: transform 120ms ease, border-color 120ms ease, background 120ms ease;
}
.svc-row--active {
  transform: translateY(-2rpx);
}
.svc-row--on {
  border-color: var(--ygm-primary);
  box-shadow: 0 10rpx 32rpx var(--ygm-shadow);
  background: var(--ygm-bg-elevated);
}


.svc-ico {
  width: 88rpx;
  height: 88rpx;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1rpx solid var(--ygm-border);
}
.tint-orange {
  background: rgba(217, 119, 87, 0.14);
}
.tint-green {
  background: rgba(34, 197, 94, 0.12);
}
.tint-pink {
  background: rgba(236, 72, 153, 0.1);
}
.tint-purple {
  background: rgba(139, 92, 246, 0.1);
}
.tint-blue {
  background: rgba(59, 130, 246, 0.1);
}

.svc-meta {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}
.svc-title {
  font-size: var(--ygm-font-body);
  font-weight: 600;
  color: var(--ygm-text-primary);
}
.svc-sub {
  font-size: var(--ygm-font-caption);
  color: var(--ygm-text-secondary);
}
.svc-price {
  font-size: var(--ygm-font-body);
  font-weight: 600;
  color: var(--ygm-primary);
}

.form-card {
  border-radius: var(--book-radius);
  padding: 24rpx;
}

.form-section + .form-section {
  margin-top: 24rpx;
}

.sec-title {
  display: block;
  font-size: var(--ygm-font-body);
  font-weight: 700;
  color: var(--ygm-text-primary);
  margin-bottom: 10rpx;
}

.divider {
  height: 1rpx;
  background: var(--ygm-border);
  margin: 18rpx 0;
}

.form-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 16rpx 0;
  border-bottom: 1rpx solid var(--ygm-border);
}

.form-row:last-child {
  border-bottom: none;
}

.form-row--col {
  align-items: flex-start;
}

.row-k {
  flex: 0 0 160rpx;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-secondary);
}

.row-k--top {
  padding-top: 10rpx;
}

.row-v {
  flex: 1;
  display: flex;
  gap: 16rpx;
  justify-content: flex-end;
  align-items: center;
  min-width: 0;
}

.finp {
  flex: 1;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-primary);
  text-align: right;
}

.finp--sm {
  flex: 0 0 160rpx;
}

.pick-input {
  flex: 1;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  min-height: 44rpx;
}

.pick-input--sm {
  flex: 0 0 160rpx;
}

.pick-txt {
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-primary);
}

.pick-txt--ph {
  color: var(--ygm-text-muted);
}

.area {
  width: 100%;
  min-height: 120rpx;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-primary);
  text-align: left;
}

.pick-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18rpx 0;
  border-bottom: 1rpx solid var(--ygm-border);
  gap: 12rpx;
}

.pick-left {
  display: flex;
  align-items: center;
  gap: 10rpx;
  min-width: 0;
}

.pick-right {
  display: flex;
  align-items: center;
  gap: 10rpx;
  min-width: 0;
}

.pick-v {
  max-width: 360rpx;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  text-align: right;
}

.hint-mini {
  display: block;
  margin-top: 12rpx;
  font-size: 22rpx;
  color: var(--ygm-text-muted);
}

.foot-pad {
  height: 24rpx;
}

.btn {
  width: 100%;
  height: 96rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}

.btn--primary {
  background: var(--ygm-primary);
  box-shadow: 0 10rpx 32rpx var(--ygm-shadow);
}

.btn--ghost {
  background: var(--ygm-bg-elevated);
  border: 1rpx solid var(--ygm-border);
}

.btn--secondary {
  background: var(--ygm-bg-card);
  border: 1rpx solid var(--ygm-border);
}

.btn--active {
  opacity: 0.92;
}

.btn--disabled {
  opacity: 0.55;
  pointer-events: none;
}

.btn-text {
  font-size: var(--ygm-font-body);
  font-weight: 700;
  color: var(--ygm-primary-contrast);
}

.btn-text--ghost {
  color: var(--ygm-text-primary);
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: var(--book-tabbar-h);
  z-index: 20;
  padding: 14rpx 18rpx calc(14rpx + env(safe-area-inset-bottom));
  background: var(--ygm-bg-page);
  border-top: 1rpx solid var(--ygm-border);
}

.bottom-inner {
  max-width: 920rpx;
  margin: 0 auto;
  padding: 0 24rpx;
  box-sizing: border-box;
}

.bar-row {
  display: flex;
  gap: 20rpx;
}

.bar-row--split .btn {
  flex: 1;
}

.bar-row--stack {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.bar-row--stack .pill-btn--secondary {
  margin-top: 0 !important;
}

.filter-row {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
  margin-top: 16rpx;
}
.chip {
  padding: 12rpx 28rpx;
  border-radius: 999rpx;
  background: var(--ygm-bg-card);
  border: 1rpx solid var(--ygm-border);
  font-size: var(--ygm-font-caption);
  color: var(--ygm-text-secondary);
}
.chip--on {
  border-color: var(--ygm-primary);
  color: var(--ygm-primary);
  background: rgba(217, 119, 87, 0.08);
}

.filters {
  border-radius: var(--book-radius);
  padding: 24rpx;
  margin-bottom: var(--ygm-space-block);
}

.city-field {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-top: 18rpx;
  padding-top: 18rpx;
  border-top: 1rpx solid var(--ygm-border);
}

.city-k {
  flex: 0 0 120rpx;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-secondary);
}

.city-inp {
  flex: 1;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-primary);
  text-align: right;
}

.muted {
  color: var(--ygm-text-muted);
  font-size: var(--ygm-font-sm);
}

.clean-card {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 24rpx;
  margin-bottom: var(--ygm-space-block);
  border-radius: var(--book-radius);
  background: var(--ygm-bg-card);
  border: 2rpx solid var(--ygm-border);
  transition: transform 120ms ease, border-color 120ms ease, opacity 120ms ease;
}
.clean-card--active {
  transform: translateY(-2rpx);
}
.clean-card--on {
  border-color: var(--ygm-primary);
}
.clean-av {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: var(--ygm-bg-elevated);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1rpx solid var(--ygm-border);
}
.clean-meta {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}
.clean-name {
  font-size: var(--ygm-font-body);
  font-weight: 600;
  color: var(--ygm-text-primary);
}
.clean-sub {
  font-size: var(--ygm-font-caption);
  color: var(--ygm-text-secondary);
}
.radio {
  width: 36rpx;
  height: 36rpx;
  border-radius: 50%;
  border: 2rpx solid var(--ygm-border);
}
.radio--on {
  border-color: var(--ygm-primary);
  background: radial-gradient(circle, var(--ygm-primary) 0 45%, transparent 46%);
}

.legal {
  display: block;
  font-size: 22rpx;
  color: var(--ygm-text-muted);
  line-height: 1.55;
  margin: var(--ygm-space-block) 0;
}
</style>

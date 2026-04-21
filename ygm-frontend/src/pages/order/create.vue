<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll">
      <view class="ygm-section">
        <text class="ygm-section-title">服务时间</text>
        <view class="ygm-card block">
          <view class="row">
            <text class="k">开始日期</text>
            <input v-model="startDate" class="inp" placeholder="yyyy-mm-dd" />
          </view>
          <view class="row">
            <text class="k">开始时间</text>
            <input v-model="startTime" class="inp" placeholder="HH:mm" />
          </view>
          <view class="row">
            <text class="k">结束日期</text>
            <input v-model="endDate" class="inp" placeholder="yyyy-mm-dd" />
          </view>
          <view class="row">
            <text class="k">结束时间</text>
            <input v-model="endTime" class="inp" placeholder="HH:mm" />
          </view>
          <text class="ygm-text-muted hint">与后端 Date 一致，示例 2026-04-11 / 09:00</text>
        </view>
      </view>

      <view class="ygm-section">
        <text class="ygm-section-title">地址与类型</text>
        <view class="ygm-card block">
          <view class="row">
            <text class="k">服务类型</text>
            <picker :value="typeIndex" :range="orderTypeLabels" @change="onTypePick">
              <view class="picker-val">{{ orderTypeLabels[typeIndex] }}</view>
            </picker>
          </view>
          <view class="row col">
            <text class="k top">address_info（JSON）</text>
            <textarea
              v-model="addressInfo"
              class="area"
              placeholder="与接口一致的 JSON：含 id、contactName、province、门牌等；建议点下方按钮从地址列表填入"
            />
          </view>
          <view class="row actions-row">
            <text class="k" />
            <button type="button" class="ygm-btn ygm-btn--default ygm-btn--mini mini" @click="pickAddress">从地址列表填入快照</button>
          </view>
          <text class="ygm-text-muted hint">与下单接口字段一致；可从地址列表一键写入完整快照。需登录后拉列表。</text>
        </view>
      </view>

      <view class="ygm-section">
        <text class="ygm-section-title">应急联系人</text>
        <view class="ygm-card block">
          <view class="row">
            <text class="k">姓名</text>
            <input v-model="emergencyName" class="inp" placeholder="同城亲友，选填" />
          </view>
          <view class="row">
            <text class="k">电话</text>
            <input v-model="emergencyPhone" class="inp" type="number" placeholder="手机号，选填" />
          </view>
          <view class="row">
            <text class="k">关系</text>
            <input v-model="emergencyRelation" class="inp" placeholder="如：同事，选填" />
          </view>
          <text class="ygm-text-muted hint"
            >用于特殊情况下平台按规则联系备用联系人；与门锁无关信息仅作说明展示。</text
          >
        </view>
      </view>

      <view class="ygm-section">
        <text class="ygm-section-title">可选信息</text>
        <view class="ygm-card block">
          <view class="row col">
            <text class="k top">cat_info</text>
            <textarea v-model="catInfo" class="area" placeholder="快照 JSON 或说明，可空" />
          </view>
          <view class="row actions-row">
            <text class="k" />
            <button type="button" class="ygm-btn ygm-btn--default ygm-btn--mini mini" @click="pickSnapshot">从档案快照选择</button>
          </view>
          <view class="row">
            <text class="k">服务天数</text>
            <input v-model="serviceDays" class="inp" type="number" placeholder="可空" />
          </view>
          <view class="row col">
            <text class="k top">特殊要求</text>
            <textarea v-model="specialRequirements" class="area" placeholder="可空" />
          </view>
        </view>
      </view>

      <view class="ygm-section">
        <text class="ygm-section-title">金额</text>
        <view class="ygm-card block">
          <view class="row">
            <text class="k">原价 *</text>
            <input v-model="originalPrice" class="inp" type="digit" placeholder="元" />
          </view>
          <view class="row">
            <text class="k">优惠</text>
            <input v-model="discountAmount" class="inp" type="digit" placeholder="可空，默认 0" />
          </view>
          <view class="row">
            <text class="k">实付 *</text>
            <input v-model="payAmount" class="inp" type="digit" placeholder="元" />
          </view>
        </view>
      </view>

      <view class="ygm-section foot">
        <button
          type="button"
          class="ygm-btn ygm-btn--primary ygm-btn--block"
          :loading="submitting"
          :disabled="submitting"
          @click="submit"
        >
          提交订单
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
import { ORDER_TYPE_OPTIONS } from '@/constants/orderUi'
import type { CatProfileSnapshotVo, UserAddressListItemVo } from '@/types/domain'
import type { YgmOrderCreateRequest } from '@/types/openapi'
import { StorageUtil } from '@/utils/storage'
import { ThemeUtil } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'

const LAST_ORDER_KEY = 'ygm_last_order_id'

const typeIndex = ref(0)
const orderTypeLabels = computed(() =>
  ORDER_TYPE_OPTIONS.map((o: (typeof ORDER_TYPE_OPTIONS)[number]) => o.label)
)

const startDate = ref('')
const startTime = ref('09:00')
const endDate = ref('')
const endTime = ref('18:00')
const addressInfo = ref('')
const catInfo = ref('')
const serviceDays = ref('')
const specialRequirements = ref('')
const originalPrice = ref('')
const discountAmount = ref('')
const payAmount = ref('')
const emergencyName = ref('')
const emergencyPhone = ref('')
const emergencyRelation = ref('')
const submitting = ref(false)

function onTypePick(e: { detail: { value: string } }): void {
  typeIndex.value = Number.parseInt(e.detail.value, 10) || 0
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

function pickAddress(): void {
  uni.navigateTo({
    url: '/pages/user/address-list?mode=pick',
    success: (res) => {
      const ec = res.eventChannel
      ec.on('picked', (p: { id: number; snapshot?: UserAddressListItemVo }) => {
        if (p?.snapshot) {
          try {
            addressInfo.value = JSON.stringify(p.snapshot, null, 2)
          } catch {
            addressInfo.value = ''
          }
        } else if (p?.id != null) {
          try {
            addressInfo.value = JSON.stringify({ id: p.id }, null, 2)
          } catch {
            addressInfo.value = ''
          }
        }
      })
    },
  })
}

function pickSnapshot(): void {
  uni.navigateTo({
    url: '/pages/user/cat-snapshots?mode=pick',
    success: (res) => {
      const ec = res.eventChannel
      ec.on('picked', (p: { row: CatProfileSnapshotVo }) => {
        if (!p?.row) return
        try {
          catInfo.value = JSON.stringify(p.row)
        } catch {
          catInfo.value = String(p.row)
        }
      })
    },
  })
}

async function submit(): Promise<void> {
  if (submitting.value) return
  const st = toLocalIso(startDate.value, startTime.value)
  const et = toLocalIso(endDate.value, endTime.value)
  if (!st || !et) {
    ToastUtil.error('请填写合法的开始/结束日期与时间')
    return
  }
  const ai = String(addressInfo.value).trim()
  if (!ai) {
    ToastUtil.error('请填写或选择服务地址 JSON')
    return
  }
  try {
    const parsed = JSON.parse(ai) as unknown
    if (parsed === null || typeof parsed !== 'object' || Array.isArray(parsed)) {
      throw new Error('invalid')
    }
  } catch {
    ToastUtil.error('服务地址须为 JSON 对象')
    return
  }
  if (!String(catInfo.value).trim()) {
    ToastUtil.error('请填写或选择猫咪档案')
    return
  }
  const orig = num(originalPrice.value, true)
  const pay = num(payAmount.value, true)
  if (orig === null || pay === null) {
    ToastUtil.error('请填写原价与实付金额')
    return
  }
  const discRaw = String(discountAmount.value).trim()
  const disc = discRaw === '' ? null : num(discRaw, false)
  const sdRaw = String(serviceDays.value).trim()
  const sd = sdRaw === '' ? null : Number.parseInt(sdRaw, 10)
  const orderType = ORDER_TYPE_OPTIONS[typeIndex.value]?.code ?? 1

  const en = String(emergencyName.value).trim()
  const ep = String(emergencyPhone.value).trim()
  const er = String(emergencyRelation.value).trim()

  const body: YgmOrderCreateRequest = {
    orderType,
    addressInfo: ai,
    serviceStartTime: st,
    serviceEndTime: et,
    originalPrice: orig,
    payAmount: pay,
    catInfo: String(catInfo.value).trim() || null,
    serviceDays: sd !== null && Number.isFinite(sd) ? sd : null,
    specialRequirements: String(specialRequirements.value).trim() || null,
    discountAmount: disc !== null && disc > 0 ? disc : null,
    emergencyContactName: en || null,
    emergencyContactPhone: ep || null,
    emergencyContactRelation: er || null,
  }

  submitting.value = true
  try {
    const id = await ApiClient.post<number | null>(ApiPaths.orders, body)
    if (id != null && typeof id === 'number') {
      StorageUtil.set(LAST_ORDER_KEY, id)
    }
    ToastUtil.success('创建成功')
    uni.redirectTo({ url: `/pages/order/detail?id=${id}` })
  } catch {
    /* toast 已由 ApiClient */
  } finally {
    submitting.value = false
  }
}

onShow(() => {
  ThemeUtil.refreshNavigationBar()
})
</script>

<style lang="scss" scoped>
.scroll {
  max-height: 100vh;
}

.block .row {
  display: flex;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1px solid var(--ygm-border);
  gap: 16rpx;
}

.block .row.col {
  align-items: flex-start;
}

.block .row:last-child {
  border-bottom: none;
}

.k {
  flex: 0 0 180rpx;
  color: var(--ygm-text-secondary);
  font-size: var(--ygm-font-sm);
}

.k.top {
  padding-top: 8rpx;
}

.inp {
  flex: 1;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text);
}

.picker-val {
  flex: 1;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text);
}

.area {
  flex: 1;
  min-height: 120rpx;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text);
}

.hint {
  display: block;
  margin-top: 16rpx;
  font-size: 22rpx;
}

.actions-row {
  padding-top: 8rpx;
}

.mini {
  margin: 0 !important;
}

.foot {
  padding-bottom: 48rpx;
}
</style>

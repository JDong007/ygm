<template>
  <YgmPageShell>
    <view v-if="errorMsg" class="ygm-section">
      <YgmEmptyState
        variant="error"
        title="加载失败"
        :description="errorMsg"
        show-retry
        @retry="loadOrder"
      />
    </view>
    <view v-else-if="loading" class="ygm-section">
      <view class="ygm-card">
        <text class="ygm-text-muted">加载中…</text>
      </view>
    </view>
    <template v-else-if="order">
      <view class="hero">
        <view class="hero-top">
          <view class="status-pill" :class="statusPillClass">
            <text class="status-pill-text">{{ statusText }}</text>
          </view>
          <text class="hero-no">订单号 {{ str(order.orderNo) }}</text>
        </view>
        <view class="hero-main">
          <text class="hero-price">{{ moneyPayText }}</text>
          <text class="hero-sub ygm-text-muted">{{ heroSub }}</text>
        </view>
      </view>

      <view v-if="payConfirming" class="pay-banner">
        <text class="pay-banner-t">支付结果确认中，请稍候；返回本页将自动刷新</text>
      </view>

      <view class="ygm-section">
        <text class="ygm-section-title">服务信息</text>
        <view class="ygm-card block">
          <view class="row">
            <text class="k">服务类型</text>
            <text class="v">{{ serviceTypeText }}</text>
          </view>
          <view class="row">
            <text class="k">服务时间</text>
            <text class="v multiline">{{ timeRangeText }}</text>
          </view>
          <view class="row">
            <text class="k">服务天数</text>
            <text class="v">{{ str(order.serviceDays) }}</text>
          </view>
          <view class="row">
            <text class="k">特殊要求</text>
            <text class="v multiline">{{ prettyText(order.specialRequirements) }}</text>
          </view>
        </view>

        <text class="sub-section-title">服务地址</text>
        <view v-if="addressRecord" class="ygm-card addr-info-card">
          <text v-if="hasVal(addressRecord.contactName)" class="addr-name">{{ str(addressRecord.contactName) }}</text>
          <text v-if="hasVal(addressRecord.contactPhone)" class="addr-line">{{ str(addressRecord.contactPhone) }}</text>
          <text class="addr-line addr-line--main">{{ formatAddressLine(addressRecord) }}</text>
          <text v-if="hasVal(addressRecord.remark)" class="addr-remark ygm-text-muted"
            >备注 {{ str(addressRecord.remark) }}</text
          >
        </view>
        <view v-else-if="order.addressId != null && String(order.addressId) !== ''" class="ygm-card addr-info-card">
          <text class="addr-line ygm-text-muted">历史订单仅含地址 ID：#{{ str(order.addressId) }}</text>
        </view>
        <view v-else class="ygm-card addr-info-empty">
          <text class="ygm-text-muted">未填写服务地址</text>
        </view>

        <text class="sub-section-title">猫咪信息</text>
        <view v-if="catInfoCards.length" class="cat-cards">
          <view
            v-for="(c, idx) in catInfoCards"
            :key="idx"
            class="ygm-card cat-info-card"
            hover-class="cat-info-card--hit"
          >
            <view class="cat-info-card__main">
              <image
                v-if="catAvatarSrc(c)"
                class="cat-info-card__avatar"
                :src="catAvatarSrc(c)!"
                mode="aspectFill"
              />
              <view v-else class="cat-info-card__avatar cat-info-card__avatar--ph">
                <text class="cat-info-card__ph">{{ catNameInitial(c) }}</text>
              </view>
              <view class="cat-info-card__body">
                <text class="cat-info-card__name">{{ str(c.catName) }}</text>
                <view class="cat-info-card__tags">
                  <text v-if="hasVal(c.catNo)" class="cat-tag ygm-text-muted">编号 {{ str(c.catNo) }}</text>
                  <text v-if="hasVal(c.breed)" class="cat-tag">{{ str(c.breed) }}</text>
                </view>
              </view>
            </view>
          </view>
        </view>
        <view v-else-if="catInfoFallbackRaw" class="ygm-card cat-info-fallback">
          <text class="cat-info-fallback__label ygm-text-muted">原始信息</text>
          <text class="cat-info-fallback__text">{{ catInfoFallbackRaw }}</text>
        </view>
        <view v-else class="ygm-card cat-info-empty">
          <text class="ygm-text-muted">未填写猫咪信息</text>
        </view>

        <template v-if="emergencyContact">
          <text class="sub-section-title">应急联系人</text>
          <view class="ygm-card block">
            <view class="row">
              <text class="k">姓名</text>
              <text class="v">{{ emergencyContact.name }}</text>
            </view>
            <view class="row">
              <text class="k">电话</text>
              <text class="v">{{ emergencyContact.phone }}</text>
            </view>
            <view v-if="emergencyContact.relation" class="row">
              <text class="k">关系</text>
              <text class="v">{{ emergencyContact.relation }}</text>
            </view>
            <text class="ygm-text-muted hint-inline">用于订单无法履约且本人失联时，按平台规则由三方确认后联系（以产品说明为准）。</text>
          </view>
        </template>
      </view>

      <view v-if="briefingSection" class="ygm-section">
        <text class="ygm-section-title">服务简报（喵星云）</text>
        <view class="ygm-card block briefing-card">
          <view v-if="briefingHighlights.length" class="brief-block">
            <text class="brief-label">要点</text>
            <text v-for="(h, i) in briefingHighlights" :key="i" class="brief-line">{{ h }}</text>
          </view>
          <view v-if="briefingAlerts.length" class="brief-block brief-block--alert">
            <text class="brief-label">异常提示</text>
            <text v-for="(a, i) in briefingAlerts" :key="i" class="brief-line alert">{{ a }}</text>
          </view>
          <text v-if="!briefingHighlights.length && !briefingAlerts.length" class="ygm-text-muted"
            >简报数据已就绪，暂无摘要条目。</text
          >
        </view>
      </view>

      <view class="ygm-section">
        <text class="ygm-section-title">金额</text>
        <view class="ygm-card block">
          <view class="row">
            <text class="k">原价</text>
            <text class="v">{{ moneyOrigText }}</text>
          </view>
          <view class="row">
            <text class="k">优惠</text>
            <text class="v">{{ moneyDiscText }}</text>
          </view>
          <view class="row">
            <text class="k">实付</text>
            <text class="v strong">{{ moneyPayText }}</text>
          </view>
          <view class="row">
            <text class="k">支付</text>
            <text class="v">{{ payStateLine }}</text>
          </view>
        </view>
      </view>

      <view v-if="order.mjsId != null && String(order.mjsId) !== ''" class="ygm-section">
        <text class="ygm-section-title">猫洁士</text>
        <view v-if="mjsProfile" class="ygm-card mjs-info-card">
          <view class="mjs-info-card__main">
            <image
              v-if="mjsAvatarDisplayUrl"
              class="mjs-info-card__avatar"
              :src="mjsAvatarDisplayUrl"
              mode="aspectFill"
            />
            <view v-else class="mjs-info-card__avatar mjs-info-card__avatar--ph">
              <text class="mjs-info-card__ph">{{ mjsNameInitial(mjsProfile) }}</text>
            </view>
            <view class="mjs-info-card__body">
              <text class="mjs-info-card__name">{{ mjsDisplayName(mjsProfile) }}</text>
              <view class="mjs-info-card__tags">
                <text v-if="hasVal(mjsProfile.mjsNo)" class="cat-tag ygm-text-muted">编号 {{ str(mjsProfile.mjsNo) }}</text>
                <text v-if="mjsProfile.rating != null && String(mjsProfile.rating) !== ''" class="cat-tag"
                  >评分 {{ str(mjsProfile.rating) }}</text
                >
                <text
                  v-if="mjsProfile.level != null && String(mjsProfile.level) !== ''"
                  class="cat-tag"
                  >等级 {{ str(mjsProfile.level)
                  }}{{
                    hasVal(mjsProfile.levelName) ? ` · ${str(mjsProfile.levelName)}` : ''
                  }}</text
                >
              </view>
              <view class="mjs-info-card__meta">
                <text v-if="mjsProfile.serviceYears != null && String(mjsProfile.serviceYears) !== ''" class="cat-meta-line"
                  >服务年限 {{ str(mjsProfile.serviceYears) }} 年</text
                >
                <text v-if="hasVal(mjsProfile.catTypes)" class="cat-meta-line"
                  >擅长猫种 {{ str(mjsProfile.catTypes) }}</text
                >
                <text v-if="hasVal(mjsProfile.intro)" class="cat-meta-line mjs-intro">{{ str(mjsProfile.intro) }}</text>
              </view>
            </view>
          </view>
        </view>
        <view v-else class="ygm-card block">
          <view class="row">
            <text class="k">猫洁士 ID</text>
            <text class="v">{{ str(order.mjsId) }}</text>
          </view>
          <text class="ygm-text-muted mjs-fallback-hint">详情加载中或档案不可用</text>
        </view>
      </view>

      <view class="foot-pad" />

      <view v-if="showPayBar || showComplete || showReviewCta" class="bottom-bar">
        <view class="bottom-inner">
          <view
            v-if="showPayBar"
            class="btn btn--primary"
            :class="{ 'btn--disabled': payLoading }"
            hover-class="btn--hit"
            @click="onPay"
          >
            <text class="btn-t">{{ payLoading ? '拉起支付…' : '去支付' }}</text>
          </view>
          <view
            v-else-if="showComplete"
            class="btn btn--primary"
            :class="{ 'btn--disabled': actionLoading }"
            hover-class="btn--hit"
            @click="onComplete"
          >
            <text class="btn-t">{{ actionLoading ? '处理中…' : '确认完成' }}</text>
          </view>
          <view v-else class="btn btn--primary" hover-class="btn--hit" @click="onReview">
            <text class="btn-t">去评价</text>
          </view>
        </view>
      </view>
    </template>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onLoad, onShow } from '@dcloudio/uni-app'
import { computed, ref, watch } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import { orderStatusLabel, orderTypeLabel, payStatusLabel } from '@/constants/orderUi'
import type { PayPrepayResult } from '@/types/openapi'
import { WX_OPENID_STORAGE_KEY } from '@/utils/authSession'
import { extractUserAvatarOssId } from '@/utils/avatarDisplay'
import { fetchOssIdToUrlMap, normalizeOssFileUrl } from '@/utils/resourceOss'
import { StorageUtil } from '@/utils/storage'
import { ThemeUtil } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'
import { requestWechatMiniProgramPay } from '@/utils/wechatPay'
import {
  formatOrderAddressLine,
  parseEmergencyContact,
  parseOrderAddressRecord,
  parseServiceBriefing,
} from '@/utils/orderDisplay'

type OrderRow = Record<string, unknown>

const loading = ref(true)
const errorMsg = ref('')
const order = ref<OrderRow | null>(null)
const orderId = ref<number | null>(null)
const actionLoading = ref(false)
const payLoading = ref(false)
/** 调起微信支付成功但服务端尚未标记已付（异步通知延迟） */
const payConfirming = ref(false)
/** 猫洁士头像：兼容 OSS 主键 /相对路径 / 绝对 URL */
const mjsAvatarDisplayUrl = ref('')

const statusCode = computed(() => {
  const s = order.value?.status
  if (typeof s === 'number') return s
  if (typeof s === 'string') return Number.parseInt(s, 10)
  return NaN
})

const payStatusVal = computed(() => {
  const p = order.value?.payStatus
  if (typeof p === 'number') return p
  if (typeof p === 'string') return Number.parseInt(p, 10)
  return NaN
})

const isPaid = computed(() => payStatusVal.value === 1)

const payFulfilled = computed(() => {
  const amt = Number(order.value?.payAmount)
  if (!Number.isFinite(amt) || amt <= 0) return true
  return isPaid.value
})

const payStateLine = computed(() => {
  const amt = Number(order.value?.payAmount)
  if (!Number.isFinite(amt) || amt <= 0) return '无需支付'
  if (payConfirming.value) return '支付结果确认中，请稍候'
  return payStatusLabel(order.value?.payStatus)
})

/** 有待付金额且未标记已付、订单未取消 */
const showPayBar = computed(() => {
  if (statusCode.value === 5) return false
  const amt = Number(order.value?.payAmount)
  if (!Number.isFinite(amt) || amt <= 0) return false
  return !isPaid.value
})

/** 待确认且已满足支付条件（0 元或已付）时可点完成 */
const showComplete = computed(() => statusCode.value === 3 && payFulfilled.value)

/** 已完成且未显式标记已评价时可点去评价（后端未返回 rated 时亦展示入口） */
const showReviewCta = computed(() => {
  if (statusCode.value !== 4) return false
  const r = order.value?.rated
  if (r === 1 || r === true || r === '1') return false
  return true
})

function str(v: unknown): string {
  if (v === null || v === undefined) return '—'
  if (typeof v === 'string') return v.length ? v : '—'
  return String(v)
}

function prettyText(v: unknown): string {
  const s = str(v)
  if (s === '—') return '—'
  return s
}

const statusText = computed(() => orderStatusLabel(order.value?.status))
const statusPillClass = computed(() => {
  const s = statusCode.value
  if (s === 4) return 'ok' // 已完成
  if (s === 5) return 'bad' // 已取消
  if (s === 2) return 'warn' // 服务中
  if (s === 1) return 'wait' // 待服务
  if (s === 3) return 'wait' // 待确认
  return 'idle'
})

function money(n: unknown): string {
  const v = Number(n)
  if (!Number.isFinite(v)) return '—'
  return `¥${v.toFixed(2)}`
}

const moneyOrigText = computed(() => money(order.value?.originalPrice))
const moneyDiscText = computed(() => {
  const v = Number(order.value?.discountAmount)
  if (!Number.isFinite(v) || v <= 0) return '—'
  return `-¥${v.toFixed(2)}`
})
const moneyPayText = computed(() => money(order.value?.payAmount))

const heroSub = computed(() => {
  const t = timeRangeText.value
  return t === '—' ? '查看订单详情与服务信息' : t
})

const serviceTypeText = computed(() => orderTypeLabel(order.value?.orderType))

const emergencyContact = computed(() => {
  if (!order.value) return null
  return parseEmergencyContact(order.value as Record<string, unknown>)
})

const briefingSection = computed(() => {
  if (!order.value) return false
  const o = order.value as Record<string, unknown>
  const b = parseServiceBriefing(o.serviceBriefing ?? o.nebulaBrief)
  if (b !== null && Object.keys(b).length > 0) return true
  const ext = o.briefingAlerts
  return Array.isArray(ext) && ext.length > 0
})

const briefingHighlights = computed((): string[] => {
  if (!order.value) return []
  const o = order.value as Record<string, unknown>
  const b = parseServiceBriefing(o.serviceBriefing ?? o.nebulaBrief)
  if (!b) return []
  const raw = b.highlights ?? b.summary ?? b.points
  if (Array.isArray(raw)) {
    return raw.map((x) => String(x)).filter((s) => s.trim())
  }
  if (typeof raw === 'string' && raw.trim()) {
    return [raw.trim()]
  }
  return []
})

const briefingAlerts = computed((): string[] => {
  if (!order.value) return []
  const o = order.value as Record<string, unknown>
  const b = parseServiceBriefing(o.serviceBriefing ?? o.nebulaBrief)
  const fromBrief = b?.alerts ?? b?.warnings
  if (Array.isArray(fromBrief)) {
    return fromBrief.map((x) => String(x)).filter((s) => s.trim())
  }
  const ext = o.briefingAlerts
  if (Array.isArray(ext)) {
    return ext.map((x) => String(x)).filter((s) => s.trim())
  }
  return []
})

const timeRangeText = computed(() => {
  const st = str(order.value?.serviceStartTime)
  const et = str(order.value?.serviceEndTime)
  if (st === '—' && et === '—') return '—'
  if (st === '—') return et
  if (et === '—') return st
  return `${st}\n至 ${et}`
})

const addressRecord = computed(() => parseOrderAddressRecord(order.value?.addressInfo))

const mjsProfile = computed(() => {
  const p = order.value?.mjsProfile
  if (p !== null && typeof p === 'object' && !Array.isArray(p)) {
    return p as Record<string, unknown>
  }
  return null
})

function formatAddressLine(o: Record<string, unknown>): string {
  return formatOrderAddressLine(o)
}

async function hydrateMjsAvatar(): Promise<void> {
  mjsAvatarDisplayUrl.value = ''
  const m = mjsProfile.value
  if (!m) return

  const oid = extractUserAvatarOssId(m as { avatar?: unknown; avatarOssId?: unknown })
  if (oid) {
    const map = await fetchOssIdToUrlMap([oid]).catch(() => ({} as Record<string, string>))
    if (map[oid]) {
      mjsAvatarDisplayUrl.value = map[oid]
      return
    }
  }

  const a = m.avatar
  if (typeof a === 'string') {
    const s = a.trim()
    if (!s) return
    if (s.startsWith('http://') || s.startsWith('https://') || s.startsWith('data:')) {
      mjsAvatarDisplayUrl.value = normalizeOssFileUrl(s)
      return
    }
    if (/^\d+$/.test(s)) return
    mjsAvatarDisplayUrl.value = normalizeOssFileUrl(s.startsWith('/') ? s : `/${s}`)
    return
  }
  if (typeof a === 'number' && Number.isFinite(a) && a > 0) {
    const id = String(Math.trunc(a))
    const map = await fetchOssIdToUrlMap([id]).catch(() => ({} as Record<string, string>))
    if (map[id]) mjsAvatarDisplayUrl.value = map[id]
  }
}

function mjsNameInitial(m: Record<string, unknown>): string {
  const n = m.nickname
  const s = typeof n === 'string' ? n.trim() : ''
  if (s.length) {
    return s.slice(0, 1)
  }
  const no = m.mjsNo
  const ms = typeof no === 'string' ? no.trim() : ''
  return ms.length ? ms.slice(0, 1) : '喵'
}

function mjsDisplayName(m: Record<string, unknown>): string {
  const n = m.nickname
  if (typeof n === 'string' && n.trim()) {
    return n.trim()
  }
  if (hasVal(m.mjsNo)) {
    return str(m.mjsNo)
  }
  return '猫洁士'
}

/**
 * 将接口返回的 catInfo（JSON 字符串 / 对象 / 数组）规范为猫咪卡片数据行。
 */
function parseCatInfoToCards(raw: unknown): Record<string, unknown>[] {
  if (raw === null || raw === undefined) {
    return []
  }
  let data: unknown
  if (typeof raw === 'string') {
    const s = raw.trim()
    if (!s) {
      return []
    }
    try {
      data = JSON.parse(s) as unknown
    } catch {
      return []
    }
  } else {
    data = raw
  }
  if (Array.isArray(data)) {
    return data.filter(
      (x): x is Record<string, unknown> => x !== null && typeof x === 'object' && !Array.isArray(x),
    )
  }
  if (typeof data === 'object' && data !== null && !Array.isArray(data)) {
    return [data as Record<string, unknown>]
  }
  return []
}

const catInfoCards = computed(() => parseCatInfoToCards(order.value?.catInfo))

/** 无法解析为 JSON 对象时的纯文本回退 */
const catInfoFallbackRaw = computed(() => {
  const raw = order.value?.catInfo
  if (raw === null || raw === undefined) {
    return ''
  }
  if (typeof raw === 'string') {
    const s = raw.trim()
    if (!s || catInfoCards.value.length > 0) {
      return ''
    }
    return s
  }
  return ''
})

function hasVal(v: unknown): boolean {
  if (v === null || v === undefined) {
    return false
  }
  const s = String(v).trim()
  return s.length > 0
}

function catAvatarSrc(c: Record<string, unknown>): string | null {
  const a = c.avatar
  if (typeof a !== 'string') {
    return null
  }
  const u = a.trim()
  if (!u) {
    return null
  }
  if (u.startsWith('http://') || u.startsWith('https://') || u.startsWith('//') || u.startsWith('/')) {
    return u
  }
  return null
}

function catNameInitial(c: Record<string, unknown>): string {
  const n = c.catName
  const s = typeof n === 'string' ? n.trim() : ''
  if (s.length) {
    return s.slice(0, 1)
  }
  return '猫'
}

async function loadOrder(): Promise<void> {
  if (orderId.value == null) {
    errorMsg.value = '缺少订单 id'
    loading.value = false
    mjsAvatarDisplayUrl.value = ''
    return
  }
  errorMsg.value = ''
  loading.value = true
  try {
    const data = await ApiClient.get<OrderRow | null | undefined>(ApiPaths.orderById(orderId.value))
    order.value = data && typeof data === 'object' ? data : null
    await hydrateMjsAvatar()
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
    order.value = null
    mjsAvatarDisplayUrl.value = ''
  } finally {
    loading.value = false
  }
}

function isMpWeixin(): boolean {
  try {
    return uni.getSystemInfoSync().uniPlatform === 'mp-weixin'
  } catch {
    return false
  }
}

async function onPay(): Promise<void> {
  if (orderId.value == null || payLoading.value) return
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
    const prepay = await ApiClient.post<PayPrepayResult>(ApiPaths.orderPayPrepay(orderId.value), {
      payWay: 1,
      wxOpenid,
    })
    if (prepay.payWay !== 1 || !prepay.wechatPayParams || typeof prepay.wechatPayParams !== 'object') {
      throw new Error('未返回微信支付参数')
    }
    await requestWechatMiniProgramPay(prepay.wechatPayParams)
    await loadOrder()
    if (!isPaid.value) {
      payConfirming.value = true
      ToastUtil.info('支付结果确认中，请稍候')
    }
  } catch (e) {
    const msg = e instanceof Error ? e.message : '支付失败'
    if (!/cancel|取消/i.test(msg)) ToastUtil.error(msg)
  } finally {
    payLoading.value = false
  }
}

function onComplete(): void {
  if (orderId.value == null) return
  if (actionLoading.value) return
  uni.showModal({
    title: '确认完成',
    content: '确认订单已完成？',
    success: async (res) => {
      if (!res.confirm) return
      actionLoading.value = true
      try {
        await ApiClient.post<void>(ApiPaths.orderComplete(orderId.value!))
        ToastUtil.success('已确认')
        await loadOrder()
      } catch {
        /* ApiClient */
      } finally {
        actionLoading.value = false
      }
    },
  })
}

function onReview(): void {
  if (orderId.value == null) return
  uni.navigateTo({ url: `/pages/order/review?id=${orderId.value}` })
}

watch(isPaid, (v) => {
  if (v) payConfirming.value = false
})

onLoad((q) => {
  const raw = q?.id
  const n = typeof raw === 'string' ? Number.parseInt(raw, 10) : Number.NaN
  orderId.value = Number.isFinite(n) ? n : null
})

onShow(() => {
  ThemeUtil.refreshNavigationBar()
  if (orderId.value != null) {
    void loadOrder()
  }
})
</script>

<style lang="scss" scoped>
.hero {
  padding: 44rpx 28rpx 26rpx;
  background: linear-gradient(
    165deg,
    rgba(217, 119, 87, 0.18) 0%,
    rgba(217, 119, 87, 0.05) 55%,
    transparent 100%
  );
  border-bottom-left-radius: 36rpx;
  border-bottom-right-radius: 36rpx;
}

.hero-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.hero-no {
  font-size: 22rpx;
  color: var(--ygm-text-muted);
}

.hero-main {
  margin-top: 18rpx;
}

.hero-price {
  display: block;
  font-size: 54rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
  letter-spacing: 1rpx;
}

.hero-sub {
  display: block;
  margin-top: 10rpx;
  font-size: var(--ygm-font-caption);
  line-height: 1.5;
}

.pay-banner {
  margin: 0 24rpx 20rpx;
  padding: 20rpx 24rpx;
  border-radius: 20rpx;
  background: rgba(217, 119, 87, 0.12);
  border: 1rpx solid rgba(217, 119, 87, 0.28);
}

.pay-banner-t {
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-primary);
  line-height: 1.5;
}

.status-pill {
  padding: 10rpx 14rpx;
  border-radius: 999rpx;
  border: 1rpx solid var(--ygm-border);
  background: var(--ygm-bg-elevated);
}
.status-pill-text {
  font-size: 22rpx;
  font-weight: 900;
  color: var(--ygm-text-secondary);
}
.status-pill.ok {
  background: rgba(34, 197, 94, 0.12);
  border-color: rgba(34, 197, 94, 0.28);
}
.status-pill.ok .status-pill-text {
  color: #16a34a;
}
.status-pill.bad {
  background: rgba(239, 68, 68, 0.1);
  border-color: rgba(239, 68, 68, 0.25);
}
.status-pill.bad .status-pill-text {
  color: #dc2626;
}
.status-pill.warn {
  background: rgba(245, 158, 11, 0.12);
  border-color: rgba(245, 158, 11, 0.28);
}
.status-pill.warn .status-pill-text {
  color: #b45309;
}
.status-pill.wait {
  background: rgba(107, 100, 92, 0.1);
}

.block .row {
  display: flex;
  padding: 12rpx 0;
  border-bottom: 1px solid var(--ygm-border);
  gap: 24rpx;
}

.block .row:last-child {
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
  word-break: break-all;
}

.v.multiline {
  white-space: pre-wrap;
}

.v.strong {
  font-weight: 900;
  color: var(--ygm-text-primary);
}

.sub-section-title {
  display: block;
  margin: 28rpx 0 16rpx;
  padding: 0 8rpx;
  font-size: 28rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.cat-cards {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.cat-info-card {
  padding: 24rpx 26rpx;
  border-radius: var(--ygm-radius-card, 24rpx);
  border: 1rpx solid var(--ygm-border);
  box-sizing: border-box;
}

.cat-info-card--hit {
  opacity: 0.96;
}

.cat-info-card__main {
  display: flex;
  flex-direction: row;
  align-items: flex-start;
  gap: 22rpx;
}

.cat-info-card__avatar {
  width: 112rpx;
  height: 112rpx;
  border-radius: 22rpx;
  flex-shrink: 0;
  background: var(--ygm-bg-elevated);
}

.cat-info-card__avatar--ph {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(145deg, rgba(217, 119, 87, 0.2), rgba(217, 119, 87, 0.06));
  border: 1rpx solid rgba(217, 119, 87, 0.22);
}

.cat-info-card__ph {
  font-size: 40rpx;
  font-weight: 900;
  color: var(--ygm-primary);
}

.cat-info-card__body {
  flex: 1;
  min-width: 0;
}

.cat-info-card__name {
  display: block;
  font-size: 32rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
  line-height: 1.35;
}

.cat-info-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx 14rpx;
  margin-top: 12rpx;
}

.cat-tag {
  font-size: 22rpx;
  line-height: 1.4;
  padding: 6rpx 14rpx;
  border-radius: 999rpx;
  background: var(--ygm-bg-elevated);
  border: 1rpx solid var(--ygm-border);
  color: var(--ygm-text-secondary);
}

.cat-info-card__meta {
  margin-top: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid var(--ygm-border);
}

.cat-meta-line {
  display: block;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text);
  line-height: 1.55;
  margin-top: 6rpx;
}

.cat-meta-line:first-child {
  margin-top: 0;
}

.cat-info-fallback {
  padding: 24rpx 26rpx;
}

.cat-info-fallback__label {
  display: block;
  font-size: 22rpx;
  margin-bottom: 12rpx;
}

.cat-info-fallback__text {
  display: block;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text);
  line-height: 1.55;
  white-space: pre-wrap;
  word-break: break-all;
}

.cat-info-empty {
  padding: 28rpx 26rpx;
  text-align: center;
}

.addr-info-card {
  padding: 24rpx 26rpx;
  border-radius: var(--ygm-radius-card, 24rpx);
  border: 1rpx solid var(--ygm-border);
  box-sizing: border-box;
}

.addr-name {
  display: block;
  font-size: 32rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
}

.addr-line {
  display: block;
  margin-top: 10rpx;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text);
  line-height: 1.5;
  word-break: break-all;
}

.addr-line--main {
  margin-top: 14rpx;
  font-size: 28rpx;
  font-weight: 650;
  color: var(--ygm-text-primary);
}

.addr-remark {
  display: block;
  margin-top: 14rpx;
  font-size: 24rpx;
  line-height: 1.45;
}

.addr-info-empty {
  padding: 28rpx 26rpx;
  text-align: center;
}

.mjs-info-card {
  padding: 24rpx 26rpx;
  border-radius: var(--ygm-radius-card, 24rpx);
  border: 1rpx solid var(--ygm-border);
  box-sizing: border-box;
}

.mjs-info-card__main {
  display: flex;
  flex-direction: row;
  align-items: flex-start;
  gap: 22rpx;
}

.mjs-info-card__avatar {
  width: 112rpx;
  height: 112rpx;
  border-radius: 22rpx;
  flex-shrink: 0;
  background: var(--ygm-bg-elevated);
}

.mjs-info-card__avatar--ph {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(145deg, rgba(120, 113, 108, 0.18), rgba(120, 113, 108, 0.06));
  border: 1rpx solid var(--ygm-border);
}

.mjs-info-card__ph {
  font-size: 40rpx;
  font-weight: 900;
  color: var(--ygm-text-secondary);
}

.mjs-info-card__body {
  flex: 1;
  min-width: 0;
}

.mjs-info-card__name {
  display: block;
  font-size: 32rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
  line-height: 1.35;
}

.mjs-info-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx 14rpx;
  margin-top: 12rpx;
}

.mjs-info-card__meta {
  margin-top: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid var(--ygm-border);
}

.mjs-intro {
  white-space: pre-wrap;
  word-break: break-all;
}

.mjs-fallback-hint {
  display: block;
  padding: 12rpx 0 0;
  font-size: 24rpx;
}

.foot-pad {
  height: 36rpx;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 110rpx; /* 与 tabBar 高度对齐 */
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

.btn {
  width: 100%;
  padding: 22rpx 24rpx;
  border-radius: 24rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn--primary {
  background: linear-gradient(145deg, var(--ygm-primary), #c2410c);
  box-shadow: 0 14rpx 36rpx rgba(217, 119, 87, 0.28);
}

.btn--hit {
  opacity: 0.92;
  transform: translateY(1rpx);
}

.btn--disabled {
  opacity: 0.55;
  pointer-events: none;
}

.btn-t {
  color: #fffaf5;
  font-size: 30rpx;
  font-weight: 800;
}

.hint-inline {
  display: block;
  margin-top: 12rpx;
  font-size: 22rpx;
  line-height: 1.45;
}

.briefing-card {
  border: 1rpx solid rgba(217, 119, 87, 0.22);
  background: rgba(255, 255, 255, 0.85);
}
.brief-block {
  margin-bottom: 18rpx;
}
.brief-block:last-child {
  margin-bottom: 0;
}
.brief-label {
  display: block;
  font-size: 24rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
  margin-bottom: 8rpx;
}
.brief-line {
  display: block;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text);
  line-height: 1.5;
  margin-top: 6rpx;
}
.brief-line.alert {
  color: #b45309;
  font-weight: 700;
}
.brief-block--alert {
  padding: 16rpx;
  border-radius: 16rpx;
  background: rgba(245, 158, 11, 0.1);
  border: 1rpx solid rgba(245, 158, 11, 0.35);
}
</style>

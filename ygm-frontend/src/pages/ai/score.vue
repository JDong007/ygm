<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll" :show-scrollbar="false">
      <view class="hero">
        <view class="hero-badge">AI 猫咪评分</view>
        <text class="hero-title">看看 Ta 有几分可爱</text>
        <text class="hero-sub">上传猫咪清晰正面照，相册/拍照会以图片文件直传服务端，由多模态模型读图评分（需登录）</text>
        <text class="hero-disclaimer">评分结果仅供娱乐与参考，不作为健康或品种鉴定依据。</text>
      </view>

      <view class="layer">
        <view class="layer-head">
          <view class="layer-accent" />
          <view class="layer-titles">
            <text class="layer-title">猫咪照片</text>
            <text class="layer-sub">本地照片 multipart 上传，无需先传 OSS</text>
          </view>
        </view>

        <view class="photo-shell" hover-class="photo-shell--hit" @click="pickImage">
          <image v-if="previewSrc" class="photo-img" :src="previewSrc" mode="aspectFill" />
          <view v-else class="photo-empty">
            <uni-icons type="camera-filled" :size="48" :color="iconMuted" />
            <text class="photo-empty-t">点击选择或拍摄照片</text>
            <text class="photo-empty-h">建议光线充足、猫咪五官清晰</text>
          </view>
          <view v-if="phase !== 'idle'" class="photo-mask">
            <text class="photo-mask-t">AI 评分中…</text>
          </view>
        </view>

        <view v-if="previewSrc" class="photo-actions">
          <view class="text-btn" hover-class="text-btn--hit" @click.stop="clearImage">
            <text class="text-btn-t">重新选择</text>
          </view>
        </view>

        <view class="divider">
          <text class="divider-t">或</text>
        </view>

        <view class="url-block">
          <text class="url-label">使用已有图片链接（可选）</text>
          <uni-easyinput
            v-model="manualPhotoUrl"
            :inputBorder="true"
            placeholder="https:// 开头的可访问图片地址"
            :disabled="phase !== 'idle'"
          />
        </view>

        <view class="opt-row">
          <text class="opt-label">关联猫咪档案 ID</text>
          <uni-easyinput
            v-model="catIdInput"
            :inputBorder="true"
            type="number"
            placeholder="选填，可在「我的猫咪」中查看"
            :disabled="phase !== 'idle'"
          />
        </view>

        <view
          class="cta"
          :class="{ 'cta--disabled': !canSubmit || phase !== 'idle' }"
          hover-class="cta--hit"
          @click="submit"
        >
          <uni-icons type="star-filled" :size="22" color="#fffaf5" />
          <text class="cta-t">{{ primaryCtaText }}</text>
        </view>

        <text class="foot-hint ygm-text-muted">评分由服务端 AI 读图生成；未接入 DashScope 时使用演示算法便于联调。</text>
      </view>

      <view v-if="result" class="layer layer--result">
        <view class="layer-head">
          <view class="layer-accent layer-accent--gold" />
          <view class="layer-titles">
            <text class="layer-title">评分报告</text>
            <text class="layer-sub">本次 AI 输出结果</text>
          </view>
        </view>

        <view class="overall-card">
          <text class="overall-label">综合分</text>
          <text class="overall-num">{{ overallDisplay }}</text>
          <text class="overall-unit">/ 100</text>
        </view>

        <view class="dim-list">
          <view v-for="d in dimensionRows" :key="d.key" class="dim-row">
            <view class="dim-top">
              <text class="dim-name">{{ d.label }}</text>
              <text class="dim-val">{{ d.score }}</text>
            </view>
            <view class="dim-track">
              <view class="dim-fill" :style="{ width: d.pct + '%' }" />
            </view>
          </view>
        </view>

        <view v-if="breedHint" class="hint-card">
          <uni-icons type="info-filled" :size="18" :color="iconPrimarySoft" />
          <text class="hint-t">{{ breedHint }}</text>
        </view>

        <view v-if="reportUrl" class="report-row">
          <view class="report-btn" hover-class="report-btn--hit" @click="openReportUrl">
            <uni-icons type="paperplane" :size="20" color="#fffaf5" />
            <text class="report-btn-t">查看成绩单链接</text>
          </view>
        </view>
      </view>

      <view class="scroll-pad" />
    </scroll-view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import type { YgmScoreRequest } from '@/types/openapi'
import { ThemeUtil, themeRef } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'
import { StorageUtil } from '@/utils/storage'

type Phase = 'idle' | 'scoring'

const previewSrc = ref('')
const pickedLocalPath = ref('')
const manualPhotoUrl = ref('')
const catIdInput = ref('')
const phase = ref<Phase>('idle')
const result = ref<Record<string, unknown> | null>(null)

const iconMuted = computed(() => {
  const t = themeRef.value
  return t === 'dark' ? '#a1a1aa' : t === 'cream-yellow' ? '#8a7a62' : '#78716c'
})

const iconPrimarySoft = computed(() =>
  themeRef.value === 'dark' ? '#fdba74' : themeRef.value === 'cream-yellow' ? '#b45309' : '#d97757',
)

const canSubmit = computed(() => {
  if (phase.value !== 'idle') return false
  if (pickedLocalPath.value.trim()) return true
  if (manualPhotoUrl.value.trim()) return true
  return false
})

const primaryCtaText = computed(() => {
  if (pickedLocalPath.value.trim()) return '上传并 AI 评分'
  if (manualPhotoUrl.value.trim()) return '使用链接评分'
  return '请先选择照片或填写链接'
})

const overallDisplay = computed(() => {
  const n = numScore(result.value?.overallScore)
  return Number.isFinite(n) ? String(Math.round(n)) : '—'
})

const breedHint = computed(() => {
  const h = result.value?.breedRankHint
  return typeof h === 'string' && h.trim() ? h.trim() : ''
})

const reportUrl = computed(() => {
  const u = result.value?.reportCardUrl
  return typeof u === 'string' && u.trim() ? u.trim() : ''
})

type DimRow = { key: string; label: string; score: number; pct: number }

const dimensionRows = computed<DimRow[]>(() => {
  const r = result.value
  if (!r) return []
  const defs: { key: string; label: string; field: string }[] = [
    { key: 'appearance', label: '颜值', field: 'appearanceScore' },
    { key: 'cuteness', label: '可爱度', field: 'cutenessScore' },
    { key: 'health', label: '健康度', field: 'healthScore' },
    { key: 'activity', label: '活力', field: 'activityScore' },
  ]
  return defs.map((d) => {
    const score = Math.max(0, Math.min(100, numScore((r as Record<string, unknown>)[d.field])))
    return { key: d.key, label: d.label, score, pct: score }
  })
})

function numScore(v: unknown): number {
  const n = typeof v === 'number' ? v : typeof v === 'string' ? Number.parseFloat(v) : Number.NaN
  return Number.isFinite(n) ? n : Number.NaN
}

function ensureLoggedIn(): boolean {
  const t = StorageUtil.get<string>('ygm_token', '')
  if (typeof t !== 'string' || !t.trim()) {
    ToastUtil.info('请先登录后再使用 AI 评分')
    uni.navigateTo({ url: '/pages/auth/login' })
    return false
  }
  return true
}

function pickImage(): void {
  if (phase.value !== 'idle') return
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const p = res.tempFilePaths?.[0]
      if (!p) return
      pickedLocalPath.value = p
      previewSrc.value = p
      manualPhotoUrl.value = ''
      result.value = null
    },
  })
}

function clearImage(): void {
  if (phase.value !== 'idle') return
  pickedLocalPath.value = ''
  previewSrc.value = ''
  result.value = null
}

/** 未填返回 undefined；非法返回 invalid */
function parseOptionalCatId(): number | undefined | 'invalid' {
  const cidRaw = catIdInput.value.trim()
  if (!cidRaw) return undefined
  const n = Number.parseInt(cidRaw, 10)
  if (!Number.isFinite(n)) return 'invalid'
  return n
}

async function submit(): Promise<void> {
  if (!ensureLoggedIn()) return
  if (!canSubmit.value) {
    ToastUtil.info('请先选择猫咪照片或填写可访问的图片链接')
    return
  }

  const catOpt = parseOptionalCatId()
  if (catOpt === 'invalid') {
    ToastUtil.error('档案 ID 须为数字')
    return
  }

  const localPath = pickedLocalPath.value.trim()
  if (localPath) {
    const formData: Record<string, string | number | undefined | null> = {}
    if (catOpt !== undefined) {
      formData.catId = catOpt
    }

    phase.value = 'scoring'
    try {
      const data = await ApiClient.uploadFile<Record<string, unknown>>(
        ApiPaths.catScoreScoreUpload,
        localPath,
        /** DashScope 多模态推理常超过默认 30s，避免客户端先超时无响应 */
        { formData, timeoutMs: 120_000 },
      )
      result.value = data && typeof data === 'object' ? data : null
      if (result.value) {
        ToastUtil.success('评分完成')
      } else {
        ToastUtil.info('未返回评分数据')
      }
    } catch {
      result.value = null
    } finally {
      phase.value = 'idle'
    }
    return
  }

  const manual = manualPhotoUrl.value.trim()
  if (!manual) {
    ToastUtil.info('请填写图片链接')
    return
  }

  const body: YgmScoreRequest = {
    photoUrl: manual,
    catId: catOpt,
  }

  phase.value = 'scoring'
  try {
    const data = await ApiClient.post<Record<string, unknown> | null | undefined>(
      ApiPaths.catScoreScore,
      body,
    )
    result.value = data && typeof data === 'object' ? data : null
    if (result.value) {
      ToastUtil.success('评分完成')
    } else {
      ToastUtil.info('未返回评分数据')
    }
  } catch {
    result.value = null
  } finally {
    phase.value = 'idle'
  }
}

function openReportUrl(): void {
  const u = reportUrl.value
  if (!u) return
  // #ifdef H5
  window.open(u, '_blank')
  // #endif
  // #ifndef H5
  uni.setClipboardData({
    data: u,
    success: () => ToastUtil.success('成绩单链接已复制，可在浏览器打开'),
  })
  // #endif
}

onShow(() => {
  ThemeUtil.refreshNavigationBar()
})
</script>

<style lang="scss" scoped>
.scroll {
  max-height: 100vh;
  box-sizing: border-box;
}

.scroll-pad {
  height: calc(32rpx + env(safe-area-inset-bottom));
}

.hero {
  padding: 36rpx 8rpx 28rpx;
  margin-bottom: 8rpx;
}

.hero-badge {
  align-self: flex-start;
  padding: 8rpx 20rpx;
  border-radius: 999rpx;
  font-size: 22rpx;
  font-weight: 800;
  color: var(--ygm-primary);
  background: rgba(217, 119, 87, 0.12);
  border: 1rpx solid rgba(217, 119, 87, 0.22);
  display: inline-block;
  margin-bottom: 18rpx;
}

.hero-title {
  display: block;
  font-size: 44rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
  letter-spacing: -0.02em;
  line-height: 1.2;
}

.hero-sub {
  display: block;
  margin-top: 14rpx;
  font-size: 26rpx;
  color: var(--ygm-text-muted);
  line-height: 1.55;
}

.hero-disclaimer {
  display: block;
  margin-top: 16rpx;
  padding: 14rpx 18rpx;
  border-radius: 16rpx;
  font-size: 24rpx;
  color: var(--ygm-text-secondary);
  line-height: 1.5;
  background: rgba(120, 113, 108, 0.08);
  border: 1rpx solid var(--ygm-border);
}

.layer {
  margin-bottom: 28rpx;
  padding: 28rpx 24rpx 32rpx;
  border-radius: 36rpx;
  background: var(--ygm-bg-card);
  border: 1rpx solid var(--ygm-border);
  box-shadow: 0 12rpx 36rpx var(--ygm-shadow);
}

.layer--result {
  background: linear-gradient(180deg, var(--ygm-bg-card) 0%, rgba(250, 249, 246, 0.97) 100%);
}

.layer-head {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.layer-accent {
  width: 8rpx;
  min-height: 64rpx;
  border-radius: 999rpx;
  background: linear-gradient(180deg, var(--ygm-primary), rgba(217, 119, 87, 0.35));
  flex-shrink: 0;
  margin-top: 4rpx;
}

.layer-accent--gold {
  background: linear-gradient(180deg, #e8a55f, rgba(232, 165, 95, 0.35));
}

.layer-titles {
  flex: 1;
  min-width: 0;
}

.layer-title {
  display: block;
  font-size: 32rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.layer-sub {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: var(--ygm-text-muted);
  line-height: 1.45;
}

.photo-shell {
  position: relative;
  width: 100%;
  height: 420rpx;
  border-radius: 28rpx;
  overflow: hidden;
  background: var(--ygm-bg-page);
  border: 1rpx dashed rgba(217, 119, 87, 0.35);
}

.photo-shell--hit {
  opacity: 0.96;
}

.photo-img {
  width: 100%;
  height: 100%;
  display: block;
}

.photo-empty {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 24rpx;
}

.photo-empty-t {
  font-size: 30rpx;
  font-weight: 700;
  color: var(--ygm-text-secondary);
}

.photo-empty-h {
  font-size: 24rpx;
  color: var(--ygm-text-muted);
}

.photo-mask {
  position: absolute;
  inset: 0;
  background: rgba(28, 25, 23, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
}

.photo-mask-t {
  font-size: 28rpx;
  font-weight: 700;
  color: #fffaf5;
}

.photo-actions {
  margin-top: 16rpx;
  display: flex;
  justify-content: flex-end;
}

.text-btn {
  padding: 8rpx 12rpx;
}

.text-btn--hit {
  opacity: 0.85;
}

.text-btn-t {
  font-size: 26rpx;
  font-weight: 700;
  color: var(--ygm-primary);
}

.divider {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 28rpx 0 20rpx;
}

.divider-t {
  font-size: 24rpx;
  color: var(--ygm-text-muted);
  padding: 0 20rpx;
}

.url-block {
  margin-bottom: 24rpx;
}

.url-label {
  display: block;
  font-size: 26rpx;
  font-weight: 600;
  color: var(--ygm-text-secondary);
  margin-bottom: 12rpx;
}

.opt-row {
  margin-bottom: 28rpx;
}

.opt-label {
  display: block;
  font-size: 26rpx;
  font-weight: 600;
  color: var(--ygm-text-secondary);
  margin-bottom: 12rpx;
}

.cta {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 26rpx 24rpx;
  border-radius: 28rpx;
  background: linear-gradient(145deg, var(--ygm-primary), #c2410c);
  box-shadow: 0 14rpx 36rpx rgba(217, 119, 87, 0.28);
}

.cta--hit {
  opacity: 0.92;
}

.cta--disabled {
  opacity: 0.5;
  pointer-events: none;
}

.cta-t {
  font-size: 30rpx;
  font-weight: 800;
  color: #fffaf5;
}

.foot-hint {
  display: block;
  margin-top: 20rpx;
  font-size: 22rpx;
  line-height: 1.5;
}

.overall-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 32rpx 20rpx 36rpx;
  border-radius: 28rpx;
  background: linear-gradient(145deg, rgba(217, 119, 87, 0.12), rgba(232, 165, 95, 0.08));
  border: 1rpx solid rgba(217, 119, 87, 0.2);
  margin-bottom: 28rpx;
}

.overall-label {
  font-size: 26rpx;
  font-weight: 700;
  color: var(--ygm-text-secondary);
}

.overall-num {
  margin-top: 8rpx;
  font-size: 88rpx;
  font-weight: 900;
  color: var(--ygm-primary);
  line-height: 1;
}

.overall-unit {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: var(--ygm-text-muted);
}

.dim-list {
  display: flex;
  flex-direction: column;
  gap: 22rpx;
  margin-bottom: 24rpx;
}

.dim-row {
  padding: 4rpx 0;
}

.dim-top {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 10rpx;
}

.dim-name {
  font-size: 28rpx;
  font-weight: 700;
  color: var(--ygm-text-primary);
}

.dim-val {
  font-size: 28rpx;
  font-weight: 800;
  color: var(--ygm-text-secondary);
}

.dim-track {
  height: 16rpx;
  border-radius: 999rpx;
  background: var(--ygm-bg-elevated);
  overflow: hidden;
  border: 1rpx solid var(--ygm-border);
}

.dim-fill {
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, var(--ygm-primary), #e8a55f);
  transition: width 0.35s ease;
}

.hint-card {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
  padding: 20rpx 22rpx;
  border-radius: 24rpx;
  background: var(--ygm-bg-page);
  border: 1rpx solid var(--ygm-border);
  margin-bottom: 20rpx;
}

.hint-t {
  flex: 1;
  font-size: 26rpx;
  color: var(--ygm-text-secondary);
  line-height: 1.5;
}

.report-row {
  margin-top: 8rpx;
}

.report-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  padding: 22rpx 24rpx;
  border-radius: 24rpx;
  background: linear-gradient(145deg, #57534e, #44403c);
  box-shadow: 0 10rpx 28rpx rgba(28, 25, 23, 0.12);
}

.report-btn--hit {
  opacity: 0.92;
}

.report-btn-t {
  font-size: 28rpx;
  font-weight: 800;
  color: #fffaf5;
}
</style>

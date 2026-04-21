<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll" :show-scrollbar="false">
      <view class="hero">
        <view class="badge">升级身份</view>
        <text class="title">铲屎官升级成为猫洁士</text>
        <text class="sub">完成认证与申请后即可接单，获得更多权益与曝光。</text>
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
          <view class="status ygm-card">
            <view class="status-row">
              <text class="status-title">当前状态</text>
              <view class="pill" :class="pillClass">
                <text class="pill-text">{{ statusText }}</text>
              </view>
            </view>
            <text class="ygm-text-muted status-sub">{{ statusSub }}</text>
          </view>

          <view class="form ygm-card">
            <text class="form-title">申请资料</text>
            <text class="ygm-text-muted form-sub">提交申请前请先填写资料（必填）。</text>

            <view class="field">
              <text class="label">身份证照片</text>
              <text class="ygm-text-muted form-sub">需上传正反面（必填）。</text>
              <view class="idcard-grid">
                <view class="idcard-item" @click="pickIdCard('front')">
                  <image v-if="idCardFrontUrl" class="idcard-img" :src="idCardFrontUrl" mode="aspectFill" />
                  <view v-else class="idcard-ph">
                    <text class="idcard-ph-t">正面</text>
                    <text class="idcard-ph-s ygm-text-muted">点击上传</text>
                  </view>
                  <view v-if="idCardUploading" class="idcard-mask">
                    <text class="idcard-mask-t">上传中…</text>
                  </view>
                </view>
                <view class="idcard-item" @click="pickIdCard('back')">
                  <image v-if="idCardBackUrl" class="idcard-img" :src="idCardBackUrl" mode="aspectFill" />
                  <view v-else class="idcard-ph">
                    <text class="idcard-ph-t">反面</text>
                    <text class="idcard-ph-s ygm-text-muted">点击上传</text>
                  </view>
                  <view v-if="idCardUploading" class="idcard-mask">
                    <text class="idcard-mask-t">上传中…</text>
                  </view>
                </view>
              </view>
            </view>

            <view class="field">
              <text class="label">养猫年限</text>
              <uni-easyinput v-model="serviceYears" type="number" :inputBorder="false" placeholder="例如：3" />
            </view>
            <view class="field">
              <text class="label">擅长类型</text>
              <uni-easyinput
                v-model="catTypes"
                :inputBorder="false"
                placeholder="例如：英短、布偶（用逗号分隔）"
              />
            </view>
            <view class="field">
              <text class="label">个人简介</text>
              <uni-easyinput
                v-model="intro"
                type="textarea"
                :maxlength="200"
                :inputBorder="false"
                placeholder="简单介绍你的养猫经验、服务风格等…"
                :autoHeight="true"
              />
              <view class="hint-row">
                <text class="ygm-text-muted">{{ intro.length }}/200</text>
              </view>
            </view>
          </view>

          <view class="steps ygm-card">
            <text class="steps-title">升级流程</text>
            <view class="step" v-for="s in stepList" :key="s.no">
              <view class="dot" :class="{ on: s.done }" />
              <view class="step-body">
                <text class="step-title">{{ s.title }}</text>
                <text class="step-sub ygm-text-muted">{{ s.sub }}</text>
              </view>
            </view>
          </view>

          <view class="ygm-card tips">
            <text class="tips-title">保证金与权益</text>
            <text class="ygm-text-muted tips-sub">
              保证金用于平台服务保障。通过审核后将解锁接单与推荐权益。
            </text>
            <view class="kv">
              <text class="k">保证金（参考）</text>
              <text class="v">{{ depositAmountText }}</text>
            </view>
            <view class="kv">
              <text class="k">安全等级</text>
              <text class="v link" @click="go('/pages/mjs/safety-level')">查看</text>
            </view>
            <view class="kv">
              <text class="k">等级规则</text>
              <text class="v link" @click="go('/pages/mjs/level-thresholds')">查看</text>
            </view>
          </view>

          <view class="actions">
            <!-- 待审核/培训中：按需求仅保留“撤回”入口，不展示“查看申请状态”按钮 -->
            <view v-if="showOnlyRevoke" class="revoke-btn revoke-btn--solo" hover-class="revoke-btn--hit" @click="revoke">
              <text class="revoke-btn-text">撤回申请</text>
            </view>

            <template v-else>
              <view
                class="submit-btn"
                :class="{
                  'submit-btn--disabled':
                    submitting ||
                  ((applyStatus === undefined || applyStatus === 4) && !canSubmit) ||
                  applyStatus === 3,
                }"
                hover-class="submit-btn--active"
                @click="submit"
              >
                <text class="submit-btn-text">{{ submitting ? '提交中…' : buttonText }}</text>
              </view>

              <view v-if="canRevoke" class="revoke-btn" hover-class="revoke-btn--hit" @click="revoke">
                <text class="revoke-btn-text">撤回申请</text>
              </view>
            </template>
          </view>

          <view v-if="applyStatus === 3" class="ygm-card toggle-card">
            <view class="toggle-row">
              <view class="toggle-left">
                <text class="toggle-title">喵洁士接单功能</text>
                <text class="ygm-text-muted toggle-sub">
                  {{ cleanerEnabled ? '已启用：可被推荐、可被选择' : '已禁用：不再推荐、不可被选择' }}
                </text>
              </view>
              <switch :checked="cleanerEnabled" @change="onToggleCleaner" />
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
import { AppConfig } from '@/constants/config'
import { ApiPaths } from '@/constants/apiPaths'
import type { CleanerApplyVo } from '@/types/domain'
import { uploadOssFile } from '@/utils/ossUpload'
import { fetchOssIdToUrlMap } from '@/utils/resourceOss'
import { ThemeUtil } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'
import { StorageUtil } from '@/utils/storage'

const loading = ref(true)
const submitting = ref(false)
const errorMsg = ref('')
const row = ref<CleanerApplyVo | null>(null)
const serviceYears = ref('')
const catTypes = ref('')
const intro = ref('')
const cleanerEnabled = ref(false)
const idCardFrontOssId = ref<string | null>(null)
const idCardBackOssId = ref<string | null>(null)
const idCardFrontUrl = ref('')
const idCardBackUrl = ref('')
const idCardUploading = ref(false)

const DRAFT_KEY = 'ygm_cleaner_apply_draft'

function go(url: string): void {
  uni.navigateTo({ url }).catch(() => ToastUtil.info('页面尚未实现'))
}

const applyStatus = computed(() => (typeof row.value?.applyStatus === 'number' ? row.value!.applyStatus : undefined))
// 按需求：只有已提交且未结束（待审核/培训中）允许撤回
const canRevoke = computed(() => Boolean(row.value?.id) && (applyStatus.value === 1 || applyStatus.value === 2))
const showOnlyRevoke = computed(() => applyStatus.value === 1 || applyStatus.value === 2)

const statusText = computed(() => {
  const s = applyStatus.value
  if (s === 0) return '未申请'
  if (s === 1) return '待审核'
  if (s === 2) return '培训中'
  if (s === 3) return '已通过'
  if (s === 4) return '拒绝'
  return '未申请'
})

const pillClass = computed(() => {
  const s = applyStatus.value
  if (s === 3) return 'ok'
  if (s === 4) return 'bad'
  if (s === 2) return 'warn'
  if (s === 1) return 'wait'
  return 'idle'
})

const statusSub = computed(() => {
  const s = applyStatus.value
  if (s === 0) return '完善资料后可提交申请。'
  if (s === 1) return '资料已提交，等待平台审核。'
  if (s === 2) return '请按指引完成培训与认证流程。'
  if (s === 3) return '恭喜！你已成为猫洁士，可以开始接单了。'
  if (s === 4) return '申请未通过，可完善资料后再次提交。'
  return '完善资料后可提交申请。'
})

const depositAmountText = computed(() => {
  const v = row.value?.depositAmount
  if (v === null || v === undefined || v === '') return '¥500（以运营配置为准）'
  return `¥${String(v)}（以运营配置为准）`
})

const stepList = computed(() => {
  const s = applyStatus.value
  const has = Boolean(row.value?.id) && s !== 0
  return [
    { no: 1, title: '完善资料', sub: '填写养猫年限、擅长类型、个人简介等', done: has },
    { no: 2, title: '提交申请', sub: '提交后进入审核流程', done: has && (s === 1 || s === 2 || s === 3 || s === 4) },
    { no: 3, title: '培训与审核', sub: '按要求完成培训；平台完成审核', done: s === 2 || s === 3 },
    { no: 4, title: '成为猫洁士', sub: '解锁接单与推荐权益', done: s === 3 },
  ]
})

const buttonText = computed(() => {
  const s = applyStatus.value
  if (s === 3) return '已通过（去接单）'
  if (s === 4) return '重新提交申请'
  return '提交申请'
})

const canSubmit = computed(() => {
  const y = Number(serviceYears.value)
  if (!Number.isFinite(y) || y < 0) return false
  if (!catTypes.value.trim()) return false
  if (!intro.value.trim()) return false
  if (!idCardFrontOssId.value || !idCardBackOssId.value) return false
  return true
})

function toViewUrl(ossId: string): string {
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  return `${base}${ApiPaths.resourceOssDownload(ossId)}`
}

async function hydrateIdCardUrls(): Promise<void> {
  const ids: string[] = []
  if (idCardFrontOssId.value) ids.push(idCardFrontOssId.value)
  if (idCardBackOssId.value) ids.push(idCardBackOssId.value)
  if (ids.length === 0) return
  const map = await fetchOssIdToUrlMap(ids)
  if (idCardFrontOssId.value && map[idCardFrontOssId.value]) idCardFrontUrl.value = map[idCardFrontOssId.value]
  if (idCardBackOssId.value && map[idCardBackOssId.value]) idCardBackUrl.value = map[idCardBackOssId.value]
}

async function pickIdCard(side: 'front' | 'back'): Promise<void> {
  if (submitting.value || idCardUploading.value) return
  await new Promise<void>((resolve, reject) => {
    uni.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: async (res) => {
        try {
          const p = (res as any).tempFilePaths?.[0] as string | undefined
          if (!p) return resolve()
          idCardUploading.value = true
          ApiClient.loading('上传中…')
          const meta = await uploadOssFile(p)
          const ossId = String(meta.ossId)
          const url = meta.url || toViewUrl(ossId)
          if (side === 'front') {
            idCardFrontOssId.value = ossId
            idCardFrontUrl.value = url
          } else {
            idCardBackOssId.value = ossId
            idCardBackUrl.value = url
          }
          resolve()
        } catch (e) {
          reject(e)
        } finally {
          idCardUploading.value = false
          ApiClient.hideLoading()
        }
      },
      fail: reject,
    })
  }).catch(() => ToastUtil.info('未选择图片'))
}

async function load(): Promise<void> {
  errorMsg.value = ''
  loading.value = true
  try {
    const data = await ApiClient.get<CleanerApplyVo | null | undefined>(ApiPaths.cleanerApplyMine)
    row.value = (data as CleanerApplyVo) || null
    serviceYears.value = row.value?.serviceYears == null ? '' : String(row.value?.serviceYears)
    catTypes.value = typeof row.value?.catTypes === 'string' ? row.value!.catTypes : ''
    intro.value = typeof row.value?.intro === 'string' ? row.value!.intro : ''
    cleanerEnabled.value = (row.value?.status ?? 0) === 1
    idCardFrontOssId.value = row.value?.idCardFrontOssId == null ? null : String(row.value?.idCardFrontOssId)
    idCardBackOssId.value = row.value?.idCardBackOssId == null ? null : String(row.value?.idCardBackOssId)
    idCardFrontUrl.value = ''
    idCardBackUrl.value = ''
    await hydrateIdCardUrls()

    // 若未申请（后端返回空），尝试回显本地草稿
    if (!row.value?.id) {
      const draft = StorageUtil.get<{
        serviceYears?: string
        catTypes?: string
        intro?: string
        idCardFrontOssId?: string
        idCardBackOssId?: string
      }>(DRAFT_KEY)
      if (draft && typeof draft === 'object') {
        if (typeof draft.serviceYears === 'string') serviceYears.value = draft.serviceYears
        if (typeof draft.catTypes === 'string') catTypes.value = draft.catTypes
        if (typeof draft.intro === 'string') intro.value = draft.intro
        if (typeof draft.idCardFrontOssId === 'string') idCardFrontOssId.value = draft.idCardFrontOssId
        if (typeof draft.idCardBackOssId === 'string') idCardBackOssId.value = draft.idCardBackOssId
        await hydrateIdCardUrls()
      }
    }
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
    row.value = null
  } finally {
    loading.value = false
  }
}

async function revoke(): Promise<void> {
  if (submitting.value) return
  if (!canRevoke.value) return

  const ok = await new Promise<boolean>((resolve) => {
    uni.showModal({
      title: '撤回申请',
      content: '撤回后会保留资料记录，但申请状态会变为“未申请”。再次提交会重新进入待审核。',
      confirmText: '撤回',
      cancelText: '取消',
      success: (res) => resolve(Boolean((res as any).confirm)),
      fail: () => resolve(false),
    })
  })
  if (!ok) return

  // 撤销前保留草稿，方便后续再次提交
  StorageUtil.set(DRAFT_KEY, {
    serviceYears: serviceYears.value,
    catTypes: catTypes.value,
    intro: intro.value,
    idCardFrontOssId: idCardFrontOssId.value,
    idCardBackOssId: idCardBackOssId.value,
  })

  submitting.value = true
  ApiClient.loading('处理中…')
  try {
    await ApiClient.post<void>(ApiPaths.cleanerApplyRevoke)
    ToastUtil.success('已撤销')
    await load()
  } catch (e) {
    ToastUtil.error(e instanceof Error ? e.message : '撤销失败')
  } finally {
    submitting.value = false
    ApiClient.hideLoading()
  }
}

async function onToggleCleaner(e: unknown): Promise<void> {
  const detail = (e as { detail?: { value?: boolean } }).detail
  if (submitting.value) return
  if (applyStatus.value !== 3) return
  const next = Boolean(detail?.value)
  submitting.value = true
  ApiClient.loading('保存中…')
  try {
    await ApiClient.put<void>(ApiPaths.cleanerProfile, { status: next ? 1 : 0 })
    cleanerEnabled.value = next
    ToastUtil.success('已保存')
    await load()
  } catch (err) {
    ToastUtil.error(err instanceof Error ? err.message : '保存失败')
    cleanerEnabled.value = !next
  } finally {
    submitting.value = false
    ApiClient.hideLoading()
  }
}

async function submit(): Promise<void> {
  if (submitting.value) return
  if (applyStatus.value === 3) {
    ToastUtil.info('你已通过审核，可在下方开关启用/禁用接单')
    return
  }

  if (!canSubmit.value) {
    ToastUtil.info('请先填写申请资料')
    return
  }

  submitting.value = true
  ApiClient.loading('提交中…')
  try {
    const payload = {
      serviceYears: Number(serviceYears.value),
      catTypes: catTypes.value.trim(),
      intro: intro.value.trim(),
      idCardFrontOssId: idCardFrontOssId.value,
      idCardBackOssId: idCardBackOssId.value,
    }
    // 需求：有记录则走“修改”(PUT)。若状态为未申请/拒绝，则通过 PUT 将状态提升为待审核（1）
    if (row.value?.id) {
      await ApiClient.put<number | string>(ApiPaths.cleanerApplySubmit, {
        ...payload,
        applyStatus: applyStatus.value === 0 || applyStatus.value === 4 ? 1 : undefined,
      })
      ToastUtil.success(applyStatus.value === 0 || applyStatus.value === 4 ? '已提交' : '已修改')
      StorageUtil.remove(DRAFT_KEY)
    } else {
      await ApiClient.post<number | string>(ApiPaths.cleanerApplySubmit, payload)
      ToastUtil.success('已提交')
      StorageUtil.remove(DRAFT_KEY)
    }
    await load()
  } catch (e) {
    ToastUtil.error(e instanceof Error ? e.message : '提交失败')
  } finally {
    submitting.value = false
    ApiClient.hideLoading()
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

.form {
  padding: 18rpx;
}

.form-title {
  display: block;
  font-size: 30rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
}

.form-sub {
  display: block;
  margin-top: 8rpx;
  font-size: var(--ygm-font-sm);
}

.field {
  margin-top: 14rpx;
  padding: 14rpx 14rpx 12rpx;
  border-radius: 20rpx;
  background: var(--ygm-bg-elevated);
  border: 1rpx solid var(--ygm-border);
}

.field.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.label {
  display: block;
  font-size: 24rpx;
  color: var(--ygm-text-secondary);
  margin-bottom: 10rpx;
}

.hint-row {
  display: flex;
  justify-content: flex-end;
  margin-top: 10rpx;
}

.idcard-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12rpx;
}

.idcard-item {
  position: relative;
  width: 100%;
  padding-top: 62%;
  border-radius: 18rpx;
  overflow: hidden;
  border: 1rpx solid var(--ygm-border);
  background: rgba(0, 0, 0, 0.03);
}

.idcard-img {
  position: absolute;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
}

.idcard-ph {
  position: absolute;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
}

.idcard-ph-t {
  font-size: 26rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.idcard-ph-s {
  font-size: 22rpx;
}

.idcard-mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
}

.idcard-mask-t {
  font-size: 24rpx;
  color: #fff;
  font-weight: 700;
}

.status {
  padding: 18rpx 18rpx 16rpx;
}

.status-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.status-title {
  font-size: 30rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
}

.status-sub {
  display: block;
  margin-top: 10rpx;
  font-size: var(--ygm-font-sm);
}

.pill {
  padding: 10rpx 14rpx;
  border-radius: 999rpx;
  border: 1rpx solid var(--ygm-border);
  background: var(--ygm-bg-elevated);
}

.pill-text {
  font-size: 22rpx;
  font-weight: 900;
  color: var(--ygm-text-secondary);
}

.pill.ok {
  background: rgba(34, 197, 94, 0.12);
  border-color: rgba(34, 197, 94, 0.28);
}
.pill.ok .pill-text {
  color: #16a34a;
}
.pill.bad {
  background: rgba(239, 68, 68, 0.10);
  border-color: rgba(239, 68, 68, 0.25);
}
.pill.bad .pill-text {
  color: #dc2626;
}
.pill.warn {
  background: rgba(245, 158, 11, 0.12);
  border-color: rgba(245, 158, 11, 0.28);
}
.pill.warn .pill-text {
  color: #b45309;
}
.pill.wait {
  background: rgba(107, 100, 92, 0.10);
}

.steps {
  padding: 18rpx;
}

.steps-title {
  display: block;
  font-size: 30rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
  margin-bottom: 12rpx;
}

.step {
  display: flex;
  gap: 14rpx;
  padding: 12rpx 0;
}

.dot {
  width: 18rpx;
  height: 18rpx;
  border-radius: 50%;
  background: rgba(107, 100, 92, 0.25);
  margin-top: 10rpx;
  flex-shrink: 0;
}

.dot.on {
  background: var(--ygm-primary);
}

.step-body {
  flex: 1;
  min-width: 0;
}

.step-title {
  display: block;
  font-size: 28rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.step-sub {
  display: block;
  margin-top: 6rpx;
  font-size: var(--ygm-font-sm);
  line-height: 1.45;
}

.tips {
  padding: 18rpx;
}

.tips-title {
  display: block;
  font-size: 30rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
}

.tips-sub {
  display: block;
  margin-top: 10rpx;
  font-size: var(--ygm-font-sm);
  line-height: 1.5;
}

.kv {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  margin-top: 12rpx;
}

.k {
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-secondary);
}

.v {
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text);
  font-weight: 700;
}

.link {
  color: var(--ygm-primary);
}

.actions {
  margin-top: var(--ygm-space-section);
}

.submit-btn {
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
  padding: 22rpx 24rpx;
  border-radius: 24rpx;
  border: 0;
  background: linear-gradient(145deg, var(--ygm-primary), #c2410c);
  box-shadow: 0 14rpx 36rpx rgba(217, 119, 87, 0.28);
  display: flex;
  align-items: center;
  justify-content: center;
}

.submit-btn--active {
  transform: translateY(1rpx);
  opacity: 0.96;
}

.submit-btn--disabled {
  opacity: 0.55;
  pointer-events: none;
}

.submit-btn-text {
  color: #fffaf5;
  font-size: 30rpx;
  font-weight: 700;
  letter-spacing: 2rpx;
}

.revoke-btn {
  margin-top: 16rpx;
  width: 100%;
  padding: 18rpx 24rpx;
  border-radius: 24rpx;
  background: var(--ygm-bg-elevated);
  border: 2rpx solid var(--ygm-border);
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}

.revoke-btn--solo {
  margin-top: 0;
}

.revoke-btn--hit {
  opacity: 0.92;
}

.revoke-btn-text {
  color: var(--ygm-text-primary);
  font-size: 28rpx;
  font-weight: 700;
}

.toggle-card {
  margin-top: var(--ygm-space-block);
}

.toggle-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.toggle-left {
  flex: 1;
  min-width: 0;
}

.toggle-title {
  display: block;
  font-size: 30rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.toggle-sub {
  display: block;
  margin-top: 8rpx;
  line-height: 1.4;
}
</style>


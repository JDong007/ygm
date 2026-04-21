<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll" :show-scrollbar="false">
      <view class="hero">
        <view class="hero-badge">新档案</view>
        <text class="hero-title">添加猫咪</text>
        <text class="hero-sub">上传头像（可选）、填写名称即可保存</text>
      </view>

      <view class="card">
        <text class="card-lead">选择照片后不会立刻上传；点「保存档案」时才会请求资源服务上传并保存</text>

        <view class="photo-block">
          <view class="photo-wrap" @click="pickImage">
            <image v-if="previewPath" class="photo" :src="previewPath" mode="aspectFill" />
            <view v-else class="photo-placeholder">
              <uni-icons type="camera-filled" :size="40" :color="iconMuted" />
              <text class="photo-hint">点击选择照片</text>
            </view>
            <view v-if="uploading" class="photo-mask">
              <text class="photo-mask-text">上传中…</text>
            </view>
          </view>
          <text v-if="pickedImagePath && !avatarOssId" class="photo-meta">已选择照片，保存时上传</text>
          <text v-else-if="avatarOssId" class="photo-meta">头像已上传并会保存到档案</text>
        </view>

        <view class="input-group">
          <view class="field">
            <view class="field-head">
              <uni-icons type="compose" :size="18" :color="iconMuted" />
              <text class="label">昵称</text>
            </view>
            <uni-easyinput v-model="catName" :inputBorder="false" placeholder="给 Ta 起个名字" />
          </view>
          <view class="field">
            <view class="field-head">
              <uni-icons type="info-filled" :size="18" :color="iconMuted" />
              <text class="label">品种</text>
              <text class="label-optional">选填</text>
            </view>
            <uni-easyinput v-model="breed" :inputBorder="false" placeholder="如：英短蓝猫" />
          </view>
        </view>

        <view
          class="submit-btn"
          :class="{ 'submit-btn--disabled': submitting || uploading }"
          hover-class="submit-btn--active"
          @click="submit"
        >
          <text class="submit-btn-text">{{ submitting ? '保存中…' : '保存档案' }}</text>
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
import { ThemeUtil, themeRef } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'
import { uploadOssImage } from '@/utils/ossUpload'

const catName = ref('')
const breed = ref('')
const previewPath = ref('')
/** 选择的本地图片路径（仅用于保存时上传） */
const pickedImagePath = ref('')
const avatarUrl = ref('')
/** OSS 主键（雪花 ID 等），以字符串保存避免 JS 精度丢失 */
const avatarOssId = ref<string | null>(null)
const uploading = ref(false)
const submitting = ref(false)

const iconMuted = computed(() => {
  const t = themeRef.value
  return t === 'dark' ? '#a1a1aa' : t === 'cream-yellow' ? '#8a7a62' : '#78716c'
})

function pickImage(): void {
  if (uploading.value || submitting.value) return
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const p = res.tempFilePaths[0]
      if (!p) return
      pickedImagePath.value = p
      previewPath.value = p
      // 选择图片不立刻上传；保存时再请求资源服务
      avatarUrl.value = ''
      avatarOssId.value = null
    },
  })
}

const CAT_NAME_MAX = 64
const BREED_MAX = 64

async function submit(): Promise<void> {
  if (submitting.value || uploading.value) return
  const name = catName.value.trim()
  if (!name) return ToastUtil.error('请填写猫咪昵称')
  if (name.length > CAT_NAME_MAX) return ToastUtil.error(`昵称请控制在 ${CAT_NAME_MAX} 字以内`)
  const br = breed.value.trim()
  if (br.length > BREED_MAX) return ToastUtil.error(`品种请控制在 ${BREED_MAX} 字以内`)

  submitting.value = true
  try {
    // 保存时才上传头像（可选）
    if (pickedImagePath.value && !avatarOssId.value) {
      uploading.value = true
      try {
        const meta = await uploadOssImage(pickedImagePath.value)
        avatarOssId.value = meta.ossId
        avatarUrl.value = meta.url || ''
        if (meta.url) previewPath.value = meta.url
      } finally {
        uploading.value = false
      }
    }

    const body: Record<string, unknown> = { catName: name }
    if (br) body.breed = br
    if (avatarUrl.value) body.avatar = avatarUrl.value
    if (avatarOssId.value) body.avatarOssId = avatarOssId.value

    await ApiClient.post<unknown>(ApiPaths.catProfiles, body)
    ToastUtil.success('已添加')
    setTimeout(() => {
      uni.navigateBack()
    }, 400)
  } catch (e) {
    ToastUtil.error(e instanceof Error ? e.message : '保存失败')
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

.card-lead {
  display: block;
  margin-bottom: 24rpx;
  font-size: var(--ygm-font-caption);
  color: var(--ygm-text-secondary);
  line-height: 1.45;
}

.photo-block {
  margin-bottom: 28rpx;
}

.photo-wrap {
  position: relative;
  width: 240rpx;
  height: 240rpx;
  border-radius: 20rpx;
  overflow: hidden;
  border: 1rpx solid var(--ygm-border);
  background: var(--ygm-bg-elevated);
}

.photo {
  width: 100%;
  height: 100%;
}

.photo-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
}

.photo-hint {
  font-size: 22rpx;
  color: var(--ygm-text-muted);
}

.photo-mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
}

.photo-mask-text {
  font-size: 26rpx;
  color: #fff;
  font-weight: 600;
}

.photo-meta {
  display: block;
  margin-top: 12rpx;
  font-size: 22rpx;
  color: var(--ygm-text-muted);
}

.input-group {
  border-radius: var(--ygm-radius-card);
  background: var(--ygm-bg-elevated);
  border: 1rpx solid var(--ygm-border);
  padding: 8rpx 24rpx 4rpx;
}

.field {
  padding: 20rpx 0;
  border-bottom: 1rpx solid var(--ygm-border);
}

.field:last-child {
  border-bottom: none;
}

.field-head {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 10rpx;
}

.label {
  font-size: 24rpx;
  color: var(--ygm-text-secondary);
  font-weight: 600;
}

.label-optional {
  margin-left: auto;
  font-size: 22rpx;
  color: var(--ygm-text-muted);
  font-weight: 400;
}

.input-group :deep(.uni-easyinput__content) {
  background: transparent !important;
}

.submit-btn {
  margin-top: 32rpx;
  width: 100%;
  height: 92rpx;
  border-radius: 999rpx;
  background: var(--ygm-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10rpx 32rpx var(--ygm-shadow);
}

.submit-btn--active {
  opacity: 0.92;
}

.submit-btn--disabled {
  opacity: 0.55;
  pointer-events: none;
}

.submit-btn-text {
  font-size: var(--ygm-font-body);
  font-weight: 600;
  color: var(--ygm-primary-contrast);
}
</style>

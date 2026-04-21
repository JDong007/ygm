<template>
  <YgmPageShell>
    <view class="ygm-section">
      <text class="ygm-section-title">发布到喵圈</text>

      <view class="mode-bar">
        <view
          :class="['mode-item', publishMode === 1 && 'mode-item--on']"
          hover-class="mode-item--hit"
          @click="setPublishMode(1)"
        >
          <text class="mode-t">图文</text>
          <text class="mode-d">最多 9 张</text>
        </view>
        <view
          :class="['mode-item', publishMode === 2 && 'mode-item--on']"
          hover-class="mode-item--hit"
          @click="setPublishMode(2)"
        >
          <text class="mode-t">视频</text>
          <text class="mode-d">1 条短视频</text>
        </view>
      </view>

      <view class="ygm-card">
        <uni-easyinput
          v-model="content"
          type="textarea"
          :maxlength="500"
          :inputBorder="false"
          placeholder="分享一下今天的喵事…"
          :autoHeight="true"
        />
        <view class="hint-row">
          <text class="ygm-text-muted">{{ content.length }}/500</text>
        </view>
      </view>

      <view class="ygm-card media-card">
        <view class="media-actions">
          <template v-if="publishMode === 1">
            <view
              class="mini-btn mini-btn--primary"
              :class="{ 'mini-btn--disabled': uploading || hasVideo || imageCount >= 9 }"
              hover-class="mini-btn--hit"
              @click="pickImages"
            >
              <text class="mini-btn-t">选图片（{{ imageCount }}/9）</text>
            </view>
            <view
              class="mini-btn mini-btn--ghost"
              :class="{ 'mini-btn--disabled': uploading || (!hasImages && !hasVideo) }"
              hover-class="mini-btn--hit"
              @click="clearMedia"
            >
              <text class="mini-btn-t">清空</text>
            </view>
          </template>
          <template v-else>
            <view
              class="mini-btn mini-btn--primary"
              :class="{ 'mini-btn--disabled': uploading }"
              hover-class="mini-btn--hit"
              @click="pickVideo"
            >
              <text class="mini-btn-t">{{ hasVideo ? '重新选择视频' : '选择视频' }}</text>
            </view>
            <view
              class="mini-btn mini-btn--ghost"
              :class="{ 'mini-btn--disabled': uploading || !hasVideo }"
              hover-class="mini-btn--hit"
              @click="clearMedia"
            >
              <text class="mini-btn-t">清空</text>
            </view>
          </template>
        </view>

        <view v-if="publishMode === 1 && hasImages" class="img-grid">
          <view v-for="(m, idx) in images" :key="m.key" class="img-cell">
            <view class="img-frame" @click="previewImage(idx)">
              <image class="img" :src="m.url" mode="aspectFit" />
            </view>
            <view class="rm" @click.stop="removeImage(idx)">
              <uni-icons type="closeempty" :size="18" color="#fff" />
            </view>
          </view>
          <view v-if="canAddImage" class="img-cell img-cell--add" @click="pickImages">
            <view class="add-placeholder">
              <uni-icons type="camera-filled" :size="32" color="var(--ygm-text-muted)" />
              <text class="add-hint">点击添加</text>
            </view>
          </view>
        </view>

        <view v-else-if="publishMode === 2 && hasVideo" class="video-wrap video-wrap--hero">
          <video class="video video--preview" :src="video!.url" controls object-fit="contain" />
          <view v-if="videoCover" class="cover-strip">
            <text class="cover-strip-t">列表封面</text>
            <image class="cover-strip-img" :src="videoCover.url" mode="aspectFill" />
          </view>
          <view class="rm-video" @click="clearMedia">
            <uni-icons type="closeempty" :size="18" color="#fff" />
          </view>
        </view>

        <view v-else-if="publishMode === 1" class="placeholder">
          <view class="pick-card" @click="pickImages">
            <view class="pick-card-inner">
              <uni-icons type="camera-filled" :size="40" color="var(--ygm-text-muted)" />
              <text class="pick-card-hint">点击选择照片</text>
              <text class="pick-card-sub">最多 9 张</text>
            </view>
          </view>
          <text class="ygm-text-muted pick-tip">切换到「视频」可发布短视频动态</text>
        </view>

        <view v-else class="placeholder placeholder--video">
          <view class="video-pick-hero" @click="pickVideo">
            <view class="video-pick-inner">
              <uni-icons type="videocam" :size="48" color="var(--ygm-primary)" />
              <text class="video-pick-title">点击拍摄或相册选视频</text>
              <text class="video-pick-sub">建议 60 秒内，竖屏效果更佳</text>
            </view>
          </view>
          <text class="ygm-text-muted pick-tip">发布后为全屏播放样式，与图文详情不同</text>
        </view>
      </view>

      <view class="ygm-card footer-card">
        <view
          class="submit-btn"
          :class="{ 'submit-btn--disabled': publishing || uploading || !canPublishMode }"
          hover-class="submit-btn--active"
          @click="publish"
        >
          <text class="submit-btn-text">{{ publishing ? '发布中…' : '发布' }}</text>
        </view>
      </view>
    </view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { publishMoment } from '@/api/socialMoments'
import { AppConfig } from '@/constants/config'
import { ApiPaths } from '@/constants/apiPaths'
import { MomentContentType } from '@/constants/social'
import type { OssUploadMeta } from '@/utils/ossUpload'
import { uploadOssBlob, uploadOssFile } from '@/utils/ossUpload'
import { StorageUtil } from '@/utils/storage'
import { ThemeUtil } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'
import { captureVideoFirstFrameBlob } from '@/utils/videoFirstFrame'

const FEED_REFRESH_KEY = 'ygm_social_feed_refresh'

const content = ref('')
const publishing = ref(false)
const uploading = ref(false)

type MediaItem = { key: string; ossId: string; url: string }
const images = ref<MediaItem[]>([])
const video = ref<MediaItem | null>(null)
/** 视频首帧/系统缩略图，上传后用于列表封面 */
const videoCover = ref<MediaItem | null>(null)

const trimmed = computed(() => content.value.trim())
const hasImages = computed(() => images.value.length > 0)
const hasVideo = computed(() => video.value !== null)
const imageCount = computed(() => images.value.length)
const publishMode = ref<1 | 2>(1)

const canPublishMode = computed(() => {
  if (publishing.value || uploading.value) return false
  if (publishMode.value === 2) return hasVideo.value
  return Boolean(trimmed.value) || hasImages.value || hasVideo.value
})

const canAddImage = computed(() => !hasVideo.value && imageCount.value < 9 && !uploading.value)

function setPublishMode(m: 1 | 2): void {
  if (uploading.value) return
  if (publishMode.value === m) return
  if (m === 1) {
    video.value = null
    videoCover.value = null
  } else {
    images.value = []
  }
  publishMode.value = m
}

onShow(() => {
  ThemeUtil.refreshNavigationBar()
})

function toViewUrl(meta: OssUploadMeta): string {
  if (meta.url) return meta.url
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  return `${base}${ApiPaths.resourceOssDownload(meta.ossId)}`
}

function chooseImages(count: number): Promise<string[]> {
  return new Promise((resolve, reject) => {
    uni.chooseImage({
      count,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => resolve((res as any).tempFilePaths || []),
      fail: reject,
    })
  })
}

type ChooseVideoResult = { tempFilePath?: string; thumbTempFilePath?: string }

function chooseVideo(): Promise<ChooseVideoResult> {
  return new Promise((resolve, reject) => {
    uni.chooseVideo({
      sourceType: ['album', 'camera'],
      compressed: true,
      maxDuration: 60,
      success: (res) => {
        const r = res as unknown as Record<string, unknown>
        const tempFilePath = typeof r.tempFilePath === 'string' ? r.tempFilePath : undefined
        const thumb =
          typeof r.thumbTempFilePath === 'string' && r.thumbTempFilePath.trim()
            ? (r.thumbTempFilePath as string)
            : undefined
        resolve({ tempFilePath, thumbTempFilePath: thumb })
      },
      fail: reject,
    })
  })
}

async function pickImages(): Promise<void> {
  if (uploading.value) return
  if (hasVideo.value || imageCount.value >= 9) {
    if (imageCount.value >= 9) ToastUtil.info('最多 9 张')
    return
  }
  if (publishMode.value !== 1) {
    ToastUtil.info('请切换到「图文」模式选图')
    return
  }
  const remain = Math.max(0, 9 - images.value.length)
  if (remain <= 0) {
    ToastUtil.info('最多 9 张')
    return
  }
  try {
    const paths = await chooseImages(remain)
    if (paths.length === 0) return
    uploading.value = true
    ApiClient.loading('上传中…')
    for (const p of paths) {
      const meta = await uploadOssFile(p)
      images.value.push({ key: `${Date.now()}_${Math.random()}`, ossId: meta.ossId, url: toViewUrl(meta) })
    }
  } catch (e) {
    const msg = e instanceof Error ? e.message : '图片上传失败'
    if (!/cancel|取消/i.test(msg)) ToastUtil.error(msg)
  } finally {
    uploading.value = false
    ApiClient.hideLoading()
  }
}

async function pickVideo(): Promise<void> {
  if (uploading.value) return
  if (publishMode.value !== 2) {
    setPublishMode(2)
  }
  if (hasImages.value) {
    ToastUtil.info('已选择图片，先清空后再选视频')
    return
  }
  try {
    const picked = await chooseVideo()
    const p = picked.tempFilePath
    if (!p) return
    uploading.value = true
    ApiClient.loading('上传中…')
    video.value = null
    videoCover.value = null

    let coverMeta: OssUploadMeta | undefined
    const thumb = picked.thumbTempFilePath
    if (thumb) {
      try {
        coverMeta = await uploadOssFile(thumb)
      } catch {
        coverMeta = undefined
      }
    }
    if (!coverMeta) {
      try {
        ApiClient.loading('正在生成封面…')
        const frameBlob = await captureVideoFirstFrameBlob(p)
        if (frameBlob) {
          coverMeta = await uploadOssBlob(frameBlob, 'moment-cover.jpg')
        }
      } catch {
        coverMeta = undefined
      } finally {
        ApiClient.loading('上传中…')
      }
    }

    const videoMeta = await uploadOssFile(p)
    video.value = { key: `${Date.now()}_${Math.random()}`, ossId: videoMeta.ossId, url: toViewUrl(videoMeta) }
    if (coverMeta) {
      videoCover.value = {
        key: `${Date.now()}_cover`,
        ossId: coverMeta.ossId,
        url: toViewUrl(coverMeta),
      }
    }
  } catch (e) {
    const msg = e instanceof Error ? e.message : '视频上传失败'
    if (!/cancel|取消/i.test(msg)) ToastUtil.error(msg)
  } finally {
    uploading.value = false
    ApiClient.hideLoading()
  }
}

function clearMedia(): void {
  if (uploading.value) return
  if (!hasImages.value && !hasVideo.value) return
  images.value = []
  video.value = null
  videoCover.value = null
}

function removeImage(idx: number): void {
  if (uploading.value) return
  images.value.splice(idx, 1)
}

function previewImage(idx: number): void {
  const urls = images.value.map((x) => x.url)
  const current = urls[idx]
  if (!current) return
  uni.previewImage({ urls, current })
}

async function publish(): Promise<void> {
  if (publishing.value) return
  if (!canPublishMode.value) {
    ToastUtil.info(publishMode.value === 2 ? '请先选择要发布的视频' : '写点内容或选个媒体')
    return
  }
  if (uploading.value) return
  publishing.value = true
  ApiClient.loading('发布中…')
  try {
    const mediaList = hasVideo.value ? [video.value!] : images.value
    const mediaUrls = mediaList.length ? JSON.stringify(mediaList.map((m) => m.url)) : undefined
    const mediaOssIds = mediaList.length ? JSON.stringify(mediaList.map((m) => m.ossId)) : undefined
    const finalContent =
      trimmed.value || (hasVideo.value ? '分享视频' : hasImages.value ? '分享图片' : '')
    await publishMoment({
      content: finalContent,
      contentType: hasVideo.value ? MomentContentType.VIDEO : MomentContentType.IMAGE_TEXT,
      mediaUrls,
      mediaOssIds,
      ...(hasVideo.value && videoCover.value ? { coverOssId: videoCover.value.ossId } : {}),
    })
    StorageUtil.set(FEED_REFRESH_KEY, Date.now())
    ToastUtil.success('发布成功')
    uni.navigateBack()
  } catch (e) {
    const msg = e instanceof Error ? e.message : '发布失败'
    if (/审核|未通过|拒绝|违规|敏感/i.test(msg)) {
      uni.showModal({
        title: '发布未通过审核',
        content: msg,
        showCancel: false,
      })
    } else {
      ToastUtil.error(msg)
    }
  } finally {
    publishing.value = false
    ApiClient.hideLoading()
  }
}
</script>

<style lang="scss" scoped>
.hint-row {
  display: flex;
  justify-content: flex-end;
  margin-top: 12rpx;
}

.media-card {
  margin-top: var(--ygm-space-block);
}

.media-actions {
  display: flex;
  gap: 16rpx;
  flex-wrap: wrap;
  align-items: center;
  margin-bottom: 16rpx;
}

.mini-btn {
  padding: 14rpx 22rpx;
  border-radius: 999rpx;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  max-width: 100%;
}

.mini-btn-t {
  font-size: 26rpx;
  font-weight: 600;
  line-height: 1.25;
}

.mini-btn--primary {
  background: linear-gradient(145deg, var(--ygm-primary), #c2410c);
  box-shadow: 0 6rpx 18rpx rgba(217, 119, 87, 0.28);
}

.mini-btn--primary .mini-btn-t {
  color: #fffaf5;
}

.mini-btn--ghost {
  background: var(--ygm-bg-elevated);
  border: 2rpx solid var(--ygm-border);
}

.mini-btn--ghost .mini-btn-t {
  color: var(--ygm-text-primary);
}

.mini-btn--hit {
  opacity: 0.9;
}

.mini-btn--disabled {
  opacity: 0.45;
  pointer-events: none;
}

.footer-card {
  margin-top: var(--ygm-space-block);
}

.placeholder {
  padding: 10rpx 0;
}

.pick-card {
  width: 240rpx;
  height: 240rpx;
  border-radius: 20rpx;
  overflow: hidden;
  border: 1rpx solid var(--ygm-border);
  background: var(--ygm-bg-elevated);
}

.pick-card-inner {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
}

.pick-card-hint {
  font-size: 22rpx;
  color: var(--ygm-text-muted);
}

.pick-card-sub {
  font-size: 20rpx;
  color: var(--ygm-text-secondary);
}

.pick-tip {
  display: block;
  margin-top: 14rpx;
}

.img-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14rpx;
}

.img-cell {
  position: relative;
  width: 100%;
  padding-top: 100%;
  border-radius: 18rpx;
  overflow: hidden;
  border: 1rpx solid var(--ygm-border);
  background: var(--ygm-bg-elevated);
}

.img-cell--add {
  display: flex;
  align-items: center;
  justify-content: center;
}

.add-placeholder {
  position: absolute;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
}

.add-hint {
  font-size: 22rpx;
  color: var(--ygm-text-muted);
}

.img-frame {
  position: absolute;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  padding: 10rpx;
  box-sizing: border-box;
  border-radius: 18rpx;
  background: rgba(0, 0, 0, 0.04);
}

.img {
  width: 100%;
  height: 100%;
  border-radius: 14rpx;
  background: #fff;
  border: 1rpx solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 6rpx 16rpx rgba(0, 0, 0, 0.08);
}

/* 覆盖旧的绝对定位规则（保留兼容） */
.img {
  position: relative;
  width: 100%;
  height: 100%;
}

.rm {
  position: absolute;
  right: 10rpx;
  top: 10rpx;
  width: 44rpx;
  height: 44rpx;
  border-radius: 999rpx;
  background: rgba(0, 0, 0, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
}

.video-wrap {
  position: relative;
  border-radius: 18rpx;
  overflow: hidden;
  border: 1rpx solid var(--ygm-border);
  background: #000;
}

.video {
  width: 100%;
  height: 420rpx;
}

.video--preview {
  display: block;
  object-fit: contain;
  vertical-align: top;
}

.cover-strip {
  padding: 12rpx 16rpx;
  background: rgba(0, 0, 0, 0.72);
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.cover-strip-t {
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.85);
  flex-shrink: 0;
}

.cover-strip-img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  background: #222;
}

.rm-video {
  position: absolute;
  right: 10rpx;
  top: 10rpx;
  width: 44rpx;
  height: 44rpx;
  border-radius: 999rpx;
  background: rgba(0, 0, 0, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 3;
}

.submit-btn {
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
  padding: 22rpx 24rpx;
  border-radius: 24rpx;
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
}

.submit-btn-text {
  color: #fffaf5;
  font-size: 30rpx;
  font-weight: 700;
  letter-spacing: 2rpx;
}

.mode-bar {
  display: flex;
  gap: 16rpx;
  margin-bottom: var(--ygm-space-block);
}

.mode-item {
  flex: 1;
  padding: 20rpx 16rpx;
  border-radius: 24rpx;
  background: var(--ygm-bg-elevated);
  border: 2rpx solid var(--ygm-border);
}

.mode-item--on {
  border-color: rgba(217, 119, 87, 0.55);
  background: rgba(217, 119, 87, 0.08);
  box-shadow: 0 8rpx 24rpx rgba(217, 119, 87, 0.12);
}

.mode-item--hit {
  opacity: 0.92;
}

.mode-t {
  display: block;
  font-size: 30rpx;
  font-weight: 900;
  color: var(--ygm-text-primary);
}

.mode-d {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: var(--ygm-text-muted);
}

.placeholder--video {
  padding-top: 8rpx;
}

.video-pick-hero {
  border-radius: 28rpx;
  overflow: hidden;
  border: 2rpx dashed rgba(217, 119, 87, 0.45);
  background: linear-gradient(
    145deg,
    rgba(217, 119, 87, 0.1) 0%,
    rgba(250, 249, 246, 0.95) 100%
  );
}

.video-pick-inner {
  padding: 56rpx 32rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

.video-pick-title {
  font-size: 30rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
}

.video-pick-sub {
  font-size: 24rpx;
  color: var(--ygm-text-secondary);
}

.video-wrap--hero .video {
  height: 520rpx;
}
</style>


<template>
  <YgmPageShell>
    <view class="ygm-section">
      <text class="ygm-section-title">裁剪头像</text>
      <text class="hint ygm-text-muted">单指拖动移动取景框；滑块缩放（以当前取景中心为锚点）</text>

      <view class="ygm-card canvas-card">
        <view class="crop-stack" :style="{ width: canvasCssPx + 'px', height: canvasCssPx + 'px' }">
          <canvas
            canvas-id="avatarCrop"
            class="crop-canvas"
            :style="{ width: canvasCssPx + 'px', height: canvasCssPx + 'px' }"
            @touchstart="onTouchStart"
            @touchmove.stop.prevent="onTouchMove"
            @touchend="onTouchEnd"
          />
        </view>
      </view>

      <view class="ygm-card">
        <text class="zoom-label">缩放 {{ zoom.toFixed(2) }}×</text>
        <slider
          :value="zoom"
          :min="1"
          :max="2.8"
          :step="0.02"
          activeColor="var(--ygm-primary)"
          block-size="20"
          show-value
          @changing="onZoomChanging"
          @change="onZoomChange"
        />
      </view>

      <view class="actions">
        <view class="btn ghost" hover-class="btn--hit" @click="goBack">
          <text class="btn-t">取消</text>
        </view>
        <view class="btn primary" :class="{ 'btn--disabled': busy }" hover-class="btn--hit" @click="confirm">
          <text class="btn-t">{{ busy ? '处理中…' : '完成并上传' }}</text>
        </view>
      </view>
    </view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onLoad } from '@dcloudio/uni-app'
import { nextTick, ref } from 'vue'
import { StorageUtil } from '@/utils/storage'
import { ThemeUtil } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'
import { bindUserProfileAvatar } from '@/utils/profileAvatar'
import { uploadOssFile } from '@/utils/ossUpload'
import { refreshUserProfileFromServer } from '@/utils/userProfileCache'

const PICK_KEY = 'ygm_avatar_pick_temp'

const busy = ref(false)
const zoom = ref(1)
const canvasCssPx = ref(300)
const imagePath = ref('')
const iw = ref(0)
const ih = ref(0)
/** 裁剪矩形在图源坐标中的左上角 */
const panSx = ref(0)
const panSy = ref(0)

const touchStart = ref({ x: 0, y: 0, sx: 0, sy: 0 })
const touching = ref(false)

function computeSide(): number {
  const w = iw.value
  const h = ih.value
  const minSide = Math.min(w, h)
  const z = Math.max(1, Math.min(2.8, zoom.value))
  return Math.min(minSide / z, minSide)
}

function clampPan(): void {
  const w = iw.value
  const h = ih.value
  const side = computeSide()
  panSx.value = Math.max(0, Math.min(panSx.value, w - side))
  panSy.value = Math.max(0, Math.min(panSy.value, h - side))
}

function cropRect(): { sx: number; sy: number; side: number } {
  const side = computeSide()
  clampPan()
  return { sx: panSx.value, sy: panSy.value, side }
}

function resetPanToCenter(): void {
  const w = iw.value
  const h = ih.value
  const side = computeSide()
  panSx.value = Math.max(0, (w - side) / 2)
  panSy.value = Math.max(0, (h - side) / 2)
}

function drawPreview(): void {
  const src = imagePath.value
  if (!src || !iw.value || !ih.value) return
  const ctx = uni.createCanvasContext('avatarCrop')
  const W = canvasCssPx.value
  const H = canvasCssPx.value
  const { sx, sy, side } = cropRect()
  ctx.clearRect(0, 0, W, H)
  ctx.drawImage(src, sx, sy, side, side, 0, 0, W, H)
  ctx.draw()
}

function onZoomChanging(e: { detail?: { value?: number } }): void {
  const v = Number(e.detail?.value)
  if (!Number.isFinite(v)) return
  const oldSide = computeSide()
  const cx = panSx.value + oldSide / 2
  const cy = panSy.value + oldSide / 2
  zoom.value = v
  const newSide = computeSide()
  panSx.value = cx - newSide / 2
  panSy.value = cy - newSide / 2
  clampPan()
  drawPreview()
}

function onZoomChange(e: { detail?: { value?: number } }): void {
  onZoomChanging(e)
}

function touchXY(e: { touches?: { clientX?: number; clientY?: number; x?: number; y?: number }[] }): {
  x: number
  y: number
} | null {
  const t = e.touches?.[0]
  if (!t) return null
  const x = Number(t.clientX ?? t.x ?? 0)
  const y = Number(t.clientY ?? t.y ?? 0)
  return { x, y }
}

function onTouchStart(e: TouchEvent): void {
  if (busy.value) return
  const p = touchXY(e as unknown as { touches?: { clientX?: number; clientY?: number; x?: number; y?: number }[] })
  if (!p) return
  touching.value = true
  touchStart.value = { x: p.x, y: p.y, sx: panSx.value, sy: panSy.value }
}

function onTouchMove(e: TouchEvent): void {
  if (!touching.value || busy.value) return
  const p = touchXY(e as unknown as { touches?: { clientX?: number; clientY?: number; x?: number; y?: number }[] })
  if (!p) return
  const dx = p.x - touchStart.value.x
  const dy = p.y - touchStart.value.y
  const W = canvasCssPx.value
  const side = computeSide()
  const ratio = side / W
  panSx.value = touchStart.value.sx - dx * ratio
  panSy.value = touchStart.value.sy - dy * ratio
  clampPan()
  drawPreview()
}

function onTouchEnd(): void {
  touching.value = false
}

function goBack(): void {
  if (busy.value) return
  StorageUtil.remove(PICK_KEY)
  uni.navigateBack()
}

function exportAndUpload(): Promise<void> {
  const W = canvasCssPx.value
  return new Promise((resolve, reject) => {
    drawPreview()
    setTimeout(() => {
      uni.canvasToTempFilePath({
        canvasId: 'avatarCrop',
        width: W,
        height: W,
        destWidth: 512,
        destHeight: 512,
        fileType: 'jpg',
        quality: 0.9,
        success: async (res) => {
          const p = (res as { tempFilePath?: string }).tempFilePath
          if (!p) {
            reject(new Error('导出失败'))
            return
          }
          try {
            const meta = await uploadOssFile(p)
            await bindUserProfileAvatar(meta.ossId)
            await refreshUserProfileFromServer().catch(() => undefined)
            StorageUtil.remove(PICK_KEY)
            ToastUtil.success('头像已更新')
            uni.navigateBack()
            resolve()
          } catch (e) {
            reject(e instanceof Error ? e : new Error('上传失败'))
          }
        },
        fail: (err) => reject(err),
      })
    }, 160)
  })
}

async function confirm(): Promise<void> {
  if (busy.value) return
  if (!imagePath.value) {
    ToastUtil.info('没有可裁剪的图片')
    return
  }
  busy.value = true
  try {
    await exportAndUpload()
  } catch (e) {
    const msg = e instanceof Error ? e.message : '处理失败'
    ToastUtil.error(msg)
  } finally {
    busy.value = false
  }
}

onLoad(() => {
  ThemeUtil.refreshNavigationBar()
  canvasCssPx.value = Math.min(uni.upx2px(560), 340)
  const p = StorageUtil.get<string>(PICK_KEY, '')
  if (!p || typeof p !== 'string') {
    ToastUtil.info('请先选择图片')
    setTimeout(() => uni.navigateBack(), 400)
    return
  }
  imagePath.value = p
  uni.getImageInfo({
    src: p,
    success: (info) => {
      iw.value = info.width
      ih.value = info.height
      resetPanToCenter()
      nextTick(() => drawPreview())
    },
    fail: () => {
      ToastUtil.error('无法读取图片')
      setTimeout(() => uni.navigateBack(), 400)
    },
  })
})
</script>

<style lang="scss" scoped>
.hint {
  display: block;
  margin-bottom: var(--ygm-space-block);
  line-height: 1.5;
}

.canvas-card {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 24rpx;
}

.crop-stack {
  position: relative;
  margin: 0 auto;
}

.crop-canvas {
  display: block;
  border-radius: 24rpx;
  background: #111;
}

.zoom-label {
  display: block;
  font-size: 26rpx;
  color: var(--ygm-text-secondary);
  margin-bottom: 12rpx;
}

.actions {
  margin-top: var(--ygm-space-section);
  display: flex;
  gap: 20rpx;
}

.btn {
  flex: 1;
  padding: 22rpx 20rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}

.btn-t {
  font-size: 28rpx;
  font-weight: 700;
}

.btn--hit {
  opacity: 0.92;
}

.btn--disabled {
  opacity: 0.5;
  pointer-events: none;
}

.btn.primary {
  background: linear-gradient(145deg, var(--ygm-primary), #c2410c);
}

.btn.primary .btn-t {
  color: #fffaf5;
}

.btn.ghost {
  background: var(--ygm-bg-elevated);
  border: 2rpx solid var(--ygm-border);
}

.btn.ghost .btn-t {
  color: var(--ygm-text-primary);
}
</style>

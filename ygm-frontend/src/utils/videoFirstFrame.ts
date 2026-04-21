/**
 * 从本地视频路径截取一帧为 JPEG Blob（用于 H5 等不提供 thumbTempFilePath 的环境）。
 * 小程序等无 document 时返回 null。
 */
export function captureVideoFirstFrameBlob(videoSrc: string): Promise<Blob | null> {
  if (typeof document === 'undefined') {
    return Promise.resolve(null)
  }
  if (!videoSrc || typeof videoSrc !== 'string') {
    return Promise.resolve(null)
  }

  return new Promise((resolve) => {
    const video = document.createElement('video')
    video.muted = true
    video.defaultMuted = true
    video.setAttribute('muted', 'true')
    video.setAttribute('playsinline', 'true')
    video.setAttribute('webkit-playsinline', 'true')
    video.playsInline = true
    video.preload = 'auto'
    video.src = videoSrc

    const timer = window.setTimeout(() => finish(null), 15000)
    let settled = false
    let drawStarted = false

    function finish(blob: Blob | null): void {
      if (settled) return
      settled = true
      window.clearTimeout(timer)
      try {
        video.pause()
        video.removeAttribute('src')
        video.load()
      } catch {
        /* ignore */
      }
      resolve(blob)
    }

    function drawFrame(): void {
      if (settled) return
      try {
        const vw = video.videoWidth
        const vh = video.videoHeight
        if (!vw || !vh) {
          return
        }
        if (drawStarted) return
        drawStarted = true
        const maxW = 720
        const scale = vw > maxW ? maxW / vw : 1
        const cw = Math.max(1, Math.round(vw * scale))
        const ch = Math.max(1, Math.round(vh * scale))
        const canvas = document.createElement('canvas')
        canvas.width = cw
        canvas.height = ch
        const ctx = canvas.getContext('2d')
        if (!ctx) {
          finish(null)
          return
        }
        ctx.drawImage(video, 0, 0, cw, ch)
        canvas.toBlob(
          (blob) => finish(blob ?? null),
          'image/jpeg',
          0.82,
        )
      } catch {
        finish(null)
      }
    }

    video.onerror = () => finish(null)

    video.onloadeddata = () => {
      const dur = Number.isFinite(video.duration) && video.duration > 0 ? video.duration : 3
      const seekTo = Math.min(0.35, Math.max(0.04, dur * 0.02))

      const onSeeked = (): void => {
        video.removeEventListener('seeked', onSeeked)
        window.requestAnimationFrame(() => drawFrame())
      }
      video.addEventListener('seeked', onSeeked)

      window.setTimeout(() => {
        if (!settled) {
          video.removeEventListener('seeked', onSeeked)
          window.requestAnimationFrame(() => drawFrame())
        }
      }, 900)

      void (async () => {
        try {
          await video.play()
          video.pause()
        } catch {
          /* 部分环境需 play 后才能 seek 到有效帧 */
        }
        try {
          video.currentTime = seekTo
        } catch {
          finish(null)
        }
      })()
    }
  })
}

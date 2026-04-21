<template>
  <YgmPageShell>
    <!-- ========== 短视频详情：全屏视频 + 浮层（参考短视频布局）========== -->
    <view v-if="isVideoLayout" class="video-shell">
      <video
        id="mq-detail-video"
        class="v-video"
        :src="firstVideoSrc"
        :poster="videoPosterUrl"
        :controls="false"
        :show-center-play-btn="true"
        object-fit="cover"
        :enable-progress-gesture="true"
        playsinline
        @timeupdate="onVideoTimeUpdate"
        @loadedmetadata="onVideoLoadedMeta"
        @play="videoPlaying = true"
        @pause="videoPlaying = false"
        @click.stop="toggleVideoPlayback"
      />
      <view class="v-scrim" />
      <view class="v-top" :style="{ paddingTop: statusBarPx + 'px' }">
        <view class="v-top-btn" hover-class="v-opacity" @click="onBack">
          <uni-icons type="back" :size="22" color="#ffffff" />
        </view>
        <view class="v-top-right">
          <view class="v-top-btn" hover-class="v-opacity" @click="onVideoSearch">
            <uni-icons type="search" :size="22" color="#ffffff" />
          </view>
          <view class="v-top-btn" hover-class="v-opacity" @click="onShare">
            <uni-icons type="upload" :size="22" color="#ffffff" />
          </view>
        </view>
      </view>

      <view class="v-bottom-stack" :style="{ paddingBottom: bottomTotalPx + 8 + 'px' }">
        <view class="v-author-row">
          <view class="v-avatar">
            <image v-if="authorAvatar" class="v-avatar-img" :src="authorAvatar" mode="aspectFill" />
            <uni-icons v-else type="person-filled" :size="20" color="#ffffff" />
          </view>
          <text class="v-name">{{ authorName }}</text>
          <view class="v-follow" hover-class="v-opacity" @click="onFollow">
            <text class="v-follow-t">关注</text>
          </view>
          <view class="v-danmu" hover-class="v-opacity" @click="onDanmaku">
            <text class="v-danmu-t">弹</text>
          </view>
        </view>
        <view v-if="auditRejected" class="v-audit">
          <text class="v-audit-t">未通过审核</text>
          <text class="v-audit-d">{{ auditRejectText }}</text>
        </view>

        <view class="v-desc-wrap">
          <text class="v-desc">{{ videoDescDisplay }}</text>
        </view>

        <view v-if="commentComposerOpen" class="v-composer">
          <uni-easyinput
            v-model="commentDraft"
            type="textarea"
            :inputBorder="false"
            placeholder="写下你的评论…"
            :maxlength="500"
          />
          <view class="v-composer-row">
            <text class="v-composer-cancel" @click="closeCommentComposer">取消</text>
            <view class="v-composer-send" hover-class="v-composer-send--hit" @click="submitComment">
              <text class="v-composer-send-t">发送</text>
            </view>
          </view>
        </view>

        <view class="v-dock">
          <view class="v-input-pill" @click="openCommentComposer">
            <uni-icons type="compose" :size="18" color="rgba(255,255,255,0.55)" />
            <text class="v-input-ph">说点什么…</text>
          </view>
          <view class="v-stat" @click="toggleLike">
            <uni-icons
              :type="likedMe ? 'heart-filled' : 'heart'"
              :size="22"
              :color="likedMe ? '#fca5a5' : '#ffffff'"
            />
            <text class="v-stat-num">{{ fmtCountVideo(row?.likeCount) }}</text>
          </view>
          <view class="v-stat" @click="toggleCollect">
            <uni-icons
              :type="collectedMe ? 'star-filled' : 'star'"
              :size="22"
              :color="collectedMe ? '#fde047' : '#ffffff'"
            />
            <text class="v-stat-num">{{ fmtCountVideo(row?.collectCount) }}</text>
          </view>
          <view class="v-stat" @click="openCommentComposer">
            <uni-icons type="chatbubble" :size="22" color="#ffffff" />
            <text class="v-stat-num">{{ fmtCountVideo(row?.commentCount) }}</text>
          </view>
        </view>
      </view>

      <view class="v-progress-wrap">
        <view class="v-progress-inner" :style="{ width: progressPct + '%' }" />
      </view>
    </view>

    <!-- ========== 图文详情 ========== -->
    <view v-else class="page">
    <!-- 顶栏：返回 | 头像+昵称 | 关注 + 分享 -->
    <view class="nav" :style="{ paddingTop: statusBarPx + 'px' }">
      <view class="nav-inner">
        <view class="nav-left" hover-class="nav-hit" @click="onBack">
          <uni-icons type="back" :size="22" color="var(--ygm-text-primary)" />
        </view>
        <view class="nav-center">
          <view class="nav-avatar">
            <image v-if="authorAvatar" class="nav-avatar-img" :src="authorAvatar" mode="aspectFill" />
            <uni-icons v-else type="person-filled" :size="18" color="var(--ygm-text-secondary)" />
          </view>
          <text class="nav-name">{{ authorName }}</text>
        </view>
        <view class="nav-right">
          <view class="follow-btn" hover-class="follow-btn--hit" @click="onFollow">
            <text class="follow-text">关注</text>
          </view>
          <view class="icon-hit" hover-class="nav-hit" @click="onShare">
            <uni-icons type="upload" :size="22" color="var(--ygm-text-primary)" />
          </view>
        </view>
      </view>
    </view>

    <scroll-view
      scroll-y
      class="scroll"
      :show-scrollbar="false"
      :style="{ marginTop: navTotalPx + 'px', height: scrollHeightPx + 'px' }"
    >
      <view v-if="errorMsg" class="state state--fill">
        <YgmEmptyState variant="error" title="加载失败" :description="errorMsg" show-retry @retry="loadDetail" />
      </view>

      <view v-else-if="loading" class="state state--fill">
        <text class="ygm-text-muted">加载中…</text>
      </view>

      <view v-else-if="row" class="main">
        <!-- 图文轮播（短视频走全屏 video-shell，不在此展示） -->
        <view v-if="row.contentType !== MomentContentType.VIDEO && mediaUrls.length" class="media-block">
          <swiper
            class="swiper"
            circular
            :indicator-dots="mediaUrls.length > 1"
            indicator-color="rgba(0,0,0,0.18)"
            indicator-active-color="var(--ygm-primary)"
            :current="swiperIndex"
            @change="onSwiperChange"
          >
            <swiper-item v-for="(u, idx) in mediaUrls" :key="u + idx">
              <image class="swiper-img" :src="u" mode="aspectFill" @click="previewAt(idx)" />
            </swiper-item>
          </swiper>
        </view>

        <view class="text-block">
          <text v-if="cleanContent" class="body body--moment" selectable>{{ cleanContent }}</text>
          <view v-if="hashtags.length" class="tags">
            <text v-for="(t, i) in hashtags" :key="i" class="tag">{{ t }}</text>
          </view>
        </view>

        <view v-if="auditRejected" class="audit-card">
          <text class="audit-card-t">未通过审核</text>
          <text class="audit-card-d">{{ auditRejectText }}</text>
        </view>

        <view class="hint-card" @click="onHint">
          <uni-icons type="search" :size="16" color="var(--ygm-text-secondary)" />
          <text class="hint-text">你可能感兴趣 · 喵圈精选</text>
        </view>

        <view class="translate" @click="onTranslate">
          <text class="translate-t">翻译</text>
        </view>

        <view class="meta-row">
          <text class="meta-left">{{ dateLocationText }}</text>
          <view class="dislike" hover-class="dislike--hit" @click="onDislike">
            <text class="dislike-emoji">🙁</text>
            <text class="dislike-t">不感兴趣</text>
          </view>
        </view>

        <view class="cmt-head">
          <text class="cmt-count">{{ commentCountText }}</text>
          <view class="cmt-sort" @click="onSortComments">
            <view class="sort-bar" />
            <view class="sort-bar" />
            <view class="sort-bar" />
          </view>
        </view>

        <view v-if="commentsLoading" class="cmt-loading">
          <text class="ygm-text-muted">评论加载中…</text>
        </view>
        <view v-else-if="!comments.length" class="cmt-empty">
          <text class="ygm-text-muted">暂无评论，来抢沙发吧</text>
        </view>
        <view v-else class="cmt-list">
          <view v-for="c in comments" :key="String(c.id)" class="cmt-item">
            <view class="cmt-avatar">
              <uni-icons type="person-filled" :size="16" color="var(--ygm-text-secondary)" />
            </view>
            <view class="cmt-body">
              <view class="cmt-headline">
                <text class="cmt-user">用户 {{ shortUser(c.userId) }}</text>
                <text
                  v-if="canDeleteComment(c)"
                  class="cmt-del"
                  @click="removeComment(c)"
                >删除</text>
              </view>
              <text class="cmt-content">{{ c.content }}</text>
              <text class="cmt-time">{{ fmtCommentTime(c.createdAt) }}</text>
            </view>
          </view>
        </view>

        <view class="scroll-pad" />
      </view>
    </scroll-view>

    <!-- 评论输入（顶在底栏上方） -->
    <view
      v-if="commentComposerOpen"
      class="composer"
      :style="{ bottom: bottomTotalPx + 'px' }"
    >
      <uni-easyinput
        v-model="commentDraft"
        type="textarea"
        :inputBorder="false"
        placeholder="写下你的评论…"
        :maxlength="500"
      />
      <view class="composer-row">
        <text class="composer-cancel" @click="closeCommentComposer">取消</text>
        <view class="composer-send" hover-class="composer-send--hit" @click="submitComment">
          <text class="composer-send-t">发送</text>
        </view>
      </view>
    </view>

    <!-- 底栏 -->
    <view class="bottom" :style="{ paddingBottom: safeBottomPx + 'px' }">
      <view class="input-pill" @click="openCommentComposer">
        <uni-icons type="compose" :size="18" color="var(--ygm-text-secondary)" />
        <text class="input-ph">说点什么…</text>
      </view>
      <view class="stat" @click="toggleLike">
        <uni-icons
          :type="likedMe ? 'heart-filled' : 'heart'"
          :size="22"
          :color="likedMe ? 'var(--ygm-primary)' : 'var(--ygm-text-secondary)'"
        />
        <text class="stat-num">{{ fmtCount(row?.likeCount) }}</text>
      </view>
      <view class="stat" @click="toggleCollect">
        <uni-icons
          :type="collectedMe ? 'star-filled' : 'star'"
          :size="22"
          :color="collectedMe ? 'var(--ygm-primary)' : 'var(--ygm-text-secondary)'"
        />
        <text class="stat-num">{{ fmtCount(row?.collectCount) }}</text>
      </view>
      <view class="stat" @click="openCommentComposer">
        <uni-icons type="chatbubble" :size="22" color="var(--ygm-text-secondary)" />
        <text class="stat-num">{{ fmtCount(row?.commentCount) }}</text>
      </view>
    </view>
  </view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onLoad, onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { fetchMomentComments, fetchMomentDetail } from '@/api/socialMoments'
import { AppConfig } from '@/constants/config'
import YgmEmptyState from '@/components/YgmEmptyState.vue'
import { ApiPaths } from '@/constants/apiPaths'
import {
  MomentContentType,
  SocialFollowType,
  SocialLikeTarget,
  isMomentAuditRejected,
} from '@/constants/social'
import type { MomentCommentVo, MomentFeedItemVo } from '@/types/domain'
import { StorageUtil } from '@/utils/storage'
import { getCachedUserProfile, refreshUserProfileFromServer } from '@/utils/userProfileCache'
import { ThemeUtil } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'

const NAV_INNER_PX = 44
const BOTTOM_BAR_PX = 52
const COMPOSER_EXTRA_PX = 112
const TOKEN_KEY = 'ygm_token'

const id = ref<string>('')
const row = ref<MomentFeedItemVo | null>(null)
const loading = ref(false)
const errorMsg = ref('')
const urlByOssId = ref<Record<string, string>>({})
const swiperIndex = ref(0)

const statusBarPx = ref(20)
const windowHeightPx = ref(667)
const safeBottomPx = ref(0)

const comments = ref<MomentCommentVo[]>([])
const commentsLoading = ref(false)
const commentComposerOpen = ref(false)
const commentDraft = ref('')
const mineUserId = ref<number | null>(null)
const liking = ref(false)
const collecting = ref(false)

function str(v: unknown): string {
  if (v === null || v === undefined || v === '') return '—'
  return String(v)
}

function shortUser(uid: unknown): string {
  const s = str(uid)
  if (s === '—') return '—'
  return s.length > 4 ? s.slice(-4) : s
}

function parseJsonList(s: unknown): string[] {
  if (typeof s !== 'string' || !s.trim()) return []
  const v = s.trim()
  if (v.startsWith('[') && v.endsWith(']')) {
    try {
      const arr = JSON.parse(v) as unknown
      return Array.isArray(arr) ? arr.map((x) => String(x)).filter(Boolean) : []
    } catch {
      return []
    }
  }
  return v
    .split(',')
    .map((x) => x.trim())
    .filter(Boolean)
}

function normalizeUrl(u: string): string {
  if (u.startsWith('http://') || u.startsWith('https://') || u.startsWith('data:') || u.startsWith('blob:')) return u
  const base = AppConfig.baseUrl.replace(/\/$/, '')
  const p = u.startsWith('/') ? u : `/${u}`
  return `${base}${p}`
}

function extractHashtags(raw: string): string[] {
  const m = raw.match(/#[^\s#]+/g)
  return m ? Array.from(new Set(m)) : []
}

/** 去掉话题标签；保留换行与空行，不把整段压成一行。 */
function stripHashtags(raw: string): string {
  if (typeof raw !== 'string' || !raw) return ''
  return raw
    .replace(/#[^\s#]+/g, '')
    .split(/\r?\n/)
    .map((line) => line.replace(/[ \t\f\v]+/g, ' ').trimEnd())
    .join('\n')
    .replace(/\n+$/, '')
}

const cleanContent = computed(() => {
  const c = typeof row.value?.content === 'string' ? row.value.content : ''
  return stripHashtags(c)
})

const hashtags = computed(() => {
  const c = typeof row.value?.content === 'string' ? row.value!.content : ''
  return extractHashtags(c)
})

const auditRejected = computed(() => isMomentAuditRejected(row.value?.auditStatus))

const auditRejectText = computed(() => {
  const r = row.value
  if (!r) return '内容未符合社区规范。'
  const o = r as Record<string, unknown>
  const pick = (k: string): string => {
    const v = o[k]
    return typeof v === 'string' ? v.trim() : ''
  }
  const raw = pick('auditRemark') || pick('rejectReason') || pick('auditReason')
  return raw || '内容未符合社区规范，仅本人可见。'
})

/** 视频浮层文案：与图文详情一致保留换行 */
const videoDescDisplay = computed(() => {
  const t = cleanContent.value
  if (!t || !/[^\s\u00a0]/.test(t)) return '分享视频'
  return t
})

const authorName = computed(() => {
  const n = row.value?.nickName
  if (typeof n === 'string' && n.trim()) return n.trim()
  return `用户 ${shortUser(row.value?.userId)}`
})

const authorAvatar = computed(() => {
  const raw = row.value?.avatar
  if (raw === null || raw === undefined || raw === '') return ''
  const s = typeof raw === 'string' ? raw.trim() : String(raw).trim()
  if (!s) return ''
  if (s.startsWith('http://') || s.startsWith('https://') || s.startsWith('data:')) return normalizeUrl(s)
  if (/^\d+$/.test(s)) return urlByOssId.value[s] || ''
  return normalizeUrl(s.startsWith('/') ? s : `/${s}`)
})

const navTotalPx = computed(() => statusBarPx.value + NAV_INNER_PX)
const bottomTotalPx = computed(() => BOTTOM_BAR_PX + safeBottomPx.value)
const likedMe = computed(() => row.value?.likedMe === true)
const collectedMe = computed(() => row.value?.collectedMe === true)
const scrollHeightPx = computed(() =>
  Math.max(
    120,
    windowHeightPx.value -
      navTotalPx.value -
      bottomTotalPx.value -
      (commentComposerOpen.value ? COMPOSER_EXTRA_PX : 0),
  ),
)

function hasToken(): boolean {
  const t = StorageUtil.get<string>(TOKEN_KEY, '')
  return typeof t === 'string' && t.trim().length > 0
}

function requireAuth(): boolean {
  if (!hasToken()) {
    ToastUtil.info('请先登录')
    return false
  }
  return true
}

async function loadMineId(): Promise<void> {
  if (!hasToken()) {
    mineUserId.value = null
    return
  }
  const cached = getCachedUserProfile()
  const uid0 = cached?.id
  if (uid0 !== undefined && uid0 !== null && uid0 !== '') {
    mineUserId.value = typeof uid0 === 'number' ? uid0 : typeof uid0 === 'string' ? Number(uid0) || null : null
    return
  }
  try {
    const p = await refreshUserProfileFromServer()
    const uid = p?.id
    mineUserId.value = typeof uid === 'number' ? uid : typeof uid === 'string' ? Number(uid) || null : null
  } catch {
    mineUserId.value = null
  }
}

async function loadOssUrls(ids: string[]): Promise<void> {
  const miss = ids.filter((x) => x && !urlByOssId.value[x])
  const uniq = Array.from(new Set(miss)).slice(0, 90)
  if (uniq.length === 0) return
  try {
    const data = await ApiClient.get<unknown[]>(ApiPaths.resourceOssList(uniq.join(',')))
    const map: Record<string, string> = { ...urlByOssId.value }
    for (const it of data) {
      if (!it || typeof it !== 'object') continue
      const o = it as Record<string, unknown>
      const rawId = o.ossId ?? o.id ?? o.oss_id
      const rawUrl = (o.url ?? o.fileUrl ?? o.path ?? o.file_url) as string | undefined
      if (!rawId || typeof rawUrl !== 'string' || !rawUrl) continue
      map[String(rawId)] = normalizeUrl(rawUrl)
    }
    urlByOssId.value = map
  } catch {
    // ignore
  }
}

const mediaUrls = computed(() => {
  if (!row.value) return []
  const ids = parseJsonList(row.value.mediaOssIds)
  if (ids.length) {
    return ids.map((x) => urlByOssId.value[x] || normalizeUrl(ApiPaths.resourceOssDownload(x)))
  }
  const urls = parseJsonList(row.value.mediaUrls)
  return urls.map((u) => normalizeUrl(u))
})

/** 短视频全屏详情（与图文详情分流） */
const isVideoLayout = computed(
  () =>
    Boolean(
      !loading.value && row.value && row.value.contentType === MomentContentType.VIDEO && mediaUrls.value.length > 0,
    ),
)

const firstVideoSrc = computed(() => mediaUrls.value[0] || '')

const videoPosterUrl = computed(() => {
  const r = row.value
  if (!r || r.contentType !== MomentContentType.VIDEO) return ''
  const cid = typeof r.coverOssId === 'string' ? r.coverOssId.trim() : ''
  if (!cid) return ''
  return urlByOssId.value[cid] || ''
})

const videoDuration = ref(0)
const videoCurrent = ref(0)
const videoPlaying = ref(false)

const progressPct = computed(() => {
  const d = videoDuration.value
  if (!d || d <= 0) return 0
  return Math.min(100, (videoCurrent.value / d) * 100)
})

function onVideoTimeUpdate(e: unknown): void {
  const d = (e as { detail?: { currentTime?: number } }).detail
  videoCurrent.value = Number(d?.currentTime ?? 0)
}

function onVideoLoadedMeta(e: unknown): void {
  const d = (e as { detail?: { duration?: number } }).detail
  videoDuration.value = Number(d?.duration ?? 0)
}

function toggleVideoPlayback(): void {
  try {
    const ctx = uni.createVideoContext('mq-detail-video')
    if (videoPlaying.value) ctx.pause()
    else ctx.play()
  } catch {
    /* 部分端异常时忽略 */
  }
}

function onVideoSearch(): void {
  ToastUtil.info('搜索功能开发中')
}

function onDanmaku(): void {
  ToastUtil.info('弹幕功能开发中')
}

function fmtCountVideo(n: unknown): string {
  const x = Number(n)
  if (!Number.isFinite(x) || x < 0) return '0'
  return Math.floor(x).toLocaleString('en-US')
}

const MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'] as const

function fmtPostDate(iso?: string): string {
  if (!iso) return ''
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) return ''
  return `${MONTHS[d.getMonth()]} ${d.getDate()}`
}

const dateLocationText = computed(() => {
  const d = fmtPostDate(typeof row.value?.createdAt === 'string' ? row.value!.createdAt : '')
  const loc = typeof row.value?.location === 'string' ? row.value!.location.trim() : ''
  if (d && loc) return `${d}  ${loc}`
  if (d) return d
  if (loc) return loc
  return ''
})

function fmtCount(n: unknown): string {
  const x = Number(n)
  if (!Number.isFinite(x) || x < 0) return '0'
  if (x >= 10000) return `${(x / 10000).toFixed(1)}w`
  if (x >= 1000) return `${(x / 1000).toFixed(1)}k`
  return String(Math.floor(x))
}

const commentCountText = computed(() => {
  const n = Number(row.value?.commentCount ?? 0)
  const safe = Number.isFinite(n) && n >= 0 ? Math.floor(n) : 0
  return `${safe.toLocaleString('zh-CN')} 条评论`
})

function fmtCommentTime(iso?: string): string {
  if (!iso) return ''
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) return ''
  const pad = (x: number) => (x < 10 ? `0${x}` : String(x))
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

async function loadComments(momentId: string): Promise<void> {
  if (!momentId) return
  commentsLoading.value = true
  try {
    const data = await fetchMomentComments(momentId)
    const list = Array.isArray(data) ? data : []
    comments.value = list.slice(0, 50)
  } catch (e) {
    comments.value = []
    ToastUtil.error(e instanceof Error ? e.message : '评论加载失败')
  } finally {
    commentsLoading.value = false
  }
}

async function loadDetail(): Promise<void> {
  if (!id.value) return
  if (loading.value) return
  loading.value = true
  errorMsg.value = ''
  try {
    const data = await fetchMomentDetail(id.value)
    row.value = (data as MomentFeedItemVo) || null
    const ids = new Set<string>(row.value ? parseJsonList(row.value.mediaOssIds) : [])
    const cover = row.value && typeof row.value.coverOssId === 'string' ? row.value.coverOssId.trim() : ''
    if (cover) ids.add(cover)
    const av = row.value?.avatar
    if (typeof av === 'string' && /^\d+$/.test(av.trim())) ids.add(av.trim())
    else if (typeof av === 'number' && Number.isFinite(av) && av > 0) ids.add(String(Math.trunc(av)))
    if (ids.size) void loadOssUrls([...ids])
    void loadComments(id.value)
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
    row.value = null
    comments.value = []
  } finally {
    loading.value = false
  }
}

function onBack(): void {
  uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/social/feed' }) })
}

async function onFollow(): Promise<void> {
  if (!requireAuth()) return
  const uid = row.value?.userId
  if (uid === undefined || uid === null || uid === '') {
    ToastUtil.info('无法关注该用户')
    return
  }
  ApiClient.loading('处理中…')
  try {
    await ApiClient.post<void>(ApiPaths.socialFollow, {
      followType: SocialFollowType.USER,
      targetId: Number(uid),
    })
    ToastUtil.success('已关注')
  } catch {
    /* toast by client */
  } finally {
    ApiClient.hideLoading()
  }
}

function onShare(): void {
  ToastUtil.info('分享功能开发中')
}

function onSwiperChange(e: { detail?: { current?: number } }): void {
  swiperIndex.value = Number(e.detail?.current ?? 0)
}

function previewAt(idx: number): void {
  const urls = mediaUrls.value
  if (!urls.length) return
  const cur = urls[idx] || urls[0]
  uni.previewImage({ urls, current: cur })
}

function onHint(): void {
  ToastUtil.info('推荐内容开发中')
}

function onTranslate(): void {
  ToastUtil.info('翻译功能开发中')
}

function onDislike(): void {
  ToastUtil.info('已收到反馈')
}

function onSortComments(): void {
  ToastUtil.info('排序功能开发中')
}

function openCommentComposer(): void {
  if (!requireAuth()) return
  commentComposerOpen.value = true
}

function closeCommentComposer(): void {
  commentComposerOpen.value = false
}

async function submitComment(): Promise<void> {
  if (!requireAuth()) return
  const text = commentDraft.value.trim()
  if (!text) {
    ToastUtil.info('请输入评论内容')
    return
  }
  if (!id.value) return
  ApiClient.loading('发送中…')
  try {
    await ApiClient.post<number | string>(ApiPaths.socialCommentCreate, {
      momentId: Number(id.value),
      content: text,
    })
    commentDraft.value = ''
    commentComposerOpen.value = false
    ToastUtil.success('已发送')
    await loadComments(id.value)
    await loadDetail()
  } catch {
    /* handled */
  } finally {
    ApiClient.hideLoading()
  }
}

function canDeleteComment(c: MomentCommentVo): boolean {
  if (mineUserId.value == null) return false
  return Number(c.userId) === mineUserId.value
}

async function removeComment(c: MomentCommentVo): Promise<void> {
  if (!requireAuth() || c.id == null) return
  const ok = await new Promise<boolean>((resolve) => {
    uni.showModal({
      title: '删除评论',
      content: '确定删除这条评论吗？',
      success: (res) => resolve(res.confirm === true),
      fail: () => resolve(false),
    })
  })
  if (!ok) return
  ApiClient.loading('删除中…')
  try {
    await ApiClient.delete<void>(ApiPaths.socialCommentDelete(c.id))
    ToastUtil.success('已删除')
    await loadComments(String(id.value))
    await loadDetail()
  } catch {
    /* handled */
  } finally {
    ApiClient.hideLoading()
  }
}

async function toggleLike(): Promise<void> {
  if (!requireAuth()) return
  if (!row.value?.id || liking.value) return
  liking.value = true
  const was = likedMe.value
  const cur = Number(row.value.likeCount ?? 0)
  row.value.likedMe = !was
  row.value.likeCount = Math.max(0, cur + (was ? -1 : 1))
  try {
    if (was) {
      await ApiClient.delete<void>(ApiPaths.socialUnlike(SocialLikeTarget.MOMENT, row.value.id))
    } else {
      await ApiClient.post<void>(ApiPaths.socialLike, {
        targetType: SocialLikeTarget.MOMENT,
        targetId: Number(row.value.id),
      })
    }
    await loadDetail()
  } catch {
    row.value.likedMe = was
    row.value.likeCount = cur
  } finally {
    liking.value = false
  }
}

async function toggleCollect(): Promise<void> {
  if (!requireAuth()) return
  if (!row.value?.id || collecting.value) return
  collecting.value = true
  const was = collectedMe.value
  const cur = Number(row.value.collectCount ?? 0)
  row.value.collectedMe = !was
  row.value.collectCount = Math.max(0, cur + (was ? -1 : 1))
  try {
    if (was) {
      await ApiClient.delete<void>(ApiPaths.socialUncollect(row.value.id))
    } else {
      await ApiClient.post<void>(ApiPaths.socialCollect, { momentId: Number(row.value.id) })
    }
    await loadDetail()
  } catch {
    row.value.collectedMe = was
    row.value.collectCount = cur
  } finally {
    collecting.value = false
  }
}

onLoad((q) => {
  try {
    const s = uni.getSystemInfoSync()
    statusBarPx.value = s.statusBarHeight || 20
    windowHeightPx.value = s.windowHeight || 667
    const sb = (s as unknown as { safeAreaInsets?: { bottom?: number } }).safeAreaInsets?.bottom
    safeBottomPx.value = typeof sb === 'number' && sb > 0 ? sb : 0
  } catch {
    statusBarPx.value = 20
    windowHeightPx.value = 667
    safeBottomPx.value = 0
  }
  id.value = String((q as Record<string, string>)?.id || '')
  void loadMineId()
  void loadDetail()
})

onShow(() => {
  ThemeUtil.refreshNavigationBar()
  void loadMineId()
})
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #fff;
  display: flex;
  flex-direction: column;
}

.nav {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 50;
  background: #fff;
  border-bottom: 1rpx solid rgba(0, 0, 0, 0.06);
}

.nav-inner {
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 12px;
}

.nav-left,
.icon-hit {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-hit {
  opacity: 0.65;
}

.nav-center {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.nav-avatar {
  width: 28px;
  height: 28px;
  border-radius: 999px;
  background: rgba(107, 100, 92, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.nav-avatar-img {
  width: 100%;
  height: 100%;
}

.nav-name {
  max-width: 46vw;
  font-size: 15px;
  font-weight: 700;
  color: var(--ygm-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 4px;
}

.follow-btn {
  padding: 4px 12px;
  border-radius: 999px;
  border: 1rpx solid rgba(217, 119, 87, 0.55);
  background: rgba(217, 119, 87, 0.06);
}

.follow-btn--hit {
  opacity: 0.85;
}

.follow-text {
  font-size: 13px;
  font-weight: 700;
  color: var(--ygm-primary);
}

.scroll {
  margin-top: 0;
  flex-shrink: 0;
}

.state {
  padding: 48rpx 32rpx;
}

.state--fill {
  min-height: 420rpx;
  box-sizing: border-box;
}

.main {
  padding-bottom: 24rpx;
}

.media-block {
  width: 100%;
  background: #f3f3f3;
}

.swiper {
  width: 100%;
  height: 750rpx;
}

.swiper-img {
  width: 100%;
  height: 100%;
  display: block;
}

.video {
  width: 100%;
  height: 750rpx;
  display: block;
  background: #000;
}

.text-block {
  padding: 28rpx 32rpx 0;
}

.title {
  display: block;
  font-size: 40rpx;
  font-weight: 800;
  color: #111;
  line-height: 1.35;
  word-break: break-word;
}

.body {
  display: block;
  margin-top: 16rpx;
  font-size: 30rpx;
  color: #222;
  line-height: 1.55;
  white-space: pre-wrap;
  word-break: break-word;
}

.body--moment {
  margin-top: 0;
  font-size: 32rpx;
  line-height: 1.65;
}

.tags {
  margin-top: 20rpx;
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx 20rpx;
}

.tag {
  font-size: 28rpx;
  color: #2563eb;
  font-weight: 600;
}

.audit-card {
  margin: 20rpx 32rpx 0;
  padding: 20rpx 24rpx;
  border-radius: 16rpx;
  border: 1rpx solid rgba(220, 38, 38, 0.35);
  background: rgba(254, 226, 226, 0.55);
}
.audit-card-t {
  display: block;
  font-size: 28rpx;
  font-weight: 800;
  color: #b91c1c;
}
.audit-card-d {
  display: block;
  margin-top: 10rpx;
  font-size: 26rpx;
  color: #7f1d1d;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-word;
}

.hint-card {
  margin: 28rpx 32rpx 0;
  padding: 20rpx 24rpx;
  border-radius: 16rpx;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.hint-text {
  font-size: 26rpx;
  color: var(--ygm-text-secondary);
}

.translate {
  padding: 16rpx 32rpx 0;
}

.translate-t {
  font-size: 28rpx;
  color: #2563eb;
  font-weight: 600;
}

.meta-row {
  margin-top: 20rpx;
  padding: 0 32rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.meta-left {
  flex: 1;
  font-size: 24rpx;
  color: #9ca3af;
}

.dislike {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 8rpx 16rpx;
  border-radius: 999rpx;
  border: 1rpx solid #e5e7eb;
  background: #fff;
}

.dislike--hit {
  opacity: 0.85;
}

.dislike-emoji {
  font-size: 26rpx;
}

.dislike-t {
  font-size: 22rpx;
  color: #6b7280;
}

.cmt-head {
  margin-top: 36rpx;
  padding: 0 32rpx 16rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1rpx solid #f0f0f0;
}

.cmt-count {
  font-size: 28rpx;
  font-weight: 800;
  color: #111;
}

.cmt-sort {
  width: 40rpx;
  height: 32rpx;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 6rpx;
  align-items: flex-end;
  padding-right: 4rpx;
}

.sort-bar {
  width: 28rpx;
  height: 4rpx;
  border-radius: 2rpx;
  background: #9ca3af;
}

.cmt-loading,
.cmt-empty {
  padding: 32rpx;
}

.cmt-list {
  padding: 8rpx 32rpx 0;
}

.cmt-item {
  display: flex;
  gap: 16rpx;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.cmt-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 999rpx;
  background: rgba(107, 100, 92, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.cmt-body {
  flex: 1;
  min-width: 0;
}

.cmt-user {
  display: block;
  font-size: 26rpx;
  font-weight: 700;
  color: #6b7280;
}

.cmt-content {
  display: block;
  margin-top: 8rpx;
  font-size: 28rpx;
  color: #111;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-word;
}

.cmt-time {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #9ca3af;
}

.scroll-pad {
  height: 24rpx;
}

.bottom {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 50;
  background: #fff;
  border-top: 1rpx solid rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px 8px;
}

.input-pill {
  flex: 1;
  min-width: 0;
  height: 36px;
  border-radius: 999px;
  background: #f3f4f6;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 14px;
}

.input-ph {
  font-size: 14px;
  color: #9ca3af;
}

.stat {
  width: 48px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.stat-num {
  font-size: 11px;
  color: #6b7280;
  font-weight: 600;
}

.composer {
  position: fixed;
  left: 0;
  right: 0;
  z-index: 48;
  background: #fff;
  border-top: 1rpx solid rgba(0, 0, 0, 0.06);
  padding: 10px 12px 8px;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.composer-row {
  margin-top: 8px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
}

.composer-cancel {
  font-size: 14px;
  color: #6b7280;
}

.composer-send {
  padding: 6px 16px;
  border-radius: 999px;
  background: var(--ygm-primary);
}

.composer-send--hit {
  opacity: 0.9;
}

.composer-send-t {
  font-size: 14px;
  font-weight: 700;
  color: #fffaf5;
}

.cmt-headline {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12rpx;
}

.cmt-del {
  font-size: 24rpx;
  color: #9ca3af;
  flex-shrink: 0;
}

/* ---------- 短视频全屏详情 ---------- */
.video-shell {
  position: fixed;
  inset: 0;
  z-index: 100;
  background: #000;
  overflow: hidden;
}

.v-video {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  display: block;
}

.v-scrim {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 58%;
  background: linear-gradient(180deg, transparent 0%, rgba(0, 0, 0, 0.78) 100%);
  pointer-events: none;
  z-index: 2;
}

.v-top {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-left: 10px;
  padding-right: 10px;
  padding-bottom: 8px;
}

.v-top-right {
  display: flex;
  align-items: center;
  gap: 2px;
}

.v-top-btn {
  width: 42px;
  height: 42px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.v-opacity {
  opacity: 0.75;
}

.v-bottom-stack {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 8;
  padding-left: 14px;
  padding-right: 14px;
}

.v-author-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.v-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.35);
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.12);
  flex-shrink: 0;
}

.v-avatar-img {
  width: 100%;
  height: 100%;
}

.v-name {
  flex: 1;
  min-width: 0;
  color: #ffffff;
  font-size: 15px;
  font-weight: 800;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.v-follow {
  padding: 5px 16px;
  border-radius: 999px;
  background: #ef4444;
  flex-shrink: 0;
}

.v-follow-t {
  font-size: 13px;
  font-weight: 800;
  color: #ffffff;
}

.v-danmu {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: rgba(0, 0, 0, 0.2);
}

.v-danmu-t {
  font-size: 12px;
  font-weight: 900;
  color: #ffffff;
}

.v-audit {
  margin-bottom: 10px;
  padding: 10px 12px;
  border-radius: 12px;
  background: rgba(220, 38, 38, 0.22);
  border: 1px solid rgba(254, 202, 202, 0.45);
}
.v-audit-t {
  display: block;
  color: #fee2e2;
  font-size: 13px;
  font-weight: 800;
}
.v-audit-d {
  display: block;
  margin-top: 6px;
  color: rgba(255, 255, 255, 0.92);
  font-size: 13px;
  line-height: 1.45;
  white-space: pre-wrap;
  word-break: break-word;
}

.v-desc-wrap {
  max-height: 34vh;
  overflow-y: auto;
  margin-bottom: 12px;
}

.v-desc {
  display: block;
  color: rgba(255, 255, 255, 0.92);
  font-size: 14px;
  line-height: 1.55;
  white-space: pre-wrap;
  word-break: break-word;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.45);
}

.v-composer {
  margin-bottom: 10px;
  padding: 10px 12px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.v-composer-row {
  margin-top: 8px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 14px;
}

.v-composer-cancel {
  color: rgba(255, 255, 255, 0.82);
  font-size: 14px;
}

.v-composer-send {
  padding: 6px 16px;
  border-radius: 999px;
  background: var(--ygm-primary);
}

.v-composer-send--hit {
  opacity: 0.9;
}

.v-composer-send-t {
  color: #fffaf5;
  font-size: 14px;
  font-weight: 700;
}

.v-dock {
  display: flex;
  align-items: center;
  gap: 10px;
}

.v-input-pill {
  flex: 1;
  min-width: 0;
  height: 40px;
  border-radius: 999px;
  background: rgba(28, 28, 28, 0.62);
  border: 1px solid rgba(255, 255, 255, 0.12);
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 14px;
}

.v-input-ph {
  color: rgba(255, 255, 255, 0.55);
  font-size: 14px;
}

.v-stat {
  width: 48px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.v-stat-num {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.92);
  font-weight: 700;
}

.v-progress-wrap {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 3px;
  z-index: 20;
  background: rgba(255, 255, 255, 0.18);
}

.v-progress-inner {
  height: 100%;
  background: #ffffff;
  transition: width 0.12s linear;
}
</style>

<template>
  <YgmPageShell>
    <scroll-view scroll-y class="page-scroll" :show-scrollbar="false">
      <view class="hero-atmos">
        <view class="profile-card">
          <view class="profile-top">
            <view class="avatar" hover-class="avatar--hit" @click="onAvatarTap">
              <image v-if="avatarDisplayUrl" class="avatar-img" :src="avatarDisplayUrl" mode="aspectFill" />
              <uni-icons v-else type="person-filled" :size="44" color="var(--ygm-text-muted)" />
            </view>
            <view class="profile-meta">
              <text class="profile-name">{{ profileTitle }}</text>
              <text class="profile-sub">{{ profileSub }}</text>
            </view>
            <view v-if="!isLoggedIn" class="login-pill" hover-class="login-pill--hit" @click="goAuth">
              <text class="login-pill-t">去登录</text>
              <uni-icons type="right" :size="14" color="#fffaf5" />
            </view>
            <view v-else class="status-pill">
              <uni-icons type="checkmarkempty" :size="16" color="var(--ygm-primary)" />
              <text class="status-pill-t">已登录</text>
            </view>
          </view>
          <text v-if="isLoggedIn" class="profile-hint">点击头像可更换（裁剪后上传）</text>
        </view>
      </view>

      <view class="layer">
        <view class="layer-head">
          <view class="layer-accent" />
          <view class="layer-titles">
            <text class="layer-title">常用服务</text>
            <text class="layer-sub">预约与档案一站式入口</text>
          </view>
        </view>
        <view class="quick-grid">
          <view class="q-item" hover-class="q-item--hit" @click="goBookTab">
            <view class="q-ico q-ico--a">
              <uni-icons type="compose" :size="26" color="#d97757" />
            </view>
            <text class="q-t">预约服务</text>
          </view>
          <view class="q-item" hover-class="q-item--hit" @click="go('/pages/order/list')">
            <view class="q-ico q-ico--b">
              <uni-icons type="list" :size="26" color="#c97a2e" />
            </view>
            <text class="q-t">订单记录</text>
          </view>
          <view class="q-item" hover-class="q-item--hit" @click="go('/pages/user/cat-list')">
            <view class="q-ico q-ico--c">
              <uni-icons type="heart-filled" :size="26" color="#e8a55f" />
            </view>
            <text class="q-t">我的猫咪</text>
          </view>
          <view class="q-item" hover-class="q-item--hit" @click="go('/pages/user/address-list')">
            <view class="q-ico q-ico--d">
              <uni-icons type="location-filled" :size="26" color="#6b645c" />
            </view>
            <text class="q-t">服务地址</text>
          </view>
        </view>
      </view>

      <view class="layer layer--theme">
        <view class="layer-head layer-head--tight">
          <view class="layer-accent layer-accent--alt" />
          <view class="layer-titles">
            <text class="layer-title">主题外观</text>
            <text class="layer-sub">奶白 / 奶黄 / 暗黑 · 仅保存在本机</text>
          </view>
        </view>
        <view class="theme-chips">
          <view
            v-for="opt in themeOptions"
            :key="opt.value"
            :class="['theme-chip', theme === opt.value && 'theme-chip--on']"
            hover-class="theme-chip--hit"
            @click="setTheme(opt.value)"
          >
            <text class="theme-chip-t">{{ opt.label }}</text>
          </view>
        </view>
      </view>

      <view class="layer layer--more">
        <view class="layer-head layer-head--tight">
          <view class="layer-accent" />
          <view class="layer-titles">
            <text class="layer-title">更多</text>
            <text class="layer-sub">扩展能力以版本冻结清单为准；下列为联调入口</text>
          </view>
        </view>
        <view class="links-card">
          <uni-list>
            <uni-list-item title="档案快照" show-arrow clickable @click="go('/pages/user/cat-snapshots')" />
            <uni-list-item title="成为猫洁士" show-arrow clickable @click="go('/pages/mjs/become-cleaner')" />
            <uni-list-item title="猫洁士安全等级" show-arrow clickable @click="go('/pages/mjs/safety-level')" />
            <uni-list-item title="喵洁士等级规则" show-arrow clickable @click="go('/pages/mjs/level-thresholds')" />
            <uni-list-item title="AI 猫咪评分" show-arrow clickable @click="go('/pages/ai/score')" />
            <uni-list-item title="猫咪助手" show-arrow clickable @click="go('/pages/ai/assistant')" />
            <uni-list-item title="猫咪商城" show-arrow clickable @click="go('/pages/mall/index')" />
            <uni-list-item title="领养广场" show-arrow clickable @click="go('/pages/adoption/index')" />
            <uni-list-item title="寻猫启事" show-arrow clickable @click="go('/pages/lost-cat/index')" />
            <uni-list-item title="救助地图" show-arrow clickable @click="go('/pages/rescue-map/index')" />
          </uni-list>
        </view>
      </view>

      <view v-if="isLoggedIn" class="logout-block">
        <view class="logout-btn" hover-class="logout-btn--hit" @click="confirmLogout">
          <uni-icons type="closeempty" :size="22" color="#b91c1c" />
          <text class="logout-btn-t">退出系统</text>
        </view>
      </view>

      <view class="scroll-pad" />
    </scroll-view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { resolveUserAvatarDisplayUrl } from '@/utils/avatarDisplay'
import { useAppTheme } from '@/composables/useAppTheme'
import type { ProfileUserVo } from '@/types/domain'
import type { AppTheme } from '@/utils/theme'
import { ThemeUtil } from '@/utils/theme'
import { StorageUtil } from '@/utils/storage'
import { ToastUtil } from '@/utils/toast'
import { clearAuthSession } from '@/utils/authSession'
import {
  clearCachedUserProfile,
  getCachedUserProfile,
  refreshUserProfileFromServer,
} from '@/utils/userProfileCache'

const { theme, setTheme } = useAppTheme()

const themeOptions: { value: AppTheme; label: string }[] = [
  { value: 'cream-white', label: '奶白色' },
  { value: 'cream-yellow', label: '奶黄色' },
  { value: 'dark', label: '暗黑' },
]

const token = ref('')
const TOKEN_KEY = 'ygm_token'
const PICK_KEY = 'ygm_avatar_pick_temp'

const profile = ref<ProfileUserVo | null>(null)

const isLoggedIn = computed(() => Boolean(token.value.trim()))

const profileTitle = computed(() => {
  if (!isLoggedIn.value) return '游客'
  const n = profile.value?.nickname
  if (typeof n === 'string' && n.trim()) return n.trim()
  const u = profile.value?.username
  if (typeof u === 'string' && u.trim()) return u.trim()
  return '已登录'
})

const profileSub = computed(() => {
  if (!isLoggedIn.value) return '登录解锁完整服务'
  const u = profile.value?.username
  if (typeof u === 'string' && u.trim()) return `@${u.trim()}`
  return '个人中心'
})

const avatarDisplayUrl = ref('')

async function hydrateAvatarUrl(): Promise<void> {
  avatarDisplayUrl.value = await resolveUserAvatarDisplayUrl(profile.value)
}

function go(url: string) {
  uni.navigateTo({
    url,
    fail() {
      uni.showToast({ title: '页面尚未实现', icon: 'none' })
    },
  })
}

function goBookTab(): void {
  uni.switchTab({ url: '/pages/order/book' })
}

function goAuth(): void {
  go('/pages/auth/login')
}

function onAvatarTap(): void {
  if (!isLoggedIn.value) {
    goAuth()
    return
  }
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const paths = (res as { tempFilePaths?: string[] }).tempFilePaths
      const p = paths?.[0]
      if (!p) return
      StorageUtil.set(PICK_KEY, p)
      uni.navigateTo({
        url: '/pages/user/avatar-crop',
        fail: () => ToastUtil.info('无法打开裁剪页'),
      })
    },
    fail: () => ToastUtil.info('未选择图片'),
  })
}

function hydrateProfileFromCache(): void {
  if (!isLoggedIn.value) {
    profile.value = null
    return
  }
  profile.value = getCachedUserProfile()
}

/** 先读本地缓存展示，再请求 `/user/profile` 刷新缓存与界面 */
async function loadProfile(): Promise<void> {
  hydrateProfileFromCache()
  await hydrateAvatarUrl()
  if (!isLoggedIn.value) return
  const fresh = await refreshUserProfileFromServer().catch(() => null)
  if (fresh) profile.value = fresh
  await hydrateAvatarUrl()
}

function loadToken(): void {
  const t = StorageUtil.get<string>(TOKEN_KEY, '')
  token.value = typeof t === 'string' ? t : ''
}

function performLogout(): void {
  token.value = ''
  clearAuthSession()
  profile.value = null
  avatarDisplayUrl.value = ''
  ToastUtil.success('已退出')
  uni.reLaunch({ url: '/pages/auth/login' })
}

function confirmLogout(): void {
  uni.showModal({
    title: '退出系统',
    content: '确定退出当前账号？本地登录状态将被清除。',
    confirmText: '退出',
    cancelText: '取消',
    confirmColor: '#b91c1c',
    success: (res) => {
      if (res.confirm) performLogout()
    },
  })
}

onShow(() => {
  ThemeUtil.refreshNavigationBar()
  loadToken()
  void loadProfile()
})
</script>

<style lang="scss" scoped>
.page-scroll {
  max-height: 100vh;
  box-sizing: border-box;
}

.scroll-pad {
  height: calc(24rpx + env(safe-area-inset-bottom));
}

/* ---------- 顶部个人卡 ---------- */
.hero-atmos {
  padding: 8rpx 0 8rpx;
  margin-bottom: 8rpx;
}

.profile-card {
  position: relative;
  border-radius: 40rpx;
  padding: 36rpx 28rpx 32rpx;
  overflow: hidden;
  background: linear-gradient(
    145deg,
    rgba(217, 119, 87, 0.14) 0%,
    rgba(217, 119, 87, 0.05) 45%,
    transparent 78%
  );
  border: 1rpx solid rgba(217, 119, 87, 0.18);
  box-shadow:
    0 20rpx 48rpx var(--ygm-shadow),
    inset 0 1rpx 0 rgba(255, 255, 255, 0.55);
}

.profile-card::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  pointer-events: none;
  background: radial-gradient(120% 80% at 100% 0%, rgba(255, 255, 255, 0.38) 0%, transparent 55%);
  opacity: 0.85;
}

.profile-top {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 22rpx;
}

.avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: var(--ygm-bg-elevated);
  border: 2rpx solid rgba(255, 255, 255, 0.85);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  flex-shrink: 0;
  box-shadow: 0 12rpx 28rpx rgba(28, 25, 23, 0.08);
}

.avatar--hit {
  opacity: 0.9;
  transform: scale(0.98);
}

.avatar-img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}

.profile-meta {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.profile-name {
  font-size: 38rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
  letter-spacing: -0.02em;
}

.profile-sub {
  font-size: 24rpx;
  color: var(--ygm-text-secondary);
  line-height: 1.4;
}

.profile-hint {
  position: relative;
  z-index: 1;
  display: block;
  margin-top: 24rpx;
  font-size: 22rpx;
  color: var(--ygm-text-muted);
  line-height: 1.45;
}

.login-pill {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding: 14rpx 22rpx;
  border-radius: 999rpx;
  background: linear-gradient(145deg, var(--ygm-primary), #c2410c);
  box-shadow: 0 10rpx 28rpx rgba(217, 119, 87, 0.35);
}

.login-pill--hit {
  opacity: 0.92;
  transform: scale(0.98);
}

.login-pill-t {
  font-size: 24rpx;
  font-weight: 700;
  color: #fffaf5;
}

.status-pill {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 18rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.72);
  border: 1rpx solid var(--ygm-border);
}

.status-pill-t {
  font-size: 22rpx;
  font-weight: 600;
  color: var(--ygm-text-secondary);
}

/* ---------- 分层区块 ---------- */
.layer {
  margin-bottom: 28rpx;
  padding: 28rpx 24rpx 32rpx;
  border-radius: 36rpx;
  background: var(--ygm-bg-card);
  border: 1rpx solid var(--ygm-border);
  box-shadow: 0 12rpx 36rpx var(--ygm-shadow);
}

.layer--theme {
  background: linear-gradient(180deg, var(--ygm-bg-card) 0%, rgba(250, 249, 246, 0.97) 100%);
}

.layer--more {
  padding-bottom: 24rpx;
}

.layer-head {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.layer-head--tight {
  margin-bottom: 20rpx;
}

.layer-accent {
  width: 8rpx;
  min-height: 64rpx;
  border-radius: 999rpx;
  background: linear-gradient(180deg, var(--ygm-primary), rgba(217, 119, 87, 0.35));
  flex-shrink: 0;
  margin-top: 4rpx;
}

.layer-accent--alt {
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
  letter-spacing: -0.02em;
}

.layer-sub {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: var(--ygm-text-muted);
  line-height: 1.45;
}

.quick-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16rpx;
}

.q-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14rpx;
  padding: 28rpx 16rpx;
  border-radius: 28rpx;
  background: var(--ygm-bg-page);
  border: 1rpx solid rgba(231, 229, 228, 0.9);
  box-shadow: inset 0 1rpx 0 rgba(255, 255, 255, 0.65);
}

.q-item--hit {
  opacity: 0.94;
  transform: translateY(2rpx);
}

.q-ico {
  width: 88rpx;
  height: 88rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1rpx solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 8rpx 20rpx rgba(28, 25, 23, 0.06);
}

.q-ico--a {
  background: rgba(217, 119, 87, 0.16);
}
.q-ico--b {
  background: rgba(201, 122, 46, 0.16);
}
.q-ico--c {
  background: rgba(232, 165, 95, 0.18);
}
.q-ico--d {
  background: rgba(107, 100, 92, 0.12);
}

.q-t {
  font-size: 26rpx;
  font-weight: 600;
  color: var(--ygm-text-secondary);
}

.theme-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.theme-chip {
  padding: 16rpx 28rpx;
  border-radius: 999rpx;
  background: var(--ygm-bg-elevated);
  border: 1rpx solid var(--ygm-border);
}

.theme-chip--on {
  background: rgba(217, 119, 87, 0.14);
  border-color: rgba(217, 119, 87, 0.45);
  box-shadow: 0 6rpx 16rpx rgba(217, 119, 87, 0.12);
}

.theme-chip--hit {
  opacity: 0.9;
}

.theme-chip-t {
  font-size: 26rpx;
  font-weight: 700;
  color: var(--ygm-text-primary);
}

.theme-chip--on .theme-chip-t {
  color: var(--ygm-primary);
}

.links-card {
  padding: 0;
  overflow: hidden;
  border-radius: 24rpx;
  border: 1rpx solid var(--ygm-border);
  background: var(--ygm-bg-page);
}

/* ---------- 退出 ---------- */
.logout-block {
  margin-bottom: 16rpx;
}

.logout-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 26rpx 24rpx;
  border-radius: 28rpx;
  background: var(--ygm-bg-card);
  border: 1rpx solid rgba(185, 28, 28, 0.22);
  box-shadow: 0 10rpx 28rpx var(--ygm-shadow);
}

.logout-btn--hit {
  opacity: 0.92;
}

.logout-btn-t {
  font-size: 30rpx;
  font-weight: 700;
  color: #b91c1c;
}
</style>

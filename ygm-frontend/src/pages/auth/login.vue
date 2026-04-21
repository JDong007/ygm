<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll" :show-scrollbar="false">
      <view class="hero">
        <view class="hero-badge">欢迎回来</view>
        <text class="hero-title">约个喵</text>
        <text class="hero-sub">上门养猫 · 安心可见</text>
        <view class="hero-chips">
          <text class="chip">账号安全</text>
          <text class="chip">多端同步</text>
        </view>
      </view>

      <view class="card">
        <view class="tabs">
          <view
            :class="['tab', mode === 'password' && 'tab--active']"
            @click="mode = 'password'"
          >
            <text>密码登录</text>
          </view>
          <view
            :class="['tab', mode === 'sms' && 'tab--active']"
            @click="mode = 'sms'"
          >
            <text>短信登录</text>
          </view>
        </view>

        <text class="card-lead">
          {{ mode === 'password' ? '使用已注册的用户名与密码登录' : '使用手机号与短信验证码登录' }}
        </text>

        <view v-if="mode === 'password'" class="input-group">
          <view class="field">
            <view class="field-head">
              <uni-icons type="person-filled" :size="18" :color="iconMuted" />
              <text class="label">用户名</text>
            </view>
            <uni-easyinput v-model="username" :inputBorder="false" placeholder="请输入用户名" />
          </view>
          <view class="field">
            <view class="field-head">
              <uni-icons type="auth-filled" :size="18" :color="iconMuted" />
              <text class="label">密码</text>
            </view>
            <view class="pwd-wrap">
              <uni-easyinput
                v-model="password"
                :type="loginPwdPlain ? 'text' : 'password'"
                :inputBorder="false"
                :password-icon="false"
                :clearable="false"
                placeholder="请输入密码"
              />
              <view class="pwd-eye" hover-class="pwd-eye--active" @click.stop="loginPwdPlain = !loginPwdPlain">
                <uni-icons
                  :type="loginPwdPlain ? 'eye-slash-filled' : 'eye-filled'"
                  :size="22"
                  :color="iconMuted"
                />
              </view>
            </view>
          </view>

          <view v-if="captchaEnabled" class="field field--captcha">
            <view class="field-head">
              <uni-icons type="compose" :size="18" :color="iconMuted" />
              <text class="label">图形验证码</text>
            </view>
            <view class="captcha-row">
              <uni-easyinput v-model="captchaCode" :inputBorder="false" placeholder="输入图中字符" />
              <image
                class="captcha-img"
                mode="aspectFit"
                :src="captchaImgSrc"
                @click="loadCaptcha"
              />
            </view>
            <text class="hint">看不清可点击图片换一张</text>
          </view>
        </view>

        <view v-else class="input-group">
          <view class="field">
            <view class="field-head">
              <uni-icons type="phone-filled" :size="18" :color="iconMuted" />
              <text class="label">手机号</text>
            </view>
            <uni-easyinput v-model="phone" :inputBorder="false" placeholder="11 位手机号" />
          </view>
          <view class="field">
            <view class="field-head">
              <uni-icons type="chatboxes-filled" :size="18" :color="iconMuted" />
              <text class="label">短信验证码</text>
            </view>
            <uni-easyinput v-model="smsCode" :inputBorder="false" placeholder="请输入短信验证码" />
          </view>
        </view>

        <view
          class="submit-btn"
          :class="{ 'submit-btn--disabled': loading || wechatLoading }"
          hover-class="submit-btn--active"
          @click="submit"
        >
          <text class="submit-btn-text">{{ loading ? '登录中…' : '登录' }}</text>
        </view>

        <view class="oauth">
          <view class="oauth-row">
            <view class="oauth-line" />
            <text class="oauth-text">其他方式</text>
            <view class="oauth-line" />
          </view>
          <view
            class="wechat-btn"
            :class="{ 'wechat-btn--disabled': wechatLoading || loading }"
            hover-class="wechat-btn--active"
            @click="wechatLogin"
          >
            <uni-icons type="weixin" :size="22" color="#ffffff" />
            <text class="wechat-btn-text">{{ wechatLoading ? '微信授权中…' : '微信登录' }}</text>
          </view>
        </view>

        <view class="links">
          <text class="link-muted">还没有账号？</text>
          <text class="link" @click="goRegister">立即注册</text>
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
import { AppConfig } from '@/constants/config'
import { WX_OPENID_STORAGE_KEY } from '@/utils/authSession'
import { StorageUtil } from '@/utils/storage'
import { ThemeUtil, themeRef } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'
import { refreshUserProfileFromServer } from '@/utils/userProfileCache'

type LoginResp = { access_token?: string; accessToken?: string; expire_in?: number; openid?: string }
type CaptchaResp = { captchaEnabled: boolean; uuid?: string; img?: string }

const TOKEN_KEY = 'ygm_token'

const mode = ref<'password' | 'sms'>('password')
const username = ref('')
const password = ref('')
const phone = ref('')
const smsCode = ref('')
const uuid = ref('')
const captchaCode = ref('')
const captchaEnabled = ref(false)
const captchaImg = ref('')
const loading = ref(false)
const wechatLoading = ref(false)
/** 为 true 时明文显示密码（右侧眼睛切换） */
const loginPwdPlain = ref(false)

const iconMuted = computed(() => {
  const t = themeRef.value
  return t === 'dark' ? '#a1a1aa' : t === 'cream-yellow' ? '#8a7a62' : '#78716c'
})

const captchaImgSrc = computed(() => {
  if (!captchaImg.value) return ''
  return captchaImg.value.startsWith('data:') ? captchaImg.value : `data:image/png;base64,${captchaImg.value}`
})

function goRegister(): void {
  uni.navigateTo({ url: '/pages/auth/register' })
}

function pickToken(data: LoginResp): string | undefined {
  return data.access_token ?? data.accessToken
}

/** 微信登录返回的 openid 供订单预下单；非微信登录则清除避免串号 */
function persistWxOpenidFromLogin(data: LoginResp): void {
  const oid = typeof data.openid === 'string' ? data.openid.trim() : ''
  if (oid) StorageUtil.set(WX_OPENID_STORAGE_KEY, oid)
  else StorageUtil.remove(WX_OPENID_STORAGE_KEY)
}

async function wechatLogin(): Promise<void> {
  if (wechatLoading.value || loading.value) return
  wechatLoading.value = true
  try {
    // #ifdef MP-WEIXIN
    const loginRes = await uni.login({ provider: 'weixin' })
    const code = loginRes.code
    if (!code) throw new Error('未获取到微信登录凭证')

    const body: Record<string, string> = {
      clientId: AppConfig.authClientId,
      grantType: 'xcx',
      xcxCode: code,
    }
    const mpAppid = import.meta.env.VITE_WECHAT_MP_APPID?.trim()
    if (mpAppid) body.appid = mpAppid

    const data = await ApiClient.postAuthJson<LoginResp>(ApiPaths.authLogin, body)
    const token = pickToken(data as LoginResp)
    if (!token) throw new Error('登录响应缺少 token')
    StorageUtil.set(TOKEN_KEY, token)
    persistWxOpenidFromLogin(data as LoginResp)
    await refreshUserProfileFromServer().catch(() => undefined)
    ToastUtil.success('登录成功')
    uni.switchTab({ url: '/pages/index/index' })
    // #endif
    // #ifndef MP-WEIXIN
    ToastUtil.info('微信登录请在微信小程序内使用')
    // #endif
  } catch (e) {
    ToastUtil.error(e instanceof Error ? e.message : '微信登录失败')
  } finally {
    wechatLoading.value = false
  }
}

async function submit(): Promise<void> {
  if (loading.value || wechatLoading.value) return
  const cid = AppConfig.authClientId

  if (mode.value === 'password') {
    const u = username.value.trim()
    if (!u) return ToastUtil.error('请输入用户名')
    if (!password.value) return ToastUtil.error('请输入密码')
    if (captchaEnabled.value && !captchaCode.value.trim()) {
      return ToastUtil.error('请输入图形验证码')
    }
    if (captchaEnabled.value && !uuid.value.trim()) {
      ToastUtil.error('验证码未就绪，请点击图片刷新')
      return
    }

    loading.value = true
    try {
      const body: Record<string, string> = {
        clientId: cid,
        grantType: 'password',
        username: u,
        password: password.value,
      }
      if (uuid.value.trim()) body.uuid = uuid.value.trim()
      if (captchaCode.value.trim()) body.code = captchaCode.value.trim()

      const data = await ApiClient.postAuthJson<LoginResp>(ApiPaths.authLogin, body)
      const token = pickToken(data as LoginResp)
      if (!token) throw new Error('登录响应缺少 token')
      StorageUtil.set(TOKEN_KEY, token)
      persistWxOpenidFromLogin(data as LoginResp)
      await refreshUserProfileFromServer().catch(() => undefined)
      ToastUtil.success('登录成功')
      uni.switchTab({ url: '/pages/index/index' })
    } catch (e) {
      if (captchaEnabled.value) void loadCaptcha()
      ToastUtil.error(e instanceof Error ? e.message : '登录失败')
    } finally {
      loading.value = false
    }
    return
  }

  const ph = phone.value.trim()
  if (!ph) return ToastUtil.error('请输入手机号')
  if (!smsCode.value.trim()) return ToastUtil.error('请输入短信验证码')

  loading.value = true
  try {
    const body = {
      clientId: cid,
      grantType: 'sms',
      phonenumber: ph,
      smsCode: smsCode.value.trim(),
    }
    const data = await ApiClient.postAuthJson<LoginResp>(ApiPaths.authLogin, body)
    const token = pickToken(data as LoginResp)
    if (!token) throw new Error('登录响应缺少 token')
    StorageUtil.set(TOKEN_KEY, token)
    persistWxOpenidFromLogin(data as LoginResp)
    await refreshUserProfileFromServer().catch(() => undefined)
    ToastUtil.success('登录成功')
    uni.switchTab({ url: '/pages/index/index' })
  } catch (e) {
    ToastUtil.error(e instanceof Error ? e.message : '登录失败')
  } finally {
    loading.value = false
  }
}

async function loadCaptcha(): Promise<void> {
  try {
    const data = await ApiClient.get<CaptchaResp | null | undefined>(ApiPaths.authCode, undefined, { auth: false })
    captchaEnabled.value = Boolean(data?.captchaEnabled)
    if (!captchaEnabled.value) return
    uuid.value = String(data?.uuid || '')
    captchaImg.value = String(data?.img || '')
  } catch {
    captchaEnabled.value = false
    uuid.value = ''
    captchaImg.value = ''
  }
}

onShow(() => {
  ThemeUtil.refreshNavigationBar()
  void loadCaptcha()
})
</script>

<style lang="scss" scoped>
.scroll {
  max-height: 100vh;
  min-height: 100vh;
  background: var(--ygm-bg-page);
}

.hero {
  padding: 56rpx 40rpx 48rpx;
  background: linear-gradient(
    165deg,
    rgba(217, 119, 87, 0.18) 0%,
    rgba(217, 119, 87, 0.05) 45%,
    transparent 78%
  );
  border-bottom-left-radius: 40rpx;
  border-bottom-right-radius: 40rpx;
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
  margin-bottom: 20rpx;
}

.hero-title {
  display: block;
  font-size: 52rpx;
  font-weight: 800;
  color: var(--ygm-text-primary);
  letter-spacing: 2rpx;
}

.hero-sub {
  display: block;
  margin-top: 12rpx;
  font-size: var(--ygm-font-caption);
  color: var(--ygm-text-muted);
  line-height: 1.5;
}

.hero-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 28rpx;
}

.chip {
  padding: 10rpx 22rpx;
  border-radius: 999rpx;
  font-size: 22rpx;
  color: var(--ygm-text-secondary);
  background: var(--ygm-bg-card);
  border: 1rpx solid var(--ygm-border);
}

.card {
  margin: -28rpx 28rpx 48rpx;
  padding: 36rpx 28rpx 32rpx;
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

.tabs {
  display: flex;
  margin-bottom: 24rpx;
  padding: 6rpx;
  border-radius: 999rpx;
  background: var(--ygm-bg-elevated);
  border: 1rpx solid var(--ygm-border);
}

.tab {
  flex: 1;
  text-align: center;
  padding: 18rpx 12rpx;
  border-radius: 999rpx;
  font-size: var(--ygm-font-sm);
  color: var(--ygm-text-secondary);
}

.tab--active {
  background: var(--ygm-bg-card);
  color: var(--ygm-primary);
  font-weight: 700;
  box-shadow: 0 4rpx 14rpx var(--ygm-shadow);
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

.input-group .field:last-child {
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

.input-group :deep(.uni-easyinput__content) {
  background: transparent !important;
}

.pwd-wrap {
  display: flex;
  align-items: center;
  gap: 4rpx;
}

.pwd-wrap :deep(.uni-easyinput) {
  flex: 1;
  min-width: 0;
}

.pwd-eye {
  flex-shrink: 0;
  width: 72rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12rpx;
}

.pwd-eye--active {
  opacity: 0.72;
}

.field--captcha .captcha-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.field--captcha .captcha-row :deep(.uni-easyinput) {
  flex: 1;
}

.captcha-img {
  width: 220rpx;
  height: 88rpx;
  border-radius: var(--ygm-radius-control);
  background: var(--ygm-bg-card);
  border: 1rpx solid var(--ygm-border);
}

.hint {
  display: block;
  margin-top: 10rpx;
  font-size: 22rpx;
  color: var(--ygm-text-muted);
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

.oauth {
  margin-top: 28rpx;
}

.oauth-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 22rpx;
}

.oauth-line {
  flex: 1;
  height: 1rpx;
  background: var(--ygm-border);
}

.oauth-text {
  font-size: 22rpx;
  color: var(--ygm-text-muted);
  flex-shrink: 0;
}

.wechat-btn {
  width: 100%;
  height: 92rpx;
  border-radius: 999rpx;
  background: #07c160;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  box-shadow: 0 8rpx 24rpx rgba(7, 193, 96, 0.28);
}

.wechat-btn--active {
  opacity: 0.92;
}

.wechat-btn--disabled {
  opacity: 0.55;
  pointer-events: none;
}

.wechat-btn-text {
  font-size: var(--ygm-font-body);
  font-weight: 600;
  color: #ffffff;
}

.links {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8rpx;
  margin-top: 28rpx;
}

.link-muted {
  font-size: var(--ygm-font-caption);
  color: var(--ygm-text-muted);
}

.link {
  font-size: var(--ygm-font-caption);
  color: var(--ygm-primary);
  font-weight: 600;
}
</style>

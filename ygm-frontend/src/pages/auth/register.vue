<template>
  <YgmPageShell>
    <scroll-view scroll-y class="scroll" :show-scrollbar="false">
      <view class="hero">
        <view class="hero-badge">欢迎加入</view>
        <text class="hero-title">创建账号</text>
        <text class="hero-sub">预约上门养猫，从这一步开始</text>
        <view class="hero-chips">
          <text class="chip">快速注册</text>
          <text class="chip">可选绑定手机</text>
        </view>
      </view>

      <view class="card">
        <text class="card-lead">填写信息后即可使用约个喵服务</text>

        <view class="input-group">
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
                :type="regPwdPlain ? 'text' : 'password'"
                :inputBorder="false"
                :password-icon="false"
                :clearable="false"
                placeholder="请设置登录密码"
              />
              <view class="pwd-eye" hover-class="pwd-eye--active" @click.stop="regPwdPlain = !regPwdPlain">
                <uni-icons
                  :type="regPwdPlain ? 'eye-slash-filled' : 'eye-filled'"
                  :size="22"
                  :color="iconMuted"
                />
              </view>
            </view>
          </view>
          <view class="field">
            <view class="field-head">
              <uni-icons type="auth-filled" :size="18" :color="iconMuted" />
              <text class="label">确认密码</text>
            </view>
            <view class="pwd-wrap">
              <uni-easyinput
                v-model="password2"
                :type="regPwd2Plain ? 'text' : 'password'"
                :inputBorder="false"
                :password-icon="false"
                :clearable="false"
                placeholder="请再次输入密码"
              />
              <view class="pwd-eye" hover-class="pwd-eye--active" @click.stop="regPwd2Plain = !regPwd2Plain">
                <uni-icons
                  :type="regPwd2Plain ? 'eye-slash-filled' : 'eye-filled'"
                  :size="22"
                  :color="iconMuted"
                />
              </view>
            </view>
          </view>
          <view class="field field--last">
            <view class="field-head">
              <uni-icons type="phone-filled" :size="18" :color="iconMuted" />
              <text class="label">手机号</text>
              <text class="label-optional">选填</text>
            </view>
            <uni-easyinput v-model="phone" :inputBorder="false" placeholder="绑定后可接收服务提醒" />
          </view>
        </view>

        <view
          class="submit-btn"
          :class="{ 'submit-btn--disabled': loading }"
          hover-class="submit-btn--active"
          @click="onRegister"
        >
          <text class="submit-btn-text">{{ loading ? '提交中…' : '完成注册' }}</text>
        </view>

        <view class="links">
          <text class="link-muted">已有账号？</text>
          <text class="link" @click="goLogin">去登录</text>
        </view>

        <text class="trust-line">我们会对你的账号信息做必要保护，仅用于登录与服务联系。</text>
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
import { ThemeUtil, themeRef } from '@/utils/theme'
import { ToastUtil } from '@/utils/toast'

const username = ref('')
const password = ref('')
const password2 = ref('')
const phone = ref('')
const loading = ref(false)
const regPwdPlain = ref(false)
const regPwd2Plain = ref(false)

const iconMuted = computed(() => {
  const t = themeRef.value
  return t === 'dark' ? '#a1a1aa' : t === 'cream-yellow' ? '#8a7a62' : '#78716c'
})

function goLogin(): void {
  uni.navigateBack()
}

async function onRegister(): Promise<void> {
  if (loading.value) return
  const u = username.value.trim()
  if (u.length < 2 || u.length > 30) return ToastUtil.error('用户名长度为 2–30 个字符')
  const p = password.value
  if (!p || p.length < 5 || p.length > 30) return ToastUtil.error('密码长度为 5–30 位')
  if (p !== password2.value) return ToastUtil.error('两次密码不一致')

  loading.value = true
  try {
    const body: Record<string, string> = {
      clientId: AppConfig.authClientId,
      grantType: 'password',
      username: u,
      password: p,
      userType: 'user',
    }
    const ph = phone.value.trim()
    if (ph) body.phone = ph

    await ApiClient.postAuthJson<unknown>(ApiPaths.authRegister, body, { auth: false })
    ToastUtil.success('注册成功，请登录')
    setTimeout(() => {
      uni.navigateBack()
    }, 400)
  } catch (e) {
    ToastUtil.error(e instanceof Error ? e.message : '注册失败')
  } finally {
    loading.value = false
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

.field--last {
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

.trust-line {
  display: block;
  margin-top: 28rpx;
  padding-top: 22rpx;
  border-top: 1rpx solid var(--ygm-border);
  font-size: 22rpx;
  color: var(--ygm-text-muted);
  line-height: 1.55;
  text-align: center;
}
</style>

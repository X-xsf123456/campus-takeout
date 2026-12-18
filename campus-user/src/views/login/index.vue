<template>
  <div class="login-page">
    <div class="login-hero">
      <div class="hero-bg"></div>
      <button class="back-btn" type="button" aria-label="返回" @click="goBack">
        <van-icon name="arrow-left" size="18" />
      </button>
      <div class="brand-row">
        <div class="logo"><BrandMark /></div>
        <div>
          <div class="brand">校园智慧外卖</div>
          <div class="brand-sub">CAMPUS DELIVERY</div>
        </div>
      </div>
      <h1>同学，<br />今天想吃点什么？</h1>
      <p>食堂档口 · 校园配送 · 优惠券天天领</p>
    </div>

    <div class="login-card">
      <div class="mode-tabs">
        <div :class="['mode-tab', { active: mode === 'password' }]" @click="mode = 'password'">
          密码登录
        </div>
        <div :class="['mode-tab', { active: mode === 'code' }]" @click="mode = 'code'">
          邮箱验证码
        </div>
      </div>

      <div class="card-title">{{ mode === 'password' ? '账号登录' : 'QQ邮箱登录' }}</div>
      <div class="card-sub">
        {{ mode === 'password' ? '使用手机号或QQ邮箱登录' : '使用已注册的QQ邮箱接收验证码' }}
      </div>

      <template v-if="mode === 'password'">
        <van-field
          v-model="account"
          placeholder="请输入手机号 / QQ邮箱"
          left-icon="user-o"
          class="field"
        />
        <van-field
          v-model="password"
          type="password"
          placeholder="请输入密码"
          left-icon="lock"
          class="field"
        />
        <div class="forgot-row">
          <span class="forgot-link" @click="goForgot">忘记密码？</span>
        </div>
        <van-button type="primary" block round class="login-btn" :loading="loading" @click="submitPassword">
          登录
        </van-button>
      </template>

      <template v-else>
        <van-field
          v-model="email"
          type="email"
          placeholder="请输入QQ邮箱"
          left-icon="envelop-o"
          class="field"
        />
        <div class="code-row">
          <van-field
            v-model="emailCode"
            type="digit"
            maxlength="6"
            placeholder="请输入邮箱验证码"
            left-icon="shield-o"
            class="field code-field"
          />
          <van-button size="small" plain type="primary" class="code-btn" @click="send">
            {{ codeText }}
          </van-button>
        </div>
        <van-button type="primary" block round class="login-btn" :loading="loading" @click="submitCode">
          登录
        </van-button>
      </template>

      <div class="register-row">
        还没有账号？
        <span class="register-link" @click="goRegister">立即注册</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import BrandMark from '@/components/BrandMark.vue'
import { showToast } from 'vant'
import { sendEmailCode } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const store = useUserStore()

const mode = ref('password')
const account = ref('')
const password = ref('')
const email = ref('')
const emailCode = ref('')
const loading = ref(false)
const countdown = ref(0)
let timer = null

const codeText = computed(() => (countdown.value > 0 ? `${countdown.value}s` : '获取验证码'))

function startCountdown() {
  countdown.value = 60
  timer = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) clearInterval(timer)
  }, 1000)
}

async function send() {
  if (!/^[1-9]\d{4,11}@(qq|vip\.qq)\.com$/.test(email.value)) {
    showToast('请输入正确的QQ邮箱')
    return
  }
  const result = await sendEmailCode(email.value, 'login')
  showToast(result.message || '验证码已发送至QQ邮箱')
  startCountdown()
}

async function submitPassword() {
  if (!account.value.trim()) {
    showToast('请输入手机号或QQ邮箱')
    return
  }
  if (!password.value) {
    showToast('请输入密码')
    return
  }
  loading.value = true
  try {
    await store.loginByPassword(account.value.trim(), password.value)
    showToast('登录成功')
    router.replace(route.query.redirect || '/home')
  } finally {
    loading.value = false
  }
}

async function submitCode() {
  if (!/^[1-9]\d{4,11}@(qq|vip\.qq)\.com$/.test(email.value)) {
    showToast('请输入正确的QQ邮箱')
    return
  }
  if (!emailCode.value) {
    showToast('请输入邮箱验证码')
    return
  }
  loading.value = true
  try {
    await store.loginByEmailCode(email.value, emailCode.value)
    showToast('登录成功')
    router.replace(route.query.redirect || '/home')
  } finally {
    loading.value = false
  }
}

function goRegister() {
  router.push('/register')
}

function goBack() {
  const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
  const publicTarget =
    redirect === '/home' ||
    redirect === '/profile' ||
    redirect.startsWith('/merchant/')
  if (publicTarget) {
    router.replace(redirect)
    return
  }
  // 订单、优惠券、地址等页面需要登录，未登录时返回这些页面会再次被拦截。
  // 因此回到公开的个人中心，让用户可以从这里重新登录或返回首页。
  router.replace(redirect ? '/profile' : '/home')
}

function goForgot() {
  router.push('/forgot')
}

onBeforeUnmount(() => timer && clearInterval(timer))
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: #f5f7f6;
  padding-bottom: 30px;
}
.login-hero {
  position: relative;
  overflow: hidden;
  padding: 30px 26px 40px;
  color: #ecf8f1;
  background: linear-gradient(150deg, #14563c 0%, #1f8a5f 55%, #2f9e6e 100%);
  border-radius: 0 0 30px 30px;
}
.hero-bg {
  position: absolute;
  inset: 0;
  background: radial-gradient(circle at 85% 10%, rgba(255, 255, 255, 0.18), transparent 45%),
    radial-gradient(circle at 10% 90%, rgba(255, 200, 120, 0.18), transparent 40%);
}
.brand-row {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  padding-left: 44px;
}
.back-btn {
  position: absolute;
  top: 22px;
  left: 18px;
  z-index: 3;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.25);
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
  display: grid;
  place-items: center;
  cursor: pointer;
  padding: 0;
}
.logo {
  width: 44px;
  height: 44px;
  border-radius: 13px;
  background: rgba(255, 255, 255, 0.14);
  display: grid;
  place-items: center;
  color: #fff;
}
.logo svg {
  width: 24px;
  height: 24px;
}
.brand {
  font-weight: 700;
  font-size: 16px;
}
.brand-sub {
  font-size: 8px;
  letter-spacing: 2px;
  opacity: 0.55;
  margin-top: 3px;
}
.login-hero h1 {
  position: relative;
  margin: 26px 0 8px;
  font-size: 27px;
  line-height: 1.35;
  letter-spacing: 0.5px;
}
.login-hero p {
  position: relative;
  margin: 0;
  font-size: 13px;
  opacity: 0.7;
}
.login-card {
  margin: -24px 18px 0;
  position: relative;
  background: #fff;
  border-radius: 20px;
  padding: 16px 18px 18px;
  box-shadow: 0 16px 36px rgba(16, 60, 42, 0.12);
}
.mode-tabs {
  display: flex;
  background: #f1f6f3;
  border-radius: 12px;
  padding: 4px;
  margin-bottom: 16px;
}
.mode-tab {
  flex: 1;
  text-align: center;
  padding: 8px 0;
  border-radius: 9px;
  font-size: 13px;
  color: var(--muted);
  transition: all 0.2s;
}
.mode-tab.active {
  background: #fff;
  color: var(--brand);
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(23, 107, 74, 0.12);
}
.card-title {
  font-size: 19px;
  font-weight: 800;
}
.card-sub {
  color: var(--muted);
  font-size: 12px;
  margin: 6px 0 14px;
}
.field {
  background: #f6f9f7;
  border-radius: 12px;
  margin-bottom: 12px;
  padding: 10px 12px;
}
.code-row {
  display: flex;
  gap: 10px;
  align-items: center;
}
.code-field {
  flex: 1;
}
.code-btn {
  height: 42px;
  border-radius: 12px;
  margin-bottom: 12px;
  flex: 0 0 104px;
}
.login-btn {
  height: 46px;
  margin-top: 4px;
  font-size: 16px;
  font-weight: 700;
  background: linear-gradient(135deg, #2f9e6e, #176b4a);
  border: none;
}
.register-row {
  margin-top: 14px;
  text-align: center;
  font-size: 12px;
  color: var(--muted);
}
.register-link {
  color: var(--brand);
  font-weight: 700;
  margin-left: 4px;
}
.forgot-row {
  text-align: right;
  margin: -2px 4px 10px;
}
.forgot-link {
  font-size: 12px;
  color: var(--brand);
  cursor: pointer;
}
</style>

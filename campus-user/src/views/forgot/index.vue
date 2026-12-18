<template>
  <div class="forgot-page">
    <van-nav-bar title="找回密码" left-arrow :border="false" @click-left="$router.back()" />

    <div class="forgot-hero">
      <div class="brand">校园智慧外卖</div>
      <div class="brand-sub">CAMPUS DELIVERY</div>
      <h2>找回你的账号</h2>
      <p>通过注册时绑定的 QQ 邮箱验证身份</p>
    </div>

    <div class="forgot-card">
      <div class="card-title">验证 QQ 邮箱</div>
      <div class="card-sub">验证码将发送至你注册时填写的 QQ 邮箱，5 分钟内有效</div>

      <van-field
        v-model="email"
        type="email"
        placeholder="请输入注册时使用的QQ邮箱"
        left-icon="envelop-o"
        class="field"
        autocomplete="email"
      />

      <div class="code-row">
        <van-field
          v-model="code"
          type="digit"
          maxlength="6"
          placeholder="请输入邮箱验证码"
          left-icon="shield-o"
          class="field code-field"
        />
        <van-button
          size="small"
          plain
          type="primary"
          class="code-btn"
          :disabled="countdown > 0"
          @click="sendCode"
        >
          {{ codeText }}
        </van-button>
      </div>

      <van-field
        v-model="password"
        type="password"
        placeholder="请输入新密码（至少 6 位）"
        left-icon="lock"
        class="field"
        autocomplete="new-password"
      />
      <van-field
        v-model="confirmPassword"
        type="password"
        placeholder="请再次输入新密码"
        left-icon="lock"
        class="field"
        autocomplete="new-password"
      />

      <van-button type="primary" block round class="submit-btn" :loading="loading" @click="submit">
        重置密码
      </van-button>

      <div class="back-row">
        <span class="back-link" @click="$router.replace('/login')">返回登录</span>
      </div>
    </div>

    <div class="forgot-foot">如果 QQ 邮箱已无法使用，请联系食堂服务台协助处理。</div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { resetPassword, sendEmailCode } from '@/api'

const router = useRouter()
const email = ref('')
const code = ref('')
const password = ref('')
const confirmPassword = ref('')
const loading = ref(false)
const countdown = ref(0)
let timer = null

const codeText = computed(() => (countdown.value > 0 ? `${countdown.value}s` : '获取验证码'))

function validEmail(value) {
  return /^[1-9]\d{4,11}@(qq|vip\.qq)\.com$/.test(value)
}

function startCountdown() {
  countdown.value = 60
  timer = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) clearInterval(timer)
  }, 1000)
}

async function sendCode() {
  if (!validEmail(email.value)) {
    showToast('请输入正确的QQ邮箱')
    return
  }
  const result = await sendEmailCode(email.value, 'reset')
  showToast(result.message || '验证码已发送至QQ邮箱')
  startCountdown()
}

async function submit() {
  if (!validEmail(email.value)) {
    showToast('请输入正确的QQ邮箱')
    return
  }
  if (!code.value) {
    showToast('请输入邮箱验证码')
    return
  }
  if (password.value.length < 6) {
    showToast('新密码不能少于 6 位')
    return
  }
  if (password.value !== confirmPassword.value) {
    showToast('两次输入的密码不一致')
    return
  }
  loading.value = true
  try {
    await resetPassword({
      email: email.value,
      code: code.value,
      password: password.value,
      confirmPassword: confirmPassword.value
    })
    showToast('密码已重置，请使用新密码登录')
    router.replace('/login')
  } finally {
    loading.value = false
  }
}

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.forgot-page {
  min-height: 100vh;
  background: #f5f8f6;
  padding-bottom: 30px;
}
.forgot-hero {
  padding: 24px 22px 54px;
  color: #fff;
  background: linear-gradient(150deg, #14563c, #1f8a5f 65%, #2f9e6e);
  border-radius: 0 0 26px 26px;
}
.brand {
  font-size: 19px;
  font-weight: 800;
  letter-spacing: 1px;
}
.brand-sub {
  margin-top: 3px;
  font-size: 10px;
  letter-spacing: 2px;
  opacity: 0.75;
}
.forgot-hero h2 {
  margin: 24px 0 8px;
  font-size: 24px;
}
.forgot-hero p {
  margin: 0;
  font-size: 12px;
  opacity: 0.78;
}
.forgot-card {
  margin: -30px 14px 0;
  padding: 22px 16px 16px;
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 10px 28px rgba(23, 60, 45, 0.08);
  position: relative;
}
.card-title {
  font-size: 20px;
  font-weight: 800;
  color: #1b2723;
}
.card-sub {
  margin: 7px 0 16px;
  font-size: 11px;
  line-height: 1.6;
  color: #8c9a93;
}
.field {
  margin-bottom: 10px;
  border-radius: 12px;
  background: #f5f8f6;
  overflow: hidden;
}
.code-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}
.code-field {
  flex: 1;
}
.code-btn {
  height: 40px;
  min-width: 98px;
  border-radius: 12px;
  margin-top: 1px;
}
.submit-btn {
  height: 48px;
  margin-top: 10px;
  font-size: 15px;
  font-weight: 700;
  border: none;
  background: linear-gradient(135deg, #2f9e6e, #176b4a);
}
.back-row {
  margin-top: 15px;
  text-align: center;
}
.back-link {
  font-size: 12px;
  color: #1f8a5f;
  cursor: pointer;
}
.forgot-foot {
  padding: 22px 28px 0;
  text-align: center;
  font-size: 10px;
  line-height: 1.7;
  color: #a1aea7;
}
</style>

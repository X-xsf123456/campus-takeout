<template>
  <div class="register-page">
    <van-nav-bar
      title="注册账号"
      left-arrow
      :border="false"
      class="nav"
      @click-left="router.back()"
    />

    <div class="register-card">
      <h1>创建校园外卖账号</h1>
      <p class="sub">手机号作为登录账号，QQ邮箱用于接收验证码</p>

      <div class="section-label">手机号</div>
      <van-field
        v-model="phone"
        type="tel"
        maxlength="11"
        placeholder="请输入登录手机号"
        left-icon="phone-o"
        class="field"
      />

      <div class="section-label">QQ邮箱</div>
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
          placeholder="邮箱验证码"
          left-icon="shield-o"
          class="field code-field"
        />
        <van-button size="small" plain type="primary" class="code-btn" @click="sendEmail">
          {{ emailText }}
        </van-button>
      </div>

      <div class="section-label">设置密码</div>
      <van-field
        v-model="password"
        type="password"
        maxlength="20"
        placeholder="6-20 位登录密码"
        left-icon="lock"
        class="field"
      />
      <van-field
        v-model="confirm"
        type="password"
        maxlength="20"
        placeholder="再次输入密码"
        left-icon="lock"
        class="field"
      />

      <div class="section-label">基本信息</div>
      <van-field
        v-model="name"
        maxlength="20"
        placeholder="请输入姓名"
        left-icon="user-o"
        class="field"
      />
      <div class="sex-row">
        <span class="sex-label">性别</span>
        <van-radio-group v-model="sex" direction="horizontal" class="sex-group">
          <van-radio name="1">男</van-radio>
          <van-radio name="0">女</van-radio>
        </van-radio-group>
      </div>
      <van-field
        v-model="college"
        maxlength="30"
        placeholder="请输入学院，如 计算机学院"
        left-icon="cluster-o"
        class="field"
      />

      <van-button type="primary" block round class="register-btn" :loading="loading" @click="submit">
        注册并登录
      </van-button>

      <div class="login-link">
        已有账号？
        <span @click="router.replace('/login')">返回登录</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { sendEmailCode } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const store = useUserStore()

const phone = ref('')
const email = ref('')
const emailCode = ref('')
const password = ref('')
const confirm = ref('')
const name = ref('')
const sex = ref('1')
const college = ref('')
const loading = ref(false)
const emailCountdown = ref(0)
let emailTimer = null

const emailText = computed(() => (emailCountdown.value > 0 ? `${emailCountdown.value}s` : '获取验证码'))

function startEmailCountdown() {
  emailCountdown.value = 60
  emailTimer = setInterval(() => {
    emailCountdown.value -= 1
    if (emailCountdown.value <= 0) clearInterval(emailTimer)
  }, 1000)
}

async function sendEmail() {
  if (!/^[1-9]\d{4,11}@(qq|vip\.qq)\.com$/.test(email.value)) {
    showToast('请输入正确的QQ邮箱')
    return
  }
  const result = await sendEmailCode(email.value, 'register')
  showToast(result.message || '验证码已发送')
  startEmailCountdown()
}

async function submit() {
  if (!/^1\d{10}$/.test(phone.value)) {
    showToast('请输入正确的手机号')
    return
  }
  if (!/^[1-9]\d{4,11}@(qq|vip\.qq)\.com$/.test(email.value)) {
    showToast('请输入正确的QQ邮箱')
    return
  }
  if (!emailCode.value) {
    showToast('请输入邮箱验证码')
    return
  }
  if (!password.value || password.value.length < 6 || password.value.length > 20) {
    showToast('密码长度需为 6-20 位')
    return
  }
  if (password.value !== confirm.value) {
    showToast('两次输入的密码不一致')
    return
  }
  if (!name.value.trim()) {
    showToast('请输入姓名')
    return
  }
  if (!college.value.trim()) {
    showToast('请输入学院')
    return
  }

  loading.value = true
  try {
    await store.register({
      phone: phone.value,
      email: email.value,
      emailCode: emailCode.value,
      password: password.value,
      confirmPassword: confirm.value,
      name: name.value.trim(),
      sex: sex.value,
      college: college.value.trim()
    })
    showToast('注册成功')
    router.replace('/home')
  } finally {
    loading.value = false
  }
}

onBeforeUnmount(() => {
  if (emailTimer) clearInterval(emailTimer)
})
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  background: #f5f7f6;
  padding-bottom: 34px;
}
.nav {
  background: #ffffff;
}
.register-card {
  margin: 16px 18px 0;
  background: #fff;
  border-radius: 20px;
  padding: 22px 18px 20px;
  box-shadow: 0 16px 36px rgba(16, 60, 42, 0.1);
}
h1 {
  margin: 0;
  font-size: 22px;
  color: #1d2b24;
}
.sub {
  margin: 7px 0 18px;
  color: var(--muted);
  font-size: 12px;
}
.section-label {
  margin: 4px 0 8px;
  font-size: 12px;
  font-weight: 700;
  color: #3d5a4b;
}
.sex-row {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #f6f9f7;
  border-radius: 12px;
  padding: 10px 12px;
  margin-bottom: 12px;
}
.sex-label {
  font-size: 12px;
  color: #3d5a4b;
  font-weight: 700;
}
.sex-group {
  flex: 1;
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
.register-btn {
  height: 46px;
  margin-top: 8px;
  font-size: 16px;
  font-weight: 700;
  background: linear-gradient(135deg, #2f9e6e, #176b4a);
  border: none;
}
.login-link {
  margin-top: 15px;
  text-align: center;
  font-size: 12px;
  color: var(--muted);
}
.login-link span {
  color: var(--brand);
  font-weight: 700;
  margin-left: 4px;
}
.tip {
  margin-top: 16px;
  font-size: 10px;
  line-height: 1.6;
  color: #9aa7a0;
  text-align: center;
}
</style>

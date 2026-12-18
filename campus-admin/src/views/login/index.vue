<template>
  <div class="login-page">
    <div class="glow glow-a"></div>
    <div class="glow glow-b"></div>

    <div class="login-wrap">
      <section class="panel">
        <div class="panel-inner">
          <div class="panel-head">
            <h2>欢迎回来</h2>
            <p>请使用管理员 / 商家 / 配送员账号登录</p>
          </div>

          <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
            <el-form-item label="账号" prop="username">
              <el-input v-model="form.username" size="large" placeholder="请输入账号" clearable>
                <template #prefix><el-icon><User /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="form.password"
                size="large"
                type="password"
                show-password
                placeholder="请输入密码"
              >
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </el-form-item>

            <el-button class="submit" type="primary" size="large" :loading="loading" @click="submit">
              进入管理后台
            </el-button>
          </el-form>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const store = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const data = await login({ ...form })
      store.setLogin(data)
      ElMessage.success(`欢迎回来，${data.name}`)
      const target = route.query.redirect || (data.role === 3 ? '/rider' : '/dashboard')
      router.replace(target)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  display: grid;
  place-items: center;
  overflow: hidden;
  background:
    radial-gradient(circle at 15% 10%, rgba(47, 158, 110, 0.22), transparent 42%),
    radial-gradient(circle at 90% 90%, rgba(240, 160, 75, 0.18), transparent 40%),
    #0b2f22;
  padding: 36px;
}

.glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.55;
}
.glow-a {
  width: 420px;
  height: 420px;
  background: #1f8a5f;
  top: -120px;
  left: -80px;
}
.glow-b {
  width: 360px;
  height: 360px;
  background: #c47a34;
  bottom: -140px;
  right: -60px;
}

.login-wrap {
  position: relative;
  z-index: 2;
  display: block;
  width: min(420px, 100%);
  border-radius: 22px;
  overflow: hidden;
  box-shadow: 0 30px 70px rgba(3, 24, 16, 0.42);
  background: #ffffff;
}

.hero {
  padding: 48px 52px;
  color: #eaf6ef;
  background:
    radial-gradient(circle at 80% 0%, rgba(47, 158, 110, 0.45), transparent 55%),
    linear-gradient(155deg, #114736, #0a2a1e 70%);
  display: flex;
  flex-direction: column;
}

.hero-top {
  display: flex;
  align-items: center;
  gap: 14px;
}

.brand-mark {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.1);
  display: grid;
  place-items: center;
  font-size: 26px;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.12);
}

.brand-name {
  font-weight: 700;
  letter-spacing: 1px;
  font-size: 17px;
}
.brand-en {
  font-size: 9px;
  letter-spacing: 2.4px;
  opacity: 0.5;
  margin-top: 4px;
}

.hero h1 {
  margin: 48px 0 16px;
  font-size: 40px;
  line-height: 1.35;
  letter-spacing: 0.5px;
}
.hero h1 em {
  font-style: normal;
  color: #6fd3a2;
}

.hero-desc {
  color: rgba(226, 242, 233, 0.68);
  line-height: 1.9;
  font-size: 14px;
  max-width: 460px;
}

.feature-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-top: 40px;
}

.feature {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.feature span {
  font-size: 20px;
}
.feature b {
  font-size: 13px;
}
.feature i {
  font-style: normal;
  font-size: 11px;
  opacity: 0.5;
}

.hero-note {
  margin-top: auto;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: rgba(226, 242, 233, 0.6);
  padding-top: 32px;
}
.note-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #6fd3a2;
  box-shadow: 0 0 0 5px rgba(111, 211, 162, 0.14);
}

.panel {
  background: #fff;
  display: block;
  padding: 38px 34px;
  border-radius: 22px;
}

.panel-inner {
  width: 100%;
  max-width: 340px;
  margin: 0 auto;
}

.panel-head h2 {
  margin: 0;
  font-size: 26px;
}
.panel-head p {
  margin: 8px 0 26px;
  color: var(--muted);
  font-size: 13px;
}

.submit {
  width: 100%;
  height: 46px;
  margin-top: 6px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 1px;
  background: linear-gradient(135deg, #2f9e6e, #176b4a);
  border: none;
}
.submit:hover {
  background: linear-gradient(135deg, #34ad79, #1a7a54);
}

.demo {
  margin-top: 26px;
  border-top: 1px dashed #e7eeea;
  padding-top: 18px;
}
.demo-title {
  font-size: 12px;
  color: var(--muted);
  margin-bottom: 10px;
}
.demo-list {
  display: flex;
  flex-direction: column;
  gap: 7px;
}
.demo-item {
  display: flex;
  align-items: center;
  gap: 10px;
  border: 1px solid #edf2ef;
  background: #f8fbf9;
  border-radius: 10px;
  padding: 8px 10px;
  cursor: pointer;
  font-size: 12px;
  color: #3f4f47;
  transition: all 0.15s ease;
}
.demo-item:hover {
  border-color: #b9dcc9;
  background: #f1f9f4;
}
.demo-role {
  background: #e7f5ee;
  color: #1f8a5f;
  border-radius: 6px;
  padding: 2px 7px;
  font-weight: 600;
}
.demo-account {
  font-weight: 600;
}
.demo-pass {
  margin-left: auto;
  color: #9aa8a1;
}

.panel-foot {
  margin-top: 26px;
  text-align: center;
  font-size: 11px;
  color: #a9b5ae;
}

@media (max-width: 900px) {
  .login-wrap {
    grid-template-columns: 1fr;
  }
  .hero {
    display: none;
  }
}
</style>

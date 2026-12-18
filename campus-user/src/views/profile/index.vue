<template>
  <div class="page page-with-tab profile-page">
    <div class="head">
      <div class="head-bg"></div>
      <div class="user-row" :class="{ guest: !loggedIn }" @click="handleHeader">
        <div class="avatar" @click.stop="openEdit">
          <img v-if="loggedIn && user.avatar" :src="user.avatar" alt="头像" />
          <van-icon v-else-if="!loggedIn" name="user-o" class="guest-avatar-icon" />
          <span v-else>{{ initial }}</span>
          <i v-if="loggedIn" class="avatar-camera"><van-icon name="photograph" /></i>
        </div>
        <div class="user-info">
          <h2>{{ loggedIn ? (user.name || '同学') : '点击登录' }}</h2>
          <p>{{ loggedIn ? user.phone : '登录后查看订单、优惠券和收货地址' }}</p>
          <span v-if="loggedIn" class="school"><van-icon name="wap-home-o" class="school-icon" /> {{ user.school || '广西大学' }} · {{ user.college || '在校学生' }}</span>
          <span v-else class="school">登录 / 注册</span>
        </div>
        <button v-if="loggedIn" class="edit" @click.stop="openEdit"><van-icon name="edit" /></button>
        <van-icon v-else name="arrow" class="guest-arrow" />
      </div>
    </div>

    <div class="stats">
      <div class="stat" @click="$router.push('/orders')">
        <b>{{ loggedIn ? stats.orders : '--' }}</b>
        <span>全部订单</span>
      </div>
      <div class="stat" @click="$router.push('/coupons')">
        <b>{{ loggedIn ? stats.coupons : '--' }}</b>
        <span>优惠券</span>
      </div>
      <div class="stat" @click="$router.push('/address')">
        <b>{{ loggedIn ? stats.addresses : '--' }}</b>
        <span>收货地址</span>
      </div>
    </div>

    <div class="menu-card">
      <van-cell title="我的订单" icon="orders-o" is-link to="/orders" />
      <van-cell title="优惠券中心" icon="coupon-o" is-link to="/coupons" />
      <van-cell title="收货地址" icon="location-o" is-link to="/address" />
      <van-cell title="联系客服" icon="service-o" is-link @click="contact" />
      <van-cell title="关于校园外卖" icon="info-o" is-link @click="about" />
    </div>

    <div class="menu-card">
      <van-cell v-if="!loggedIn" title="登录 / 注册" icon="user-o" is-link @click="goLogin" />
      <van-cell v-else title="退出登录" icon="revoke" @click="logout" class="logout-cell" />
    </div>

    <van-popup v-model:show="editShow" position="bottom" round :style="{ maxHeight: '86%' }">
      <div class="edit-panel">
        <div class="edit-head">
          <b>编辑个人资料</b>
          <van-icon name="cross" @click="editShow = false" />
        </div>

        <div class="avatar-editor" @click="chooseAvatar">
          <div class="avatar-preview">
            <img v-if="form.avatar" :src="form.avatar" alt="头像预览" />
            <span v-else>{{ (form.name || '同').slice(0, 1) }}</span>
            <i class="avatar-camera"><van-icon name="photograph" /></i>
          </div>
          <div class="avatar-tip">
            <b>点击更换头像</b>
            <span>支持 jpg、png、webp、gif，最大 5MB</span>
          </div>
          <van-loading v-if="uploading" size="18" color="#1f8a5f" />
        </div>

        <van-cell-group inset>
          <van-field v-model="form.name" label="姓名" placeholder="请输入姓名" maxlength="12" />
          <van-field label="性别">
            <template #input>
              <van-radio-group v-model="form.sex" direction="horizontal">
                <van-radio name="1">男</van-radio>
                <van-radio name="0">女</van-radio>
              </van-radio-group>
            </template>
          </van-field>
          <van-field v-model="form.school" label="学校" placeholder="请输入学校" />
          <van-field v-model="form.college" label="学院" placeholder="请输入学院" />
          <van-field v-model="form.email" label="QQ邮箱" placeholder="请输入QQ邮箱" type="email" />
          <van-field :model-value="user.phone" label="手机号" readonly />
        </van-cell-group>

        <div class="edit-actions">
          <van-button block round type="primary" :loading="saving" @click="saveProfile">
            保存修改
          </van-button>
        </div>
      </div>
    </van-popup>

    <input ref="fileInput" class="file-input" type="file" accept="image/*" @change="onFileChange" />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showDialog, showToast } from 'vant'
import { listAddress, listOrders, myCoupons, updateProfile, uploadAvatar } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const store = useUserStore()
const user = computed(() => store.user || {})
const loggedIn = computed(() => !!store.token)
const initial = computed(() => (user.value.name || '同').slice(0, 1))
const stats = reactive({ orders: 0, coupons: 0, addresses: 0 })
const editShow = ref(false)
const saving = ref(false)
const uploading = ref(false)
const fileInput = ref(null)
const form = reactive({
  name: '',
  sex: '1',
  school: '',
  college: '',
  email: '',
  avatar: ''
})

function openEdit() {
  if (!loggedIn.value) {
    goLogin()
    return
  }
  Object.assign(form, {
    name: user.value.name || '',
    sex: user.value.sex || '1',
    school: user.value.school || '',
    college: user.value.college || '',
    email: user.value.email || '',
    avatar: user.value.avatar || ''
  })
  editShow.value = true
}

function goLogin() {
  router.push({ path: '/login', query: { redirect: '/profile' } })
}

function handleHeader() {
  if (!loggedIn.value) {
    goLogin()
  } else {
    openEdit()
  }
}

function chooseAvatar() {
  fileInput.value?.click()
}

async function onFileChange(event) {
  const file = event.target.files?.[0]
  if (!file) return
  if (!file.type.startsWith('image/')) {
    showToast('请选择图片文件')
    event.target.value = ''
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    showToast('头像不能超过 5MB')
    event.target.value = ''
    return
  }
  uploading.value = true
  try {
    const avatar = await uploadAvatar(file)
    form.avatar = avatar
    await updateProfile({ avatar })
    await store.refresh()
    showToast('头像已更新')
  } finally {
    uploading.value = false
    event.target.value = ''
  }
}

async function saveProfile() {
  if (!form.name.trim()) {
    showToast('姓名不能为空')
    return
  }
  if (form.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
    showToast('请输入正确的邮箱')
    return
  }
  saving.value = true
  try {
    await updateProfile({
      name: form.name.trim(),
      sex: form.sex,
      school: form.school.trim(),
      college: form.college.trim(),
      email: form.email.trim(),
      avatar: form.avatar
    })
    await store.refresh()
    editShow.value = false
    showToast('个人资料已更新')
  } finally {
    saving.value = false
  }
}

async function load() {
  if (!store.token) {
    stats.orders = 0
    stats.coupons = 0
    stats.addresses = 0
    return
  }
  await store.refresh()
  const [orderPage, coupons, addresses] = await Promise.all([
    listOrders(1, 1, null),
    myCoupons(0),
    listAddress()
  ])
  stats.orders = orderPage.total || 0
  stats.coupons = (coupons || []).filter((c) => c.status === 0).length
  stats.addresses = (addresses || []).length
}

function contact() {
  showDialog({
    title: '联系客服',
    message: '校园外卖服务热线：027-8801 0000\n服务时间：09:00 - 21:00\n也可前往第一食堂一楼服务台咨询。'
  })
}

function about() {
  showDialog({
    title: '关于校园外卖',
    message: '校园智慧外卖管理系统\n采用 Vue3 + Spring Boot 前后端分离架构\n覆盖商家、菜品、优惠券、订单、配送与评价全流程。'
  })
}

async function logout() {
  await showConfirmDialog({ title: '退出登录', message: '确定退出当前账号吗？' })
  store.logout()
  router.replace('/login')
}

onMounted(() => {
  load()
})
</script>

<style scoped>
.profile-page {
  background: #f5f7f6;
}
.head {
  position: relative;
  padding: 26px 18px 46px;
  background: linear-gradient(150deg, #14563c, #1f8a5f 65%, #2f9e6e);
  color: #eff9f3;
  border-radius: 0 0 26px 26px;
  overflow: hidden;
}
.head-bg {
  position: absolute;
  width: 200px;
  height: 200px;
  right: -70px;
  top: -80px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}
.user-row {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
}
.avatar {
  width: 64px;
  height: 64px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.2);
  border: 2px solid rgba(255, 255, 255, 0.3);
  display: grid;
  place-items: center;
  font-size: 26px;
  font-weight: 800;
}
.user-info h2 {
  margin: 0;
  font-size: 21px;
}
.user-info p {
  margin: 5px 0;
  font-size: 12px;
  opacity: 0.75;
}
.school {
  font-size: 10px;
  background: rgba(255, 255, 255, 0.14);
  padding: 3px 8px;
  border-radius: 6px;
  display: inline-flex;
  align-items: center;
  gap: 3px;
}
.school-icon {
  font-size: 11px;
}
.guest-avatar-icon {
  font-size: 34px;
  color: #fff;
}
.user-row.guest {
  cursor: pointer;
}
.guest-arrow {
  margin-left: auto;
  color: rgba(255, 255, 255, 0.72);
  font-size: 18px;
}
.edit {
  margin-left: auto;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.25);
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  display: grid;
  place-items: center;
}
.stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  margin: -26px 14px 0;
  background: #fff;
  border-radius: 16px;
  padding: 16px 8px;
  position: relative;
  box-shadow: 0 10px 24px rgba(23, 60, 45, 0.08);
}
.stat {
  text-align: center;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.stat b {
  font-size: 21px;
  color: #1b2723;
}
.stat span {
  font-size: 11px;
  color: var(--muted);
}
.menu-card {
  margin: 14px 14px 0;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
}
.menu-card :deep(.van-cell) {
  padding: 15px 16px;
}
.menu-card :deep(.van-cell__title) {
  font-size: 14px;
}
.logout-cell :deep(.van-cell__title) {
  color: #e05252;
}
.foot {
  text-align: center;
  font-size: 10px;
  color: #b3bfb9;
  margin-top: 22px;
}
.avatar {
  position: relative;
  width: 64px;
  height: 64px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.2);
  border: 2px solid rgba(255, 255, 255, 0.3);
  display: grid;
  place-items: center;
  font-size: 26px;
  font-weight: 800;
  overflow: hidden;
  cursor: pointer;
  flex-shrink: 0;
}
.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.avatar-camera {
  position: absolute;
  right: 1px;
  bottom: 1px;
  width: 19px;
  height: 19px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: #1f8a5f;
  color: #fff;
  font-size: 11px;
  border: 2px solid #fff;
  font-style: normal;
}
.edit-panel {
  max-height: 86vh;
  overflow-y: auto;
  padding-bottom: 8px;
  background: #f6f8f7;
}
.edit-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 18px 10px;
  font-size: 16px;
}
.edit-head .van-icon {
  font-size: 18px;
  color: #98a59f;
  padding: 4px;
}
.avatar-editor {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 4px 16px 12px;
  padding: 14px;
  border-radius: 16px;
  background: #fff;
  cursor: pointer;
}
.avatar-preview {
  position: relative;
  width: 64px;
  height: 64px;
  border-radius: 18px;
  background: #e8f4ed;
  color: #1f8a5f;
  display: grid;
  place-items: center;
  font-size: 24px;
  font-weight: 800;
  overflow: hidden;
  flex-shrink: 0;
}
.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.avatar-tip {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.avatar-tip b {
  font-size: 13px;
  color: #1f2d26;
}
.avatar-tip span {
  font-size: 11px;
  color: #98a59f;
}
.edit-actions {
  padding: 18px 16px 8px;
}
.file-input {
  display: none;
}
</style>

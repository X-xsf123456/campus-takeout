<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>个人中心</h2>
        <p class="sub">查看当前登录账号信息与权限范围。</p>
      </div>
    </div>

    <div class="profile-grid">
      <div class="card profile-card">
        <div class="avatar-big" @click="chooseAvatar">
          <img v-if="profile.avatar" :src="profile.avatar" alt="头像" />
          <span v-else>{{ initial }}</span>
          <i class="avatar-camera">
            <el-icon><Camera /></el-icon>
          </i>
        </div>
        <p class="avatar-hint">点击头像更换</p>
        <h3>{{ profile.name }}</h3>
        <p class="muted">@{{ profile.username }}</p>
        <el-tag :type="roleType" round effect="light">{{ roleLabel }}</el-tag>

        <div class="profile-lines">
          <div><span>手机号</span><b>{{ profile.phone || '-' }}</b></div>
          <div><span>所属商家</span><b>{{ profile.merchantName || '平台管理' }}</b></div>
          <div><span>账号状态</span><b>{{ profile.status === 1 ? '正常' : '已禁用' }}</b></div>
          <div><span>创建时间</span><b>{{ fmtTime(profile.createTime) }}</b></div>
        </div>

        <el-button class="logout" plain type="danger" @click="logout">退出登录</el-button>
      </div>

      <input ref="fileInput" class="file-input" type="file" accept="image/*" @change="onFileChange" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Camera } from '@element-plus/icons-vue'
import { getProfile, uploadFile, updateEmployeeAvatar } from '@/api'
import { useUserStore } from '@/store/user'
import { ROLE_MAP, fmtTime } from '@/utils/format'

const router = useRouter()
const store = useUserStore()
const profile = reactive({})
const fileInput = ref(null)
const uploading = ref(false)

function chooseAvatar() {
  fileInput.value?.click()
}

async function onFileChange(event) {
  const file = event.target.files?.[0]
  if (!file) return
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    event.target.value = ''
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('头像不能超过 5MB')
    event.target.value = ''
    return
  }
  uploading.value = true
  try {
    const avatar = await uploadFile(file)
    await updateEmployeeAvatar(avatar)
    profile.avatar = avatar
    store.setAvatar(avatar)
    ElMessage.success('头像已更新')
  } catch (e) {
    /* 接口失败已有提示 */
  } finally {
    uploading.value = false
    event.target.value = ''
  }
}

const initial = computed(() => (profile.name || 'U').slice(0, 1))
const roleLabel = computed(() => ROLE_MAP[profile.role] || '访客')
const roleType = computed(() => ({ 1: 'danger', 2: 'success', 3: 'primary' }[profile.role] || 'info'))

const permissions = computed(() => {
  if (profile.role === 2) {
    return [
      { icon: '🏪', title: '店铺经营', desc: '管理本商家的菜品、套餐、库存与订单' },
      { icon: '💬', title: '评价互动', desc: '查看并回复用户评价' },
      { icon: '📊', title: '经营数据', desc: '查看本商家营业额与订单趋势' }
    ]
  }
  if (profile.role === 3) {
    return [
      { icon: '🛵', title: '配送接单', desc: '查看待抢订单并接单配送' },
      { icon: '📦', title: '送达确认', desc: '送达后更新订单状态' }
    ]
  }
  return [
    { icon: '🛡️', title: '平台管理', desc: '管理商家、员工、用户与分类' },
    { icon: '📈', title: '数据决策', desc: '查看全平台经营数据与排行' },
    { icon: '🎟️', title: '营销运营', desc: '创建优惠券并跟踪领取使用情况' }
  ]
})

async function logout() {
  await ElMessageBox.confirm('确定退出当前账号吗？', '提示', { type: 'warning' })
  store.logout()
  router.replace('/login')
}

onMounted(async () => {
  Object.assign(profile, (await getProfile()) || {})
  // 以数据库为准同步顶部头像，避免本地缓存残留旧头像
  store.setAvatar(profile.avatar || '')
})
</script>

<style scoped>
.profile-grid {
  max-width: 460px;
  margin: 0 auto;
}
.profile-card {
  padding: 28px 24px;
  text-align: center;
  height: fit-content;
}
.avatar-big {
  position: relative;
  width: 76px;
  height: 76px;
  border-radius: 24px;
  margin: 0 auto 6px;
  background: linear-gradient(135deg, #2f9e6e, #14563c);
  color: #fff;
  font-size: 32px;
  font-weight: 700;
  display: grid;
  place-items: center;
  overflow: hidden;
  cursor: pointer;
}
.avatar-big img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.avatar-camera {
  position: absolute;
  right: 2px;
  bottom: 2px;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: #1f8a5f;
  color: #fff;
  font-size: 12px;
  border: 2px solid #fff;
}
.avatar-hint {
  margin: 0 0 8px;
  font-size: 11px;
  color: var(--muted);
}
.file-input {
  display: none;
}
.profile-card h3 {
  margin: 0 0 4px;
}
.profile-lines {
  margin: 22px 0;
  text-align: left;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.profile-lines div {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  border-bottom: 1px dashed #eef3f0;
  padding-bottom: 10px;
}
.profile-lines span {
  color: var(--muted);
}
.logout {
  width: 100%;
}
.right-col {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.block-title {
  margin: 0 0 14px;
  font-size: 15px;
}
.perm-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 12px;
}
.perm-item {
  display: flex;
  gap: 12px;
  background: #f7fbf9;
  border-radius: 12px;
  padding: 14px;
}
.perm-icon {
  font-size: 20px;
}
.perm-item b {
  font-size: 13px;
}
.perm-item p {
  margin: 4px 0 0;
  font-size: 12px;
  line-height: 1.6;
}
.sys-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.sys-grid div {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 12px;
}
.sys-grid span {
  color: var(--muted);
}
</style>

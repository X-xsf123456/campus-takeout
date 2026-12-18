<template>
  <div class="layout" :class="{ collapsed }">
    <aside class="sidebar">
      <div class="brand">
        <div class="logo"><el-icon><Bowl /></el-icon></div>
        <div v-show="!collapsed" class="brand-text">
          <strong>校园智慧外卖</strong>
          <span>CAMPUS DELIVERY</span>
        </div>
      </div>

      <nav class="menu">
        <template v-for="group in menus" :key="group.title">
          <div v-show="!collapsed" class="menu-group">{{ group.title }}</div>
          <router-link
            v-for="item in group.items"
            :key="item.path"
            :to="item.path"
            class="menu-item"
            :class="{ active: route.path === item.path }"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <span v-show="!collapsed">{{ item.label }}</span>
            <em v-if="badgeFor(item)" class="menu-badge" :class="{ mini: collapsed }">{{ badgeFor(item) }}</em>
          </router-link>
        </template>
      </nav>

      <div class="sidebar-foot" v-show="!collapsed">
        <div class="foot-card">
          <span>今日食堂</span>
          <strong>{{ todayLabel }}</strong>
          <em>祝同学们用餐愉快</em>
        </div>
      </div>
    </aside>

    <section class="main">
      <header class="topbar">
        <div class="left">
          <el-button text class="collapse-btn" @click="collapsed = !collapsed">
            <el-icon :size="20"><Fold v-if="!collapsed" /><Expand v-else /></el-icon>
          </el-button>
          <div class="crumb">
            <span class="crumb-root">校园智慧外卖管理系统</span>
            <span class="slash">/</span>
            <span class="crumb-current">{{ route.meta.title || '首页' }}</span>
          </div>
        </div>
        <div class="right">
          <span class="role-chip">{{ roleLabel }}</span>

          <el-popover v-if="store.role !== 3" placement="bottom-end" :width="320" trigger="click">
            <template #reference>
              <button class="icon-btn" title="消息提醒" @click="markRemindersRead">
                <el-icon :size="19"><Bell /></el-icon>
                <i v-if="bellCount" class="dot">{{ bellCount }}</i>
              </button>
            </template>
            <div class="pop-title">消息提醒</div>
            <div v-if="reminders.length" class="pop-section">
              用户催单 <em>{{ reminders.length }}</em>
            </div>
            <el-scrollbar max-height="186px" always class="reminder-scroll">
              <div class="reminder-list">
                <div
                  v-for="r in reminders"
                  :key="r.id"
                  class="pop-row clickable"
                  @click="goOrder"
                >
                  <span class="pop-name">订单 {{ r.orderNumber }}</span>
                  <div class="pop-actions">
                    <span class="pop-stock warn">催单</span>
                    <button class="ack-btn" @click.stop="ackReminder(r)">我已知晓</button>
                  </div>
                </div>
              </div>
            </el-scrollbar>
            <div class="pop-section">
              库存预警 <em v-if="warnings.length">{{ warnings.length }}</em>
            </div>
            <div v-if="!warnings.length" class="pop-empty">暂无库存预警，库存充足</div>
            <div class="stock-list">
              <div v-for="d in warnings" :key="d.id" class="pop-row">
                <span class="pop-name">{{ d.name }}</span>
                <span class="pop-stock">剩 {{ d.stock }}</span>
              </div>
            </div>
            <div v-if="warnings.length" class="pop-more" @click="goStock">查看全部库存预警 →</div>
          </el-popover>

          <el-dropdown trigger="click" @command="onCommand">
            <div class="user">
              <div class="avatar">
                <img v-if="user.avatar" :src="user.avatar" alt="头像" />
                <span v-else>{{ avatarText }}</span>
              </div>
              <div class="user-meta">
                <strong>{{ user.name || user.userName }}</strong>
                <span>{{ user.merchantName || roleLabel }}</span>
              </div>
              <el-icon class="arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </section>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Bowl } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getWarningDishes, getBadges, getReminders, getProfile, ackReminder as apiAckReminder } from '@/api'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const user = computed(() => store.user || {})
const collapsed = ref(false)
const warnings = ref([])
const badges = ref({})
const reminders = ref([])
const unreadReminderIds = ref([])
let badgeTimer = null
let lastReminderId = 0
let reminderReady = false

const badgeFor = (item) => Number(item.badge || 0)

const roleLabel = computed(() => ({ 1: '超级管理员', 2: '商家账号', 3: '配送员' }[store.role] || '访客'))
const avatarText = computed(() => (user.value.name || user.value.userName || 'U').slice(0, 1))
const todayLabel = computed(() => {
  const d = new Date()
  return `${d.getMonth() + 1} 月 ${d.getDate()} 日`
})

const menus = computed(() => {
  const role = store.role
  const groups = []
  if (role === 1) {
    groups.push({
      title: '经营总览',
      items: [
        { path: '/dashboard', label: '数据概览', icon: 'DataLine' },
        { path: '/statistics', label: '数据统计', icon: 'TrendCharts' }
      ]
    })
    groups.push({
      title: '订单与配送',
      items: [
        { path: '/orders', label: '订单管理', icon: 'Tickets', badge: badges.value.pendingOrders || 0 },
        { path: '/messages', label: '消息中心', icon: 'ChatDotRound', badge: badges.value.chatUnread || 0 },
        { path: '/reviews', label: '评价管理', icon: 'ChatDotSquare', badge: badges.value.pendingReviews || 0 }
      ]
    })
    groups.push({
      title: '食堂运营',
      items: [
        { path: '/merchants', label: '商家管理', icon: 'Shop' },
        { path: '/dishes', label: '菜品管理', icon: 'Dish' },
        { path: '/setmeals', label: '套餐管理', icon: 'Food' },
        { path: '/categories', label: '分类管理', icon: 'Menu' },
        { path: '/stock', label: '库存预警', icon: 'Warning', badge: badges.value.warningStock || 0 },
        { path: '/coupons', label: '优惠券', icon: 'Ticket' }
      ]
    })
    groups.push({
      title: '系统管理',
      items: [
        { path: '/users', label: '用户管理', icon: 'User' },
        { path: '/employees', label: '员工管理', icon: 'Avatar' }
      ]
    })
  } else if (role === 2) {
    groups.push({
      title: '经营总览',
      items: [
        { path: '/dashboard', label: '经营概览', icon: 'DataLine' }
      ]
    })
    groups.push({
      title: '店铺运营',
      items: [
        { path: '/orders', label: '订单管理', icon: 'Tickets', badge: badges.value.pendingOrders || 0 },
        { path: '/messages', label: '消息中心', icon: 'ChatDotRound', badge: badges.value.chatUnread || 0 },
        { path: '/dishes', label: '菜品管理', icon: 'Dish' },
        { path: '/setmeals', label: '套餐管理', icon: 'Food' },
        { path: '/stock', label: '库存预警', icon: 'Warning', badge: badges.value.warningStock || 0 },
        { path: '/reviews', label: '评价管理', icon: 'ChatDotSquare', badge: badges.value.pendingReviews || 0 }
      ]
    })
  } else if (role === 3) {
    groups.push({
      title: '配送工作',
      items: [
        { path: '/rider', label: '配送工作台', icon: 'Bicycle', badge: (badges.value.riderPool || 0) + (badges.value.riderMine || 0) },
        { path: '/messages', label: '消息中心', icon: 'ChatDotRound', badge: badges.value.chatUnread || 0 }
      ]
    })
  }
  groups.push({
    title: '账户',
    items: [{ path: '/profile', label: '个人中心', icon: 'Setting' }]
  })
  return groups
})

const warningCount = computed(() => warnings.value.length)
const bellCount = computed(() => warningCount.value + unreadReminderIds.value.length)

async function loadWarnings() {
  if (![1, 2].includes(store.role)) return
  try {
    warnings.value = (await getWarningDishes()) || []
  } catch (e) {
    /* ignore */
  }
}

async function loadBadges() {
  if (![1, 2, 3].includes(store.role)) return
  try {
    badges.value = (await getBadges()) || {}
  } catch (e) {
    /* ignore */
  }
}

async function loadReminders() {
  if (![1, 2].includes(store.role)) return
  try {
    const list = (await getReminders()) || []
    const maxId = list.reduce((max, r) => Math.max(max, Number(r.id || 0)), 0)
    if (!reminderReady) {
      lastReminderId = maxId
      const cutoff = Date.now() - 10 * 60 * 1000
      unreadReminderIds.value = list
        .filter((r) => r.createTime && new Date(r.createTime).getTime() > cutoff)
        .map((r) => r.id)
      reminderReady = true
    } else {
      const fresh = list.filter((r) => Number(r.id) > lastReminderId)
      if (fresh.length) {
        unreadReminderIds.value = [
          ...new Set([...unreadReminderIds.value, ...fresh.map((r) => r.id)])
        ]
        fresh.slice(0, 2).forEach((r) => {
          ElNotification({
            title: '用户催单提醒',
            message: `订单 ${r.orderNumber} 用户正在催单，请尽快处理`,
            type: 'warning',
            duration: 5000,
            onClick: () => router.push('/orders')
          })
        })
        lastReminderId = maxId
      }
    }
    reminders.value = list
  } catch (e) {
    /* ignore */
  }
}

function markRemindersRead() {
  unreadReminderIds.value = []
}

function goOrder() {
  markRemindersRead()
  router.push('/orders')
}

async function ackReminder(reminder) {
  try {
    await apiAckReminder(reminder.id)
    reminders.value = reminders.value.filter((r) => r.id !== reminder.id)
    unreadReminderIds.value = unreadReminderIds.value.filter((id) => id !== reminder.id)
    ElMessage.success('已标记知晓')
  } catch (e) {
    /* 失败保留当前提醒 */
  }
}

function goStock() {
  router.push('/stock')
}

async function onCommand(cmd) {
  if (cmd === 'profile') {
    router.push('/profile')
    return
  }
  if (cmd === 'logout') {
    await ElMessageBox.confirm('确定退出当前账号吗？', '提示', { type: 'warning' })
    store.logout()
    router.replace('/login')
  }
}

async function loadEmployeeProfile() {
  try {
    const profile = await getProfile()
    store.setAvatar(profile?.avatar || '')
  } catch (e) {
    /* 保留本地缓存 */
  }
}

onMounted(() => {
  loadEmployeeProfile()
  loadWarnings()
  loadBadges()
  loadReminders()
  badgeTimer = setInterval(() => {
    loadBadges()
    loadWarnings()
    loadReminders()
  }, 1000)
})

watch(() => route.path, () => {
  loadBadges()
  loadWarnings()
  loadReminders()
})

onBeforeUnmount(() => {
  if (badgeTimer) clearInterval(badgeTimer)
})
</script>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
  background: radial-gradient(circle at 80% -10%, #e8f5ee 0, transparent 45%), var(--bg);
}

.sidebar {
  width: 226px;
  flex: 0 0 226px;
  background: linear-gradient(180deg, #0d3d2c 0%, #0b2f22 100%);
  color: #dfeee6;
  display: flex;
  flex-direction: column;
  position: sticky;
  top: 0;
  height: 100vh;
  transition: width 0.22s ease, flex-basis 0.22s ease;
  z-index: 10;
}

.collapsed .sidebar {
  width: 74px;
  flex-basis: 74px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px 18px 10px;
}

.logo {
  width: 42px;
  height: 42px;
  border-radius: 13px;
  background: rgba(255, 255, 255, 0.1);
  display: grid;
  place-items: center;
  font-size: 24px;
  color: #fff;
  flex: 0 0 42px;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.12);
}

.brand-text {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  white-space: nowrap;
}
.brand-text strong {
  font-size: 16px;
  letter-spacing: 0.5px;
}
.brand-text span {
  font-size: 9px;
  letter-spacing: 2px;
  opacity: 0.55;
  margin-top: 3px;
}

.menu {
  flex: 1;
  overflow-y: auto;
  padding: 8px 12px 12px;
}

.menu::-webkit-scrollbar {
  width: 0;
}

.menu-group {
  font-size: 11px;
  letter-spacing: 1px;
  opacity: 0.45;
  padding: 14px 10px 6px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 11px;
  height: 42px;
  padding: 0 12px;
  border-radius: 10px;
  color: #cfe2d8;
  font-size: 14px;
  margin-bottom: 3px;
  transition: all 0.16s ease;
  white-space: nowrap;
  position: relative;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.07);
  color: #fff;
}

.menu-item.active {
  background: linear-gradient(135deg, #2f9e6e, #1c7a52);
  color: #fff;
  box-shadow: 0 8px 18px rgba(23, 107, 74, 0.35);
}

.menu-badge {
  margin-left: auto;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: 9px;
  background: #e86a4d;
  color: #fff;
  font-size: 11px;
  font-style: normal;
  font-weight: 700;
  line-height: 1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.collapsed .menu-badge {
  position: absolute;
  top: 3px;
  right: 8px;
  min-width: 16px;
  height: 16px;
  padding: 0 3px;
  font-size: 9px;
  border: 2px solid #0d3d2c;
}

.collapsed .menu-item {
  justify-content: center;
  padding: 0;
}

.sidebar-foot {
  padding: 14px;
}

.foot-card {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  padding: 12px 14px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.foot-card span {
  font-size: 11px;
  opacity: 0.6;
}
.foot-card strong {
  font-size: 14px;
}
.foot-card em {
  font-style: normal;
  font-size: 11px;
  opacity: 0.5;
}

.main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.topbar {
  height: 66px;
  flex: 0 0 66px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 26px;
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--line);
  position: sticky;
  top: 0;
  z-index: 9;
}

.left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.collapse-btn {
  color: #55655d;
}

.crumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}
.crumb-root {
  color: var(--muted);
}
.slash {
  color: #c8d2cd;
}
.crumb-current {
  font-weight: 600;
}

.right {
  display: flex;
  align-items: center;
  gap: 18px;
}

.role-chip {
  font-size: 12px;
  color: var(--brand);
  background: var(--brand-soft);
  padding: 5px 10px;
  border-radius: 999px;
  font-weight: 600;
}

.icon-btn {
  position: relative;
  width: 38px;
  height: 38px;
  border: 1px solid var(--line);
  background: #fff;
  border-radius: 11px;
  display: grid;
  place-items: center;
  color: #41524a;
  cursor: pointer;
}

.icon-btn:hover {
  border-color: #bcd9cb;
  color: var(--brand);
}

.dot {
  position: absolute;
  top: -6px;
  right: -5px;
  min-width: 18px;
  height: 18px;
  padding: 0 4px;
  border-radius: 9px;
  background: #e86a4d;
  color: #fff;
  font-size: 10px;
  font-style: normal;
  display: grid;
  place-items: center;
}

.user {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 5px 8px;
  border-radius: 12px;
}
.user:hover {
  background: #f2f7f4;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 11px;
  background: linear-gradient(135deg, #2f9e6e, #186c4b);
  color: #fff;
  display: grid;
  place-items: center;
  font-weight: 700;
  overflow: hidden;
}
.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}
.user-meta strong {
  font-size: 13px;
}
.user-meta span {
  font-size: 11px;
  color: var(--muted);
}
.arrow {
  color: #9aa8a1;
}

.content {
  flex: 1;
  min-height: 0;
}

.pop-title {
  font-weight: 700;
  font-size: 13px;
  margin-bottom: 8px;
}
.pop-section {
  margin: 8px 0 2px;
  font-size: 11px;
  font-weight: 700;
  color: #8a9a92;
}
.pop-section em {
  font-style: normal;
  margin-left: 4px;
  padding: 1px 6px;
  border-radius: 999px;
  background: #eef7f2;
  color: #1f8a5f;
  font-size: 10px;
}
.reminder-list {
  padding-right: 6px;
}
.reminder-scroll {
  padding-right: 0;
}
.stock-list {
  max-height: 132px;
  overflow-y: auto;
  padding-right: 4px;
}
.reminder-list::-webkit-scrollbar,
.stock-list::-webkit-scrollbar {
  width: 6px;
}
.reminder-list::-webkit-scrollbar-track,
.stock-list::-webkit-scrollbar-track {
  background: #f1f5f3;
  border-radius: 4px;
}
.reminder-list::-webkit-scrollbar-thumb,
.stock-list::-webkit-scrollbar-thumb {
  background: #b8ccc2;
  border-radius: 4px;
}
.pop-row.clickable {
  cursor: pointer;
  border-radius: 6px;
  padding-left: 4px;
  padding-right: 4px;
}
.pop-row.clickable:hover {
  background: #f4faf7;
}
.pop-stock.warn {
  color: #e6a23c;
}
.pop-actions {
  display: flex;
  align-items: center;
  gap: 6px;
}
.ack-btn {
  border: none;
  border-radius: 999px;
  padding: 3px 8px;
  font-size: 11px;
  color: #1f8a5f;
  background: #edf7f2;
  cursor: pointer;
}
.ack-btn:hover {
  background: #dff1e8;
}
.pop-empty {
  color: var(--muted);
  font-size: 12px;
  padding: 10px 0;
}
.pop-row {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  padding: 7px 0;
  border-bottom: 1px dashed #edf2ef;
}
.pop-name {
  color: #35443d;
  max-width: 210px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.pop-stock {
  color: #e2703a;
  font-weight: 600;
}
.pop-more {
  margin-top: 8px;
  text-align: right;
  font-size: 12px;
  color: var(--brand);
  cursor: pointer;
}
</style>

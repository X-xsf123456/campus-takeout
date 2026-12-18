<template>
  <div class="page page-with-tab home">
    <header class="hero">
      <div class="hero-top">
        <div class="location" @click="goAddress">
          <van-icon name="location-o" />
          <span>{{ location }}</span>
          <van-icon name="arrow" size="10" />
        </div>
        <div class="avatar" @click="$router.push('/profile')">
          <img v-if="store.user?.avatar" :src="store.user.avatar" alt="头像" />
          <span v-else>{{ avatarText }}</span>
        </div>
      </div>

      <div class="hero-title">
        <h1>校园食堂，<br /><em>即刻送达</em></h1>
        <p>今天也要好好吃饭呀</p>
      </div>

      <div class="search">
        <van-icon name="search" />
        <input v-model="keyword" placeholder="搜索食堂商家、档口" />
        <span v-if="keyword" class="clear" @click="keyword = ''">×</span>
      </div>
    </header>

    <div class="quick-nav">
      <div v-for="item in quickNav" :key="item.label" class="quick-item" @click="item.action">
        <div class="quick-icon" :style="{ background: item.bg }">
          <van-icon :name="item.icon" />
        </div>
        <span>{{ item.label }}</span>
      </div>
    </div>

    <van-notice-bar
      v-if="notices.length && !noticeClosed"
      left-icon="volume-o"
      :text="notices[0].content"
      :scrollable="false"
      mode="closeable"
      color="#8a6a2f"
      background="#fff8e8"
      class="notice"
      @close="dismissNotice"
    />

    <div v-if="!couponClosed" class="coupon-banner" @click="$router.push('/coupons')">
      <button class="banner-close" type="button" aria-label="关闭" @click.stop="dismissCoupon">×</button>
      <div class="coupon-left">
        <span class="coupon-tag">福利</span>
        <div>
          <b>新人立减 5 元 · 满减券天天领</b>
          <p>下单自动抵扣，宿舍拼单更划算</p>
        </div>
      </div>
      <van-button size="small" round color="#ffffff" class="coupon-btn">去领取</van-button>
    </div>

    <div class="section-title">
      <h3>校园商家</h3>
      <span class="more">{{ filtered.length }} 家营业中</span>
    </div>

    <div v-if="loading" class="merchant-list">
      <van-skeleton v-for="i in 4" :key="i" title :row="2" class="skeleton" />
    </div>

    <div v-else class="merchant-list">
      <div
        v-for="m in filtered"
        :key="m.id"
        class="merchant-card"
        @click="$router.push(`/merchant/${m.id}`)"
      >
        <img class="merchant-logo" :src="m.logo" :alt="m.name" />
        <div class="merchant-main">
          <div class="merchant-head">
            <b class="ellipsis">{{ m.name }}</b>
            <span class="rating">★ {{ m.rating }}</span>
          </div>
          <p class="desc ellipsis">{{ m.description }}</p>
          <div class="meta">
            <span>月售 {{ m.monthSales || 0 }}</span>
            <i></i>
            <span>起送 ¥{{ money(m.minAmount) }}</span>
            <i></i>
            <span>配送 ¥{{ money(m.deliveryFee) }}</span>
          </div>
          <div class="tags">
            <span class="tag">{{ m.businessHours }}</span>
            <span class="tag ghost">{{ m.address }}</span>
          </div>
        </div>
      </div>

      <van-empty v-if="!filtered.length" description="没有找到相关商家" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getDefaultAddress, listMerchants, listNotices } from '@/api'
import { useUserStore } from '@/stores/user'
import { money } from '@/utils/format'

const router = useRouter()
const store = useUserStore()
const merchants = ref([])
const notices = ref([])
const keyword = ref('')
const loading = ref(true)
const location = ref('广西大学 · 东区')

function todayKey() {
  const now = new Date()
  return `${now.getFullYear()}-${now.getMonth() + 1}-${now.getDate()}`
}

function dismissKey(type) {
  const userId = store.user?.id || 'guest'
  return `campus_home_${type}_${userId}_${todayKey()}`
}

function isDismissed(type) {
  return localStorage.getItem(dismissKey(type)) === '1'
}

const noticeClosed = ref(isDismissed('notice'))
const couponClosed = ref(isDismissed('coupon'))

function syncDismissed() {
  noticeClosed.value = isDismissed('notice')
  couponClosed.value = isDismissed('coupon')
}

function dismissNotice() {
  noticeClosed.value = true
  localStorage.setItem(dismissKey('notice'), '1')
}

function dismissCoupon() {
  couponClosed.value = true
  localStorage.setItem(dismissKey('coupon'), '1')
}

watch(() => store.user?.id, syncDismissed)

const avatarText = computed(() => (store.user?.name || '同').slice(0, 1))

const filtered = computed(() => {
  const k = keyword.value.trim()
  if (!k) return merchants.value
  return merchants.value.filter(
    (m) => m.name.includes(k) || (m.description || '').includes(k) || (m.address || '').includes(k)
  )
})

const quickNav = computed(() => [
  { label: '优惠券', icon: 'coupon-o', bg: '#fff1e6', action: () => router.push('/coupons') },
  { label: '我的订单', icon: 'orders-o', bg: '#eaf1ff', action: () => router.push('/orders') },
  { label: '收货地址', icon: 'location-o', bg: '#f4ecff', action: () => router.push('/address') }
])

function goAddress() {
  router.push('/address')
}

async function load() {
  loading.value = true
  try {
    if (store.token) {
      try {
        await store.refresh()
      } catch (e) {
        /* 登录信息刷新失败时保留本地缓存 */
      }
    }
    const [list, noticesData] = await Promise.all([listMerchants(), listNotices()])
    merchants.value = list || []
    notices.value = noticesData || []
    if (store.token) {
      try {
        const address = await getDefaultAddress()
        if (address) location.value = `广西大学 · ${address.detail}`
      } catch (e) {
        /* 没有默认地址 */
      }
    }
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.home {
  background: #f5f7f6;
}
.hero {
  position: relative;
  padding: 16px 18px 58px;
  color: #eef9f2;
  background: linear-gradient(150deg, #14563c 0%, #1f8a5f 58%, #2f9e6e 100%);
  border-radius: 0 0 26px 26px;
  overflow: hidden;
}
.hero::after {
  content: '';
  position: absolute;
  width: 220px;
  height: 220px;
  right: -80px;
  top: -90px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}
.hero-top {
  position: relative;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.location {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  background: rgba(255, 255, 255, 0.14);
  padding: 6px 10px;
  border-radius: 999px;
  max-width: 74%;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.avatar {
  width: 34px;
  height: 34px;
  border-radius: 11px;
  background: rgba(255, 255, 255, 0.18);
  display: grid;
  place-items: center;
  font-weight: 700;
  font-size: 14px;
  border: 1px solid rgba(255, 255, 255, 0.25);
  overflow: hidden;
}
.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.hero-title {
  position: relative;
  margin-top: 24px;
}
.hero-title h1 {
  margin: 0;
  font-size: 28px;
  line-height: 1.32;
  letter-spacing: 0.5px;
}
.hero-title h1 em {
  font-style: normal;
  color: #ffd8a8;
}
.hero-title p {
  margin: 8px 0 0;
  font-size: 12px;
  opacity: 0.7;
}
.search {
  position: absolute;
  left: 18px;
  right: 18px;
  bottom: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
  height: 42px;
  padding: 0 14px;
  border-radius: 14px;
  background: #fff;
  color: #9aa8a1;
  box-shadow: 0 10px 24px rgba(9, 45, 31, 0.18);
}
.search input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 13px;
  color: var(--ink);
  background: transparent;
}
.search .clear {
  font-size: 18px;
  color: #c2ccc7;
}
.quick-nav {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 6px;
  padding: 18px 14px 6px;
}
.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 7px;
  font-size: 12px;
  color: #46554e;
}
.quick-icon {
  width: 46px;
  height: 46px;
  border-radius: 15px;
  display: grid;
  place-items: center;
  font-size: 21px;
  color: #1f8a5f;
}
.notice {
  margin: 10px 14px 0;
  border-radius: 10px;
  font-size: 12px;
}
.coupon-banner {
  position: relative;
  margin: 12px 14px 0;
  border-radius: 16px;
  padding: 14px 16px;
  background: linear-gradient(120deg, #fff4e6, #ffe6cc);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}
.coupon-left {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}
.coupon-tag {
  background: #ff7a45;
  color: #fff;
  font-size: 10px;
  padding: 3px 7px;
  border-radius: 6px;
  flex: 0 0 auto;
}
.coupon-left b {
  font-size: 13px;
  color: #7a3c12;
}
.coupon-left p {
  margin: 3px 0 0;
  font-size: 11px;
  color: #b07a4a;
}
.coupon-btn {
  flex: 0 0 auto;
  color: #d25f21 !important;
  font-weight: 700;
  font-size: 12px;
}
.banner-close {
  position: absolute;
  top: 6px;
  right: 8px;
  z-index: 2;
  width: 22px;
  height: 22px;
  border: none;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.75);
  color: #a8733f;
  font-size: 16px;
  line-height: 1;
  display: grid;
  place-items: center;
  padding: 0;
  cursor: pointer;
}
.merchant-list {
  padding: 4px 14px 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.merchant-card {
  display: flex;
  gap: 12px;
  background: #fff;
  border-radius: 16px;
  padding: 13px;
  box-shadow: 0 6px 18px rgba(23, 60, 45, 0.05);
}
.merchant-logo {
  width: 78px;
  height: 78px;
  border-radius: 14px;
  object-fit: cover;
  flex: 0 0 78px;
  background: #f0f6f2;
}
.merchant-main {
  flex: 1;
  min-width: 0;
}
.merchant-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}
.merchant-head b {
  font-size: 15px;
}
.rating {
  color: #e6a23c;
  font-size: 12px;
  font-weight: 700;
  flex: 0 0 auto;
}
.desc {
  margin: 5px 0 0;
  font-size: 12px;
  color: #8a9791;
}
.meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 7px;
  font-size: 11px;
  color: #6f7d76;
}
.meta i {
  width: 1px;
  height: 9px;
  background: #e3eae6;
}
.tags {
  display: flex;
  gap: 6px;
  margin-top: 7px;
  overflow: hidden;
}
.tag {
  font-size: 10px;
  color: #1f8a5f;
  background: #eaf6f0;
  border-radius: 5px;
  padding: 3px 6px;
  white-space: nowrap;
}
.tag.ghost {
  color: #8a9791;
  background: #f4f7f5;
  overflow: hidden;
  text-overflow: ellipsis;
}
.skeleton {
  background: #fff;
  border-radius: 16px;
  padding: 16px;
}
.foot-note {
  text-align: center;
  font-size: 11px;
  color: #b3bfb9;
  padding: 8px 0 12px;
}
</style>

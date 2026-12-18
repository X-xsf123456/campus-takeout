<template>
  <div class="tab-layout">
    <router-view />
    <van-tabbar route :border="true" active-color="#1f8a5f" inactive-color="#9aa8a1">
      <van-tabbar-item replace to="/home" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item replace to="/orders" icon="orders-o" :badge="orderBadge || ''">订单</van-tabbar-item>
      <van-tabbar-item replace to="/messages" icon="chat-o" :badge="chatBadge || ''">消息</van-tabbar-item>
      <van-tabbar-item replace to="/coupons" icon="coupon-o" :badge="couponBadge || ''">优惠券</van-tabbar-item>
      <van-tabbar-item replace to="/profile" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { getChatUnread, getClaimableCouponCount, getOrderStatusCounts } from '@/api'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const couponBadge = ref(0)
const orderBadge = ref(0)
const chatBadge = ref(0)
let timer = null

async function loadBadges() {
  if (!store.token) {
    couponBadge.value = 0
    orderBadge.value = 0
    chatBadge.value = 0
    return
  }
  try {
    const [couponCount, counts, chatCount] = await Promise.all([
      getClaimableCouponCount(),
      getOrderStatusCounts(),
      getChatUnread()
    ])
    couponBadge.value = Number(couponCount) || 0
    orderBadge.value = Number(counts?.unfinished) || 0
    chatBadge.value = Number(chatCount) || 0
  } catch (e) {
    /* 静默失败，不影响页面 */
  }
}

onMounted(() => {
  loadBadges()
  timer = setInterval(loadBadges, 1000)
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.tab-layout {
  min-height: 100vh;
}
</style>

<template>
  <div class="page detail-page">
    <van-nav-bar title="订单详情" left-arrow :border="false" @click-left="$router.back()" />

    <template v-if="order">
      <div class="status-hero" :class="`st${order.status}`">
        <div class="status-icon"><van-icon :name="statusIcon" /></div>
        <div class="status-text">
          <h2>{{ ORDER_STATUS[order.status] }}</h2>
          <p>{{ statusTip }}</p>
        </div>
        <div v-if="order.status === 4 && order.riderName" class="rider">
          <van-icon name="logistics" /> {{ order.riderName }}
        </div>
      </div>

      <div v-if="order.status === 4 || order.status === 3" class="progress-card">
        <div class="progress-line">
          <span class="done">已支付</span>
          <i class="done"></i>
          <span :class="{ done: order.status >= 3 }">商家接单</span>
          <i :class="{ done: order.status >= 3 }"></i>
          <span :class="{ done: order.status >= 4 }">骑手取餐</span>
          <i :class="{ done: order.status >= 4 }"></i>
          <span :class="{ done: order.status >= 5 }">已送达</span>
        </div>
      </div>

      <div v-if="order.trackingList?.length" class="card track-card">
        <div class="card-title">订单跟踪</div>
        <div class="timeline">
          <div v-for="(t, i) in timeline" :key="t.id" class="track-item" :class="{ latest: i === 0 }">
            <div class="track-dot"></div>
            <div class="track-body">
              <p>{{ t.content }}</p>
              <span>{{ fmtTime(t.createTime, true) }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="card goods-card">
        <div class="shop-row">
          <img v-if="order.merchantLogo" class="shop-logo" :src="order.merchantLogo" alt="" />
          <span v-else class="shop-icon"><van-icon name="shop-o" /></span>
          <b>{{ order.merchantName }}</b>
          <van-icon name="arrow" color="#c2ccc7" @click="$router.push(`/merchant/${order.merchantId}`)" />
        </div>
        <div v-for="item in order.orderDetailList" :key="item.id" class="goods-row">
          <img :src="item.image" alt="" />
          <div class="goods-info">
            <b class="ellipsis">{{ item.name }}</b>
            <span v-if="item.dishFlavor" class="muted">{{ item.dishFlavor }}</span>
          </div>
          <span class="muted">x{{ item.number }}</span>
          <span class="price">¥{{ money(item.amount * item.number) }}</span>
        </div>
        <div class="amount-line">
          <span>配送费</span><span>¥{{ money(order.deliveryFee) }}</span>
        </div>
        <div v-if="Number(order.discountAmount) > 0" class="amount-line discount">
          <span>优惠券</span><span>-¥{{ money(order.discountAmount) }}</span>
        </div>
        <div class="amount-line total">
          <span>实付金额</span><b class="price">¥{{ money(order.amount) }}</b>
        </div>
      </div>

      <div class="card info-card">
        <div class="card-title">配送信息</div>
        <div class="info-row"><span>收货人</span><b>{{ order.consignee }} {{ order.phone }}</b></div>
        <div class="info-row"><span>收货地址</span><b>{{ order.address }}</b></div>
        <div class="info-row" v-if="order.remark"><span>备注</span><b>{{ order.remark }}</b></div>
        <div class="info-row"><span>订单号</span><b>{{ order.number }}</b></div>
        <div class="info-row"><span>下单时间</span><b>{{ fmtTime(order.orderTime, true) }}</b></div>
      </div>

      <div class="card review-card" v-if="order.review">
        <div class="card-title">我的评价</div>
        <van-rate :model-value="order.review.rating" readonly color="#ffb400" size="14" />
        <p>{{ order.review.content }}</p>
        <div v-if="order.review.images" class="review-imgs">
          <img v-for="(img, i) in order.review.images.split(',')" :key="i" :src="img" alt="" />
        </div>
        <div v-if="order.review.reply || order.review.replyImages" class="reply">
          <span v-if="order.review.reply">商家回复：{{ order.review.reply }}</span>
          <div v-if="order.review.replyImages" class="review-imgs">
            <img v-for="(img, i) in order.review.replyImages.split(',')" :key="i" :src="img" alt="" />
          </div>
        </div>
      </div>

      <div class="card contact-card">
        <div class="card-title">订单沟通</div>
        <div class="contact-row">
          <button class="contact-btn" @click="contact('MERCHANT')">
            <van-icon name="shop-o" /> 联系商家
          </button>
          <button v-if="order.riderId" class="contact-btn" @click="contact('RIDER')">
            <van-icon name="logistics" /> 联系骑手
          </button>
        </div>
      </div>

      <div class="bottom-actions">
        <template v-if="order.status === 1">
          <button class="act ghost" @click="cancel">取消订单</button>
          <button class="act primary" @click="payShow = true">立即支付</button>
        </template>
        <template v-else-if="order.status === 2">
          <button class="act ghost" @click="cancel">取消订单</button>
          <button class="act primary" @click="remind">催单</button>
        </template>
        <template v-else-if="order.status === 3 || order.status === 4">
          <button class="act ghost" @click="remind">催单</button>
          <button class="act primary" @click="again">再来一单</button>
        </template>
        <template v-else-if="order.status === 5">
          <button class="act ghost" @click="again">再来一单</button>
          <button v-if="!order.review" class="act primary" @click="$router.push(`/review/${order.id}`)">去评价</button>
        </template>
        <template v-else>
          <button class="act primary" @click="again">再来一单</button>
        </template>
      </div>
    </template>

    <van-loading v-else class="loading" color="#1f8a5f" vertical>加载中...</van-loading>

    <van-dialog
      v-model:show="payShow"
      title="模拟支付"
      :message="`需支付 ¥${money(order?.amount)}，确认支付吗？`"
      show-cancel-button
      confirm-button-text="确认支付"
      @confirm="doPay"
    />
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { cancelOrder, getOrder, payOrder, remindOrder, repeatOrder } from '@/api'
import { ORDER_STATUS, fmtTime, money } from '@/utils/format'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const cart = useCartStore()
const order = ref(null)
const payShow = ref(false)

const timeline = computed(() => [...(order.value?.trackingList || [])].reverse())

const statusIcon = computed(() => {
  return { 1: 'clock-o', 2: 'envelop-o', 3: 'shop-o', 4: 'logistics', 5: 'passed', 6: 'close' }[order.value?.status] || 'shop-o'
})

const statusTip = computed(() => {
  const map = {
    1: '请尽快完成支付，超时将自动取消',
    2: '已通知商家，正在等待接单',
    3: '商家正在备餐，请耐心等待',
    4: '骑手正在配送，注意接听电话',
    5: '订单已完成，感谢使用校园外卖',
    6: order.value?.cancelReason || '订单已取消'
  }
  return map[order.value?.status] || ''
})

async function load() {
  order.value = await getOrder(route.params.id)
}

async function doPay() {
  try {
    await payOrder({ orderNumber: order.value.number, payMethod: 1 })
    showToast('支付成功')
    await load()
  } catch (e) {
    /* ignore */
  }
}

async function cancel() {
  await showConfirmDialog({ title: '取消订单', message: '确定取消该订单吗？' })
  await cancelOrder(order.value.id)
  showToast('已取消')
  await load()
}

async function remind() {
  await remindOrder(order.value.id)
  showToast('已提醒商家')
}

async function again() {
  await repeatOrder(order.value.id)
  await cart.load()
  router.push('/checkout')
}

function contact(role) {
  const current = order.value
  const peerName = role === 'MERCHANT' ? current.merchantName : current.riderName
  const peerId = role === 'MERCHANT' ? current.merchantId : current.riderId
  router.push({
    path: `/chat/${current.id}`,
    query: { peerRole: role, peerId, peerName }
  })
}

let pollTimer = null

async function poll() {
  try {
    await load()
  } catch (e) {
    /* 轮询失败保持当前详情 */
  }
}

onMounted(async () => {
  await load()
  pollTimer = setInterval(poll, 1000)
})

onBeforeUnmount(() => {
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped>
.detail-page {
  padding-bottom: 90px;
}
.status-hero {
  display: flex;
  align-items: center;
  gap: 14px;
  margin: 6px 14px 10px;
  padding: 20px 18px;
  border-radius: 18px;
  color: #fff;
  background: linear-gradient(135deg, #2f9e6e, #176b4a);
  position: relative;
  overflow: hidden;
}
.status-hero.st1,
.status-hero.st2 {
  background: linear-gradient(135deg, #f2a65a, #e2703a);
}
.status-hero.st4 {
  background: linear-gradient(135deg, #7c6cf0, #5b46d6);
}
.status-hero.st5 {
  background: linear-gradient(135deg, #3fae7c, #1f8a5f);
}
.status-hero.st6 {
  background: linear-gradient(135deg, #9aa8a1, #74827b);
}
.status-icon {
  font-size: 34px;
}
.status-text h2 {
  margin: 0;
  font-size: 21px;
}
.status-text p {
  margin: 6px 0 0;
  font-size: 12px;
  opacity: 0.82;
}
.rider {
  position: absolute;
  right: 16px;
  top: 16px;
  font-size: 11px;
  background: rgba(255, 255, 255, 0.18);
  padding: 4px 9px;
  border-radius: 999px;
}
.progress-card {
  margin: 0 14px 10px;
  background: #fff;
  border-radius: 14px;
  padding: 16px 14px;
}
.progress-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 10px;
  color: #b3bfb9;
}
.progress-line span.done {
  color: #1f8a5f;
  font-weight: 700;
}
.progress-line i {
  flex: 1;
  height: 2px;
  background: #edf2ef;
  margin: 0 5px;
}
.progress-line i.done {
  background: #8fd3b2;
}
.card {
  margin: 10px 14px;
  background: #fff;
  border-radius: 16px;
  padding: 14px;
}
.card-title {
  font-weight: 700;
  font-size: 14px;
  margin-bottom: 10px;
}
.timeline {
  position: relative;
  padding-left: 6px;
}
.track-item {
  display: flex;
  gap: 10px;
  position: relative;
  padding-bottom: 14px;
}
.track-item:last-child {
  padding-bottom: 0;
}
.track-item::before {
  content: '';
  position: absolute;
  left: 4px;
  top: 12px;
  bottom: -2px;
  width: 1px;
  background: #e6efea;
}
.track-item:last-child::before {
  display: none;
}
.track-dot {
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: #cfe0d7;
  margin-top: 4px;
  flex: 0 0 9px;
  z-index: 1;
}
.track-item.latest .track-dot {
  background: #1f8a5f;
  box-shadow: 0 0 0 4px rgba(31, 138, 95, 0.14);
}
.track-body p {
  margin: 0;
  font-size: 12px;
  color: #37463f;
  line-height: 1.5;
}
.track-item.latest .track-body p {
  color: #176b4a;
  font-weight: 700;
}
.track-body span {
  font-size: 10px;
  color: #a5b1ab;
}
.shop-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-bottom: 10px;
  border-bottom: 1px dashed #eef3f0;
  font-size: 14px;
}
.shop-row .shop-logo {
  width: 26px;
  height: 26px;
  border-radius: 8px;
  object-fit: cover;
  flex: 0 0 26px;
}
.shop-row .shop-icon {
  width: 26px;
  height: 26px;
  border-radius: 8px;
  background: #e8f5ee;
  color: #1f8a5f;
  display: grid;
  place-items: center;
  font-size: 14px;
}
.goods-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f6f9f7;
}
.goods-row img {
  width: 46px;
  height: 46px;
  border-radius: 10px;
  object-fit: cover;
}
.goods-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  font-size: 12px;
}
.goods-info b {
  font-size: 13px;
}
.goods-row .price {
  font-size: 13px;
}
.amount-line {
  display: flex;
  justify-content: space-between;
  padding: 7px 0;
  font-size: 12px;
  color: #5c6b64;
}
.amount-line.discount {
  color: #ff6b2c;
}
.amount-line.total {
  border-top: 1px dashed #eef3f0;
  margin-top: 4px;
  padding-top: 10px;
  align-items: baseline;
}
.amount-line.total .price {
  font-size: 20px;
}
.info-row {
  display: flex;
  gap: 12px;
  font-size: 12px;
  padding: 6px 0;
}
.info-row span {
  color: var(--muted);
  flex: 0 0 66px;
}
.info-row b {
  font-weight: 500;
  color: #37463f;
  line-height: 1.6;
}
.review-card p {
  margin: 8px 0 0;
  font-size: 13px;
  line-height: 1.7;
}
.reply {
  margin-top: 8px;
  background: #f4faf7;
  border-radius: 8px;
  padding: 8px 10px;
  font-size: 11px;
  color: #3f6e55;
}
.review-imgs {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 8px;
}
.review-imgs img {
  width: 62px;
  height: 62px;
  border-radius: 8px;
  object-fit: cover;
}
.bottom-actions {
  position: fixed;
  left: 50%;
  transform: translateX(-50%);
  bottom: 0;
  width: 100%;
  max-width: 480px;
  background: #fff;
  border-top: 1px solid var(--line);
  padding: 12px 16px calc(12px + env(safe-area-inset-bottom));
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}
.act {
  border: none;
  border-radius: 999px;
  padding: 10px 24px;
  font-size: 13px;
  font-weight: 700;
}
.act.ghost {
  background: #f2f6f4;
  color: #5c6b64;
}
.act.primary {
  background: linear-gradient(135deg, #2f9e6e, #1c7a52);
  color: #fff;
}
.loading {
  padding: 80px 0;
}
.contact-row {
  display: flex;
  gap: 10px;
}
.contact-btn {
  flex: 1;
  border: 1px solid #dfece5;
  border-radius: 12px;
  padding: 10px 8px;
  background: #f7fbf8;
  color: #1f8a5f;
  font-size: 12px;
  font-weight: 600;
}
</style>

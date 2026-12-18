<template>
  <div class="page page-with-tab orders-page">
    <div class="head">
      <h2>我的订单</h2>
      <p>好吃的都在路上，耐心等待一下～</p>
    </div>

    <van-tabs
      v-model:active="active"
      sticky
      color="#1f8a5f"
      title-active-color="#1f8a5f"
      :swipe-threshold="4"
      @change="onTab"
    >
      <van-tab v-for="t in tabs" :key="t.name" :name="t.name">
        <template #title>
          <span>{{ t.label }}</span>
          <em v-if="tabCount(t.name)" class="tab-count">{{ tabCount(t.name) }}</em>
        </template>
      </van-tab>
    </van-tabs>

    <div class="order-list">
      <div v-for="order in orders" :key="order.id" class="order-card" @click="goDetail(order)">
        <div class="order-head">
          <div class="shop">
            <img v-if="order.merchantLogo" class="shop-logo" :src="order.merchantLogo" alt="" />
            <span v-else class="shop-icon"><van-icon name="shop-o" /></span>
            <b class="ellipsis">{{ order.merchantName }}</b>
          </div>
          <span class="status" :class="`s${order.status}`">{{ ORDER_STATUS[order.status] }}</span>
        </div>

        <div class="order-goods">
          <div class="goods-text">{{ order.orderDishes }}</div>
          <div class="order-amount">
            <span class="price">¥{{ money(order.amount) }}</span>
          </div>
        </div>

        <div class="order-meta">
          <span>{{ fmtTime(order.orderTime) }}</span>
          <span>订单号 {{ order.number }}</span>
        </div>

        <div class="order-actions" @click.stop>
          <template v-if="order.status === 1">
            <button class="btn ghost" @click="cancel(order)">取消订单</button>
            <button class="btn primary" @click="pay(order)">去支付</button>
          </template>
          <template v-else-if="order.status === 2">
            <button class="btn ghost" @click="cancel(order)">取消订单</button>
            <button class="btn primary" @click="remind(order)">催单</button>
          </template>
          <template v-else-if="order.status === 3 || order.status === 4">
            <button class="btn ghost" @click="remind(order)">催单</button>
            <button class="btn primary" @click="goDetail(order)">查看进度</button>
          </template>
          <template v-else-if="order.status === 5">
            <button class="btn ghost" @click="again(order)">再来一单</button>
            <button v-if="!order.review" class="btn primary" @click="$router.push(`/review/${order.id}`)">
              去评价
            </button>
            <button v-else class="btn ghost" disabled>已评价</button>
          </template>
          <template v-else>
            <button class="btn ghost" @click="again(order)">再来一单</button>
            <button class="btn primary" @click="goDetail(order)">查看详情</button>
          </template>
          <button class="btn ghost danger" @click="remove(order)">删除</button>
        </div>
      </div>

      <van-empty v-if="!loading && !orders.length" description="还没有相关订单" image="search" />

      <div v-if="orders.length" class="load-more">
        <van-button
          v-if="!finished"
          size="small"
          round
          plain
          :loading="loading"
          @click="load"
        >
          加载更多
        </van-button>
        <span v-else class="muted">没有更多订单了</span>
      </div>
    </div>

    <van-dialog
      v-model:show="payShow"
      title="模拟支付"
      :message="`需支付 ¥${money(current?.amount)}，确认支付吗？`"
      show-cancel-button
      confirm-button-text="确认支付"
      @confirm="doPay"
    />
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import {
  cancelOrder,
  deleteOrder,
  getOrderStatusCounts,
  listOrders,
  payOrder,
  remindOrder,
  repeatOrder
} from '@/api'
import { ORDER_STATUS, fmtTime, money } from '@/utils/format'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const route = useRoute()
const cart = useCartStore()

const tabs = [
  { name: 'all', label: '全部' },
  { name: '1', label: '待付款' },
  { name: '2', label: '待接单' },
  { name: '3', label: '备餐中' },
  { name: '4', label: '配送中' },
  { name: '5', label: '已完成' }
]
const initialTab = tabs.some((t) => t.name === String(route.query.tab))
  ? String(route.query.tab)
  : 'all'
const active = ref(initialTab)
const orders = ref([])
const page = ref(1)
const pageSize = 8
const loading = ref(false)
const finished = ref(false)
const total = ref(0)
const counts = ref({})
const payShow = ref(false)
const current = ref(null)

function tabCount(name) {
  if (!['1', '2', '3', '4'].includes(name)) return 0
  return Number(counts.value[name] || 0)
}

async function loadCounts() {
  try {
    counts.value = (await getOrderStatusCounts()) || {}
  } catch (e) {
    /* 数量加载失败不影响列表 */
  }
}

async function remove(order) {
  await showConfirmDialog({
    title: '删除订单',
    message: '删除后仅从你的订单列表移除，商家和管理端仍会保留订单记录。进行中的订单请先取消。',
    confirmButtonText: '删除',
    confirmButtonColor: '#d9534f',
    className: 'order-delete-dialog'
  })
  await deleteOrder(order.id)
  orders.value = orders.value.filter((item) => item.id !== order.id)
  total.value = Math.max(0, total.value - 1)
  await loadCounts()
  showToast('订单已从列表删除')
}

async function load() {
  if (loading.value || finished.value) return
  loading.value = true
  try {
    const status = active.value === 'all' ? null : Number(active.value)
    const data = await listOrders(page.value, pageSize, status)
    const records = data.records || []
    if (page.value === 1) orders.value = records
    else orders.value.push(...records)
    total.value = data.total || 0
    finished.value = orders.value.length >= total.value
    page.value += 1
  } catch (e) {
    finished.value = true
  } finally {
    loading.value = false
  }
}

function onTab(name) {
  const tab = String(name || active.value)
  active.value = tab
  router.replace({ path: '/orders', query: tab === 'all' ? {} : { tab } })
  orders.value = []
  page.value = 1
  finished.value = false
  loading.value = false
  load()
}

async function refresh() {
  if (loading.value) return
  loadCounts()
  try {
    const status = active.value === 'all' ? null : Number(active.value)
    const size = Math.max(pageSize, orders.value.length)
    const data = await listOrders(1, size, status)
    orders.value = data.records || []
    total.value = data.total || 0
    finished.value = orders.value.length >= total.value
  } catch (e) {
    /* 轮询失败保持当前列表 */
  }
}

let pollTimer = null

function goDetail(order) {
  router.push(`/order/${order.id}`)
}

function pay(order) {
  current.value = order
  payShow.value = true
}

async function doPay() {
  try {
    await payOrder({ orderNumber: current.value.number, payMethod: 1 })
    showToast('支付成功')
    onTab()
  } catch (e) {
    /* ignore */
  }
}

async function cancel(order) {
  await showConfirmDialog({ title: '取消订单', message: '确定取消该订单吗？' })
  await cancelOrder(order.id)
  showToast('订单已取消')
  onTab()
}

async function remind(order) {
  await remindOrder(order.id)
  showToast('已提醒商家，请耐心等待')
}

async function again(order) {
  await repeatOrder(order.id)
  await cart.load()
  router.push('/checkout')
}

onMounted(() => {
  load()
  loadCounts()
  pollTimer = setInterval(refresh, 1000)
})

onBeforeUnmount(() => {
  if (pollTimer) clearInterval(pollTimer)
})</script>

<style scoped>
.orders-page {
  background: #f5f7f6;
}
.head {
  padding: 18px 18px 10px;
}
.head h2 {
  margin: 0;
  font-size: 24px;
  letter-spacing: 0.5px;
}
.head p {
  margin: 6px 0 0;
  font-size: 12px;
  color: var(--muted);
}
.order-list {
  padding: 10px 14px 20px;
  min-height: 50vh;
}
.order-card {
  background: #fff;
  border-radius: 16px;
  padding: 14px;
  margin-bottom: 12px;
  box-shadow: 0 6px 18px rgba(23, 60, 45, 0.05);
}
.order-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.shop {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}
.shop-icon {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: #e8f5ee;
  display: grid;
  place-items: center;
  font-size: 15px;
  color: #1f8a5f;
}
.shop-logo {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  object-fit: cover;
  flex: 0 0 30px;
}
.shop b {
  font-size: 14px;
}
.status {
  font-size: 12px;
  font-weight: 700;
  flex: 0 0 auto;
}
.status.s1 {
  color: #e6a23c;
}
.status.s2 {
  color: #e2703a;
}
.status.s3 {
  color: #3b82f6;
}
.status.s4 {
  color: #8b5cf6;
}
.status.s5 {
  color: #1f8a5f;
}
.status.s6 {
  color: #a0aba5;
}
.order-goods {
  display: flex;
  gap: 12px;
  margin-top: 12px;
  align-items: flex-start;
}
.goods-text {
  flex: 1;
  font-size: 12px;
  color: #5c6b64;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.order-amount .price {
  font-size: 17px;
}
.order-meta {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  margin-top: 10px;
  font-size: 10px;
  color: #a5b1ab;
}
.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #eef3f0;
}
.btn {
  border: none;
  border-radius: 999px;
  padding: 7px 16px;
  font-size: 12px;
  background: #f2f6f4;
  color: #5c6b64;
}
.btn.primary {
  background: linear-gradient(135deg, #2f9e6e, #1c7a52);
  color: #fff;
  font-weight: 600;
}
.btn.danger {
  color: #d9534f;
  background: #fff3f2;
}
.btn:disabled {
  opacity: 0.5;
}
.load-more {
  text-align: center;
  padding: 10px 0 18px;
  font-size: 11px;
}
.tab-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  margin-left: 3px;
  border-radius: 8px;
  background: #ee4d38;
  color: #fff;
  font-size: 10px;
  font-style: normal;
  line-height: 1;
  vertical-align: 1px;
}
:global(.order-delete-dialog) {
  top: 50% !important;
  left: 50% !important;
  margin: 0 !important;
  transform: translate3d(-50%, -50%, 0) !important;
}
</style>

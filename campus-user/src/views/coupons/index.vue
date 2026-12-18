<template>
  <div class="page page-with-tab coupons-page">
    <div class="head">
      <h2>优惠券</h2>
      <p>领券下单更划算，宿舍拼单也能用</p>
    </div>

    <van-tabs v-model:active="tab" color="#1f8a5f" title-active-color="#1f8a5f">
      <van-tab title="领券中心">
        <div class="coupon-list">
          <div v-for="c in available" :key="c.id" class="coupon-card">
            <div class="coupon-left">
              <template v-if="c.type === 1">
                <b><em>¥</em>{{ Math.floor(c.amount) }}</b>
                <span>满 {{ money(c.minAmount) }} 可用</span>
              </template>
              <template v-else>
                <b>{{ (Number(c.amount) * 10).toFixed(1) }}<em>折</em></b>
                <span>满 {{ money(c.minAmount) }} 可用</span>
              </template>
            </div>
            <div class="coupon-main">
              <b>{{ c.name }}</b>
              <p>{{ c.merchantName ? '限 ' + c.merchantName : '全场通用' }} · 每人限领 {{ c.perLimit }} 张</p>
              <span class="valid">有效期至 {{ (c.endTime || '').slice(0, 10) }}</span>
            </div>
            <button class="receive" :class="{ disabled: c.userReceived }" @click="receive(c)">
              {{ c.userReceived ? '已领取' : '立即领取' }}
            </button>
          </div>
          <van-empty v-if="!available.length" description="暂时没有可领取的优惠券" />
        </div>
      </van-tab>

      <van-tab title="我的优惠券">
        <div class="status-pills">
          <button
            v-for="s in statuses"
            :key="s.value"
            :class="{ active: myStatus === s.value }"
            @click="switchMy(s.value)"
          >
            {{ s.label }}
          </button>
        </div>
        <div class="coupon-list">
          <div v-for="c in mine" :key="c.id" class="coupon-card mine" :class="{ used: c.status !== 0 }">
            <div class="coupon-left">
              <template v-if="c.type === 1">
                <b><em>¥</em>{{ Math.floor(c.amount) }}</b>
              </template>
              <template v-else>
                <b>{{ (Number(c.amount) * 10).toFixed(1) }}<em>折</em></b>
              </template>
              <span>{{ c.status === 0 ? '满 ' + money(c.minAmount) + ' 可用' : STATUS_TEXT[c.status] }}</span>
            </div>
            <div class="coupon-main">
              <b>{{ c.name }}</b>
              <p>{{ c.merchantName ? '限 ' + c.merchantName : '全场通用' }}</p>
              <span class="valid">
                {{ c.status === 1 ? '使用时间 ' + fmtTime(c.useTime, true) : '有效期至 ' + (c.endTime || '').slice(0, 10) }}
              </span>
            </div>
            <span class="status-tag" :class="`st${c.status}`">{{ STATUS_TEXT[c.status] }}</span>
          </div>
          <van-empty v-if="!mine.length" description="还没有优惠券，去领券中心看看吧" />
        </div>
      </van-tab>
    </van-tabs>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { listCoupons, myCoupons, receiveCoupon } from '@/api'
import { fmtTime, money } from '@/utils/format'

const tab = ref(0)
const available = ref([])
const mine = ref([])
const myStatus = ref(null)

const statuses = [
  { label: '未使用', value: 0 },
  { label: '已使用', value: 1 },
  { label: '已过期', value: 2 }
]
const STATUS_TEXT = { 0: '未使用', 1: '已使用', 2: '已过期' }

async function loadAvailable() {
  available.value = (await listCoupons()) || []
}

async function loadMine() {
  mine.value = (await myCoupons(myStatus.value)) || []
}

function switchMy(value) {
  myStatus.value = value
  loadMine()
}

async function receive(c) {
  if (c.userReceived) {
    showToast('已领取，去「我的优惠券」查看')
    return
  }
  await receiveCoupon(c.id)
  showToast('领取成功')
  await loadAvailable()
  await loadMine()
}

onMounted(() => {
  loadAvailable()
  loadMine()
})
</script>

<style scoped>
.coupons-page {
  background: #f5f7f6;
}
.head {
  padding: 22px 18px 10px;
}
.head h2 {
  margin: 0;
  font-size: 26px;
}
.head p {
  margin: 6px 0 0;
  color: #8a9791;
  font-size: 12px;
}
.coupon-list {
  padding: 12px 14px 20px;
}
.coupon-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  background: #fff;
  border-radius: 16px;
  padding: 14px;
  margin-bottom: 12px;
  box-shadow: 0 6px 18px rgba(23, 60, 45, 0.05);
}
.coupon-card::before {
  content: '';
  position: absolute;
  left: 92px;
  top: 10px;
  bottom: 10px;
  border-left: 1px dashed #f0e3d6;
}
.coupon-left {
  width: 72px;
  flex: 0 0 72px;
  text-align: center;
  color: #d46b08;
}
.coupon-left b {
  display: block;
  font-size: 24px;
  line-height: 1.2;
}
.coupon-left b em {
  font-style: normal;
  font-size: 12px;
  margin-right: 1px;
}
.coupon-left span {
  display: block;
  margin-top: 4px;
  font-size: 10px;
  color: #b08968;
}
.coupon-main {
  flex: 1;
  min-width: 0;
  padding-left: 6px;
}
.coupon-main b {
  font-size: 14px;
}
.coupon-main p {
  margin: 5px 0;
  font-size: 11px;
  color: var(--muted);
}
.valid {
  font-size: 10px;
  color: #a5b1ab;
}
.receive {
  flex: 0 0 auto;
  border: none;
  border-radius: 999px;
  background: linear-gradient(135deg, #2f9e6e, #1c7a52);
  color: #fff;
  font-size: 11px;
  padding: 7px 12px;
}
.receive.disabled {
  background: #eef2f0;
  color: #9aa8a1;
}
.status-pills {
  display: flex;
  gap: 8px;
  padding: 12px 14px 0;
}
.status-pills button {
  border: 1px solid #e6eeea;
  background: #fff;
  color: #5c6b64;
  border-radius: 999px;
  padding: 5px 12px;
  font-size: 11px;
}
.status-pills button.active {
  border-color: #1f8a5f;
  color: #1f8a5f;
  background: #e8f5ee;
  font-weight: 700;
}
.coupon-card.mine .coupon-main {
  padding-left: 6px;
}
.coupon-card.used {
  opacity: 0.72;
}
.status-tag {
  font-size: 10px;
  position: absolute;
  right: 14px;
  top: 12px;
  color: #9aa8a1;
}
.status-tag.st0 {
  color: #1f8a5f;
}
.status-tag.st1 {
  color: #b08968;
}
.status-tag.st2 {
  color: #a5b1ab;
}
</style>

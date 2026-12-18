<template>
  <div class="page checkout-page">
    <van-nav-bar title="确认订单" left-arrow :border="false" @click-left="$router.back()" />

    <div class="address-card" @click="chooseAddress">
      <template v-if="address">
        <van-icon name="location-o" class="addr-icon" />
        <div class="addr-main">
          <div class="addr-title">
            <b>{{ address.consignee }}</b>
            <span>{{ address.phone }}</span>
            <em v-if="address.label">{{ address.label }}</em>
          </div>
          <p>{{ address.detail }}</p>
        </div>
        <van-icon name="arrow" color="#c2ccc7" />
      </template>
      <template v-else>
        <van-icon name="location-o" class="addr-icon" />
        <div class="addr-main">
          <div class="addr-title"><b>请选择收货地址</b></div>
          <p>点击新增或选择校内收货地址</p>
        </div>
        <van-icon name="arrow" color="#c2ccc7" />
      </template>
    </div>

    <div class="shop-block">
      <div class="shop-head">
        <img :src="merchant?.logo" alt="" />
        <b>{{ merchant?.name }}</b>
      </div>
      <div v-for="item in cart.items" :key="item.id" class="goods-row">
        <img :src="item.image" alt="" />
        <div class="goods-info">
          <b class="ellipsis">{{ item.name }}</b>
          <span v-if="item.dishFlavor" class="muted">{{ item.dishFlavor }}</span>
        </div>
        <span class="muted">x{{ item.number }}</span>
        <span class="price">¥{{ money(item.amount * item.number) }}</span>
      </div>

      <div class="row" @click="couponShow = true">
        <span>优惠券</span>
        <div class="row-right">
          <em v-if="selectedCoupon" class="discount">-¥{{ money(selectedCoupon.discount) }}</em>
          <span v-else class="muted">{{ coupons.length ? `${coupons.length} 张可用` : '暂无可用' }}</span>
          <van-icon name="arrow" color="#c2ccc7" />
        </div>
      </div>

      <div class="row">
        <span>送达时间</span>
        <div class="row-right">
          <span>预计 {{ arriveTime }}</span>
        </div>
      </div>

      <div class="row remark-row">
        <span>订单备注</span>
        <input v-model="remark" maxlength="50" placeholder="口味、餐具等要求" />
      </div>
    </div>

    <div class="amount-card">
      <div class="amount-row"><span>商品金额</span><b>¥{{ money(goodsAmount) }}</b></div>
      <div class="amount-row"><span>配送费</span><b>¥{{ money(merchant?.deliveryFee) }}</b></div>
      <div class="amount-row" v-if="selectedCoupon">
        <span>优惠券</span><b class="discount">-¥{{ money(selectedCoupon.discount) }}</b>
      </div>
      <div class="amount-row total">
        <span>合计</span>
        <b class="price">¥{{ money(payAmount) }}</b>
      </div>
    </div>

    <div class="tips">
      <p>· 下单后请尽快完成支付，超时 15 分钟订单将自动取消</p>
      <p>· 本系统为毕业设计演示，支付为模拟支付，不会产生真实扣款</p>
    </div>

    <div class="bottom-bar">
      <div class="total">
        <span>实付</span>
        <b class="price">¥{{ money(payAmount) }}</b>
      </div>
      <van-button round class="submit" :loading="submitting" @click="submit">提交订单</van-button>
    </div>

    <van-popup v-model:show="couponShow" round position="bottom" class="coupon-pop">
      <div class="pop-head">选择优惠券</div>
      <div class="coupon-list">
        <div class="coupon-item none" :class="{ active: !selectedCoupon }" @click="selectCoupon(null)">
          <div>
            <b>不使用优惠券</b>
            <p>按原价结算</p>
          </div>
          <van-icon v-if="!selectedCoupon" name="success" color="#1f8a5f" />
        </div>
        <div
          v-for="c in coupons"
          :key="c.id"
          class="coupon-item"
          :class="{ active: selectedCoupon?.id === c.id }"
          @click="selectCoupon(c)"
        >
          <div class="coupon-amount">
            <template v-if="c.type === 1"><b>¥{{ money(c.amount) }}</b></template>
            <template v-else><b>{{ (Number(c.amount) * 10).toFixed(1) }}折</b></template>
            <span>满 {{ money(c.minAmount) }} 可用</span>
          </div>
          <div class="coupon-info">
            <b>{{ c.name }}</b>
            <p>{{ c.merchantName ? '限 ' + c.merchantName : '全场通用' }}</p>
            <em>可抵扣 ¥{{ money(c.discount) }}</em>
          </div>
          <van-icon v-if="selectedCoupon?.id === c.id" name="success" color="#1f8a5f" />
        </div>
        <van-empty v-if="!coupons.length" description="暂无可用优惠券" :image-size="80" />
      </div>
    </van-popup>

    <van-dialog
      v-model:show="payShow"
      title="模拟支付"
      :message="`需支付 ¥${money(payAmount)}，确认完成支付吗？`"
      show-cancel-button
      confirm-button-text="确认支付"
      @confirm="doPay"
      @cancel="goOrder"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import {
  availableCoupons,
  getDefaultAddress,
  getMerchant,
  listAddress,
  payOrder,
  submitOrder
} from '@/api'
import { useCartStore } from '@/stores/cart'
import { money } from '@/utils/format'

const router = useRouter()
const cart = useCartStore()
const merchant = ref(null)
const address = ref(null)
const addresses = ref([])
const coupons = ref([])
const selectedCoupon = ref(null)
const remark = ref('')
const submitting = ref(false)
const payShow = ref(false)
const couponShow = ref(false)
const createdOrder = ref(null)

const goodsAmount = computed(() => cart.total)
const discount = computed(() => Number(selectedCoupon.value?.discount || 0))
const payAmount = computed(() =>
  Math.max(0.01, goodsAmount.value + Number(merchant.value?.deliveryFee || 0) - discount.value)
)
const arriveTime = computed(() => {
  const d = new Date(Date.now() + 40 * 60 * 1000)
  const pad = (n) => String(n).padStart(2, '0')
  return `${pad(d.getHours())}:${pad(d.getMinutes())}`
})

async function load() {
  await cart.load()
  if (!cart.items.length) {
    showToast('购物车为空')
    router.replace('/home')
    return
  }
  merchant.value = await getMerchant(cart.merchantId)
  addresses.value = (await listAddress()) || []
  const saved = JSON.parse(localStorage.getItem('campus_selected_address') || 'null')
  if (saved && addresses.value.some((a) => a.id === saved)) {
    address.value = addresses.value.find((a) => a.id === saved)
  } else {
    address.value = addresses.value.find((a) => a.isDefault === 1) || addresses.value[0] || null
  }
  coupons.value = (await availableCoupons(cart.merchantId, goodsAmount.value)) || []
}

function chooseAddress() {
  if (!addresses.value.length) {
    router.push('/address/edit')
    return
  }
  router.push('/address?select=1')
}

function selectCoupon(coupon) {
  selectedCoupon.value = coupon
  couponShow.value = false
}

async function submit() {
  if (!address.value) {
    showToast('请先选择收货地址')
    router.push('/address/edit')
    return
  }
  submitting.value = true
  try {
    const res = await submitOrder({
      addressBookId: address.value.id,
      payMethod: 1,
      remark: remark.value,
      deliveryStatus: 1,
      tablewareNumber: 1,
      tablewareStatus: 1,
      couponId: selectedCoupon.value?.id
    })
    createdOrder.value = res
    payShow.value = true
  } finally {
    submitting.value = false
  }
}

async function doPay() {
  try {
    await payOrder({ orderNumber: createdOrder.value.orderNumber, payMethod: 1 })
    showToast('支付成功')
    router.replace(`/order/${createdOrder.value.id}`)
  } catch (e) {
    /* 支付失败仍可去订单页重新支付 */
  }
}

function goOrder() {
  if (createdOrder.value) {
    router.replace(`/order/${createdOrder.value.id}`)
  }
}

onMounted(load)
</script>

<style scoped>
.checkout-page {
  padding-bottom: 100px;
}
.address-card {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 10px 14px;
  background: #fff;
  border-radius: 16px;
  padding: 16px 14px;
  box-shadow: 0 8px 20px rgba(23, 60, 45, 0.06);
  border-left: 4px solid #1f8a5f;
}
.addr-icon {
  font-size: 22px;
}
.addr-main {
  flex: 1;
  min-width: 0;
}
.addr-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}
.addr-title span {
  color: var(--muted);
  font-size: 12px;
}
.addr-title em {
  font-style: normal;
  font-size: 10px;
  color: #1f8a5f;
  background: #e8f5ee;
  padding: 2px 6px;
  border-radius: 4px;
}
.addr-main p {
  margin: 6px 0 0;
  font-size: 12px;
  color: #5c6b64;
  line-height: 1.5;
}
.shop-block,
.amount-card {
  margin: 10px 14px;
  background: #fff;
  border-radius: 16px;
  padding: 12px 14px;
}
.shop-head {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 4px 0 10px;
  border-bottom: 1px dashed #eef3f0;
}
.shop-head img {
  width: 32px;
  height: 32px;
  border-radius: 9px;
  object-fit: cover;
}
.shop-head b {
  font-size: 14px;
}
.goods-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f5f8f6;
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
.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 13px 0;
  font-size: 13px;
  border-bottom: 1px solid #f5f8f6;
}
.row:last-child {
  border-bottom: none;
}
.row-right {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #5c6b64;
}
.discount {
  color: #ff6b2c;
  font-style: normal;
  font-weight: 700;
}
.remark-row input {
  border: none;
  outline: none;
  text-align: right;
  flex: 1;
  font-size: 12px;
  color: #37463f;
}
.amount-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  padding: 7px 0;
  color: #4d5c55;
}
.amount-row b {
  font-weight: 600;
}
.amount-row.total {
  border-top: 1px dashed #eef3f0;
  margin-top: 6px;
  padding-top: 12px;
  align-items: baseline;
}
.amount-row.total .price {
  font-size: 22px;
}
.tips {
  padding: 6px 22px;
}
.tips p {
  margin: 4px 0;
  font-size: 10px;
  color: #a5b1ab;
  line-height: 1.6;
}
.bottom-bar {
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
  align-items: center;
  gap: 12px;
}
.total {
  flex: 1;
  display: flex;
  align-items: baseline;
  gap: 6px;
  font-size: 12px;
  color: var(--muted);
}
.total b {
  font-size: 22px;
}
.submit {
  height: 44px;
  padding: 0 28px;
  background: linear-gradient(135deg, #ff9a5c, #ff6b2c);
  border: none;
  color: #fff;
  font-weight: 700;
}
.pop-head {
  text-align: center;
  font-weight: 700;
  padding: 16px;
  border-bottom: 1px solid #f3f6f4;
}
.coupon-list {
  padding: 10px 14px 20px;
  max-height: 60vh;
  overflow-y: auto;
}
.coupon-item {
  display: flex;
  align-items: center;
  gap: 12px;
  border: 1px solid #edf2ef;
  border-radius: 12px;
  padding: 12px;
  margin-bottom: 10px;
}
.coupon-item.active {
  border-color: #1f8a5f;
  background: #f7fcf9;
}
.coupon-item.none {
  font-size: 13px;
}
.coupon-item.none p {
  margin: 4px 0 0;
  font-size: 11px;
  color: var(--muted);
}
.coupon-amount {
  width: 80px;
  flex: 0 0 80px;
  text-align: center;
  color: #ff6b2c;
}
.coupon-amount b {
  font-size: 20px;
}
.coupon-amount span {
  display: block;
  font-size: 10px;
  color: #b98a6a;
  margin-top: 2px;
}
.coupon-info {
  flex: 1;
  min-width: 0;
}
.coupon-info b {
  font-size: 13px;
}
.coupon-info p {
  margin: 4px 0;
  font-size: 11px;
  color: var(--muted);
}
.coupon-info em {
  font-style: normal;
  font-size: 11px;
  color: #1f8a5f;
}
</style>

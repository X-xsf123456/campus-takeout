<template>
  <div class="page cart-page">
    <van-nav-bar title="购物车" left-arrow :border="false" @click-left="$router.back()">
      <template #right>
        <span v-if="cart.count" class="clear" @click="clear">清空</span>
      </template>
    </van-nav-bar>

    <div v-if="merchant" class="merchant-strip">
      <img :src="merchant.logo" alt="" />
      <div>
        <b>{{ merchant.name }}</b>
        <p>{{ merchant.businessHours }} · 配送费 ¥{{ money(merchant.deliveryFee) }}</p>
      </div>
      <span class="open">营业中</span>
    </div>

    <div v-if="cart.items.length" class="cart-list">
      <div v-for="item in cart.items" :key="item.id" class="cart-item">
        <img :src="item.image" alt="" />
        <div class="item-main">
          <b class="ellipsis">{{ item.name }}</b>
          <p v-if="item.dishFlavor" class="flavor">{{ item.dishFlavor }}</p>
          <div class="item-bottom">
            <span class="price">¥{{ money(item.amount) }}</span>
            <van-stepper
              :model-value="item.number"
              :min="0"
              button-size="22"
              @change="(val) => change(item, val)"
            />
          </div>
        </div>
      </div>
    </div>

    <van-empty v-else description="购物车还是空的，去逛逛吧" image="search">
      <van-button round type="primary" class="go-btn" @click="$router.replace('/home')">去点餐</van-button>
    </van-empty>

    <div v-if="cart.items.length" class="bottom-bar">
      <div class="total">
        <span>合计</span>
        <b class="price">¥{{ money(cart.total) }}</b>
        <em>不含配送费</em>
      </div>
      <van-button round class="checkout" @click="$router.push('/checkout')">去结算</van-button>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { showConfirmDialog, showToast } from 'vant'
import { getMerchant } from '@/api'
import { useCartStore } from '@/stores/cart'
import { money } from '@/utils/format'

const cart = useCartStore()
const merchant = ref(null)

async function load() {
  await cart.load()
  if (cart.merchantId) {
    merchant.value = await getMerchant(cart.merchantId)
  }
}

async function change(item, value) {
  if (value > item.number) {
    await cart.add(item.setmealId ? { setmealId: item.setmealId } : { dishId: item.dishId, dishFlavor: item.dishFlavor })
  } else if (value < item.number) {
    await cart.sub(item.setmealId ? { setmealId: item.setmealId } : { dishId: item.dishId, dishFlavor: item.dishFlavor })
  }
}

async function clear() {
  await showConfirmDialog({ title: '清空购物车', message: '确定清空当前购物车吗？' })
  await cart.clear()
  showToast('已清空')
}

onMounted(load)
</script>

<style scoped>
.cart-page {
  padding-bottom: 110px;
}
.clear {
  font-size: 13px;
  color: #e2703a;
}
.merchant-strip {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 10px 14px;
  background: #fff;
  border-radius: 14px;
  padding: 12px 14px;
  box-shadow: 0 6px 16px rgba(23, 60, 45, 0.05);
}
.merchant-strip img {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  object-fit: cover;
}
.merchant-strip div {
  flex: 1;
}
.merchant-strip b {
  font-size: 14px;
}
.merchant-strip p {
  margin: 4px 0 0;
  font-size: 11px;
  color: var(--muted);
}
.open {
  font-size: 10px;
  color: #1f8a5f;
  background: #e8f5ee;
  padding: 4px 8px;
  border-radius: 6px;
}
.cart-list {
  margin: 0 14px;
  background: #fff;
  border-radius: 14px;
  padding: 4px 14px;
}
.cart-item {
  display: flex;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px solid #f3f6f4;
}
.cart-item:last-child {
  border-bottom: none;
}
.cart-item img {
  width: 66px;
  height: 66px;
  border-radius: 12px;
  object-fit: cover;
  background: #f3f8f5;
}
.item-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}
.item-main b {
  font-size: 14px;
}
.flavor {
  margin: 4px 0 0;
  font-size: 11px;
  color: var(--muted);
}
.item-bottom {
  margin-top: auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 6px;
}
.item-bottom .price {
  font-size: 16px;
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
.total em {
  font-style: normal;
  font-size: 10px;
}
.checkout {
  height: 44px;
  padding: 0 30px;
  background: linear-gradient(135deg, #ff9a5c, #ff6b2c);
  border: none;
  color: #fff;
  font-weight: 700;
}
.go-btn {
  background: #1f8a5f;
  border: none;
}
</style>

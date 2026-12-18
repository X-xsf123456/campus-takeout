<template>
  <div class="page merchant-page">
    <div class="head">
      <van-nav-bar
        left-arrow
        :border="false"
        class="nav"
        @click-left="$router.back()"
      >
        <template #right>
          <van-icon name="share-o" size="18" />
        </template>
      </van-nav-bar>

      <div v-if="merchant" class="merchant-hero">
        <img class="hero-logo" :src="merchant.logo" :alt="merchant.name" />
        <div class="hero-main">
          <h1>{{ merchant.name }}</h1>
          <div class="hero-meta">
            <span class="star">★ {{ merchant.rating }}</span>
            <i></i>
            <span>月售 {{ merchant.monthSales || 0 }}</span>
            <i></i>
            <span>配送 ¥{{ money(merchant.deliveryFee) }}</span>
          </div>
          <div class="hero-tags">
            <span>{{ merchant.businessHours }}</span>
            <span class="ghost">{{ merchant.address }}</span>
          </div>
        </div>
      </div>
    </div>

    <van-tabs v-model:active="tab" sticky offset-top="0" color="#1f8a5f" title-active-color="#1f8a5f">
      <van-tab title="点餐">
        <div class="menu">
          <aside class="cats">
            <button
              v-for="c in categoryList"
              :key="c.id"
              class="cat"
              :class="{ active: activeCategory === c.id }"
              @click="activeCategory = c.id"
            >
              {{ c.name }}
            </button>
          </aside>

          <section class="dish-list">
            <template v-if="activeCategory === 'all'">
              <div v-if="setmeals.length" class="block">
                <div class="block-title">
                  <span>超值套餐</span>
                  <em>搭配更实惠</em>
                </div>
                <div v-for="s in setmeals" :key="s.id" class="dish-row">
                  <img class="dish-img" :src="s.image" :alt="s.name" />
                  <div class="dish-info">
                    <b class="dish-name">{{ s.name }}</b>
                    <p class="dish-desc ellipsis-2">{{ s.description }}</p>
                    <div class="dish-bottom">
                      <span class="price">¥{{ money(s.price) }}</span>
                      <van-stepper
                        :model-value="cart.numberByDish(null, null, s.id)"
                        :min="0"
                        button-size="22"
                        @change="(val) => changeSetmeal(s, val)"
                      />
                    </div>
                  </div>
                </div>
              </div>

              <div class="block">
                <div class="block-title">
                  <span>全部菜品</span>
                  <em>{{ dishes.length }} 道</em>
                </div>
                <van-empty v-if="!dishes.length" description="商家还未上架菜品" />
                <div v-for="d in dishes" :key="d.id" class="dish-row">
                  <img class="dish-img" :src="d.image" :alt="d.name" />
                  <div class="dish-info">
                    <b class="dish-name">{{ d.name }}</b>
                    <p class="dish-desc ellipsis-2">{{ d.description }}</p>
                    <div class="dish-bottom">
                      <div class="price-wrap">
                        <span class="price">¥{{ money(d.price) }}</span>
                        <span class="sold">月售 {{ d.sold }}</span>
                      </div>
                      <van-stepper
                        v-if="!d.flavors || !d.flavors.length"
                        :model-value="cart.numberByDish(d.id)"
                        :min="0"
                        button-size="22"
                        @change="(val) => changeDish(d, val)"
                      />
                      <button v-else class="choose-btn" @click="openFlavor(d)">选规格</button>
                    </div>
                  </div>
                </div>
              </div>
            </template>

            <div v-else class="block">
              <div class="block-title">
                <span>{{ currentCategoryName }}</span>
                <em>{{ filteredDishes.length }} 道</em>
              </div>
              <van-empty v-if="!filteredDishes.length" description="该分类暂无菜品" />
              <div v-for="d in filteredDishes" :key="d.id" class="dish-row">
                <img class="dish-img" :src="d.image" :alt="d.name" />
                <div class="dish-info">
                  <b class="dish-name">{{ d.name }}</b>
                  <p class="dish-desc ellipsis-2">{{ d.description }}</p>
                  <div class="dish-bottom">
                    <div class="price-wrap">
                      <span class="price">¥{{ money(d.price) }}</span>
                      <span class="sold">月售 {{ d.sold }}</span>
                    </div>
                    <van-stepper
                      v-if="!d.flavors || !d.flavors.length"
                      :model-value="cart.numberByDish(d.id)"
                      :min="0"
                      button-size="22"
                      @change="(val) => changeDish(d, val)"
                    />
                    <button v-else class="choose-btn" @click="openFlavor(d)">选规格</button>
                  </div>
                </div>
              </div>
            </div>
          </section>
        </div>
      </van-tab>

      <van-tab title="评价">
        <div class="reviews">
          <div class="review-summary">
            <div class="score">{{ merchant?.rating || '5.0' }}</div>
            <div>
              <van-rate :model-value="Number(merchant?.rating || 5)" readonly allow-half size="14" color="#ffb400" />
              <p>{{ reviews.length }} 条评价</p>
            </div>
          </div>
          <van-empty v-if="!reviews.length" description="还没有评价，等你来抢沙发" />
          <div v-for="r in reviews" :key="r.id" class="review-card">
            <div class="review-head">
              <div class="review-user">
                <img v-if="r.userAvatar" class="review-avatar" :src="r.userAvatar" alt="" @error="r.userAvatar = ''" />
                <div v-else class="review-avatar">{{ (r.userName || '同').slice(0, 1) }}</div>
                <b>{{ maskName(r.userName) }}</b>
              </div>
              <span class="review-time">{{ fmtTime(r.createTime) }}</span>
            </div>
            <van-rate :model-value="r.rating" readonly size="12" color="#ffb400" />
            <p class="review-content">{{ r.content || '用户未填写文字评价' }}</p>
            <div v-if="parseImages(r.images).length" class="review-imgs">
              <img v-for="(img, i) in parseImages(r.images)" :key="i" :src="img" alt="" />
            </div>
            <div v-if="r.reply || r.replyImages" class="review-reply">
              <span v-if="r.reply">商家回复：{{ r.reply }}</span>
              <div v-if="parseImages(r.replyImages).length" class="review-imgs reply-pics">
                <img v-for="(img, i) in parseImages(r.replyImages)" :key="i" :src="img" alt="" />
              </div>
            </div>
          </div>
        </div>
      </van-tab>

      <van-tab title="商家">
        <div class="shop-info">
          <div class="card">
            <h3>{{ merchant?.name }}</h3>
            <p class="muted">{{ merchant?.description }}</p>
            <van-cell-group :border="false">
              <van-cell title="商家地址" :value="merchant?.address" />
              <van-cell title="营业时间" :value="merchant?.businessHours" />
              <van-cell title="联系电话" :value="merchant?.phone" />
              <van-cell title="配送费" :value="`¥${money(merchant?.deliveryFee)}`" />
              <van-cell title="起送价" :value="`¥${money(merchant?.minAmount)}`" />
            </van-cell-group>
          </div>
          <div class="hygiene">
            <span class="hygiene-icon"><van-icon name="passed" /></span>
            <div>
              <b>食堂明厨亮灶 · 卫生可追溯</b>
              <p>本商家已通过校园食品安全检查，请放心下单。</p>
            </div>
          </div>
        </div>
      </van-tab>
    </van-tabs>

    <div class="cart-bar-wrap">
      <div class="cart-bar">
        <div class="cart-left" @click="goCart">
          <div class="cart-icon" :class="{ filled: cart.count > 0 }">
            <van-icon name="shopping-cart-o" size="22" />
            <i v-if="cart.count" class="cart-badge">{{ cart.count }}</i>
          </div>
          <div class="cart-total">
            <span v-if="cart.count" class="price">¥{{ money(cart.total) }}</span>
            <span v-else class="empty-text">购物车是空的</span>
            <em v-if="cart.count">另需配送费 ¥{{ money(merchant?.deliveryFee) }}</em>
          </div>
        </div>
        <button
          class="checkout-btn"
          :disabled="!cart.count"
          @click="goCheckout"
        >
          {{ cart.count ? '去结算' : `¥${money(merchant?.minAmount)} 起送` }}
        </button>
      </div>
    </div>

    <van-popup v-model:show="flavorShow" round position="bottom" class="flavor-popup">
      <div v-if="flavorDish" class="flavor-box">
        <div class="flavor-head">
          <img :src="flavorDish.image" alt="" />
          <div>
            <b>{{ flavorDish.name }}</b>
            <p class="price">¥{{ money(flavorDish.price) }}</p>
          </div>
          <van-icon name="cross" class="close" @click="flavorShow = false" />
        </div>
        <div v-for="f in flavorDish.flavors" :key="f.id" class="flavor-group">
          <div class="flavor-title">{{ f.name }}</div>
          <div class="flavor-options">
            <button
              v-for="v in parseFlavor(f.value)"
              :key="v"
              :class="{ active: flavorSelection[f.name] === v }"
              @click="flavorSelection[f.name] = v"
            >
              {{ v }}
            </button>
          </div>
        </div>
        <div class="flavor-qty">
          数量
          <van-stepper v-model="flavorQty" :min="1" :max="10" />
        </div>
        <van-button type="primary" block round class="flavor-add" @click="addFlavorDish">
          加入购物车 ¥{{ money((flavorDish?.price || 0) * flavorQty) }}
        </van-button>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import {
  getMerchant,
  listCategories,
  listDishes,
  listSetmeals,
  listMerchantReviews
} from '@/api'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'
import { fmtTime, money, parseImages } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const cart = useCartStore()
const userStore = useUserStore()

const merchantId = Number(route.params.id)
const merchant = ref(null)
const dishes = ref([])
const setmeals = ref([])
const categories = ref([])
const reviews = ref([])
const tab = ref(0)
const activeCategory = ref('all')
const loading = ref(true)

const flavorShow = ref(false)
const flavorDish = ref(null)
const flavorSelection = reactive({})
const flavorQty = ref(1)

const categoryList = computed(() => {
  const used = new Set(dishes.value.map((d) => d.categoryId))
  return [
    { id: 'all', name: '全部' },
    ...categories.value.filter((c) => used.has(c.id)).map((c) => ({ id: c.id, name: c.name }))
  ]
})

const filteredDishes = computed(() => {
  if (activeCategory.value === 'all') return dishes.value
  return dishes.value.filter((d) => d.categoryId === activeCategory.value)
})

const currentCategoryName = computed(
  () => categoryList.value.find((c) => c.id === activeCategory.value)?.name || '菜品'
)

function parseFlavor(value) {
  try {
    return JSON.parse(value)
  } catch (e) {
    return String(value || '').split(',')
  }
}

function maskName(name) {
  if (!name) return '匿名同学'
  return name.length <= 2 ? name : name.slice(0, 1) + '**'
}

async function load() {
  loading.value = true
  try {
    const [m, dishList, cats, setmealList] = await Promise.all([
      getMerchant(merchantId),
      listDishes(merchantId),
      listCategories(1),
      listSetmeals(merchantId)
    ])
    merchant.value = m
    dishes.value = dishList || []
    categories.value = cats || []
    setmeals.value = setmealList || []
    if (userStore.token) {
      await cart.load()
    }
    reviews.value = (await listMerchantReviews(merchantId)) || []
  } finally {
    loading.value = false
  }
}

function requireLogin() {
  if (userStore.token) return true
  router.push({ path: '/login', query: { redirect: route.fullPath } })
  return false
}

async function changeDish(dish, value) {
  if (!requireLogin()) return
  const current = cart.numberByDish(dish.id)
  if (value > current) {
    await cart.add({ dishId: dish.id })
  } else if (value < current) {
    await cart.sub({ dishId: dish.id })
  }
}

async function changeSetmeal(setmeal, value) {
  if (!requireLogin()) return
  const current = cart.numberByDish(null, null, setmeal.id)
  if (value > current) {
    await cart.add({ setmealId: setmeal.id })
  } else if (value < current) {
    await cart.sub({ setmealId: setmeal.id })
  }
}

function openFlavor(dish) {
  if (!requireLogin()) return
  flavorDish.value = dish
  flavorQty.value = 1
  Object.keys(flavorSelection).forEach((k) => delete flavorSelection[k])
  dish.flavors.forEach((f) => {
    const options = parseFlavor(f.value)
    flavorSelection[f.name] = options[0]
  })
  flavorShow.value = true
}

async function addFlavorDish() {
  if (!flavorDish.value) return
  const flavor = flavorDish.value.flavors
    .map((f) => `${f.name}:${flavorSelection[f.name]}`)
    .join('、')
  try {
    for (let i = 0; i < flavorQty.value; i++) {
      await cart.add({ dishId: flavorDish.value.id, dishFlavor: flavor })
    }
    showToast('已加入购物车')
    flavorShow.value = false
  } catch (e) {
    if (String(e.message).includes('其他商家')) {
      const confirmed = await showConfirmDialog({
        title: '购物车冲突',
        message: '购物车中已有其他商家的商品，是否清空后添加？',
        confirmButtonText: '清空并添加'
      }).catch(() => false)
      if (confirmed) {
        await cart.clear()
        await cart.add({ dishId: flavorDish.value.id, dishFlavor: flavor })
        flavorShow.value = false
      }
    }
  }
}

function goCart() {
  if (!cart.count) return
  router.push('/cart')
}

function goCheckout() {
  if (!cart.count) return
  if (!requireLogin()) return
  router.push('/checkout')
}

onMounted(load)
</script>

<style scoped>
.merchant-page {
  padding-bottom: 96px;
  background: #f5f7f6;
}
.head {
  position: relative;
  padding-bottom: 16px;
  background: linear-gradient(150deg, #14563c, #1f8a5f 70%, #2f9e6e);
  color: #eff9f3;
  border-radius: 0 0 24px 24px;
}
.nav {
  background: transparent;
  --van-nav-bar-icon-color: #ffffff;
  --van-nav-bar-text-color: #ffffff;
}
.merchant-hero {
  display: flex;
  gap: 14px;
  padding: 4px 18px 4px;
}
.hero-logo {
  width: 84px;
  height: 84px;
  border-radius: 18px;
  object-fit: cover;
  border: 2px solid rgba(255, 255, 255, 0.35);
}
.hero-main {
  flex: 1;
  min-width: 0;
}
.hero-main h1 {
  margin: 2px 0 0;
  font-size: 21px;
  letter-spacing: 0.3px;
}
.hero-meta {
  display: flex;
  align-items: center;
  gap: 7px;
  margin-top: 8px;
  font-size: 12px;
  opacity: 0.86;
}
.hero-meta i {
  width: 1px;
  height: 10px;
  background: rgba(255, 255, 255, 0.35);
}
.star {
  color: #ffd36e;
  font-weight: 700;
}
.hero-tags {
  display: flex;
  gap: 6px;
  margin-top: 9px;
  font-size: 10px;
}
.hero-tags span {
  background: rgba(255, 255, 255, 0.15);
  padding: 3px 8px;
  border-radius: 6px;
  max-width: 60%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.menu {
  display: flex;
  min-height: 60vh;
  padding: 10px 10px 0;
  gap: 10px;
}
.cats {
  width: 82px;
  flex: 0 0 82px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.cat {
  border: none;
  background: #eef3f0;
  color: #5c6b64;
  font-size: 12px;
  padding: 11px 6px;
  border-radius: 10px;
  text-align: left;
  line-height: 1.3;
}
.cat.active {
  background: #fff;
  color: #1f8a5f;
  font-weight: 700;
  box-shadow: 0 4px 12px rgba(23, 60, 45, 0.08);
  border-left: 3px solid #1f8a5f;
}
.dish-list {
  flex: 1;
  min-width: 0;
}
.block {
  background: #fff;
  border-radius: 14px;
  padding: 10px 12px 4px;
  margin-bottom: 10px;
}
.block-title {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  padding: 4px 0 8px;
  font-weight: 700;
  font-size: 14px;
}
.block-title em {
  font-style: normal;
  font-size: 11px;
  color: var(--muted);
  font-weight: 400;
}
.dish-row {
  display: flex;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f4f7f5;
}
.dish-row:last-child {
  border-bottom: none;
}
.dish-img {
  width: 76px;
  height: 76px;
  border-radius: 12px;
  object-fit: cover;
  flex: 0 0 76px;
  background: #f0f6f2;
}
.dish-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}
.dish-name {
  font-size: 14px;
  line-height: 1.35;
}
.dish-desc {
  margin: 4px 0 0;
  font-size: 11px;
  color: var(--muted);
  line-height: 1.45;
}
.dish-bottom {
  margin-top: auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 7px;
  gap: 4px;
}
.dish-bottom :deep(.van-stepper) {
  flex: 0 0 auto;
}
.dish-bottom :deep(.van-stepper__input) {
  width: 28px;
  min-width: 28px;
}
.price-wrap {
  display: flex;
  align-items: baseline;
  gap: 6px;
  min-width: 0;
}
.price {
  font-size: 16px;
}
.sold {
  display: none;
}
.choose-btn {
  border: none;
  background: linear-gradient(135deg, #2f9e6e, #1c7a52);
  color: #fff;
  font-size: 11px;
  padding: 5px 10px;
  border-radius: 999px;
}
.reviews {
  padding: 12px;
}
.review-summary {
  display: flex;
  align-items: center;
  gap: 14px;
  background: #fff;
  border-radius: 14px;
  padding: 16px;
  margin-bottom: 10px;
}
.score {
  font-size: 34px;
  font-weight: 800;
  color: #ff9f1c;
  line-height: 1;
}
.review-summary p {
  margin: 6px 0 0;
  font-size: 11px;
  color: var(--muted);
}
.review-card {
  background: #fff;
  border-radius: 14px;
  padding: 14px;
  margin-bottom: 10px;
}
.review-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}
.review-user {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
}
.review-avatar {
  width: 28px;
  height: 28px;
  border-radius: 9px;
  background: #e8f5ee;
  color: #1f8a5f;
  display: grid;
  place-items: center;
  font-weight: 700;
  font-size: 12px;
  object-fit: cover;
  overflow: hidden;
}
.review-time {
  font-size: 10px;
  color: #a5b1ab;
}
.review-content {
  margin: 8px 0 0;
  font-size: 13px;
  line-height: 1.7;
  color: #37463f;
}
.review-imgs {
  display: flex;
  gap: 6px;
  margin-top: 8px;
}
.review-imgs img {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  object-fit: cover;
}
.review-reply {
  margin-top: 8px;
  background: #f5faf7;
  border-radius: 8px;
  padding: 8px 10px;
  font-size: 11px;
  color: #3f6e55;
  line-height: 1.6;
}
.review-reply .reply-pics {
  margin-top: 6px;
}
.shop-info {
  padding: 12px;
}
.shop-info h3 {
  margin: 0 0 6px;
  font-size: 16px;
}
.shop-info p {
  margin: 0 0 10px;
  font-size: 12px;
}
.hygiene {
  display: flex;
  gap: 10px;
  background: #fff8e8;
  border-radius: 14px;
  padding: 14px;
  margin-top: 10px;
}
.hygiene .hygiene-icon {
  font-size: 22px;
  color: #c58b3d;
}
.hygiene b {
  font-size: 13px;
  color: #7a5a1f;
}
.hygiene p {
  margin: 4px 0 0;
  font-size: 11px;
  color: #a3823f;
}
.cart-bar-wrap {
  position: fixed;
  left: 50%;
  transform: translateX(-50%);
  bottom: 12px;
  width: 100%;
  max-width: 480px;
  padding: 0 14px;
  z-index: 20;
}
.cart-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #17362a;
  border-radius: 999px;
  padding: 8px 8px 8px 14px;
  box-shadow: 0 12px 26px rgba(9, 45, 31, 0.35);
}
.cart-left {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
}
.cart-icon {
  position: relative;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  display: grid;
  place-items: center;
  color: #cfe6da;
}
.cart-icon.filled {
  background: #ff7a45;
  color: #fff;
}
.cart-badge {
  position: absolute;
  top: -4px;
  right: -3px;
  min-width: 17px;
  height: 17px;
  padding: 0 4px;
  border-radius: 9px;
  background: #fff;
  color: #ff7a45;
  font-size: 10px;
  font-style: normal;
  font-weight: 700;
  display: grid;
  place-items: center;
}
.cart-total {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
  min-width: 0;
}
.cart-total .price {
  color: #fff;
  font-size: 18px;
}
.cart-total em {
  font-style: normal;
  font-size: 10px;
  color: rgba(255, 255, 255, 0.5);
}
.empty-text {
  color: rgba(255, 255, 255, 0.55);
  font-size: 12px;
}
.checkout-btn {
  border: none;
  height: 42px;
  padding: 0 20px;
  border-radius: 999px;
  background: linear-gradient(135deg, #ff9a5c, #ff6b2c);
  color: #fff;
  font-weight: 800;
  font-size: 14px;
  flex: 0 0 auto;
}
.checkout-btn:disabled {
  background: #3f5a4d;
  color: #9fb5aa;
}
.flavor-box {
  padding: 18px 16px 22px;
}
.flavor-head {
  display: flex;
  gap: 12px;
  align-items: center;
  position: relative;
  padding-bottom: 12px;
  border-bottom: 1px dashed #edf2ef;
}
.flavor-head img {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  object-fit: cover;
}
.flavor-head b {
  font-size: 16px;
}
.flavor-head p {
  margin: 6px 0 0;
  font-size: 18px;
}
.close {
  position: absolute;
  right: 0;
  top: 0;
  color: #b9c4bf;
}
.flavor-group {
  margin-top: 14px;
}
.flavor-title {
  font-size: 13px;
  font-weight: 700;
  margin-bottom: 8px;
}
.flavor-options {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.flavor-options button {
  border: 1px solid #e4ece8;
  background: #f7faf8;
  color: #4b5b53;
  border-radius: 999px;
  padding: 7px 14px;
  font-size: 12px;
}
.flavor-options button.active {
  border-color: #1f8a5f;
  background: #e8f5ee;
  color: #1f8a5f;
  font-weight: 700;
}
.flavor-qty {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 18px;
  font-size: 13px;
  font-weight: 600;
}
.flavor-add {
  margin-top: 16px;
  height: 44px;
  font-weight: 700;
  background: linear-gradient(135deg, #2f9e6e, #176b4a);
  border: none;
}
</style>

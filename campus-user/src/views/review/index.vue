<template>
  <div class="page review-page">
    <van-nav-bar title="评价订单" left-arrow :border="false" @click-left="$router.back()" />

    <div v-if="order" class="shop-card">
      <img :src="order.merchantLogo || order.orderDetailList?.[0]?.image" alt="" />
      <div>
        <b>{{ order.merchantName }}</b>
        <p>{{ order.orderDishes }}</p>
      </div>
    </div>

    <div class="rate-card">
      <div class="rate-title">这次体验怎么样？</div>
      <van-rate
        v-model="rating"
        :size="34"
        color="#ffb400"
        void-color="#e8eeeb"
        void-icon="star"
        allow-half
      />
      <p class="rate-text">{{ ratingText }}</p>
    </div>

    <div class="tags">
      <button
        v-for="tag in tagOptions"
        :key="tag"
        :class="{ active: tags.includes(tag) }"
        @click="toggleTag(tag)"
      >
        {{ tag }}
      </button>
    </div>

    <div class="textarea-card">
      <van-field
        v-model="content"
        type="textarea"
        rows="4"
        maxlength="200"
        show-word-limit
        placeholder="说说这一餐的味道、分量和配送体验吧～"
        border
      />
    </div>

    <div class="image-card">
      <div class="image-head">
        <span>评价图片</span>
        <em>{{ images.length }}/6</em>
      </div>
      <div class="image-grid">
        <div v-for="(img, index) in images" :key="img" class="image-item">
          <img :src="img" alt="" />
          <i @click="removeImage(index)">×</i>
        </div>
        <label v-if="images.length < 6" class="image-add" :class="{ loading: imageUploading }">
          <input type="file" accept="image/*" multiple @change="onImages" />
          <van-icon name="photograph" />
          <span>{{ imageUploading ? '上传中' : '添加图片' }}</span>
        </label>
      </div>
    </div>

    <div class="anonymous">
      <span>匿名评价</span>
      <van-switch v-model="anonymous" size="20" />
    </div>

    <van-button
      class="submit"
      type="primary"
      block
      round
      :loading="submitting"
      @click="submit"
    >
      提交评价
    </van-button>

    <p class="tip">评价发布后可帮助其他同学更好地选择食堂商家</p>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getOrder, getReview, submitReview, uploadReviewImage } from '@/api'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const rating = ref(5)
const tags = ref([])
const content = ref('')
const images = ref([])
const imageUploading = ref(false)
const anonymous = ref(false)
const submitting = ref(false)

const tagOptions = ['味道很棒', '分量很足', '配送很快', '包装干净', '价格实惠', '会再来']

const ratingText = computed(() => {
  return ['', '很不满意', '不太满意', '一般般', '比较满意', '非常满意'][Math.round(rating.value)] || ''
})

function toggleTag(tag) {
  tags.value = tags.value.includes(tag)
    ? tags.value.filter((t) => t !== tag)
    : [...tags.value, tag]
}

function removeImage(index) {
  images.value.splice(index, 1)
}

async function onImages(event) {
  const files = Array.from(event.target.files || [])
  event.target.value = ''
  if (!files.length) return
  if (images.value.length + files.length > 6) {
    showToast('最多上传 6 张评价图片')
    return
  }
  imageUploading.value = true
  try {
    for (const file of files) {
      if (!file.type.startsWith('image/')) {
        showToast('只能上传图片文件')
        continue
      }
      if (file.size > 5 * 1024 * 1024) {
        showToast(`${file.name} 超过 5MB`)
        continue
      }
      const url = await uploadReviewImage(file)
      images.value.push(url)
    }
  } finally {
    imageUploading.value = false
  }
}

async function load() {
  order.value = await getOrder(route.params.orderId)
  const existing = await getReview(route.params.orderId)
  if (existing) {
    showToast('该订单已评价')
    router.replace(`/order/${route.params.orderId}`)
  }
}

async function submit() {
  if (!content.value.trim() && !tags.value.length && !images.value.length) {
    showToast('写点什么或上传图片再提交吧')
    return
  }
  submitting.value = true
  try {
    const text = [tags.value.join('、'), content.value.trim()].filter(Boolean).join('。')
    await submitReview({
      orderId: Number(route.params.orderId),
      rating: rating.value,
      content: text,
      images: images.value
    })
    showToast('评价成功，感谢反馈')
    router.replace('/orders')
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.review-page {
  padding-bottom: 30px;
  background: #f5f7f6;
}
.shop-card {
  display: flex;
  gap: 12px;
  align-items: center;
  margin: 10px 14px;
  background: #fff;
  border-radius: 14px;
  padding: 14px;
}
.shop-card img {
  width: 54px;
  height: 54px;
  border-radius: 12px;
  object-fit: cover;
}
.shop-card b {
  font-size: 14px;
}
.shop-card p {
  margin: 5px 0 0;
  font-size: 11px;
  color: var(--muted);
  line-height: 1.5;
}
.rate-card {
  margin: 10px 14px;
  background: #fff;
  border-radius: 16px;
  padding: 24px 16px;
  text-align: center;
}
.rate-title {
  font-size: 15px;
  font-weight: 700;
  margin-bottom: 16px;
}
.rate-text {
  margin: 12px 0 0;
  font-size: 12px;
  color: #e6a23c;
  font-weight: 600;
}
.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 12px 14px;
}
.tags button {
  border: 1px solid #e6eeea;
  background: #fff;
  color: #5c6b64;
  border-radius: 999px;
  padding: 7px 14px;
  font-size: 12px;
}
.tags button.active {
  border-color: #1f8a5f;
  color: #1f8a5f;
  background: #e8f5ee;
  font-weight: 700;
}
.textarea-card {
  margin: 12px 14px;
  background: #fff;
  border-radius: 14px;
  overflow: hidden;
}
.image-card {
  margin: 12px 14px;
  background: #fff;
  border-radius: 14px;
  padding: 14px;
}
.image-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-size: 13px;
  font-weight: 600;
  color: #34443c;
}
.image-head em {
  font-style: normal;
  font-size: 11px;
  font-weight: 400;
  color: #9aa8a1;
}
.image-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}
.image-item,
.image-add {
  position: relative;
  aspect-ratio: 1;
  border-radius: 10px;
  overflow: hidden;
  background: #f4f7f5;
}
.image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.image-item i {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.55);
  color: #fff;
  font-size: 14px;
  font-style: normal;
  display: grid;
  place-items: center;
}
.image-add {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  border: 1px dashed #d7e4dc;
  color: #8b9a92;
  font-size: 10px;
  cursor: pointer;
}
.image-add .van-icon {
  font-size: 22px;
}
.image-add input {
  display: none;
}
.image-add.loading {
  opacity: 0.6;
  pointer-events: none;
}
.anonymous {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 4px 20px 16px;
  font-size: 13px;
  color: #5c6b64;
}
.submit {
  margin: 0 14px;
  width: calc(100% - 28px);
  height: 46px;
  background: linear-gradient(135deg, #2f9e6e, #176b4a);
  border: none;
  font-size: 15px;
  font-weight: 700;
}
.tip {
  text-align: center;
  font-size: 10px;
  color: #a5b1ab;
  margin-top: 12px;
}
</style>

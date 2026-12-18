<template>
  <div class="page edit-page">
    <van-nav-bar :title="form.id ? '编辑地址' : '新增地址'" left-arrow :border="false" @click-left="$router.back()" />

    <div class="form-card">
      <van-field v-model="form.consignee" label="收货人" placeholder="请输入收货人姓名" />
      <van-field v-model="form.phone" label="手机号" type="tel" maxlength="11" placeholder="请输入手机号" />
      <van-field label="性别">
        <template #input>
          <van-radio-group v-model="form.sex" direction="horizontal">
            <van-radio name="1">男</van-radio>
            <van-radio name="0">女</van-radio>
          </van-radio-group>
        </template>
      </van-field>
      <van-field
        v-model="form.detail"
        label="详细地址"
        type="textarea"
        rows="2"
        maxlength="100"
        placeholder="如：东区 7 号宿舍楼 302"
      />
      <van-field label="标签">
        <template #input>
          <div class="labels">
            <button
              v-for="l in labels"
              :key="l"
              :class="{ active: form.label === l }"
              @click="form.label = form.label === l ? '' : l"
            >
              {{ l }}
            </button>
          </div>
        </template>
      </van-field>
      <van-field label="设为默认">
        <template #input>
          <van-switch v-model="isDefault" size="20" />
        </template>
      </van-field>
    </div>

    <van-button class="save" type="primary" block round :loading="saving" @click="save">
      保存地址
    </van-button>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { addAddress, getAddress, listAddress, setDefaultAddress, updateAddress } from '@/api'

const route = useRoute()
const router = useRouter()
const form = reactive({
  id: null,
  consignee: '',
  phone: '',
  sex: '1',
  detail: '',
  label: '宿舍'
})
const isDefault = ref(false)
const saving = ref(false)
const labels = ['宿舍', '教学楼', '食堂', '其他']

async function load() {
  const id = route.query.id
  if (!id) return
  const data = await getAddress(id)
  Object.assign(form, data)
  isDefault.value = data.isDefault === 1
}

async function save() {
  if (!form.consignee.trim()) return showToast('请输入收货人')
  if (!/^1\d{10}$/.test(form.phone)) return showToast('请输入正确的手机号')
  if (!form.detail.trim()) return showToast('请输入详细地址')
  saving.value = true
  try {
    if (form.id) {
      await updateAddress({ ...form })
      if (isDefault.value) await setDefaultAddress(form.id)
    } else {
      await addAddress({ ...form })
      if (isDefault.value) {
        const list = await listAddress()
        const latest = [...list].sort((a, b) => b.id - a.id)[0]
        if (latest) await setDefaultAddress(latest.id)
      }
    }
    showToast('保存成功')
    router.back()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.edit-page {
  padding-bottom: 100px;
}
.form-card {
  margin: 10px 14px;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
}
.form-card :deep(.van-cell) {
  padding: 14px 16px;
}
.labels {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.labels button {
  border: 1px solid #e6eeea;
  background: #f7faf8;
  color: #5c6b64;
  font-size: 11px;
  padding: 5px 12px;
  border-radius: 999px;
}
.labels button.active {
  border-color: #1f8a5f;
  color: #1f8a5f;
  background: #e8f5ee;
  font-weight: 700;
}
.save {
  position: fixed;
  left: 50%;
  transform: translateX(-50%);
  bottom: 20px;
  width: calc(100% - 28px);
  max-width: 452px;
  height: 46px;
  background: linear-gradient(135deg, #2f9e6e, #176b4a);
  border: none;
  font-weight: 700;
}
</style>

<template>
  <div class="page address-page">
    <van-nav-bar :title="selectMode ? '选择收货地址' : '收货地址'" left-arrow :border="false" @click-left="back" />

    <div v-if="selectMode" class="select-tip">点击地址卡片即可用于本次下单</div>

    <div class="address-list">
      <div
        v-for="a in addresses"
        :key="a.id"
        class="address-card"
        :class="{ selected: selectMode }"
        @click="onCardClick(a)"
      >
        <div class="addr-head">
          <b>{{ a.consignee }}</b>
          <span>{{ a.phone }}</span>
          <em v-if="a.isDefault === 1" class="default">默认</em>
          <em v-if="a.label" class="label">{{ a.label }}</em>
        </div>
        <p class="addr-detail">{{ a.detail }}</p>
        <div class="addr-actions" @click.stop>
          <button class="act" @click="setDefault(a)">
            <van-icon :name="a.isDefault === 1 ? 'checked' : 'circle'" />
            {{ a.isDefault === 1 ? '默认地址' : '设为默认' }}
          </button>
          <div class="right">
            <button class="act" @click="edit(a)"><van-icon name="edit" /> 编辑</button>
            <button class="act danger" @click="remove(a)"><van-icon name="delete-o" /> 删除</button>
          </div>
        </div>
      </div>

      <van-empty v-if="!addresses.length" description="还没有收货地址，添加一个吧" />
    </div>

    <div class="add-bar">
      <van-button type="primary" block round icon="plus" @click="$router.push('/address/edit')">
        新增收货地址
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { deleteAddress, listAddress, setDefaultAddress } from '@/api'

const route = useRoute()
const router = useRouter()
const addresses = ref([])
const selectMode = computed(() => route.query.select === '1')

async function load() {
  addresses.value = (await listAddress()) || []
}

function back() {
  router.back()
}

function onCardClick(address) {
  if (!selectMode.value) return
  localStorage.setItem('campus_selected_address', JSON.stringify(address.id))
  router.back()
}

async function setDefault(a) {
  if (a.isDefault === 1) return
  await setDefaultAddress(a.id)
  showToast('已设为默认地址')
  load()
}

function edit(a) {
  router.push(`/address/edit?id=${a.id}`)
}

async function remove(a) {
  await showConfirmDialog({ title: '删除地址', message: '确定删除该收货地址吗？' })
  await deleteAddress(a.id)
  showToast('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.address-page {
  padding-bottom: 100px;
}
.select-tip {
  margin: 10px 16px 0;
  font-size: 11px;
  color: #8a9791;
}
.address-list {
  padding: 10px 14px;
}
.address-card {
  background: #fff;
  border-radius: 16px;
  padding: 15px 14px;
  margin-bottom: 12px;
  box-shadow: 0 6px 18px rgba(23, 60, 45, 0.05);
  border: 1px solid transparent;
}
.address-card.selected:active {
  border-color: #1f8a5f;
}
.addr-head {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}
.addr-head span {
  color: var(--muted);
  font-size: 12px;
}
.default,
.label {
  font-style: normal;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
  background: #e8f5ee;
  color: #1f8a5f;
}
.label {
  background: #f4f1ff;
  color: #7a5cd6;
}
.addr-detail {
  margin: 9px 0 12px;
  font-size: 13px;
  line-height: 1.6;
  color: #37463f;
}
.addr-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px dashed #eef3f0;
  padding-top: 10px;
}
.addr-actions .right {
  display: flex;
  gap: 14px;
}
.act {
  border: none;
  background: transparent;
  font-size: 11px;
  color: #7a8781;
  display: flex;
  align-items: center;
  gap: 3px;
  padding: 0;
}
.act.danger {
  color: #e07b7b;
}
.add-bar {
  position: fixed;
  left: 50%;
  transform: translateX(-50%);
  bottom: 0;
  width: 100%;
  max-width: 480px;
  background: #fff;
  padding: 12px 16px calc(12px + env(safe-area-inset-bottom));
  border-top: 1px solid var(--line);
}
</style>

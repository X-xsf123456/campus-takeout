<template>
  <div class="page page-with-tab messages-page">
    <div class="head">
      <h2>消息</h2>
      <p>订单沟通、商家回复和骑手联系都在这里</p>
    </div>

    <div v-if="conversations.length" class="chat-list">
      <div
        v-for="item in conversations"
        :key="item.key"
        class="chat-card"
        @click="openChat(item)"
      >
        <div class="chat-avatar">
          <img v-if="item.avatar" :src="item.avatar" alt="" />
          <span v-else>{{ item.name.slice(0, 1) }}</span>
        </div>
        <div class="chat-main">
          <div class="chat-top">
            <b>{{ item.name }}</b>
            <div class="chat-meta">
              <em v-if="item.unread" class="chat-unread">{{ item.unread }}</em>
              <span>{{ fmtTime(item.time, true) }}</span>
            </div>
          </div>
          <p>{{ item.lastMessage }}</p>
          <span class="chat-order">订单 {{ item.orderNumber }}</span>
        </div>
        <button class="chat-delete" @click.stop="removeConversation(item)">删除</button>
      </div>
    </div>

    <van-empty v-else description="还没有订单消息" image="search">
      <van-button size="small" round plain type="primary" @click="$router.push('/orders')">
        去查看订单
      </van-button>
    </van-empty>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { deleteChatConversation, getChatList } from '@/api'
import { fmtTime } from '@/utils/format'

const router = useRouter()
const messages = ref([])

function peerOf(message) {
  const role = message.senderRole === 'USER' ? message.receiverRole : message.senderRole
  if (role === 'MERCHANT') {
    return { role, id: message.merchantId }
  }
  if (role === 'RIDER') {
    return { role, id: message.riderId }
  }
  return { role, id: message.senderRole === 'USER' ? message.receiverId : message.senderId }
}

function peerName(message, peer) {
  if (peer.role === 'MERCHANT') return message.merchantName || '商家'
  if (peer.role === 'RIDER') return message.riderName || '骑手'
  if (peer.role === 'ADMIN') return '平台客服'
  return message.userName || '同学'
}

function peerAvatar(message, peer) {
  if (peer.role === 'MERCHANT') return message.merchantLogo || ''
  if (peer.role === 'RIDER') return message.riderAvatar || ''
  if (peer.role === 'ADMIN') return message.adminAvatar || ''
  if (peer.role === 'USER') return message.userAvatar || ''
  return ''
}

function isImage(message) {
  return message?.messageType === 'IMAGE' || !!message?.image
}

const conversations = computed(() => {
  const map = new Map()
  for (const message of messages.value) {
    const peer = peerOf(message)
    const key = `${message.orderId}-${peer.role}-${peer.id}`
    const name = peerName(message, peer)
    const existing = map.get(key) || {
      key,
      orderId: message.orderId,
      orderNumber: message.orderNumber,
      peerRole: peer.role,
      peerId: peer.id,
      name,
      avatar: peerAvatar(message, peer),
      lastMessage: '',
      lastId: 0,
      time: message.createTime,
      unread: 0
    }
    if (message.receiverRole === 'USER' && !message.isRead && !message.isRecalled) {
      existing.unread += 1
    }
    if (Number(message.id) >= Number(existing.lastId)) {
      existing.lastMessage = message.isRecalled
        ? '该消息已撤回'
        : isImage(message) ? '[图片]' : message.content
      existing.lastId = message.id
      existing.time = message.createTime
      existing.name = name
      existing.avatar = peerAvatar(message, peer)
      existing.orderNumber = message.orderNumber
    }
    map.set(key, existing)
  }
  return [...map.values()].sort((a, b) => Number(b.lastId) - Number(a.lastId))
})

function openChat(item) {
  router.push({
    path: `/chat/${item.orderId}`,
    query: { peerRole: item.peerRole, peerId: item.peerId, peerName: item.name }
  })
}

async function removeConversation(item) {
  try {
    await showConfirmDialog({
      title: '删除会话',
      message: `确定删除与 ${item.name} 的当前会话吗？`
    })
  } catch (e) {
    return
  }
  await deleteChatConversation(item.orderId, item.peerRole)
  showToast('会话已删除')
  await load()
}

async function load() {
  try {
    messages.value = (await getChatList()) || []
  } catch (e) {
    /* 保留当前列表 */
  }
}

let timer = null
onMounted(() => {
  load()
  timer = setInterval(load, 1000)
})
onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.messages-page {
  background: #f5f7f6;
}
.head {
  padding: 8px 4px 16px;
}
.head h2 {
  margin: 0;
  font-size: 24px;
  color: #1b2723;
}
.head p {
  margin: 6px 0 0;
  font-size: 11px;
  color: #8c9a93;
}
.chat-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.chat-card {
  position: relative;
  display: flex;
  gap: 12px;
  padding: 14px 58px 14px 14px;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 6px 18px rgba(23, 60, 45, 0.05);
}
.chat-delete {
  position: absolute;
  right: 10px;
  bottom: 12px;
  border: none;
  border-radius: 999px;
  padding: 4px 8px;
  background: #fff4f3;
  color: #d9534f;
  font-size: 10px;
  cursor: pointer;
}
.chat-avatar {
  width: 44px;
  height: 44px;
  flex-shrink: 0;
  border-radius: 14px;
  display: grid;
  place-items: center;
  background: #e8f5ee;
  color: #1f8a5f;
  font-weight: 800;
  font-size: 17px;
  overflow: hidden;
}
.chat-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.chat-main {
  min-width: 0;
  flex: 1;
}
.chat-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}
.chat-top b {
  font-size: 14px;
  color: #1b2723;
}
.chat-top span {
  font-size: 10px;
  color: #a1aea7;
  flex-shrink: 0;
}
.chat-meta {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}
.chat-unread {
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  border-radius: 8px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #ee4d38;
  color: #fff;
  font-size: 10px;
  font-style: normal;
}
.chat-main p {
  margin: 6px 0 4px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 12px;
  color: #6c7b73;
}
.chat-order {
  font-size: 10px;
  color: #a1aea7;
}
</style>

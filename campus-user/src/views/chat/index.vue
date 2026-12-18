<template>
  <div class="chat-page">
    <van-nav-bar
      :title="peerName || '订单沟通'"
      left-arrow
      :border="false"
      @click-left="$router.back()"
    >
      <template #right>
        <span class="order-no">{{ orderNumber }}</span>
      </template>
    </van-nav-bar>

    <div ref="listRef" class="message-list">
      <div v-if="!messages.length" class="empty-tip">
        <van-icon name="chat-o" size="34" />
        <p>可以开始和{{ peerName || '对方' }}沟通订单了</p>
      </div>
      <div
        v-for="message in messages"
        :key="message.id"
        class="message-row"
        :class="{ mine: message.senderRole === 'USER' }"
        @contextmenu.prevent.stop="openMenu($event, message)"
      >
        <div class="bubble" :class="{ recalled: message.isRecalled, 'image-bubble': isImage(message) }">
          <template v-if="message.isRecalled">该消息已撤回</template>
          <img
            v-else-if="isImage(message)"
            class="chat-image"
            :src="message.image"
            alt="图片消息"
            @click.stop="previewImage(message.image)"
          />
          <template v-else>{{ message.content }}</template>
        </div>
        <span class="time">{{ fmtTime(message.createTime, true) }}</span>
      </div>
    </div>

    <div v-if="replyTo" class="reply-bar">
      <span>回复：{{ isImage(replyTo) ? '[图片]' : replyTo.content.slice(0, 30) }}</span>
      <van-icon name="cross" @click="replyTo = null" />
    </div>

    <div class="chat-input">
      <button class="image-btn" type="button" :disabled="imageSending" @click="fileInput?.click()">
        <van-icon name="photograph" />
      </button>
      <input ref="fileInput" class="file-input" type="file" accept="image/*" @change="sendImage" />
      <van-field
        v-model="content"
        :placeholder="replyTo ? '输入回复内容...' : '输入消息...'"
        maxlength="500"
        class="input"
        @keyup.enter="send"
      />
      <van-button type="primary" size="small" round :loading="sending" @click="send">
        发送
      </van-button>
    </div>

    <div
      v-if="menuVisible"
      class="context-menu"
      :style="{ left: menuX + 'px', top: menuY + 'px' }"
      @click.stop
    >
      <button @click="replyMessage(menuMessage)">回复</button>
      <template v-if="canModify(menuMessage)">
        <button @click="recallMessage(menuMessage)">撤回</button>
        <button class="danger" @click="removeMessage(menuMessage)">删除</button>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { showConfirmDialog, showImagePreview, showToast } from 'vant'
import {
  deleteChatMessage,
  getChatList,
  markChatRead,
  recallChatMessage,
  sendChat,
  uploadChatImage
} from '@/api'
import { fmtTime } from '@/utils/format'

const route = useRoute()
const orderId = Number(route.params.orderId)
const peerRole = String(route.query.peerRole || '').toUpperCase()
const peerId = Number(route.query.peerId || 0)
const peerName = computed(() => route.query.peerName || '')
const allMessages = ref([])
const content = ref('')
const sending = ref(false)
const imageSending = ref(false)
const fileInput = ref(null)
const listRef = ref(null)
const replyTo = ref(null)
const menuVisible = ref(false)
const menuX = ref(0)
const menuY = ref(0)
const menuMessage = ref(null)
let timer = null
let lastCount = 0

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

const messages = computed(() =>
  allMessages.value.filter((message) => {
    if (Number(message.orderId) !== orderId) return false
    const peer = peerOf(message)
    return peer.role === peerRole && Number(peer.id) === peerId
  })
)

const orderNumber = computed(() => messages.value[0]?.orderNumber || '')

async function load() {
  try {
    allMessages.value = (await getChatList()) || []
    if (messages.value.length !== lastCount) {
      lastCount = messages.value.length
      await nextTick()
      if (listRef.value) listRef.value.scrollTop = listRef.value.scrollHeight
    }
  } catch (e) {
    /* 保留当前消息 */
  }
}

async function send() {
  const text = content.value.trim()
  if (!text) return
  const payload = replyTo.value ? `回复：${text}` : text
  sending.value = true
  try {
    await sendChat({ orderId, receiverRole: peerRole, content: payload, messageType: 'TEXT' })
    content.value = ''
    replyTo.value = null
    await load()
  } finally {
    sending.value = false
  }
}

function isImage(message) {
  return message?.messageType === 'IMAGE' || !!message?.image
}

function previewImage(url) {
  if (url) showImagePreview([url])
}

async function sendImage(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file) return
  if (!file.type.startsWith('image/')) {
    showToast('只能发送图片')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    showToast('图片不能超过 5MB')
    return
  }
  imageSending.value = true
  try {
    const image = await uploadChatImage(file)
    await sendChat({ orderId, receiverRole: peerRole, content: '', messageType: 'IMAGE', image })
    replyTo.value = null
    await load()
  } finally {
    imageSending.value = false
  }
}

function canModify(message) {
  return message && message.senderRole === 'USER'
}

function openMenu(event, message) {
  menuMessage.value = message
  menuX.value = Math.min(event.clientX, window.innerWidth - 120)
  menuY.value = Math.min(event.clientY, window.innerHeight - 140)
  menuVisible.value = true
}

function closeMenu() {
  menuVisible.value = false
}

function replyMessage(message) {
  if (!message) return
  replyTo.value = message
  closeMenu()
  nextTick(() => {
    const input = document.querySelector('.chat-input input')
    if (input) input.focus()
  })
}

async function recallMessage(message) {
  closeMenu()
  if (!message) return
  try {
    await showConfirmDialog({ title: '撤回消息', message: '确定撤回这条消息吗？' })
  } catch (e) {
    return
  }
  await recallChatMessage(message.id)
  showToast('消息已撤回')
  await load()
}

async function removeMessage(message) {
  closeMenu()
  if (!message) return
  try {
    await showConfirmDialog({ title: '删除消息', message: '确定删除这条消息吗？' })
  } catch (e) {
    return
  }
  await deleteChatMessage(message.id)
  showToast('消息已删除')
  await load()
}

onMounted(() => {
  markChatRead(orderId, peerRole).catch(() => {})
  load()
  timer = setInterval(load, 1000)
  document.addEventListener('click', closeMenu)
})
onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
  document.removeEventListener('click', closeMenu)
})
</script>

<style scoped>
.chat-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f4f7f5;
}
.order-no {
  font-size: 9px;
  color: #9aa8a1;
  max-width: 160px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px 14px 12px;
}
.empty-tip {
  padding-top: 80px;
  text-align: center;
  color: #9aa8a1;
  font-size: 12px;
}
.empty-tip p {
  margin-top: 10px;
}
.message-row {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  margin-bottom: 14px;
}
.message-row.mine {
  align-items: flex-end;
}
.bubble {
  max-width: 78%;
  padding: 10px 13px;
  border-radius: 4px 14px 14px 14px;
  background: #fff;
  color: #26352d;
  font-size: 13px;
  line-height: 1.6;
  word-break: break-word;
}
.message-row.mine .bubble {
  background: #1f8a5f;
  color: #fff;
  border-radius: 14px 4px 14px 14px;
}
.bubble.recalled {
  color: #8c9a93;
  font-style: italic;
  background: #edf1ef;
}
.bubble.image-bubble {
  padding: 4px;
  background: transparent;
}
.message-row.mine .bubble.image-bubble {
  background: transparent;
}
.chat-image {
  display: block;
  max-width: 180px;
  max-height: 220px;
  border-radius: 10px;
  object-fit: cover;
  cursor: pointer;
}
.image-btn {
  flex: 0 0 auto;
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 50%;
  background: #eef7f2;
  color: #1f8a5f;
  font-size: 20px;
  display: grid;
  place-items: center;
  padding: 0;
}
.image-btn:disabled {
  opacity: 0.5;
}
.file-input {
  display: none;
}
.message-row.mine .bubble.recalled {
  color: #5d6d65;
  background: #e4ece7;
}
.time {
  margin-top: 4px;
  font-size: 9px;
  color: #a1aea7;
}
.chat-input {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px calc(10px + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -6px 18px rgba(23, 60, 45, 0.05);
}
.reply-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin: 0 12px;
  padding: 7px 10px;
  border-radius: 8px;
  background: #eef7f2;
  color: #5d6d65;
  font-size: 11px;
}
.reply-bar span {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.context-menu {
  position: fixed;
  z-index: 3000;
  width: 100px;
  padding: 6px;
  border-radius: 10px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(23, 60, 45, 0.18);
  border: 1px solid #e7efeb;
}
.context-menu button {
  display: block;
  width: 100%;
  border: none;
  border-radius: 6px;
  padding: 8px 10px;
  text-align: left;
  background: transparent;
  color: #3d4d45;
  font-size: 12px;
}
.context-menu button.danger {
  color: #d9534f;
}
.input {
  flex: 1;
  border-radius: 20px;
  background: #f3f7f4;
  padding: 2px 12px;
}
</style>

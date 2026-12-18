<template>
  <div class="page chat-center">
    <div class="page-head">
      <div>
        <h2>消息中心</h2>
        <p class="sub">查看用户订单消息，及时回复商家、骑手和用户。</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>

    <div class="chat-shell card">
      <aside class="conversation-list">
        <div v-if="!conversations.length" class="empty-side">暂无订单消息</div>
        <div
          v-for="item in conversations"
          :key="item.orderId"
          class="conversation"
          :class="{ active: selectedOrderId === item.orderId }"
          @click="selectConversation(item.orderId)"
        >
          <div class="conv-avatar">
            <img v-if="item.avatar" :src="item.avatar" alt="" />
            <span v-else>{{ (item.userName || '用').slice(0, 1) }}</span>
          </div>
          <div class="conv-main">
            <div class="conv-top">
              <b>{{ item.userName || '用户' }}</b>
              <div class="conv-meta">
                <em v-if="item.unread" class="conv-unread">{{ item.unread }}</em>
                <span>{{ fmtTime(item.lastTime, true) }}</span>
              </div>
            </div>
            <p>{{ item.lastMessage }}</p>
            <small>{{ item.orderNumber }}</small>
          </div>
          <button class="conv-delete" title="删除会话" @click.stop="removeConversation(item)">
            删除
          </button>
        </div>
      </aside>

      <section class="chat-panel" @click="closeMenu">
        <template v-if="selected">
          <div class="chat-head">
            <div class="chat-user">
              <div class="chat-user-avatar">
                <img v-if="selected.avatar" :src="selected.avatar" alt="" />
                <span v-else>{{ (selected.userName || '用').slice(0, 1) }}</span>
              </div>
              <div>
                <b>{{ selected.userName || '用户' }}</b>
                <span>订单 {{ selected.orderNumber }}</span>
              </div>
            </div>
            <el-tag size="small" effect="plain">{{ roleLabel(selected) }}</el-tag>
          </div>

          <div ref="messageBox" class="messages">
            <div
              v-for="m in selectedMessages"
              :key="m.id"
              class="message"
              :class="{ mine: isMine(m) }"
              @contextmenu.prevent.stop="openMenu($event, m)"
            >
              <div class="bubble" :class="{ recalled: m.isRecalled, 'image-bubble': isImage(m) }">
                <template v-if="m.isRecalled">该消息已撤回</template>
                <el-image
                  v-else-if="isImage(m)"
                  class="chat-image"
                  :src="m.image"
                  :preview-src-list="[m.image]"
                  fit="cover"
                  preview-teleported
                />
                <template v-else>{{ m.content }}</template>
              </div>
              <span>{{ senderLabel(m) }} · {{ fmtTime(m.createTime, true) }}</span>
            </div>
            <div v-if="!selectedMessages.length" class="empty-chat">还没有消息，可以主动联系用户</div>
          </div>

          <div v-if="replyTo" class="reply-bar">
            <span>回复 {{ senderLabel(replyTo) }}：{{ isImage(replyTo) ? '[图片]' : replyTo.content.slice(0, 30) }}</span>
            <el-icon @click="replyTo = null"><Close /></el-icon>
          </div>

          <div class="send-row">
            <el-button :icon="Picture" :loading="imageSending" circle @click="fileInput?.click()" />
            <input ref="fileInput" class="file-input" type="file" accept="image/*" @change="sendImage" />
            <el-input
              v-model="content"
              type="textarea"
              :rows="2"
              maxlength="500"
              show-word-limit
              :placeholder="replyTo ? '输入回复内容...' : '输入消息，回复用户...'"
              @keyup.enter.exact="send"
            />
            <el-button type="primary" :loading="sending" @click="send">发送</el-button>
          </div>
        </template>
        <div v-else class="empty-panel">
          <el-icon :size="42"><ChatDotRound /></el-icon>
          <p>选择左侧会话查看消息</p>
        </div>
      </section>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotRound, Refresh, Picture } from '@element-plus/icons-vue'
import {
  getChatList,
  sendChat,
  deleteChatMessage,
  recallChatMessage,
  deleteChatConversation,
  markChatRead,
  uploadFile
} from '@/api'
import { useUserStore } from '@/store/user'
import { fmtTime } from '@/utils/format'

const store = useUserStore()
const messages = ref([])
const selectedOrderId = ref(null)
const content = ref('')
const sending = ref(false)
const imageSending = ref(false)
const fileInput = ref(null)
const messageBox = ref(null)
const replyTo = ref(null)
const menuVisible = ref(false)
const menuX = ref(0)
const menuY = ref(0)
const menuMessage = ref(null)
let timer = null
let lastCount = 0

const conversations = computed(() => {
  const map = new Map()
  for (const message of messages.value) {
    const existing = map.get(message.orderId) || {
      orderId: message.orderId,
      orderNumber: message.orderNumber,
      userName: message.userName,
      avatar: message.userAvatar || '',
      lastMessage: '',
      lastTime: message.createTime,
      lastId: 0,
      merchantName: message.merchantName,
      riderName: message.riderName,
      unread: 0
    }
    if (isUnread(message)) {
      existing.unread += 1
    }
    if (Number(message.id) >= Number(existing.lastId)) {
      existing.lastMessage = message.isRecalled
        ? '该消息已撤回'
        : isImage(message) ? '[图片]' : message.content
      existing.lastTime = message.createTime
      existing.lastId = message.id
      existing.userName = message.userName
      existing.avatar = message.userAvatar || ''
      existing.orderNumber = message.orderNumber
      existing.merchantName = message.merchantName
      existing.riderName = message.riderName
    }
    map.set(message.orderId, existing)
  }
  return [...map.values()].sort((a, b) => Number(b.lastId) - Number(a.lastId))
})

const selected = computed(() =>
  conversations.value.find((item) => item.orderId === selectedOrderId.value) || null
)

const selectedMessages = computed(() =>
  messages.value.filter((message) => message.orderId === selectedOrderId.value)
)

function isMine(message) {
  if (store.role === 1) return message.senderRole === 'ADMIN'
  if (store.role === 2) return message.senderRole === 'MERCHANT'
  return message.senderRole === 'RIDER'
}

function isUnread(message) {
  if (message.isRecalled) return false
  if (store.role === 1) return !message.isAdminRead
  if (store.role === 2) return message.receiverRole === 'MERCHANT' && !message.isRead
  return message.receiverRole === 'RIDER' && !message.isRead
}

function senderLabel(message) {
  if (isMine(message)) return '我'
  if (message.senderRole === 'USER') return message.userName || '用户'
  if (message.senderRole === 'MERCHANT') return message.merchantName || '商家'
  if (message.senderRole === 'RIDER') return message.riderName || '骑手'
  return '平台'
}

function roleLabel(item) {
  if (item.riderName) return '配送订单'
  return item.merchantName || '订单会话'
}

function canModify(message) {
  if (!message) return false
  if (store.role === 1) return true
  if (store.role === 2) return message.senderRole === 'MERCHANT'
  if (store.role === 3) return message.senderRole === 'RIDER'
  return false
}

function openMenu(event, message) {
  menuMessage.value = message
  menuX.value = Math.min(event.clientX, window.innerWidth - 130)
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
    const input = document.querySelector('.send-row textarea')
    if (input) input.focus()
  })
}

async function removeMessage(message) {
  closeMenu()
  if (!message) return
  const confirmed = await ElMessageBox.confirm('确定删除这条消息吗？', '删除消息', { type: 'warning' })
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await deleteChatMessage(message.id)
  ElMessage.success('消息已删除')
  await load()
}

async function recallMessage(message) {
  closeMenu()
  if (!message) return
  const confirmed = await ElMessageBox.confirm('确定撤回这条消息吗？', '撤回消息', { type: 'warning' })
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await recallChatMessage(message.id)
  ElMessage.success('消息已撤回')
  await load()
}

async function removeConversation(item) {
  const confirmed = await ElMessageBox.confirm(
    `确定删除与 ${item.userName || '用户'} 的当前会话吗？`,
    '删除会话',
    { type: 'warning' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await deleteChatConversation(item.orderId)
  if (selectedOrderId.value === item.orderId) {
    selectedOrderId.value = null
    replyTo.value = null
  }
  ElMessage.success('会话已删除')
  await load()
}

async function selectConversation(orderId) {
  selectedOrderId.value = orderId
  content.value = ''
  replyTo.value = null
  closeMenu()
  await markChatRead(orderId)
  await load()
  nextTick(() => {
    if (messageBox.value) messageBox.value.scrollTop = messageBox.value.scrollHeight
  })
}

async function load() {
  try {
    messages.value = (await getChatList()) || []
    if (!conversations.value.some((item) => item.orderId === selectedOrderId.value)) {
      selectedOrderId.value = conversations.value[0]?.orderId || null
      replyTo.value = null
    }
    if (selectedMessages.value.length !== lastCount) {
      lastCount = selectedMessages.value.length
      await nextTick()
      if (messageBox.value) messageBox.value.scrollTop = messageBox.value.scrollHeight
    }
  } catch (e) {
    /* 保留当前消息 */
  }
}

async function send() {
  const text = content.value.trim()
  if (!text || !selected.value) return
  const payload = replyTo.value
    ? `回复 ${senderLabel(replyTo.value)}：${text}`
    : text
  sending.value = true
  try {
    await sendChat({ orderId: selected.value.orderId, content: payload, messageType: 'TEXT' })
    content.value = ''
    replyTo.value = null
    await load()
    ElMessage.success('已发送')
  } finally {
    sending.value = false
  }
}

function isImage(message) {
  return message?.messageType === 'IMAGE' || !!message?.image
}

async function sendImage(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file || !selected.value) return
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('只能发送图片')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片不能超过 5MB')
    return
  }
  imageSending.value = true
  try {
    const image = await uploadFile(file)
    await sendChat({
      orderId: selected.value.orderId,
      content: '',
      messageType: 'IMAGE',
      image
    })
    replyTo.value = null
    await load()
    ElMessage.success('图片已发送')
  } finally {
    imageSending.value = false
  }
}

onMounted(() => {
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
.chat-center {
  max-width: 1400px;
}
.chat-shell {
  display: grid;
  grid-template-columns: 320px 1fr;
  min-height: 560px;
  overflow: hidden;
}
.conversation-list {
  border-right: 1px solid #edf2ef;
  overflow-y: auto;
  max-height: calc(100vh - 220px);
  padding: 8px;
  background: #fbfdfc;
}
.empty-side {
  padding: 40px 12px;
  text-align: center;
  color: var(--muted);
  font-size: 12px;
}
.conversation {
  position: relative;
  width: 100%;
  display: flex;
  gap: 10px;
  text-align: left;
  border: none;
  border-radius: 12px;
  padding: 10px;
  background: transparent;
  cursor: pointer;
}
.conv-delete {
  position: absolute;
  right: 8px;
  bottom: 8px;
  display: none;
  border: none;
  background: transparent;
  color: #d9534f;
  font-size: 10px;
  cursor: pointer;
}
.conversation:hover .conv-delete {
  display: block;
}
.reply-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin: 0 18px;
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
.reply-bar .el-icon {
  cursor: pointer;
  flex-shrink: 0;
}
.context-menu {
  position: fixed;
  z-index: 3000;
  width: 110px;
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
  cursor: pointer;
}
.context-menu button:hover {
  background: #f2f8f5;
}
.context-menu button.danger {
  color: #d9534f;
}
.bubble.recalled {
  color: #9aa8a1;
  font-style: italic;
  background: #f0f3f1;
}
.message.mine .bubble.recalled {
  color: #6b7b72;
  background: #e7eeea;
}
.conversation:hover,
.conversation.active {
  background: #edf7f2;
}
.conv-avatar {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  flex-shrink: 0;
  display: grid;
  place-items: center;
  background: #e8f5ee;
  color: #1f8a5f;
  font-weight: 700;
  overflow: hidden;
}
.conv-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.conv-main {
  min-width: 0;
  flex: 1;
}
.conv-top {
  display: flex;
  justify-content: space-between;
  gap: 6px;
}
.conv-top b {
  font-size: 13px;
}
.conv-meta {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}
.conv-unread {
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
.conv-top span {
  color: #a1aea7;
  font-size: 10px;
  flex-shrink: 0;
}
.conv-main p {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  margin: 4px 0 2px;
  color: #72827b;
  font-size: 11px;
}
.conv-main small {
  color: #a1aea7;
  font-size: 10px;
}
.chat-panel {
  display: flex;
  flex-direction: column;
  min-width: 0;
}
.chat-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 16px 20px;
  border-bottom: 1px solid #edf2ef;
}
.chat-head div {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.chat-user {
  flex-direction: row !important;
  align-items: center;
  gap: 10px !important;
}
.chat-user-avatar {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  display: grid;
  place-items: center;
  overflow: hidden;
  background: #e8f5ee;
  color: #1f8a5f;
  font-weight: 700;
  flex-shrink: 0;
}
.chat-user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.chat-user > div:last-child {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.chat-head b {
  font-size: 15px;
}
.chat-head span {
  color: var(--muted);
  font-size: 11px;
}
.messages {
  flex: 1;
  overflow-y: auto;
  padding: 18px 20px;
  max-height: calc(100vh - 390px);
  background: #f8fbf9;
}
.message {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  margin-bottom: 14px;
}
.message.mine {
  align-items: flex-end;
}
.bubble {
  max-width: 70%;
  padding: 9px 12px;
  background: #fff;
  border-radius: 4px 12px 12px 12px;
  font-size: 13px;
  line-height: 1.6;
  word-break: break-word;
  box-shadow: 0 2px 8px rgba(23, 60, 45, 0.04);
}
.message.mine .bubble {
  background: #1f8a5f;
  color: #fff;
  border-radius: 12px 4px 12px 12px;
}
.bubble.image-bubble {
  padding: 4px;
  background: transparent;
  box-shadow: none;
}
.message.mine .bubble.image-bubble {
  background: transparent;
}
.chat-image {
  width: 160px;
  max-height: 220px;
  border-radius: 10px;
  cursor: pointer;
}
.file-input {
  display: none;
}
.message span {
  margin-top: 4px;
  color: #a1aea7;
  font-size: 10px;
}
.empty-chat,
.empty-panel {
  color: #a1aea7;
  text-align: center;
  padding: 60px 20px;
  font-size: 12px;
}
.empty-panel {
  margin: auto;
}
.send-row {
  display: flex;
  gap: 10px;
  align-items: flex-end;
  padding: 14px 18px;
  border-top: 1px solid #edf2ef;
  background: #fff;
}
.send-row .el-button {
  height: 54px;
}
@media (max-width: 900px) {
  .chat-shell {
    grid-template-columns: 1fr;
  }
  .conversation-list {
    max-height: 220px;
    border-right: none;
    border-bottom: 1px solid #edf2ef;
  }
}
</style>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>评价管理</h2>
        <p class="sub">查看用户评分与评价内容，及时回复并处理低分反馈，维护食堂口碑。</p>
      </div>
    </div>

    <div class="card card-pad">
      <div class="toolbar">
        <el-select v-if="isAdmin" v-model="query.merchantId" placeholder="全部商家" clearable style="width: 170px">
          <el-option v-for="m in merchants" :key="m.id" :label="m.name" :value="m.id" />
        </el-select>
        <el-select v-model="query.rating" placeholder="全部评分" clearable style="width: 130px">
          <el-option v-for="n in 5" :key="n" :label="`${n} 星`" :value="n" />
        </el-select>
        <el-select v-model="query.status" placeholder="显示状态" clearable style="width: 130px">
          <el-option label="显示中" :value="1" />
          <el-option label="已隐藏" :value="0" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="评价内容关键词" clearable style="width: 200px" @keyup.enter="search" />
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button type="danger" plain :disabled="!selection.length" @click="batchDelete">
          批量删除{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
        <div class="spacer"></div>
        <span class="muted" style="font-size: 12px">共 {{ total }} 条评价</span>
      </div>

      <div class="reply-filter">
        <button :class="{ active: query.replyStatus === null }" @click="setReplyFilter(null)">
          全部 <b>{{ stats.total || 0 }}</b>
        </button>
        <button :class="{ active: query.replyStatus === 1 }" @click="setReplyFilter(1)">
          已回复 <b>{{ stats.replied || 0 }}</b>
        </button>
        <button :class="{ active: query.replyStatus === 0 }" @click="setReplyFilter(0)">
          未回复 <b>{{ stats.unreplied || 0 }}</b>
        </button>
      </div>

      <el-table v-loading="loading" :data="records" @selection-change="selection = $event">
        <el-table-column type="selection" width="42" />
        <el-table-column label="用户" width="150">
          <template #default="{ row }">
            <div class="person">
              <img v-if="row.userAvatar" class="avatar-img" :src="row.userAvatar" alt="" @error="row.userAvatar = ''" />
              <div v-else class="avatar-fallback">{{ row.userName?.slice(0, 1) || 'U' }}</div>
              <div>
                <b>{{ row.userName }}</b>
                <div class="muted small">{{ row.orderNumber }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="150">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled size="small" />
          </template>
        </el-table-column>
        <el-table-column label="评价内容" min-width="280">
          <template #default="{ row }">
            <div class="content">{{ row.content || '用户未填写文字评价' }}</div>
            <div v-if="row.images" class="imgs">
              <img v-for="(img, i) in row.images.split(',')" :key="i" :src="img" alt="" />
            </div>
            <div v-if="row.reply" class="reply">商家回复：{{ row.reply }}</div>
            <div v-if="row.replyImages" class="reply-imgs">
              <img v-for="(img, i) in row.replyImages.split(',')" :key="i" :src="img" alt="" />
            </div>
          </template>
        </el-table-column>
        <el-table-column label="回复情况" width="100">
          <template #default="{ row }">
            <el-tag :type="row.reply || row.replyImages ? 'success' : 'warning'" effect="light" round size="small">
              {{ row.reply || row.replyImages ? '已回复' : '未回复' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="merchantName" label="商家" width="150" />
        <el-table-column label="评价时间" width="150">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="显示" width="90">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="toggle(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openReply(row)">回复</el-button>
            <el-button link type="danger" @click="removeReview(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="justify-content: flex-end; margin-top: 14px"
        @current-change="load"
      />
    </div>

    <el-dialog v-model="dialog" title="回复评价" width="520px">
      <div v-if="current" class="quote">
        <el-rate :model-value="current.rating" disabled size="small" />
        <p>{{ current.content }}</p>
        <div v-if="current.images" class="quote-imgs">
          <img v-for="(img, i) in current.images.split(',')" :key="i" :src="img" alt="" />
        </div>
      </div>
      <el-input v-model="replyText" type="textarea" :rows="4" maxlength="200" show-word-limit placeholder="请输入回复内容" />
      <div class="reply-image-head">
        <span>回复图片</span>
        <em>{{ replyImages.length }}/6</em>
      </div>
      <div class="reply-image-grid">
        <div v-for="(img, index) in replyImages" :key="img" class="reply-image-item">
          <img :src="img" alt="" />
          <i @click="removeReplyImage(index)">×</i>
        </div>
        <label v-if="replyImages.length < 6" class="reply-image-add" :class="{ loading: replyUploading }">
          <input type="file" accept="image/*" multiple @change="onReplyImages" />
          <span>{{ replyUploading ? '上传中' : '+ 图片' }}</span>
        </label>
      </div>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="replyUploading" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { pageReviews, getReviewStats, replyReview, updateReviewStatus, deleteReview, listMerchants, uploadFile } from '@/api'
import { useUserStore } from '@/store/user'
import { fmtTime } from '@/utils/format'

const store = useUserStore()
const isAdmin = computed(() => store.role === 1)

const loading = ref(false)
const records = ref([])
const total = ref(0)
const selection = ref([])
const merchants = ref([])
const stats = ref({ total: 0, unreplied: 0, replied: 0 })
const query = reactive({ page: 1, pageSize: 8, merchantId: null, rating: null, status: null, replyStatus: 0, keyword: '' })
const dialog = ref(false)
const current = ref(null)
const replyText = ref('')
const replyImages = ref([])
const replyUploading = ref(false)

async function load(silent = false) {
  if (!silent) loading.value = true
  try {
    const data = await pageReviews({ ...query })
    records.value = data.records || []
    total.value = data.total || 0
  } finally {
    if (!silent) loading.value = false
  }
}

let pollTimer = null

async function poll() {
  if (selection.value.length) return
  try {
    await load(true)
  } catch (e) {
    /* 轮询失败保持当前列表 */
  }
}

async function loadStats() {
  try {
    stats.value = (await getReviewStats()) || { total: 0, unreplied: 0, replied: 0 }
  } catch (e) {
    /* ignore */
  }
}

function setReplyFilter(value) {
  query.replyStatus = value
  query.page = 1
  load()
}

function search() {
  query.page = 1
  load()
}

function reset() {
  Object.assign(query, { page: 1, merchantId: null, rating: null, status: null, replyStatus: 0, keyword: '' })
  load()
}

function openReply(row) {
  current.value = row
  replyText.value = row.reply || ''
  replyImages.value = row.replyImages ? row.replyImages.split(',') : []
  dialog.value = true
}

function removeReplyImage(index) {
  replyImages.value.splice(index, 1)
}

async function onReplyImages(event) {
  const files = Array.from(event.target.files || [])
  event.target.value = ''
  if (!files.length) return
  if (replyImages.value.length + files.length > 6) {
    ElMessage.warning('最多上传 6 张回复图片')
    return
  }
  replyUploading.value = true
  try {
    for (const file of files) {
      if (!file.type.startsWith('image/')) {
        ElMessage.warning('只能上传图片文件')
        continue
      }
      if (file.size > 5 * 1024 * 1024) {
        ElMessage.warning(`${file.name} 超过 5MB`)
        continue
      }
      const url = await uploadFile(file)
      replyImages.value.push(url)
    }
  } finally {
    replyUploading.value = false
  }
}

async function submitReply() {
  if (!replyText.value.trim() && !replyImages.value.length) {
    ElMessage.warning('请输入回复内容或上传图片')
    return
  }
  await replyReview({ id: current.value.id, reply: replyText.value, images: replyImages.value })
  ElMessage.success('回复成功')
  dialog.value = false
  await loadStats()
  load()
}

async function batchDelete() {
  const count = selection.value.length
  const confirmed = await ElMessageBox.confirm(
    `确定删除选中的 ${count} 条评价吗？删除后无法恢复。`,
    '批量删除',
    { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  for (const row of selection.value) {
    await deleteReview(row.id)
  }
  ElMessage.success(`已删除 ${count} 条评价`)
  selection.value = []
  await loadStats()
  load()
}

async function removeReview(row) {
  const confirmed = await ElMessageBox.confirm(
    '删除后该评价将从列表和订单评价中移除，确定删除吗？',
    '删除评价',
    { type: 'warning' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await deleteReview(row.id)
  ElMessage.success('评价已删除')
  await loadStats()
  await load()
}

async function toggle(row) {
  try {
    await updateReviewStatus(row.id, row.status)
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
  }
}

onMounted(async () => {
  load()
  loadStats()
  if (isAdmin.value) merchants.value = (await listMerchants()) || []
  pollTimer = setInterval(poll, 1000)
})

onBeforeUnmount(() => {
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped>
.person {
  display: flex;
  align-items: center;
  gap: 10px;
}
.small {
  font-size: 11px;
  line-height: 1.5;
}
.content {
  font-size: 13px;
  line-height: 1.7;
  color: #34443c;
}
.imgs {
  display: flex;
  gap: 6px;
  margin-top: 6px;
}
.imgs img {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  object-fit: cover;
}
.reply {
  margin-top: 6px;
  background: #f2f9f5;
  border-radius: 8px;
  padding: 6px 10px;
  font-size: 12px;
  color: #2f6b4f;
}
.reply-imgs,
.quote-imgs {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 6px;
}
.reply-imgs img,
.quote-imgs img {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  object-fit: cover;
}
.reply-image-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 12px 0 8px;
  font-size: 13px;
  color: #46564e;
}
.reply-image-head em {
  font-style: normal;
  font-size: 11px;
  color: #9aa8a1;
}
.reply-image-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.reply-image-item,
.reply-image-add {
  position: relative;
  width: 72px;
  height: 72px;
  border-radius: 9px;
  overflow: hidden;
  background: #f4f7f5;
}
.reply-image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.reply-image-item i {
  position: absolute;
  top: 2px;
  right: 2px;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.55);
  color: #fff;
  font-size: 13px;
  font-style: normal;
  display: grid;
  place-items: center;
  cursor: pointer;
}
.reply-image-add {
  display: grid;
  place-items: center;
  border: 1px dashed #d7e4dc;
  color: #8b9a92;
  font-size: 11px;
  cursor: pointer;
}
.reply-image-add input {
  display: none;
}
.reply-image-add.loading {
  opacity: 0.6;
  pointer-events: none;
}
.quote {
  background: #f7faf8;
  border-radius: 10px;
  padding: 12px 14px;
  margin-bottom: 14px;
}
.quote p {
  margin: 8px 0 0;
  font-size: 13px;
  color: #46564e;
}
.reply-filter {
  display: flex;
  gap: 8px;
  margin: 2px 0 12px;
}
.reply-filter button {
  border: 1px solid #e5eeea;
  background: #fff;
  color: #5d6d65;
  border-radius: 999px;
  padding: 6px 14px;
  font-size: 12px;
  cursor: pointer;
}
.reply-filter button.active {
  border-color: #2f9e6e;
  background: #ecf8f1;
  color: #1f8a5f;
  font-weight: 700;
}
.reply-filter b {
  margin-left: 4px;
  font-size: 12px;
}
</style>

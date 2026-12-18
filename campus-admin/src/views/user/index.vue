<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>用户管理</h2>
        <p class="sub">查看校园注册用户、学院信息与账号状态，禁用后无法下单。</p>
      </div>
      <div class="muted" style="font-size: 12px">共 {{ total }} 位用户</div>
    </div>

    <div class="card card-pad">
      <div class="toolbar">
        <el-input v-model="query.name" placeholder="昵称" clearable style="width: 180px" @keyup.enter="search" />
        <el-input v-model="query.phone" placeholder="手机号" clearable style="width: 180px" @keyup.enter="search" />
        <el-select v-model="query.status" placeholder="账号状态" clearable style="width: 140px">
          <el-option label="正常" :value="1" />
          <el-option label="已禁用" :value="0" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button
          :type="batchAllDisabled ? 'success' : 'danger'"
          plain
          :disabled="!selection.length"
          @click="batchToggleStatus"
        >
          {{ batchAllDisabled ? '批量开启' : '批量禁用' }}{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
        <el-button type="danger" plain :disabled="!selection.length" @click="batchDelete">
          批量删除{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
      </div>

      <el-table v-loading="loading" :data="records" @selection-change="selection = $event">
        <el-table-column type="selection" width="42" />
        <el-table-column label="用户" min-width="180">
          <template #default="{ row }">
            <div class="person">
              <img v-if="row.avatar" class="avatar-img" :src="row.avatar" alt="" @error="row.avatar = ''" />
              <div v-else class="avatar-fallback">{{ row.name?.slice(0, 1) || 'U' }}</div>
              <div>
                <b>{{ row.name }}</b>
                <div class="muted small">{{ row.phone }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="school" label="学校" min-width="140" />
        <el-table-column prop="college" label="学院" min-width="150" />
        <el-table-column label="性别" width="80">
          <template #default="{ row }">{{ row.sex === '1' ? '男' : row.sex === '0' ? '女' : '-' }}</template>
        </el-table-column>
        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="toggle(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="danger" @click="deleteOne(row)">删除</el-button>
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
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { pageUsers, updateUserStatus, deleteUser, deleteUsers } from '@/api'
import { fmtTime } from '@/utils/format'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const selection = ref([])
const batchAllDisabled = computed(
  () => selection.value.length > 0 && selection.value.every((row) => Number(row.status) === 0)
)
const query = reactive({ page: 1, pageSize: 10, name: '', phone: '', status: null })

async function load(silent = false) {
  if (!silent) loading.value = true
  try {
    const data = await pageUsers({ ...query })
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

function search() {
  query.page = 1
  load()
}

function reset() {
  query.name = ''
  query.phone = ''
  query.status = null
  search()
}

async function toggle(row) {
  try {
    await updateUserStatus(row.id, row.status)
    ElMessage.success(row.status === 1 ? '账号已启用' : '账号已禁用')
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
  }
}

async function batchToggleStatus() {
  const count = selection.value.length
  const enable = batchAllDisabled.value
  const targetStatus = enable ? 1 : 0
  const action = enable ? '开启' : '禁用'
  const confirmed = await ElMessageBox.confirm(
    enable
      ? `确定开启选中的 ${count} 个用户吗？开启后这些用户可以正常登录和下单。`
      : `确定禁用选中的 ${count} 个用户吗？禁用后这些用户无法登录和下单。`,
    enable ? '批量开启' : '批量禁用',
    { type: 'warning', confirmButtonText: `确认${action}`, cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  for (const row of selection.value) {
    await updateUserStatus(row.id, targetStatus)
  }
  ElMessage.success(`已${action} ${count} 个用户`)
  selection.value = []
  load()
}

async function deleteOne(row) {
  const confirmed = await ElMessageBox.confirm(
    `确定删除用户「${row.name || row.phone}」吗？删除后该用户无法登录，历史订单仍会保留。`,
    '删除用户',
    { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await deleteUser(row.id)
  ElMessage.success('用户已删除')
  selection.value = []
  load()
}

async function batchDelete() {
  const count = selection.value.length
  const confirmed = await ElMessageBox.confirm(
    `确定删除选中的 ${count} 个用户吗？删除后这些用户无法登录，历史订单仍会保留。`,
    '批量删除',
    { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await deleteUsers(selection.value.map((row) => row.id))
  ElMessage.success(`已删除 ${count} 个用户`)
  selection.value = []
  load()
}

onMounted(() => {
  load()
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
  font-size: 12px;
}
</style>

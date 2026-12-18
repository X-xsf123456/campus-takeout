<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>员工管理</h2>
        <p class="sub">管理管理员、商家账号与配送员，控制不同角色的数据范围。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增员工</el-button>
    </div>

    <div class="card card-pad">
      <div class="toolbar">
        <el-input v-model="query.name" placeholder="姓名 / 账号" clearable style="width: 200px" @keyup.enter="search" />
        <el-select v-model="query.role" placeholder="全部角色" clearable style="width: 140px">
          <el-option label="管理员" :value="1" />
          <el-option label="商家" :value="2" />
          <el-option label="配送员" :value="3" />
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
        <div class="spacer"></div>
        <span class="muted" style="font-size: 12px">共 {{ total }} 个账号</span>
      </div>

      <el-table
        v-loading="loading"
        :data="records"
        @selection-change="selection = $event"
      >
        <el-table-column
          type="selection"
          width="42"
          :selectable="row => String(row.id) !== String(store.user?.id || '')"
        />
        <el-table-column label="员工" min-width="180">
          <template #default="{ row }">
            <div class="person">
              <img v-if="row.avatar" class="avatar-img" :src="row.avatar" alt="" @error="row.avatar = ''" />
              <div v-else class="avatar-fallback">{{ row.name?.slice(0, 1) }}</div>
              <div>
                <b>{{ row.name }}</b>
                <div class="muted small">@{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="110">
          <template #default="{ row }">
            <el-tag :type="roleType(row.role)" effect="light" round size="small">{{ ROLE_MAP[row.role] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="所属商家" min-width="150">
          <template #default="{ row }">{{ row.merchantName || '—' }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @click.stop
              @change="toggleStatus(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="150">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click.stop="openEdit(row)">编辑</el-button>
            <el-button link type="warning" @click.stop="changePassword(row)">修改密码</el-button>
            <el-button link type="warning" @click.stop="resetPassword(row)">重置</el-button>
            <el-button
              v-if="String(row.id) !== String(store.user?.id || '')"
              link
              type="danger"
              @click.stop="deleteOne(row)"
            >删除</el-button>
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑员工' : '新增员工'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <div class="form-grid">
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" placeholder="登录账号，可修改" />
          </el-form-item>
          <el-form-item label="姓名" prop="name">
            <el-input v-model="form.name" placeholder="真实姓名" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="11 位手机号" />
          </el-form-item>
          <el-form-item label="性别">
            <el-radio-group v-model="form.sex">
              <el-radio value="1">男</el-radio>
              <el-radio value="0">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="角色" prop="role">
            <el-select v-model="form.role" style="width: 100%" @change="onRoleChange">
              <el-option label="管理员" :value="1" />
              <el-option label="商家" :value="2" />
              <el-option label="配送员" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="form.role === 2" label="所属商家" prop="merchantId">
            <el-select v-model="form.merchantId" placeholder="选择商家" style="width: 100%">
              <el-option v-for="m in merchants" :key="m.id" :label="m.name" :value="m.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="身份证号" class="full">
            <el-input v-model="form.idNumber" placeholder="选填" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="passwordDialog"
      title="修改密码"
      width="420px"
      align-center
      @opened="passwordFormRef?.clearValidate()"
    >
      <div class="pwd-target">为「{{ passwordTarget?.name }}」设置新登录密码</div>
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules">
        <el-form-item prop="password">
          <el-input
            v-model="passwordForm.password"
            :type="passwordVisible ? 'text' : 'password'"
            placeholder="请输入 6-20 位新密码"
            @keyup.enter="savePassword"
          >
            <template #suffix>
              <el-icon class="pwd-eye" @click="passwordVisible = !passwordVisible">
                <View v-if="!passwordVisible" />
                <Hide v-else />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialog = false">取消</el-button>
        <el-button type="primary" :loading="passwordSaving" @click="savePassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, View, Hide } from '@element-plus/icons-vue'
import {
  pageEmployees,
  saveEmployee,
  updateEmployee,
  updateEmployeeStatus,
  updateEmployeePassword,
  resetEmployeePassword,
  deleteEmployee,
  deleteEmployees,
  listMerchants
} from '@/api'
import { useUserStore } from '@/store/user'
import { ROLE_MAP, fmtTime } from '@/utils/format'

const store = useUserStore()

const loading = ref(false)
const saving = ref(false)
const records = ref([])
const total = ref(0)
const selection = ref([])
const batchAllDisabled = computed(
  () => selection.value.length > 0 && selection.value.every((row) => Number(row.status) === 0)
)
const merchants = ref([])
const query = reactive({ page: 1, pageSize: 8, name: '', role: null })

const dialog = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  username: '',
  name: '',
  phone: '',
  sex: '1',
  idNumber: '',
  role: 1,
  merchantId: null
})
const rules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_]{3,20}$/, message: '账号需为 3-20 位字母、数字或下划线', trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const passwordDialog = ref(false)
const passwordTarget = ref(null)
const passwordFormRef = ref()
const passwordSaving = ref(false)
const passwordVisible = ref(false)
const passwordForm = reactive({ password: '' })
const passwordRules = {
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需为 6-20 位', trigger: 'blur' }
  ]
}

function roleType(role) {
  return { 1: 'danger', 2: 'success', 3: 'primary' }[role] || 'info'
}

async function load(silent = false) {
  if (!silent) loading.value = true
  try {
    const data = await pageEmployees({ ...query })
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

function openCreate() {
  Object.assign(form, {
    id: null,
    username: '',
    name: '',
    phone: '',
    sex: '1',
    idNumber: '',
    role: 1,
    merchantId: null
  })
  dialog.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    username: row.username,
    name: row.name,
    phone: row.phone,
    sex: row.sex || '1',
    idNumber: row.idNumber,
    role: row.role,
    merchantId: row.merchantId
  })
  dialog.value = true
}

function onRoleChange(role) {
  if (role !== 2) form.merchantId = null
}

async function toggleStatus(row) {
  try {
    await updateEmployeeStatus(row.id, row.status)
    ElMessage.success('状态已更新')
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
  }
}

function changePassword(row) {
  passwordTarget.value = row
  passwordForm.password = ''
  passwordVisible.value = false
  passwordDialog.value = true
}

async function savePassword() {
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    passwordSaving.value = true
    try {
      await updateEmployeePassword(passwordTarget.value.id, passwordForm.password)
      ElMessage.success(`「${passwordTarget.value.name}」的密码已修改`)
      passwordDialog.value = false
    } finally {
      passwordSaving.value = false
    }
  })
}

async function batchToggleStatus() {
  const count = selection.value.length
  const enable = batchAllDisabled.value
  const targetStatus = enable ? 1 : 0
  const action = enable ? '开启' : '禁用'
  const confirmed = await ElMessageBox.confirm(
    enable
      ? `确定开启选中的 ${count} 个员工账号吗？开启后这些账号可以正常登录管理端。`
      : `确定禁用选中的 ${count} 个员工账号吗？禁用后这些账号无法登录管理端。`,
    enable ? '批量开启' : '批量禁用',
    { type: 'warning', confirmButtonText: `确认${action}`, cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  for (const row of selection.value) {
    await updateEmployeeStatus(row.id, targetStatus)
  }
  ElMessage.success(`已${action} ${count} 个员工账号`)
  selection.value = []
  load()
}

async function deleteOne(row) {
  if (String(row.id) === String(store.user?.id || '')) {
    ElMessage.warning('不能删除当前登录账号')
    return
  }
  const confirmed = await ElMessageBox.confirm(
    `确定删除员工「${row.name}」吗？删除后该账号无法登录，历史订单和聊天记录仍会保留。`,
    '删除员工',
    { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await deleteEmployee(row.id)
  ElMessage.success('员工已删除')
  selection.value = []
  load()
}

async function batchDelete() {
  const count = selection.value.length
  const confirmed = await ElMessageBox.confirm(
    `确定删除选中的 ${count} 个员工吗？删除后这些账号无法登录，历史数据仍会保留。`,
    '批量删除',
    { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await deleteEmployees(selection.value.map((row) => row.id))
  ElMessage.success(`已删除 ${count} 个员工`)
  selection.value = []
  load()
}

async function resetPassword(row) {
  const confirmed = await ElMessageBox.confirm(
    `确定将「${row.name}」的密码重置为 123456 吗？重置后需使用 123456 重新登录。`,
    '重置密码',
    { type: 'warning', confirmButtonText: '确认重置', cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await resetEmployeePassword(row.id)
  ElMessage.success(`「${row.name}」的密码已重置为 123456`)
}

async function save() {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.role === 2 && !form.merchantId) {
      ElMessage.warning('商家角色必须选择所属商家')
      return
    }
    saving.value = true
    try {
      if (form.id) {
        await updateEmployee({ ...form })
      } else {
        await saveEmployee({ ...form })
      }
      ElMessage.success('保存成功')
      dialog.value = false
      load()
    } finally {
      saving.value = false
    }
  })
}

onMounted(async () => {
  load()
  merchants.value = (await listMerchants()) || []
  pollTimer = setInterval(poll, 1000)
})

onBeforeUnmount(() => {
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped>
.pwd-target {
  margin-bottom: 14px;
  color: #5f6f68;
  font-size: 14px;
}
.pwd-eye {
  cursor: pointer;
  color: #7d8c85;
}
.person {
  display: flex;
  align-items: center;
  gap: 10px;
}
.small {
  font-size: 12px;
}
</style>

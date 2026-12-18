<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>商家管理</h2>
        <p class="sub">维护校园食堂档口信息、营业状态、配送费与起送价。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增商家</el-button>
    </div>

    <div class="card card-pad">
      <div class="toolbar">
        <el-input v-model="query.name" placeholder="搜索商家名称" clearable style="width: 220px" @keyup.enter="search" />
        <el-select v-model="query.status" placeholder="营业状态" clearable style="width: 140px">
          <el-option label="营业中" :value="1" />
          <el-option label="休息中" :value="0" />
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
        <span class="muted" style="font-size: 12px">共 {{ total }} 家商家</span>
      </div>

      <el-table v-loading="loading" :data="records" @selection-change="selection = $event">
        <el-table-column type="selection" width="42" />
        <el-table-column label="商家" min-width="240">
          <template #default="{ row }">
            <div class="merchant-cell">
              <img class="logo" :src="row.logo || '/favicon.svg'" alt="" />
              <div>
                <b>{{ row.name }}</b>
                <div class="muted small">{{ row.address }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="联系电话" width="140" prop="phone" />
        <el-table-column label="营业时间" width="140" prop="businessHours" />
        <el-table-column label="配送/起送" width="130">
          <template #default="{ row }">
            <span>¥{{ money(row.deliveryFee) }}</span>
            <span class="muted"> / ¥{{ money(row.minAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="90">
          <template #default="{ row }">
            <span class="rating">★ {{ row.rating || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="近30天单量" width="110">
          <template #default="{ row }">{{ row.monthSales || 0 }}</template>
        </el-table-column>
        <el-table-column label="营业状态" width="120">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="toggleStatus(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="success" @click="openEmployees(row)">账号</el-button>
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑商家' : '新增商家'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <div class="form-grid">
          <el-form-item label="商家名称" prop="name">
            <el-input v-model="form.name" placeholder="如：一食堂·麻辣香锅" />
          </el-form-item>
          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="form.phone" placeholder="027-88010001" />
          </el-form-item>
          <el-form-item label="地址" prop="address">
            <el-input v-model="form.address" placeholder="第一食堂二楼 12 号窗口" />
          </el-form-item>
          <el-form-item label="营业时间" prop="businessHours">
            <el-input v-model="form.businessHours" placeholder="10:00-21:00" />
          </el-form-item>
          <el-form-item label="配送费">
            <el-input-number v-model="form.deliveryFee" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="起送价">
            <el-input-number v-model="form.minAmount" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="排序">
            <el-input-number v-model="form.sort" :min="0" style="width: 100%" />
          </el-form-item>
          <el-form-item label="营业状态">
            <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="营业" inactive-text="休息" />
          </el-form-item>
          <el-form-item label="商家 Logo" class="full">
            <div class="upload-row">
              <img class="preview" :src="form.logo || '/favicon.svg'" alt="" />
              <el-upload :show-file-list="false" :http-request="doUpload" accept="image/*">
                <el-button :icon="Upload">上传图片</el-button>
              </el-upload>
              <el-input v-model="form.logo" placeholder="或直接填写图片地址" style="flex: 1" />
            </div>
          </el-form-item>
          <el-form-item label="商家简介" class="full">
            <el-input v-model="form.description" type="textarea" :rows="3" maxlength="200" show-word-limit />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="employeeDialog" title="商家账号" width="560px">
      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 14px">
        商家账号在「员工管理」中创建，角色选择「商家」并绑定当前商家；默认密码 123456。
      </el-alert>
      <el-empty description="请前往员工管理为商家创建账号" :image-size="90" />
      <template #footer>
        <el-button type="primary" @click="$router.push('/employees')">前往员工管理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Upload } from '@element-plus/icons-vue'
import {
  pageMerchants,
  saveMerchant,
  updateMerchant,
  updateMerchantStatus,
  deleteMerchant,
  deleteMerchants,
  uploadFile
} from '@/api'
import { money } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const records = ref([])
const total = ref(0)
const selection = ref([])
const batchAllDisabled = computed(
  () => selection.value.length > 0 && selection.value.every((row) => Number(row.status) === 0)
)
const query = reactive({ page: 1, pageSize: 8, name: '', status: null })

const dialog = ref(false)
const employeeDialog = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  name: '',
  logo: '',
  description: '',
  address: '',
  phone: '',
  businessHours: '',
  deliveryFee: 2,
  minAmount: 10,
  sort: 0,
  status: 1
})
const rules = {
  name: [{ required: true, message: '请输入商家名称', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const data = await pageMerchants({ ...query })
    records.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function reset() {
  query.name = ''
  query.status = null
  search()
}

async function batchToggleStatus() {
  const count = selection.value.length
  const enable = batchAllDisabled.value
  const targetStatus = enable ? 1 : 0
  const action = enable ? '开启' : '禁用'
  const confirmed = await ElMessageBox.confirm(
    enable
      ? `确定开启选中的 ${count} 个商家吗？开启后商家恢复营业。`
      : `确定禁用选中的 ${count} 个商家吗？禁用后该商家及菜品将停止营业。`,
    enable ? '批量开启' : '批量禁用',
    { type: 'warning', confirmButtonText: `确认${action}`, cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  for (const row of selection.value) {
    await updateMerchantStatus(row.id, targetStatus)
  }
  ElMessage.success(`已${action} ${count} 个商家`)
  selection.value = []
  load()
}

async function deleteOne(row) {
  const confirmed = await ElMessageBox.confirm(
    `确定删除商家「${row.name}」吗？删除后该商家无法登录，历史订单仍会保留。`,
    '删除商家',
    { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await deleteMerchant(row.id)
  ElMessage.success('商家已删除')
  selection.value = []
  load()
}

async function batchDelete() {
  const count = selection.value.length
  const confirmed = await ElMessageBox.confirm(
    `确定删除选中的 ${count} 个商家吗？删除后这些商家无法登录，历史订单仍会保留。`,
    '批量删除',
    { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await deleteMerchants(selection.value.map((row) => row.id))
  ElMessage.success(`已删除 ${count} 个商家`)
  selection.value = []
  load()
}

function openCreate() {
  Object.assign(form, {
    id: null,
    name: '',
    logo: '',
    description: '',
    address: '',
    phone: '',
    businessHours: '09:00-21:00',
    deliveryFee: 2,
    minAmount: 10,
    sort: records.value.length + 1,
    status: 1
  })
  dialog.value = true
}

function openEdit(row) {
  Object.assign(form, row)
  dialog.value = true
}

async function toggleStatus(row) {
  try {
    await updateMerchantStatus(row.id, row.status)
    ElMessage.success(row.status === 1 ? '商家已开始营业' : '商家已休息')
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
  }
}

async function doUpload({ file }) {
  form.logo = await uploadFile(file)
  ElMessage.success('上传成功')
}

async function save() {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      if (form.id) {
        await updateMerchant({ ...form })
      } else {
        await saveMerchant({ ...form })
      }
      ElMessage.success('保存成功')
      dialog.value = false
      load()
    } finally {
      saving.value = false
    }
  })
}

function openEmployees() {
  employeeDialog.value = true
}

onMounted(load)
</script>

<style scoped>
.merchant-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}
.logo {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  object-fit: cover;
  background: #f3f7f5;
}
.small {
  font-size: 12px;
}
.rating {
  color: #e6a23c;
  font-weight: 600;
}
.upload-row {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}
.preview {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  object-fit: cover;
  border: 1px solid var(--line);
}
</style>

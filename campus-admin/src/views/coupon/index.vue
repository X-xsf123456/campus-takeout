<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>优惠券管理</h2>
        <p class="sub">创建满减券与折扣券，用户领取后下单自动抵扣，支持全场或指定商家。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">创建优惠券</el-button>
    </div>

    <div class="card card-pad">
      <div class="toolbar">
        <el-input v-model="query.name" placeholder="券名称" clearable style="width: 180px" @keyup.enter="search" />
        <el-select v-model="query.type" placeholder="券类型" clearable style="width: 130px">
          <el-option label="满减券" :value="1" />
          <el-option label="折扣券" :value="2" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
          <el-option label="启用" :value="1" />
          <el-option label="停用" :value="0" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button
          :type="batchAllDisabled ? 'success' : 'danger'"
          plain
          :disabled="!selection.length"
          @click="batchToggleStatus"
        >
          {{ batchAllDisabled ? '批量启用' : '批量停用' }}{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
        <el-button type="danger" plain :disabled="!selection.length" @click="batchDelete">
          批量删除{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
        <div class="spacer"></div>
        <span class="muted" style="font-size: 12px">共 {{ total }} 张券</span>
      </div>

      <el-table v-loading="loading" :data="records" @selection-change="selection = $event">
        <el-table-column type="selection" width="42" />
        <el-table-column label="优惠券" min-width="240">
          <template #default="{ row }">
            <div class="coupon-cell">
              <div class="coupon-badge" :class="row.type === 2 ? 'discount' : ''">
                <b v-if="row.type === 1">¥{{ money(row.amount) }}</b>
                <b v-else>{{ (Number(row.amount) * 10).toFixed(1) }}折</b>
                <span>{{ row.type === 1 ? '满减' : '折扣' }}</span>
              </div>
              <div>
                <b>{{ row.name }}</b>
                <div class="muted small">
                  {{ row.merchantName ? '限 ' + row.merchantName : '全场通用' }} · 满 {{ money(row.minAmount) }} 可用
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="发行 / 领取" width="180">
          <template #default="{ row }">
            <el-progress
              :percentage="Math.min(100, Math.round((row.received / Math.max(1, row.total)) * 100))"
              :stroke-width="6"
              :show-text="false"
              color="#2f9e6e"
            />
            <span class="muted small">{{ row.received }} / {{ row.total }}</span>
          </template>
        </el-table-column>
        <el-table-column label="有效期" width="190">
          <template #default="{ row }">
            <div class="small">{{ (row.startTime || '').slice(0, 10) }}</div>
            <div class="muted small">至 {{ (row.endTime || '').slice(0, 10) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="限领" width="80">
          <template #default="{ row }">每人 {{ row.perLimit }} 张</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="toggle(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="success" @click="openStats(row)">领取统计</el-button>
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑优惠券' : '创建优惠券'" width="640px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <div class="form-grid">
          <el-form-item label="券名称" prop="name" class="full">
            <el-input v-model="form.name" placeholder="如：新人立减 5 元" />
          </el-form-item>
          <el-form-item label="券类型" prop="type">
            <el-radio-group v-model="form.type">
              <el-radio :value="1">满减券</el-radio>
              <el-radio :value="2">折扣券</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item :label="form.type === 1 ? '减免金额' : '折扣率'" prop="amount">
            <el-input-number
              v-model="form.amount"
              :min="form.type === 1 ? 0.01 : 0.01"
              :max="form.type === 2 ? 0.99 : 999"
              :precision="2"
              :step="form.type === 2 ? 0.05 : 1"
              style="width: 100%"
              @change="syncNameAmount"
            />
            <div class="muted small" v-if="form.type === 2">0.9 表示 9 折，最高优惠 15 元</div>
          </el-form-item>
          <el-form-item label="使用门槛">
            <el-input-number v-model="form.minAmount" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="发行总量">
            <el-input-number v-model="form.total" :min="1" style="width: 100%" />
          </el-form-item>
          <el-form-item label="每人限领">
            <el-input-number v-model="form.perLimit" :min="1" style="width: 100%" />
          </el-form-item>
          <el-form-item label="限定商家">
            <el-select v-model="form.merchantId" placeholder="全场通用" clearable style="width: 100%">
              <el-option v-for="m in merchants" :key="m.id" :label="m.name" :value="m.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="有效期" prop="timeRange" class="full">
            <el-date-picker
              v-model="timeRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="使用说明" class="full">
            <el-input v-model="form.description" type="textarea" :rows="2" maxlength="150" show-word-limit />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="statsDialog" title="优惠券领取统计" width="380px">
      <div class="stats-box">
        <div class="stats-item">
          <span>已领取</span>
          <b>{{ stats.received || 0 }}</b>
        </div>
        <div class="stats-item">
          <span>已使用</span>
          <b>{{ stats.used || 0 }}</b>
        </div>
        <div class="stats-item">
          <span>使用率</span>
          <b>{{ stats.received ? Math.round((stats.used / stats.received) * 100) : 0 }}%</b>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import {
  pageCoupons,
  saveCoupon,
  updateCoupon,
  updateCouponStatus,
  deleteCoupons,
  getCouponStats,
  listMerchants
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
const merchants = ref([])
const query = reactive({ page: 1, pageSize: 8, name: '', type: null, status: null })
const dialog = ref(false)
const statsDialog = ref(false)
const stats = ref({})
const timeRange = ref([])
const formRef = ref()
const form = reactive({
  id: null,
  name: '',
  type: 1,
  amount: 5,
  minAmount: 20,
  total: 200,
  perLimit: 1,
  merchantId: null,
  description: '',
  status: 1
})
const rules = {
  name: [{ required: true, message: '请输入券名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择券类型', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额/折扣', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const data = await pageCoupons({ ...query })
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
  Object.assign(query, { page: 1, name: '', type: null, status: null })
  load()
}

async function batchToggleStatus() {
  const count = selection.value.length
  const enable = batchAllDisabled.value
  const targetStatus = enable ? 1 : 0
  const action = enable ? '启用' : '停用'
  const confirmed = await ElMessageBox.confirm(
    enable
      ? `确定启用选中的 ${count} 张优惠券吗？启用后用户可以继续领取。`
      : `确定停用选中的 ${count} 张优惠券吗？停用后用户无法继续领取。`,
    enable ? '批量启用' : '批量停用',
    { type: 'warning', confirmButtonText: `确认${action}`, cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  for (const row of selection.value) {
    await updateCouponStatus(row.id, targetStatus)
  }
  ElMessage.success(`已${action} ${count} 张优惠券`)
  selection.value = []
  load()
}

async function deleteOne(row) {
  const confirmed = await ElMessageBox.confirm(
    `确定删除优惠券「${row.name}」吗？删除后已领取记录也会移除。`,
    '删除优惠券',
    { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await deleteCoupons([row.id])
  ElMessage.success('优惠券已删除')
  selection.value = []
  load()
}

async function batchDelete() {
  const count = selection.value.length
  const confirmed = await ElMessageBox.confirm(
    `确定删除选中的 ${count} 张优惠券吗？删除后已领取记录也会移除。`,
    '批量删除',
    { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await deleteCoupons(selection.value.map((row) => row.id))
  ElMessage.success(`已删除 ${count} 张优惠券`)
  selection.value = []
  load()
}

function openCreate() {
  Object.assign(form, {
    id: null,
    name: '',
    type: 1,
    amount: 5,
    minAmount: 20,
    total: 200,
    perLimit: 1,
    merchantId: null,
    description: '',
    status: 1
  })
  const now = new Date()
  const end = new Date()
  end.setDate(end.getDate() + 30)
  timeRange.value = [formatTime(now), formatTime(end)]
  dialog.value = true
}

function openEdit(row) {
  Object.assign(form, row)
  timeRange.value = [row.startTime, row.endTime]
  dialog.value = true
}

function formatTime(d) {  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} 00:00:00`
}

async function toggle(row) {
  try {
    await updateCouponStatus(row.id, row.status)
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
  }
}

function normalizeDateTime(value) {
  if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2} \d{2}:\d{2}$/.test(value)) {
    return `${value}:00`
  }
  return value
}

function syncNameAmount() {
  if (form.type !== 1) return
  const match = form.name.match(/立减\s*(\d+(?:\.\d+)?)\s*(元|块)/)
  if (!match) return
  const amount = Number(form.amount)
  const text = Number.isInteger(amount) ? String(amount) : amount.toFixed(1)
  form.name = form.name.replace(match[0], `立减${text}${match[2]}`)
}

async function save() {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    if (!timeRange.value || timeRange.value.length !== 2) {
      ElMessage.warning('请选择有效期')
      return
    }
    saving.value = true
    try {
      syncNameAmount()
      const payload = {
        ...form,
        startTime: normalizeDateTime(timeRange.value[0]),
        endTime: normalizeDateTime(timeRange.value[1])
      }
      if (payload.id) {
        await updateCoupon(payload)
      } else {
        await saveCoupon(payload)
      }
      ElMessage.success('保存成功')
      dialog.value = false
      load()
    } finally {
      saving.value = false
    }
  })
}

async function openStats(row) {
  stats.value = (await getCouponStats(row.id)) || {}
  statsDialog.value = true
}

onMounted(async () => {
  load()
  merchants.value = (await listMerchants()) || []
})
</script>

<style scoped>
.coupon-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}
.coupon-badge {
  width: 66px;
  height: 52px;
  border-radius: 10px;
  background: linear-gradient(135deg, #ffe9d1, #ffd7a8);
  color: #b45309;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  flex: 0 0 66px;
}
.coupon-badge.discount {
  background: linear-gradient(135deg, #dcf3e6, #b9e6cd);
  color: #166b47;
}
.coupon-badge b {
  font-size: 15px;
}
.coupon-badge span {
  font-size: 10px;
  opacity: 0.7;
}
.small {
  font-size: 12px;
  line-height: 1.6;
}
.stats-box {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}
.stats-item {
  background: #f6faf8;
  border-radius: 12px;
  padding: 16px;
  text-align: center;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.stats-item span {
  font-size: 12px;
  color: var(--muted);
}
.stats-item b {
  font-size: 22px;
  color: var(--brand);
}
</style>

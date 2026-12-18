<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>订单管理</h2>
        <p class="sub">接单、拒单、派送与完成，全流程跟踪每一笔校园外卖订单。</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>

    <div class="stat-grid" style="margin-bottom: 16px">
      <div class="stat-card">
        <div class="label">待接单</div>
        <div class="value">{{ stat.toBeConfirmed || 0 }}</div>
        <div class="icon"><el-icon><Bell /></el-icon></div>
      </div>
      <div class="stat-card blue">
        <div class="label">已接单 / 备餐中</div>
        <div class="value">{{ stat.confirmed || 0 }}</div>
        <div class="icon"><el-icon><Dish /></el-icon></div>
      </div>
      <div class="stat-card purple">
        <div class="label">配送中</div>
        <div class="value">{{ stat.deliveryInProgress || 0 }}</div>
        <div class="icon"><el-icon><Bicycle /></el-icon></div>
      </div>
      <div class="stat-card warm">
        <div class="label">已完成 / 全部</div>
        <div class="value">{{ stat.completed || 0 }} <small>/ {{ stat.all || 0 }}</small></div>
        <div class="icon"><el-icon><CircleCheck /></el-icon></div>
      </div>
    </div>

    <div class="card card-pad">
      <div class="toolbar">
        <el-input v-model="query.number" placeholder="订单号" clearable class="wide" @keyup.enter="search" />
        <el-input v-model="query.phone" placeholder="收货手机号" clearable @keyup.enter="search" />
        <el-select v-if="isAdmin" v-model="query.merchantId" placeholder="全部商家" clearable style="width: 180px">
          <el-option v-for="m in merchants" :key="m.id" :label="m.name" :value="m.id" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 250px"
        />
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button type="danger" plain :disabled="!selection.length" @click="batchCancel">
          批量取消{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
        <div class="spacer"></div>
        <span class="muted" style="font-size: 12px">共 {{ total }} 笔订单</span>
      </div>

      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待付款" name="1" />
        <el-tab-pane label="待接单" name="2" />
        <el-tab-pane label="已接单" name="3" />
        <el-tab-pane label="配送中" name="4" />
        <el-tab-pane label="已完成" name="5" />
        <el-tab-pane label="已取消" name="6" />
      </el-tabs>

      <el-table v-loading="loading" :data="records" style="width: 100%" @selection-change="selection = $event">
        <el-table-column type="selection" width="42" :selectable="canCancel" />
        <el-table-column prop="number" label="订单号" width="165" />
        <el-table-column prop="merchantName" label="商家" width="130" show-overflow-tooltip />
        <el-table-column label="收货信息" width="140">
          <template #default="{ row }">
            <div>{{ row.consignee }} {{ row.phone }}</div>
            <div class="muted small">{{ row.address }}</div>
          </template>
        </el-table-column>
        <el-table-column label="商品" min-width="150">
          <template #default="{ row }">
            <span class="muted small">{{ row.orderDishes }}</span>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="90">
          <template #default="{ row }">
            <div class="price">¥{{ money(row.amount) }}</div>
            <div v-if="Number(row.discountAmount) > 0" class="muted small">优惠 ¥{{ money(row.discountAmount) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="88">
          <template #default="{ row }"><OrderStatusTag :status="row.status" /></template>
        </el-table-column>
        <el-table-column label="下单时间" width="132">
          <template #default="{ row }">{{ fmtTime(row.orderTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="row.status === 2" link type="success" @click="confirmOrder(row)">接单</el-button>
            <el-button v-if="row.status === 2" link type="danger" @click="rejectOrder(row)">拒单</el-button>
            <el-button v-if="row.status === 3 && isAdmin" link type="primary" @click="assign(row)">派单</el-button>
            <el-button v-if="row.status === 4" link type="success" @click="complete(row)">完成</el-button>
            <el-button v-if="[1, 2, 3, 4].includes(row.status)" link type="warning" @click="cancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[8, 15, 30]"
        layout="total, sizes, prev, pager, next, jumper"
        style="justify-content: flex-end; margin-top: 14px"
        @size-change="load"
        @current-change="load"
      />
    </div>

    <el-drawer v-model="drawer" title="订单详情" size="480px">
      <div v-if="detail" class="detail">
        <div class="detail-head">
          <div>
            <div class="muted small">订单号</div>
            <strong>{{ detail.number }}</strong>
          </div>
          <OrderStatusTag :status="detail.status" />
        </div>
        <div class="info-grid">
          <div><span>商家</span><b>{{ detail.merchantName || '-' }}</b></div>
          <div><span>下单时间</span><b>{{ fmtTime(detail.orderTime) }}</b></div>
          <div><span>收货人</span><b>{{ detail.consignee }} {{ detail.phone }}</b></div>
          <div><span>收货地址</span><b>{{ detail.address }}</b></div>
          <div><span>配送骑手</span><b>{{ detail.riderName || '待分配' }}</b></div>
          <div><span>备注</span><b>{{ detail.remark || '无' }}</b></div>
        </div>

        <div class="detail-block">
          <div class="block-title">商品明细</div>
          <div v-for="item in detail.orderDetailList" :key="item.id" class="item-row">
            <img :src="item.image" alt="" />
            <div class="item-name">
              <b>{{ item.name }}</b>
              <span v-if="item.dishFlavor" class="muted small">{{ item.dishFlavor }}</span>
            </div>
            <span class="muted">x{{ item.number }}</span>
            <span class="price">¥{{ money(item.amount * item.number) }}</span>
          </div>
          <div class="amount-row">
            <span>配送费 ¥{{ money(detail.deliveryFee) }}</span>
            <span v-if="Number(detail.discountAmount) > 0">优惠 -¥{{ money(detail.discountAmount) }}</span>
            <strong>实付 ¥{{ money(detail.amount) }}</strong>
          </div>
        </div>

        <div class="detail-block">
          <div class="block-title">订单跟踪</div>
          <el-timeline>
            <el-timeline-item
              v-for="t in detail.trackingList"
              :key="t.id"
              :timestamp="fmtTime(t.createTime)"
              placement="top"
              :type="t.status === 5 ? 'success' : t.status === 6 ? 'danger' : 'primary'"
            >
              {{ t.content }}
            </el-timeline-item>
          </el-timeline>
        </div>

        <div v-if="detail.review" class="detail-block">
          <div class="block-title">用户评价</div>
          <el-rate :model-value="detail.review.rating" disabled />
          <p class="muted">{{ detail.review.content }}</p>
          <div v-if="detail.review.reply" class="reply">商家回复：{{ detail.review.reply }}</div>
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="riderDialog" title="分配骑手" width="420px">
      <el-select v-model="selectedRider" placeholder="选择配送员" style="width: 100%">
        <el-option v-for="r in riders" :key="r.id" :label="`${r.name}（${r.phone}）`" :value="r.id" />
      </el-select>
      <template #footer>
        <el-button @click="riderDialog = false">取消</el-button>
        <el-button type="primary" @click="doAssign">确定分配</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Search, Bell, Dish, Bicycle, CircleCheck } from '@element-plus/icons-vue'
import OrderStatusTag from '@/components/OrderStatusTag.vue'
import { useUserStore } from '@/store/user'
import {
  pageOrders,
  getOrderStatistics,
  getOrderDetail,
  confirmOrder as apiConfirm,
  rejectOrder as apiReject,
  cancelOrder as apiCancel,
  completeOrder,
  listMerchants,
  pageEmployees,
  assignRider
} from '@/api'
import { money, fmtTime, today } from '@/utils/format'

const store = useUserStore()
const isAdmin = computed(() => store.role === 1)

const loading = ref(false)
const records = ref([])
const total = ref(0)
const selection = ref([])
const stat = reactive({})
const merchants = ref([])
const riders = ref([])
const activeTab = ref('all')
const dateRange = ref([])
const query = reactive({
  page: 1,
  pageSize: 8,
  number: '',
  phone: '',
  merchantId: null,
  status: null,
  beginTime: null,
  endTime: null
})

const drawer = ref(false)
const detail = ref(null)
const riderDialog = ref(false)
const selectedRider = ref(null)
const currentOrder = ref(null)

async function load(silent = false) {
  if (!silent) loading.value = true
  try {
    const params = { ...query }
    if (dateRange.value?.length === 2) {
      params.beginTime = `${dateRange.value[0]} 00:00:00`
      params.endTime = `${dateRange.value[1]} 23:59:59`
    } else {
      delete params.beginTime
      delete params.endTime
    }
    const [page, stats] = await Promise.all([
      pageOrders(params),
      getOrderStatistics({ merchantId: query.merchantId })
    ])
    records.value = page.records || []
    total.value = page.total || 0
    Object.assign(stat, stats)
  } finally {
    if (!silent) loading.value = false
  }
}

let pollTimer = null

async function pollOrders() {
  if (selection.value.length) return
  try {
    await load(true)
  } catch (e) {
    /* 轮询失败不打断页面 */
  }
}

function search() {
  query.page = 1
  load()
}

function reset() {
  query.number = ''
  query.phone = ''
  query.merchantId = null
  dateRange.value = []
  query.page = 1
  query.status = null
  activeTab.value = 'all'
  load()
}

function onTabChange(name) {
  query.status = name === 'all' ? null : Number(name)
  query.page = 1
  load()
}

async function openDetail(row) {
  detail.value = await getOrderDetail(row.id)
  drawer.value = true
}

async function confirmOrder(row) {
  await apiConfirm(row.id)
  ElMessage.success('已接单')
  load()
}

async function rejectOrder(row) {
  const res = await ElMessageBox.prompt('请输入拒单原因', '拒单', {
    inputPlaceholder: '如：食材售罄 / 店铺繁忙',
    inputValidator: (v) => (v ? true : '请填写原因')
  }).catch(() => null)
  if (!res) return
  await apiReject({ id: row.id, rejectionReason: res.value })
  ElMessage.success('已拒单')
  load()
}

async function complete(row) {
  await completeOrder(row.id)
  ElMessage.success('订单已完成')
  load()
}

function canCancel(row) {
  return Number(row.status) < 5
}

async function batchCancel() {
  const count = selection.value.length
  const confirmed = await ElMessageBox.confirm(
    `确定取消选中的 ${count} 笔订单吗？已完成和已取消订单不会出现在可选范围。`,
    '批量取消',
    { type: 'warning', confirmButtonText: '确认取消', cancelButtonText: '返回' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  let done = 0
  let failed = 0
  for (const row of selection.value) {
    try {
      await apiCancel({ id: row.id, cancelReason: '管理员批量取消' })
      done += 1
    } catch (e) {
      failed += 1
    }
  }
  ElMessage.success(`已取消 ${done} 笔订单${failed ? `，${failed} 笔取消失败` : ''}`)
  selection.value = []
  load()
}

async function cancel(row) {
  const res = await ElMessageBox.prompt('请输入取消原因', '取消订单', {
    inputPlaceholder: '如：用户电话无人接听'
  }).catch(() => null)
  if (!res) return
  await apiCancel({ id: row.id, cancelReason: res.value || '管理员取消' })
  ElMessage.success('订单已取消')
  load()
}

async function assign(row) {
  currentOrder.value = row
  if (!riders.value.length) {
    const page = await pageEmployees({ page: 1, pageSize: 100, role: 3 })
    riders.value = page.records || []
  }
  selectedRider.value = null
  riderDialog.value = true
}

async function doAssign() {
  if (!selectedRider.value) {
    ElMessage.warning('请选择骑手')
    return
  }
  await assignRider(currentOrder.value.id, selectedRider.value)
  ElMessage.success('已分配骑手')
  riderDialog.value = false
  load()
}

onMounted(async () => {
  load()
  if (isAdmin.value) {
    merchants.value = (await listMerchants()) || []
  }
  pollTimer = setInterval(pollOrders, 1000)
})

onBeforeUnmount(() => {
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped>
.small {
  font-size: 12px;
  line-height: 1.5;
}
.detail-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 14px;
  border-bottom: 1px dashed var(--line);
}
.detail-head strong {
  font-size: 15px;
}
.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin: 16px 0;
}
.info-grid div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.info-grid span {
  font-size: 11px;
  color: var(--muted);
}
.info-grid b {
  font-size: 12px;
  line-height: 1.5;
}
.detail-block {
  margin-top: 18px;
}
.block-title {
  font-weight: 700;
  font-size: 13px;
  margin-bottom: 10px;
}
.item-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  border-bottom: 1px solid #f2f6f4;
}
.item-row img {
  width: 42px;
  height: 42px;
  border-radius: 8px;
  object-fit: cover;
}
.item-name {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.item-name b {
  font-size: 13px;
}
.amount-row {
  display: flex;
  justify-content: flex-end;
  gap: 14px;
  padding-top: 12px;
  font-size: 12px;
  color: var(--muted);
  align-items: center;
}
.amount-row strong {
  color: #e2703a;
  font-size: 16px;
}
.reply {
  margin-top: 8px;
  background: #f4f9f6;
  border-radius: 8px;
  padding: 8px 10px;
  font-size: 12px;
  color: #46604f;
}
</style>

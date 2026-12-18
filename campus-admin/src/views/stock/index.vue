<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>库存预警</h2>
        <p class="sub">库存低于预警阈值自动提醒，售出后实时扣减，取消订单自动回补。</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>

    <div class="stat-grid" style="margin-bottom: 16px">
      <div class="stat-card">
        <div class="label">预警商品</div>
        <div class="value">{{ records.length }}</div>
        <div class="hint">低于预警阈值</div>
        <div class="icon"><el-icon><Warning /></el-icon></div>
      </div>
      <div class="stat-card warm">
        <div class="label">已售罄</div>
        <div class="value">{{ soldOut }}</div>
        <div class="hint">需立即补货</div>
        <div class="icon"><el-icon><CircleClose /></el-icon></div>
      </div>
      <div class="stat-card blue">
        <div class="label">最低库存</div>
        <div class="value">{{ minStock }}</div>
        <div class="hint">所有预警商品中最低</div>
        <div class="icon"><el-icon><Bottom /></el-icon></div>
      </div>
      <div class="stat-card purple">
        <div class="label">建议补货</div>
        <div class="value">{{ suggest }}</div>
        <div class="hint">补齐至预警阈值</div>
        <div class="icon"><el-icon><Box /></el-icon></div>
      </div>
    </div>

    <div class="card card-pad">
      <div class="toolbar" style="margin-bottom: 12px">
        <el-button
          :type="batchAllOff ? 'success' : 'warning'"
          plain
          :disabled="!selection.length"
          @click="batchOff"
        >
          {{ batchAllOff ? '批量上架' : '批量下架' }}{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
        <el-button type="danger" plain :disabled="!selection.length" @click="batchDelete">
          批量删除{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
      </div>
      <el-table v-loading="loading" :data="records" @selection-change="selection = $event">
        <el-table-column type="selection" width="42" />
        <el-table-column label="菜品" min-width="240">
          <template #default="{ row }">
            <div class="dish-cell">
              <img :src="row.image || '/favicon.svg'" alt="" />
              <div>
                <b>{{ row.name }}</b>
                <div class="muted small">{{ row.merchantName }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="库存 / 阈值" width="220">
          <template #default="{ row }">
            <el-progress
              :percentage="Math.min(100, Math.round((row.stock / Math.max(1, row.warningStock)) * 100))"
              :stroke-width="8"
              :color="row.stock === 0 ? '#ef4444' : row.stock <= row.warningStock ? '#e6a23c' : '#2f9e6e'"
              :show-text="false"
            />
            <span class="stock-text">
              <b :class="row.stock === 0 ? 'danger' : 'warn'">{{ row.stock }}</b> / {{ row.warningStock }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag v-if="row.stock === 0" type="danger" round size="small">已售罄</el-tag>
            <el-tag v-else type="warning" round size="small">库存不足</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button type="primary" plain size="small" @click="openRestock(row)">立即补货</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !records.length" description="太棒了，暂无库存预警" :image-size="110" />
    </div>

    <el-dialog v-model="dialog" title="库存补货" width="400px">
      <el-form label-width="90px">
        <el-form-item label="菜品">{{ form.name }}</el-form-item>
        <el-form-item label="补货后库存">
          <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预警阈值">
          <el-input-number v-model="form.warningStock" :min="0" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">确认补货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Warning, CircleClose, Bottom, Box } from '@element-plus/icons-vue'
import { getWarningDishes, updateDishStock, updateDishStatus, deleteDishes } from '@/api'

const loading = ref(false)
const records = ref([])
const selection = ref([])
const batchAllOff = computed(
  () => selection.value.length > 0 && selection.value.every((row) => Number(row.status) === 0)
)
const dialog = ref(false)
const form = reactive({ id: null, name: '', stock: 0, warningStock: 10 })

const soldOut = computed(() => records.value.filter((r) => r.stock === 0).length)
const minStock = computed(() => (records.value.length ? Math.min(...records.value.map((r) => r.stock)) : 0))
const suggest = computed(() =>
  records.value.reduce((sum, r) => sum + Math.max(0, r.warningStock - r.stock + 5), 0)
)

async function load(silent = false) {
  if (!silent) loading.value = true
  try {
    records.value = (await getWarningDishes()) || []
  } finally {
    if (!silent) loading.value = false
  }
}

let pollTimer = null

async function poll() {
  try {
    await load(true)
  } catch (e) {
    /* 轮询失败保持当前列表 */
  }
}

function openRestock(row) {
  Object.assign(form, {
    id: row.id,
    name: row.name,
    stock: row.stock + Math.max(10, row.warningStock),
    warningStock: row.warningStock
  })
  dialog.value = true
}

async function batchOff() {
  const count = selection.value.length
  const enable = batchAllOff.value
  const targetStatus = enable ? 1 : 0
  const action = enable ? '上架' : '下架'
  const confirmed = await ElMessageBox.confirm(
    `确定${action}选中的 ${count} 个菜品吗？`,
    `批量${action}`,
    { type: 'warning', confirmButtonText: `确认${action}`, cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  for (const row of selection.value) {
    await updateDishStatus(row.id, targetStatus)
  }
  ElMessage.success(`已${action} ${count} 个菜品`)
  selection.value = []
  load()
}

async function batchDelete() {
  const count = selection.value.length
  const confirmed = await ElMessageBox.confirm(
    `确定删除选中的 ${count} 个菜品吗？删除后不可恢复。`,
    '批量删除',
    { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  await deleteDishes(selection.value.map((row) => row.id))
  ElMessage.success(`已删除 ${count} 个菜品`)
  selection.value = []
  load()
}

async function save() {
  await updateDishStock({ ...form })
  ElMessage.success('补货成功')
  dialog.value = false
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
.dish-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}
.dish-cell img {
  width: 46px;
  height: 46px;
  border-radius: 10px;
  object-fit: cover;
  background: #f4f8f6;
}
.small {
  font-size: 12px;
}
.stock-text {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  color: var(--muted);
}
.stock-text b {
  font-size: 14px;
}
.stock-text b.warn {
  color: #d9822b;
}
.stock-text b.danger {
  color: #e5484d;
}
</style>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>配送工作台</h2>
        <p class="sub">接单后请尽快前往商家取餐，送达后点击「确认送达」完成订单。</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新订单</el-button>
    </div>

    <div class="stat-grid" style="margin-bottom: 16px">
      <div class="stat-card">
        <div class="label">待抢单</div>
        <div class="value">{{ pool.length }}</div>
        <div class="hint">已接单待配送</div>
        <div class="icon"><el-icon><Promotion /></el-icon></div>
      </div>
      <div class="stat-card blue">
        <div class="label">我的配送</div>
        <div class="value">{{ mine.length }}</div>
        <div class="hint">进行中的订单</div>
        <div class="icon"><el-icon><Bicycle /></el-icon></div>
      </div>
      <div class="stat-card warm">
        <div class="label">今日收入预估</div>
        <div class="value">¥{{ money(todayIncome) }}</div>
        <div class="hint">按每单 2 元配送补贴估算</div>
        <div class="icon"><el-icon><Money /></el-icon></div>
      </div>
      <div class="stat-card purple">
        <div class="label">当前骑手</div>
        <div class="value" style="font-size: 20px">{{ user.name }}</div>
        <div class="hint">工号 {{ user.userName }}</div>
        <div class="icon"><el-icon><UserFilled /></el-icon></div>
      </div>
    </div>

    <div class="card card-pad">
      <el-tabs v-model="tab">
        <el-tab-pane :label="`待抢单 (${pool.length})`" name="pool" />
        <el-tab-pane :label="`我的配送 (${mine.length})`" name="mine" />
      </el-tabs>

      <div v-loading="loading" class="order-grid">
        <div v-for="order in currentList" :key="order.id" class="order-card">
          <div class="card-top">
            <div>
              <div class="merchant">{{ order.merchantName }}</div>
              <div class="muted small">订单号 {{ order.number }}</div>
            </div>
            <el-tag :type="order.status === 4 ? 'success' : 'warning'" round size="small">
              {{ order.status === 4 ? '配送中' : '待取餐' }}
            </el-tag>
          </div>

          <div class="addr">
            <div class="addr-line"><b>{{ order.consignee }}</b> {{ order.phone }}</div>
            <div class="muted">{{ order.address }}</div>
          </div>

          <div class="meta">
            <span>¥{{ money(order.amount) }}</span>
            <span class="muted">{{ fmtTime(order.orderTime) }} 下单</span>
          </div>
          <div v-if="order.remark" class="remark">备注：{{ order.remark }}</div>

          <div class="actions">
            <el-button
              v-if="tab === 'pool'"
              type="primary"
              :loading="acting === order.id"
              @click="grab(order)"
            >
              立即抢单
            </el-button>
            <el-button
              v-else
              type="success"
              :loading="acting === order.id"
              @click="complete(order)"
            >
              确认送达
            </el-button>
          </div>
        </div>

        <el-empty
          v-if="!loading && !currentList.length"
          :description="tab === 'pool' ? '暂无可抢订单，休息一下～' : '暂无配送中的订单'"
          :image-size="120"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Promotion, Bicycle, Money, UserFilled } from '@element-plus/icons-vue'
import { riderPool, riderMine, riderGrab, riderComplete } from '@/api'
import { useUserStore } from '@/store/user'
import { money, fmtTime } from '@/utils/format'

const store = useUserStore()
const user = computed(() => store.user || {})
const loading = ref(false)
const tab = ref('pool')
const pool = ref([])
const mine = ref([])
const acting = ref(null)

const currentList = computed(() => (tab.value === 'pool' ? pool.value : mine.value))
const todayIncome = computed(() => mine.value.length * 2 + 8)

async function load(silent = false) {
  if (!silent) loading.value = true
  try {
    const [p, m] = await Promise.all([riderPool(), riderMine()])
    pool.value = p || []
    mine.value = m || []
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

async function grab(order) {
  await ElMessageBox.confirm(`确认接单：${order.merchantName} → ${order.address}？`, '抢单确认', {
    type: 'info'
  })
  acting.value = order.id
  try {
    await riderGrab(order.id)
    ElMessage.success('抢单成功，请前往商家取餐')
    await load()
    tab.value = 'mine'
  } finally {
    acting.value = null
  }
}

async function complete(order) {
  await ElMessageBox.confirm('确认订单已送达同学手中？', '送达确认', { type: 'success' })
  acting.value = order.id
  try {
    await riderComplete(order.id)
    ElMessage.success('订单已送达')
    await load()
  } finally {
    acting.value = null
  }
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
.order-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 14px;
  min-height: 200px;
}
.order-card {
  border: 1px solid var(--line);
  border-radius: 14px;
  padding: 16px;
  background: linear-gradient(180deg, #ffffff, #fbfdfc);
  box-shadow: 0 6px 18px rgba(23, 60, 45, 0.05);
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.card-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}
.merchant {
  font-weight: 700;
  font-size: 15px;
}
.small {
  font-size: 11px;
}
.addr {
  background: #f6faf8;
  border-radius: 10px;
  padding: 10px 12px;
  font-size: 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.addr-line b {
  margin-right: 6px;
}
.meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 700;
  color: #e2703a;
}
.meta .muted {
  font-weight: 400;
  font-size: 11px;
}
.remark {
  font-size: 12px;
  color: #8a6d3b;
  background: #fff8ec;
  border-radius: 8px;
  padding: 6px 10px;
}
.actions {
  margin-top: auto;
  display: flex;
  justify-content: flex-end;
}
</style>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>{{ isMerchant ? '经营概览' : '数据概览' }}</h2>
        <p class="sub">
          {{ greeting }}，{{ userName }}。这里是{{ isMerchant ? '店铺' : '校园外卖平台' }}今日的经营情况。
        </p>
      </div>
      <div class="head-actions">
        <el-radio-group v-model="range" size="small" @change="loadCharts">
          <el-radio-button :value="7">近 7 天</el-radio-button>
          <el-radio-button :value="14">近 14 天</el-radio-button>
          <el-radio-button :value="30">近 30 天</el-radio-button>
        </el-radio-group>
        <el-button :icon="Refresh" circle @click="loadAll" />
      </div>
    </div>

    <div class="stat-grid" v-loading="loading">
      <div class="stat-card">
        <div class="label">今日营业额</div>
        <div class="value">¥{{ money(stats.todayTurnover) }}</div>
        <div class="hint">
          本月累计 ¥{{ money(stats.monthTurnover) }}
        </div>
        <div class="icon"><el-icon><Money /></el-icon></div>
      </div>
      <div class="stat-card warm">
        <div class="label">今日订单</div>
        <div class="value">{{ stats.todayOrders || 0 }}</div>
        <div class="hint">
          较昨日
          <span :class="Number(stats.orderGrowth) >= 0 ? 'up' : 'down'">
            {{ Number(stats.orderGrowth) >= 0 ? '↑' : '↓' }}{{ Math.abs(Number(stats.orderGrowth || 0)) }}%
          </span>
        </div>
        <div class="icon"><el-icon><Tickets /></el-icon></div>
      </div>
      <div class="stat-card blue">
        <div class="label">{{ isMerchant ? '待接单' : '待接单 / 配送中' }}</div>
        <div class="value">
          {{ stats.pendingOrders || 0 }}
          <small v-if="!isMerchant">/ {{ stats.deliveringOrders || 0 }}</small>
        </div>
        <div class="hint">及时处理，减少同学等待</div>
        <div class="icon"><el-icon><Clock /></el-icon></div>
      </div>
      <div class="stat-card purple">
        <div class="label">{{ isMerchant ? '库存预警商品' : '注册用户' }}</div>
        <div class="value">{{ isMerchant ? stats.lowStockCount || 0 : stats.totalUsers || 0 }}</div>
        <div class="hint">
          {{ isMerchant ? '库存低于阈值，请及时补货' : `商家 ${stats.totalMerchants || 0} 家 · 评分 ${stats.avgRating || '-'}` }}
        </div>
        <div class="icon">
          <el-icon><component :is="isMerchant ? Box : UserFilled" /></el-icon>
        </div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="card">
        <div class="chart-head">
          <h3>营业额与订单趋势</h3>
          <span class="tip">已完成订单统计</span>
        </div>
        <div class="chart-body">
          <ChartBox :option="turnoverOption" :height="320" />
        </div>
      </div>
      <div class="card">
        <div class="chart-head">
          <h3>订单状态分布</h3>
          <span class="tip">全部订单</span>
        </div>
        <div class="chart-body">
          <ChartBox :option="statusOption" :height="320" />
        </div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="card">
        <div class="chart-head">
          <h3>热销菜品 Top 8</h3>
          <span class="tip">按销量排序</span>
        </div>
        <div class="chart-body small">
          <ChartBox :option="dishOption" :height="300" />
        </div>
      </div>
      <div class="card">
        <div class="chart-head">
          <h3>{{ isMerchant ? '分类销量' : '用户增长' }}</h3>
          <span class="tip">{{ isMerchant ? '各分类销量占比' : '平台累计注册用户' }}</span>
        </div>
        <div class="chart-body small">
          <ChartBox :option="isMerchant ? categoryOption : userOption" :height="300" />
        </div>
      </div>
    </div>

    <div class="card table-card" style="margin-top: 16px">
      <div class="chart-head" style="padding-bottom: 8px">
        <h3>最新待处理订单</h3>
        <el-button text type="primary" @click="$router.push('/orders')">查看全部 →</el-button>
      </div>
      <el-table :data="recentOrders" style="width: 100%">
        <el-table-column prop="number" label="订单号" width="190" />
        <el-table-column prop="merchantName" label="商家" min-width="150" />
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">
            <span class="muted ellipsis">{{ row.orderDishes }}</span>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="100">
          <template #default="{ row }">
            <span class="price">¥{{ money(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><OrderStatusTag :status="row.status" /></template>
        </el-table-column>
        <el-table-column label="下单时间" width="150">
          <template #default="{ row }">{{ fmtTime(row.orderTime) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { Refresh, Money, Tickets, Clock, Box, UserFilled } from '@element-plus/icons-vue'
import ChartBox from '@/components/ChartBox.vue'
import OrderStatusTag from '@/components/OrderStatusTag.vue'
import { useUserStore } from '@/store/user'
import {
  getDashboard,
  getTurnoverTrend,
  getOrderStatusStats,
  getTopDishes,
  getUserGrowth,
  getCategorySales,
  pageOrders
} from '@/api'
import { money, fmtTime, ORDER_STATUS, ORDER_STATUS_COLOR } from '@/utils/format'

const store = useUserStore()
const isMerchant = computed(() => store.role === 2)
const userName = computed(() => store.user?.name || '管理员')
const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 11) return '早上好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const loading = ref(false)
const range = ref(7)
const stats = reactive({})
const recentOrders = ref([])
const trend = ref({ dates: [], turnover: [], orders: [] })
const statusData = ref([])
const topDishes = ref([])
const userData = ref({ dates: [], newUsers: [] })
const categoryData = ref([])

function dateParams() {
  const end = new Date()
  const begin = new Date()
  begin.setDate(end.getDate() - range.value + 1)
  const fmt = (d) => d.toISOString().slice(0, 10)
  return { begin: fmt(begin), end: fmt(end) }
}

const turnoverOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['营业额', '订单量'], right: 16, top: 4, itemWidth: 10, itemHeight: 10 },
  grid: { left: 46, right: 46, top: 44, bottom: 28 },
  xAxis: {
    type: 'category',
    data: trend.value.dates,
    axisLine: { lineStyle: { color: '#dfe8e3' } },
    axisLabel: { color: '#8b9a93' }
  },
  yAxis: [
    {
      type: 'value',
      splitLine: { lineStyle: { color: '#f0f5f2' } },
      axisLabel: { color: '#8b9a93' }
    },
    {
      type: 'value',
      splitLine: { show: false },
      axisLabel: { color: '#8b9a93' }
    }
  ],
  series: [
    {
      name: '营业额',
      type: 'bar',
      barWidth: 14,
      data: trend.value.turnover,
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: '#43b581' },
            { offset: 1, color: '#b7e6ce' }
          ]
        }
      }
    },
    {
      name: '订单量',
      type: 'line',
      yAxisIndex: 1,
      smooth: true,
      symbol: 'circle',
      symbolSize: 7,
      data: trend.value.orders,
      itemStyle: { color: '#f0a04b' },
      lineStyle: { width: 2.5 }
    }
  ]
}))

const statusOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} 单 ({d}%)' },
  legend: { bottom: 4, icon: 'circle', itemWidth: 8, itemHeight: 8, textStyle: { color: '#6b7a73' } },
  series: [
    {
      type: 'pie',
      radius: ['48%', '70%'],
      center: ['50%', '44%'],
      itemStyle: { borderColor: '#fff', borderWidth: 3, borderRadius: 6 },
      label: { show: false },
      data: statusData.value.map((item) => ({
        name: ORDER_STATUS[item.status] || '未知',
        value: item.count,
        itemStyle: { color: ORDER_STATUS_COLOR[item.status] || '#9aa8a1' }
      }))
    }
  ],
  graphic: {
    type: 'text',
    left: 'center',
    top: '36%',
    style: {
      text: `${statusData.value.reduce((s, i) => s + Number(i.count), 0)}\n订单`,
      textAlign: 'center',
      fill: '#1b2a24',
      fontSize: 16,
      fontWeight: 700,
      lineHeight: 22
    }
  }
}))

const dishOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 10, right: 30, top: 10, bottom: 10, containLabel: true },
  xAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: '#f0f5f2' } },
    axisLabel: { color: '#8b9a93' }
  },
  yAxis: {
    type: 'category',
    inverse: true,
    data: topDishes.value.map((d) => d.name),
    axisLine: { show: false },
    axisTick: { show: false },
    axisLabel: { color: '#44534c', width: 130, overflow: 'truncate' }
  },
  series: [
    {
      type: 'bar',
      data: topDishes.value.map((d) => d.value),
      barWidth: 12,
      itemStyle: {
        borderRadius: [0, 6, 6, 0],
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 1,
          y2: 0,
          colorStops: [
            { offset: 0, color: '#2f9e6e' },
            { offset: 1, color: '#8fd3b2' }
          ]
        }
      },
      label: { show: true, position: 'right', color: '#6b7a73', fontSize: 11 }
    }
  ]
}))

const userOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 40, right: 20, top: 20, bottom: 28 },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: userData.value.dates,
    axisLine: { lineStyle: { color: '#dfe8e3' } },
    axisLabel: { color: '#8b9a93' }
  },
  yAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: '#f0f5f2' } },
    axisLabel: { color: '#8b9a93' }
  },
  series: [
    {
      type: 'line',
      smooth: true,
      symbol: 'none',
      data: userData.value.totalUsers || [],
      lineStyle: { width: 3, color: '#2f9e6e' },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(47,158,110,0.35)' },
            { offset: 1, color: 'rgba(47,158,110,0.02)' }
          ]
        }
      }
    }
  ]
}))

const categoryOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0, icon: 'circle', itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 11 } },
  series: [
    {
      type: 'pie',
      radius: ['40%', '66%'],
      center: ['50%', '44%'],
      itemStyle: { borderColor: '#fff', borderWidth: 2 },
      label: { fontSize: 11 },
      data: categoryData.value.map((c) => ({ name: c.name, value: c.count })),
      color: ['#2f9e6e', '#f0a04b', '#5b8def', '#a78bfa', '#f472b6', '#34d399', '#facc15']
    }
  ]
}))

async function loadAll() {
  loading.value = true
  try {
    const params = dateParams()
    const tasks = [
      getDashboard(),
      getTurnoverTrend(params),
      getOrderStatusStats(),
      getTopDishes({ ...params, merchantId: store.merchantId }),
      pageOrders({ page: 1, pageSize: 6, status: 2 })
    ]
    if (isMerchant.value) {
      tasks.push(getCategorySales(params))
    } else {
      tasks.push(getUserGrowth(params))
    }
    const [dash, turn, status, dishes, orders, extra] = await Promise.all(tasks)
    Object.assign(stats, dash)
    trend.value = turn
    statusData.value = status || []
    topDishes.value = (dishes || []).slice(0, 8)
    recentOrders.value = orders.records || []
    if (isMerchant.value) {
      categoryData.value = extra || []
    } else {
      userData.value = extra || { dates: [], newUsers: [] }
    }
  } finally {
    loading.value = false
  }
}

async function loadCharts() {
  const params = dateParams()
  const [turn, dishes] = await Promise.all([
    getTurnoverTrend(params),
    getTopDishes({ ...params, merchantId: store.merchantId })
  ])
  trend.value = turn
  topDishes.value = (dishes || []).slice(0, 8)
  if (isMerchant.value) {
    categoryData.value = await getCategorySales(params)
  } else {
    userData.value = await getUserGrowth(params)
  }
}

onMounted(loadAll)
</script>

<style scoped>
.head-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
.stat-grid {
  margin-bottom: 4px;
}
.stat-card .value small {
  font-size: 15px;
  font-weight: 500;
  color: var(--muted);
}
.up {
  color: #1f8a5f;
  font-weight: 600;
}
.down {
  color: #e2703a;
  font-weight: 600;
}
.ellipsis {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 12px;
}
</style>

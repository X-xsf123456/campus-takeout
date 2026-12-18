<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>数据统计</h2>
        <p class="sub">按时间区间统计营业额、订单、用户、菜品与商家排行，为食堂经营决策提供依据。</p>
      </div>
      <div class="head-actions">
        <el-date-picker
          v-model="range"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :clearable="false"
          style="width: 260px"
        />
        <el-button type="primary" :icon="Search" @click="load">统计</el-button>
      </div>
    </div>

    <div class="stat-grid" v-loading="loading">
      <div class="stat-card">
        <div class="label">区间营业额</div>
        <div class="value">¥{{ money(summary.turnover) }}</div>
        <div class="hint">已完成订单</div>
        <div class="icon"><el-icon><Money /></el-icon></div>
      </div>
      <div class="stat-card warm">
        <div class="label">有效订单量</div>
        <div class="value">{{ summary.orders }}</div>
        <div class="hint">已完成订单（参与客单价计算）</div>
        <div class="icon"><el-icon><Tickets /></el-icon></div>
      </div>
      <div class="stat-card blue">
        <div class="label">新增用户</div>
        <div class="value">{{ summary.newUsers }}</div>
        <div class="hint">区间内注册</div>
        <div class="icon"><el-icon><UserFilled /></el-icon></div>
      </div>
      <div class="stat-card purple">
        <div class="label">客单价</div>
        <div class="value">¥{{ money(summary.avg) }}</div>
        <div class="hint">营业额 / 有效订单</div>
        <div class="icon"><el-icon><TrendCharts /></el-icon></div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="card">
        <div class="chart-head"><h3>营业额与订单趋势</h3><span class="tip">{{ label }}</span></div>
        <div class="chart-body"><ChartBox :option="turnoverOption" :height="330" /></div>
      </div>
      <div class="card">
        <div class="chart-head"><h3>用户增长</h3><span class="tip">平台累计注册用户</span></div>
        <div class="chart-body"><ChartBox :option="userOption" :height="330" /></div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="card">
        <div class="chart-head"><h3>热销菜品 Top 10</h3><span class="tip">按销量</span></div>
        <div class="chart-body"><ChartBox :option="dishOption" :height="340" /></div>
      </div>
      <div class="card">
        <div class="chart-head"><h3>分类销量占比</h3><span class="tip">全部已完成订单</span></div>
        <div class="chart-body"><ChartBox :option="categoryOption" :height="340" /></div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="card">
        <div class="chart-head"><h3>商家营业额排行</h3><span class="tip">Top 10</span></div>
        <div class="chart-body"><ChartBox :option="merchantOption" :height="330" /></div>
      </div>
      <div class="card">
        <div class="chart-head"><h3>骑手配送排行</h3><span class="tip">完成订单数</span></div>
        <div class="table-card" style="padding: 10px 16px 16px">
          <el-table :data="riders" size="small">
            <el-table-column type="index" label="#" width="50" />
            <el-table-column prop="name" label="骑手" />
            <el-table-column label="完成订单" width="110">
              <template #default="{ row }"><b>{{ row.count }}</b> 单</template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>

    <div class="card table-card" style="margin-top: 16px">
      <div class="chart-head" style="padding-bottom: 10px">
        <h3>商家经营明细</h3>
        <span class="tip">{{ label }}</span>
      </div>
      <el-table :data="merchants" size="default">
        <el-table-column type="index" label="排名" width="70" />
        <el-table-column prop="name" label="商家" min-width="180" />
        <el-table-column label="订单量" width="120">
          <template #default="{ row }">{{ row.orders }} 单</template>
        </el-table-column>
        <el-table-column label="营业额" width="140">
          <template #default="{ row }"><span class="price">¥{{ money(row.amount) }}</span></template>
        </el-table-column>
        <el-table-column label="单均" width="120">
          <template #default="{ row }">¥{{ money(row.amount / Math.max(1, row.orders)) }}</template>
        </el-table-column>
        <el-table-column label="营业额占比" min-width="200">
          <template #default="{ row }">
            <el-progress
              :percentage="Math.round((row.amount / Math.max(1, totalAmount)) * 100)"
              :stroke-width="8"
              :show-text="false"
              color="#2f9e6e"
            />
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { Search, Money, Tickets, UserFilled, TrendCharts } from '@element-plus/icons-vue'
import ChartBox from '@/components/ChartBox.vue'
import {
  getTurnoverTrend,
  getUserGrowth,
  getOrderStatusStats,
  getTopDishes,
  getCategorySales,
  getMerchantRanking,
  getRiderRanking
} from '@/api'
import { money } from '@/utils/format'

const today = new Date()
const begin = new Date()
begin.setDate(today.getDate() - 13)
const fmt = (d) => d.toISOString().slice(0, 10)
const range = ref([fmt(begin), fmt(today)])
const loading = ref(false)
const trend = ref({ dates: [], turnover: [], orders: [] })
const users = ref({ dates: [], newUsers: [] })
const statusData = ref([])
const dishes = ref([])
const categories = ref([])
const merchants = ref([])
const riders = ref([])
const summary = reactive({ turnover: 0, orders: 0, newUsers: 0, avg: 0 })

const label = computed(() => `${range.value[0]} 至 ${range.value[1]}`)
const totalAmount = computed(() => merchants.value.reduce((s, m) => s + Number(m.amount || 0), 0))

const turnoverOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['营业额', '订单量'], right: 12, top: 0 },
  grid: { left: 50, right: 50, top: 40, bottom: 30 },
  xAxis: { type: 'category', data: trend.value.dates, axisLine: { lineStyle: { color: '#dfe8e3' } }, axisLabel: { color: '#8b9a93' } },
  yAxis: [
    { type: 'value', splitLine: { lineStyle: { color: '#f0f5f2' } }, axisLabel: { color: '#8b9a93' } },
    { type: 'value', splitLine: { show: false }, axisLabel: { color: '#8b9a93' } }
  ],
  series: [
    {
      name: '营业额',
      type: 'bar',
      barWidth: 16,
      data: trend.value.turnover,
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [{ offset: 0, color: '#43b581' }, { offset: 1, color: '#c9ecd9' }]
        }
      }
    },
    {
      name: '订单量',
      type: 'line',
      yAxisIndex: 1,
      smooth: true,
      data: trend.value.orders,
      itemStyle: { color: '#f0a04b' },
      lineStyle: { width: 2.4 }
    }
  ]
}))

const userOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 44, right: 20, top: 30, bottom: 30 },
  xAxis: { type: 'category', data: users.value.dates, axisLine: { lineStyle: { color: '#dfe8e3' } }, axisLabel: { color: '#8b9a93' } },
  yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f5f2' } }, axisLabel: { color: '#8b9a93' } },
  series: [
    {
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      data: users.value.totalUsers || [],
      lineStyle: { color: '#3b82f6', width: 3 },
      itemStyle: { color: '#3b82f6' },
      areaStyle: {
        color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [{ offset: 0, color: 'rgba(59,130,246,0.28)' }, { offset: 1, color: 'rgba(59,130,246,0.02)' }]
        }
      }
    }
  ]
}))

const dishOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 10, right: 40, top: 10, bottom: 10, containLabel: true },
  xAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f5f2' } }, axisLabel: { color: '#8b9a93' } },
  yAxis: {
    type: 'category',
    inverse: true,
    data: dishes.value.map((d) => d.name),
    axisLine: { show: false },
    axisTick: { show: false },
    axisLabel: { color: '#44534c' }
  },
  series: [
    {
      type: 'bar',
      data: dishes.value.map((d) => d.value),
      barWidth: 13,
      itemStyle: {
        borderRadius: [0, 6, 6, 0],
        color: {
          type: 'linear', x: 0, y: 0, x2: 1, y2: 0,
          colorStops: [{ offset: 0, color: '#2f9e6e' }, { offset: 1, color: '#9fdec0' }]
        }
      },
      label: { show: true, position: 'right', color: '#6b7a73', fontSize: 11 }
    }
  ]
}))

const categoryOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} 份 ({d}%)' },
  legend: { bottom: 0, icon: 'circle', itemWidth: 8, itemHeight: 8 },
  series: [
    {
      type: 'pie',
      radius: ['42%', '68%'],
      center: ['50%', '45%'],
      itemStyle: { borderColor: '#fff', borderWidth: 2, borderRadius: 6 },
      label: { fontSize: 11 },
      data: categories.value.map((c) => ({ name: c.name, value: c.count })),
      color: ['#2f9e6e', '#f0a04b', '#5b8def', '#a78bfa', '#f472b6', '#34d399', '#facc15']
    }
  ]
}))

const merchantOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 10, right: 40, top: 10, bottom: 10, containLabel: true },
  xAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f5f2' } }, axisLabel: { color: '#8b9a93' } },
  yAxis: {
    type: 'category',
    inverse: true,
    data: merchants.value.map((m) => m.name),
    axisLine: { show: false },
    axisTick: { show: false },
    axisLabel: { color: '#44534c' }
  },
  series: [
    {
      type: 'bar',
      data: merchants.value.map((m) => Number(m.amount).toFixed(2)),
      barWidth: 13,
      itemStyle: { borderRadius: [0, 6, 6, 0], color: '#5b8def' },
      label: { show: true, position: 'right', color: '#6b7a73', fontSize: 11 }
    }
  ]
}))

async function load() {
  loading.value = true
  try {
    const params = { begin: range.value[0], end: range.value[1] }
    const [t, u, s, d, c, m, r] = await Promise.all([
      getTurnoverTrend(params),
      getUserGrowth(params),
      getOrderStatusStats({}),
      getTopDishes(params),
      getCategorySales(params),
      getMerchantRanking(params),
      getRiderRanking(params)
    ])
    trend.value = t
    users.value = u
    statusData.value = s || []
    dishes.value = (d || []).slice(0, 10)
    categories.value = c || []
    merchants.value = m || []
    riders.value = r || []

    summary.turnover = (t.turnover || []).reduce((a, b) => a + Number(b || 0), 0)
    summary.orders = (t.orders || []).reduce((a, b) => a + Number(b || 0), 0)
    const newUsers = (u.newUsers || []).reduce((a, b) => a + Number(b || 0), 0)
    summary.newUsers = newUsers
    const validOrders = summary.orders || 1
    summary.avg = summary.turnover / validOrders
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.head-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}
</style>

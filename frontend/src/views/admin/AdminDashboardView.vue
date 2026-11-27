<template>
  <div class="space-y-5">
    <div class="flex flex-wrap items-end justify-between gap-3">
      <div>
        <p class="text-[11.5px] font-bold uppercase tracking-[0.13em] text-brand-400">Platform overview</p>
        <h2 class="mt-1 text-[22px] font-bold tracking-[-0.04em] text-ink">平台运行概览</h2>
        <p class="mt-1 text-[11.5px] text-slate-500">
          平台数据实时更新
          <span v-if="lastUpdated"> · 更新于 {{ lastUpdated }}</span>
        </p>
      </div>
      <button
        type="button"
        class="flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3.5 py-2 text-[11.5px] font-semibold text-slate-500 shadow-sm transition hover:border-brand-200 hover:text-brand-600"
        :disabled="loading"
        @click="loadDashboard"
      >
        <RefreshCw class="h-3.5 w-3.5" :class="{ 'animate-spin': loading }" /> 刷新数据
      </button>
    </div>

    <div v-if="loading && !dashboard" class="grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
      <div v-for="index in 6" :key="index" class="skeleton h-[126px]" />
    </div>

    <div v-else-if="error && !dashboard" class="surface-card">
      <EmptyState icon="inbox" title="统计数据加载失败" :description="error">
        <el-button type="primary" plain @click="loadDashboard">重新加载</el-button>
      </EmptyState>
    </div>

    <template v-else-if="dashboard">
      <div class="grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
        <RouterLink
          v-for="card in statCards"
          :key="card.label"
          :to="card.to"
          class="group relative overflow-hidden rounded-2xl border border-slate-100 bg-white p-4 shadow-[0_10px_30px_-28px_rgba(40,42,80,.3)] transition hover:-translate-y-0.5 hover:border-brand-100 hover:shadow-[0_18px_40px_-30px_rgba(70,64,145,.35)]"
        >
          <div class="pointer-events-none absolute -right-6 -top-6 h-20 w-20 rounded-full opacity-0 blur-2xl transition group-hover:opacity-100" :class="card.glow" />
          <div class="relative flex items-start justify-between">
            <div>
              <p class="text-[12px] font-medium text-slate-500">{{ card.label }}</p>
              <p class="mt-2.5 text-[28px] font-bold leading-none tracking-[-0.045em] text-ink">{{ formatNumber(card.value) }}</p>
              <p class="mt-2 text-[11.5px] text-slate-400">{{ card.hint }}</p>
            </div>
            <div class="flex h-9 w-9 items-center justify-center rounded-xl" :class="card.soft">
              <component :is="card.icon" class="h-4 w-4" :class="card.color" />
            </div>
          </div>
          <ArrowUpRight class="absolute bottom-4 right-4 h-3.5 w-3.5 text-slate-200 transition group-hover:text-brand-400" />
        </RouterLink>
      </div>

      <div v-if="error" class="flex items-center justify-between rounded-xl border border-amber-100 bg-amber-50/60 px-4 py-2.5 text-[11.5px] text-amber-700">
        <span>刷新失败，当前展示的是上一次成功获取的数据。</span>
        <button type="button" class="font-semibold" @click="loadDashboard">重试</button>
      </div>

      <div class="grid gap-4 xl:grid-cols-[1.18fr_.82fr]">
        <section class="surface-card overflow-hidden">
          <div class="flex flex-wrap items-center justify-between gap-3 border-b border-slate-100 px-5 py-4">
            <div>
              <p class="text-[11px] font-bold uppercase tracking-[0.12em] text-brand-400">Last 7 days</p>
              <h3 class="mt-1 text-[14px] font-bold text-ink">近七天发布趋势</h3>
            </div>
            <div class="flex items-center gap-1 rounded-lg bg-slate-50 p-1">
              <button
                type="button"
                class="rounded-md px-2.5 py-1.5 text-[11px] font-semibold transition"
                :class="!showTrendTable ? 'bg-white text-brand-600 shadow-sm' : 'text-slate-400'"
                @click="showTrendTable = false"
              >
                图表
              </button>
              <button
                type="button"
                class="rounded-md px-2.5 py-1.5 text-[11px] font-semibold transition"
                :class="showTrendTable ? 'bg-white text-brand-600 shadow-sm' : 'text-slate-400'"
                @click="showTrendTable = true"
              >
                表格
              </button>
            </div>
          </div>
          <div class="px-3 pb-3 pt-2">
            <BaseChart v-if="!showTrendTable" :option="trendOption" :height="310" />
            <div v-else class="max-h-[320px] overflow-auto px-2">
              <table class="w-full text-left text-[12px]">
                <thead class="sticky top-0 bg-white text-[11px] uppercase tracking-wider text-slate-500">
                  <tr>
                    <th class="px-2 py-2.5 font-semibold">日期</th>
                    <th class="px-2 py-2.5 text-right font-semibold">失物发布</th>
                    <th class="px-2 py-2.5 text-right font-semibold">招领发布</th>
                  </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                  <tr v-for="point in dashboard.trend" :key="point.date" class="text-slate-600">
                    <td class="px-2 py-2.5">{{ point.date }}</td>
                    <td class="px-2 py-2.5 text-right tabular-nums">{{ point.lostCount }}</td>
                    <td class="px-2 py-2.5 text-right tabular-nums">{{ point.foundCount }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </section>

        <section class="surface-card overflow-hidden">
          <div class="flex flex-wrap items-center justify-between gap-3 border-b border-slate-100 px-5 py-4">
            <div>
              <p class="text-[11px] font-bold uppercase tracking-[0.12em] text-brand-400">By category</p>
              <h3 class="mt-1 text-[14px] font-bold text-ink">分类信息分布</h3>
            </div>
            <div class="flex items-center gap-1 rounded-lg bg-slate-50 p-1">
              <button
                type="button"
                class="rounded-md px-2.5 py-1.5 text-[11px] font-semibold transition"
                :class="!showCategoryTable ? 'bg-white text-brand-600 shadow-sm' : 'text-slate-400'"
                @click="showCategoryTable = false"
              >
                图表
              </button>
              <button
                type="button"
                class="rounded-md px-2.5 py-1.5 text-[11px] font-semibold transition"
                :class="showCategoryTable ? 'bg-white text-brand-600 shadow-sm' : 'text-slate-400'"
                @click="showCategoryTable = true"
              >
                表格
              </button>
            </div>
          </div>
          <div class="px-3 pb-3 pt-2">
            <BaseChart v-if="!showCategoryTable" :option="categoryOption" :height="342" />
            <div v-else class="max-h-[350px] overflow-auto px-2">
              <table class="w-full text-left text-[12px]">
                <thead class="sticky top-0 bg-white text-[11px] uppercase tracking-wider text-slate-500">
                  <tr>
                    <th class="px-2 py-2.5 font-semibold">分类</th>
                    <th class="px-2 py-2.5 text-right font-semibold">失物</th>
                    <th class="px-2 py-2.5 text-right font-semibold">招领</th>
                    <th class="px-2 py-2.5 text-right font-semibold">合计</th>
                  </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                  <tr v-for="stat in dashboard.categoryStats" :key="stat.name" class="text-slate-600">
                    <td class="px-2 py-2.5">{{ stat.name }}</td>
                    <td class="px-2 py-2.5 text-right tabular-nums">{{ stat.lostCount }}</td>
                    <td class="px-2 py-2.5 text-right tabular-nums">{{ stat.foundCount }}</td>
                    <td class="px-2 py-2.5 text-right font-semibold tabular-nums text-slate-700">{{ stat.lostCount + stat.foundCount }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </section>
      </div>

      <div class="grid gap-4 lg:grid-cols-[1fr_1fr]">
        <div class="surface-card p-5">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-[11px] font-bold uppercase tracking-[0.12em] text-brand-400">Quick actions</p>
              <h3 class="mt-1 text-[14px] font-bold text-ink">待办与快捷入口</h3>
            </div>
            <ShieldCheck class="h-4 w-4 text-slate-300" />
          </div>
          <div class="mt-4 grid grid-cols-2 gap-2.5">
            <RouterLink to="/admin/claims" class="group rounded-xl border border-slate-100 bg-slate-50/50 p-3 transition hover:border-brand-100 hover:bg-brand-50/40">
              <p class="text-[11.5px] font-semibold text-slate-600 group-hover:text-brand-600">处理认领申请</p>
              <p class="mt-1.5 text-[11px] text-slate-400">{{ dashboard.totals.pendingClaimCount }} 条待审核</p>
            </RouterLink>
            <RouterLink to="/admin/reports" class="group rounded-xl border border-slate-100 bg-slate-50/50 p-3 transition hover:border-brand-100 hover:bg-brand-50/40">
              <p class="text-[11.5px] font-semibold text-slate-600 group-hover:text-brand-600">查看举报</p>
              <p class="mt-1.5 text-[11px] text-slate-400">维护平台内容质量</p>
            </RouterLink>
            <RouterLink to="/admin/notices" class="group rounded-xl border border-slate-100 bg-slate-50/50 p-3 transition hover:border-brand-100 hover:bg-brand-50/40">
              <p class="text-[11.5px] font-semibold text-slate-600 group-hover:text-brand-600">发布公告</p>
              <p class="mt-1.5 text-[11px] text-slate-400">向校园用户同步信息</p>
            </RouterLink>
            <RouterLink to="/admin/categories" class="group rounded-xl border border-slate-100 bg-slate-50/50 p-3 transition hover:border-brand-100 hover:bg-brand-50/40">
              <p class="text-[11.5px] font-semibold text-slate-600 group-hover:text-brand-600">分类配置</p>
              <p class="mt-1.5 text-[11px] text-slate-400">调整分类与排序</p>
            </RouterLink>
          </div>
        </div>

        <div class="relative overflow-hidden rounded-[24px] border border-white bg-gradient-to-br from-brand-50 to-sky-50 p-5">
          <div class="pointer-events-none absolute -right-8 -top-8 h-32 w-32 rounded-full bg-white/60 blur-2xl" />
          <div class="relative">
            <p class="text-[11px] font-bold uppercase tracking-[0.13em] text-brand-400">Platform health</p>
            <h3 class="mt-1 text-[14px] font-bold text-ink">让每一次重逢都有记录</h3>
            <p class="mt-2 max-w-[430px] text-[11.5px] leading-5 text-slate-500">
              当前已有 {{ dashboard.totals.activeMatchCount }} 条智能匹配线索、{{ dashboard.totals.returnedCount }} 件物品完成归还。
              请定期查看待审核认领和用户举报，保持流程顺畅。
            </p>
            <div class="mt-4 flex flex-wrap gap-2">
              <RouterLink to="/admin/claims" class="rounded-full bg-white px-3.5 py-2 text-[11px] font-semibold text-brand-600 shadow-sm transition hover:-translate-y-0.5">前往认领管理</RouterLink>
              <RouterLink to="/admin/lost" class="rounded-full border border-white/80 bg-white/45 px-3.5 py-2 text-[11px] font-semibold text-slate-500 backdrop-blur transition hover:bg-white">
                查看失物信息
              </RouterLink>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  AlertTriangle,
  ArrowUpRight,
  BadgeCheck,
  HandHeart,
  PackageSearch,
  RefreshCw,
  ShieldCheck,
  Sparkles,
  Users,
  ClipboardList
} from 'lucide-vue-next'
import BaseChart from '@/components/BaseChart.vue'
import EmptyState from '@/components/EmptyState.vue'
import { getDashboard } from '@/api/admin'

const dashboard = ref(null)
const loading = ref(true)
const error = ref('')
const lastUpdated = ref('')
const showTrendTable = ref(false)
const showCategoryTable = ref(false)

// 使用 dataviz 参考调色板中已验证的蓝 / 橙组合，保证色觉障碍下的区分度。
const SERIES_LOST = '#2a78d6'
const SERIES_FOUND = '#eb6834'
const CHART_TEXT = '#52514e'
const CHART_MUTED = '#898781'
const CHART_GRID = '#e1e0d9'
const CHART_BASELINE = '#c3c2b7'

const statCards = computed(() => {
  const totals = dashboard.value?.totals || {}
  return [
    { label: '注册用户', value: totals.userCount || 0, hint: '平台全部账号', icon: Users, soft: 'bg-brand-50', color: 'text-brand-500', glow: 'bg-brand-200/50', to: '/admin/users' },
    { label: '失物信息', value: totals.lostCount || 0, hint: '累计发布数量', icon: PackageSearch, soft: 'bg-sky-50', color: 'text-sky-500', glow: 'bg-sky-200/50', to: '/admin/lost' },
    { label: '招领信息', value: totals.foundCount || 0, hint: '累计发布数量', icon: HandHeart, soft: 'bg-emerald-50', color: 'text-emerald-500', glow: 'bg-emerald-200/50', to: '/admin/found' },
    { label: '成功归还', value: totals.returnedCount || 0, hint: '已完成交接的物品', icon: BadgeCheck, soft: 'bg-amber-50', color: 'text-amber-500', glow: 'bg-amber-200/50', to: '/admin/found' },
    { label: '待审核认领', value: totals.pendingClaimCount || 0, hint: '需要管理员/发布者关注', icon: ClipboardList, soft: 'bg-rose-50', color: 'text-rose-400', glow: 'bg-rose-200/50', to: '/admin/claims' },
    { label: '匹配记录', value: totals.activeMatchCount || 0, hint: '智能算法生成的线索', icon: Sparkles, soft: 'bg-violet-50', color: 'text-violet-500', glow: 'bg-violet-200/50', to: '/admin/lost' }
  ]
})

const trendOption = computed(() => {
  const points = dashboard.value?.trend || []
  return {
    color: [SERIES_LOST, SERIES_FOUND],
    textStyle: { fontFamily: 'Avenir Next, Segoe UI, PingFang SC, sans-serif', color: CHART_TEXT },
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#ffffff',
      borderColor: '#e5e7f0',
      borderWidth: 1,
      padding: [10, 12],
      textStyle: { color: CHART_TEXT, fontSize: 12 },
      axisPointer: { type: 'line', lineStyle: { color: CHART_BASELINE, width: 1 } },
      valueFormatter: (value) => `${value} 条`
    },
    legend: {
      top: 4,
      right: 10,
      icon: 'line',
      itemWidth: 16,
      itemHeight: 2,
      itemGap: 18,
      textStyle: { color: CHART_TEXT, fontSize: 11 }
    },
    grid: { left: 34, right: 22, top: 44, bottom: 30 },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: points.map((point) => point.date),
      axisLine: { lineStyle: { color: CHART_BASELINE } },
      axisTick: { show: false },
      axisLabel: { color: CHART_MUTED, fontSize: 10.5, margin: 12 }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: CHART_GRID, width: 1, type: 'solid' } },
      axisLabel: { color: CHART_MUTED, fontSize: 10.5 },
      axisLine: { show: false },
      axisTick: { show: false }
    },
    series: [
      {
        name: '失物发布',
        type: 'line',
        data: points.map((point) => point.lostCount),
        smooth: false,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { width: 2, color: SERIES_LOST },
        itemStyle: { color: SERIES_LOST, borderColor: '#ffffff', borderWidth: 2 },
        emphasis: { focus: 'series' }
      },
      {
        name: '招领发布',
        type: 'line',
        data: points.map((point) => point.foundCount),
        smooth: false,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { width: 2, color: SERIES_FOUND },
        itemStyle: { color: SERIES_FOUND, borderColor: '#ffffff', borderWidth: 2 },
        emphasis: { focus: 'series' }
      }
    ]
  }
})

const categoryOption = computed(() => {
  const stats = dashboard.value?.categoryStats || []
  return {
    color: [SERIES_LOST, SERIES_FOUND],
    textStyle: { fontFamily: 'Avenir Next, Segoe UI, PingFang SC, sans-serif', color: CHART_TEXT },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow', shadowStyle: { color: 'rgba(117,104,232,0.04)' } },
      backgroundColor: '#ffffff',
      borderColor: '#e5e7f0',
      borderWidth: 1,
      padding: [10, 12],
      textStyle: { color: CHART_TEXT, fontSize: 12 },
      valueFormatter: (value) => `${value} 条`
    },
    legend: {
      top: 2,
      right: 10,
      icon: 'roundRect',
      itemWidth: 12,
      itemHeight: 6,
      itemGap: 16,
      textStyle: { color: CHART_TEXT, fontSize: 11 }
    },
    grid: { left: 76, right: 22, top: 38, bottom: 22 },
    xAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: CHART_GRID, width: 1, type: 'solid' } },
      axisLabel: { color: CHART_MUTED, fontSize: 10.5 },
      axisLine: { show: false },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'category',
      inverse: true,
      data: stats.map((stat) => stat.name),
      axisLine: { lineStyle: { color: CHART_BASELINE } },
      axisTick: { show: false },
      axisLabel: { color: CHART_TEXT, fontSize: 10.5, margin: 10 }
    },
    series: [
      {
        name: '失物',
        type: 'bar',
        data: stats.map((stat) => stat.lostCount),
        barMaxWidth: 9,
        barGap: '35%',
        itemStyle: { color: SERIES_LOST, borderRadius: [0, 4, 4, 0] },
        emphasis: { focus: 'series' }
      },
      {
        name: '招领',
        type: 'bar',
        data: stats.map((stat) => stat.foundCount),
        barMaxWidth: 9,
        itemStyle: { color: SERIES_FOUND, borderRadius: [0, 4, 4, 0] },
        emphasis: { focus: 'series' }
      }
    ]
  }
})

function formatNumber(value) {
  return new Intl.NumberFormat('zh-CN').format(Number(value) || 0)
}

async function loadDashboard() {
  loading.value = true
  error.value = ''
  try {
    dashboard.value = await getDashboard()
    lastUpdated.value = new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } catch (err) {
    error.value = err.message || '统计数据加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(loadDashboard)
</script>

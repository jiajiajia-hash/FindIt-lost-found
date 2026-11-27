<template>
  <div class="page-space">
    <div class="site-container">
      <section class="relative overflow-hidden rounded-[32px] border border-white bg-[#2b2a43] px-6 py-9 text-white shadow-[0_30px_80px_-50px_rgba(39,35,100,.6)] sm:px-9 sm:py-11 lg:px-12">
        <div class="pointer-events-none absolute -right-24 -top-36 h-96 w-96 rounded-full bg-brand-500/25 blur-3xl" />
        <div class="pointer-events-none absolute -bottom-36 left-1/3 h-80 w-80 rounded-full bg-sky-400/10 blur-3xl" />
        <div class="dot-grid pointer-events-none absolute inset-0 opacity-[0.06]" />
        <div class="relative grid items-center gap-9 lg:grid-cols-[1.15fr_.85fr]">
          <div>
            <div class="inline-flex items-center gap-2 rounded-full border border-white/10 bg-white/[0.07] px-3 py-1.5 text-[11px] font-bold uppercase tracking-[0.16em] text-white/60 backdrop-blur">
              <Sparkles class="h-3 w-3 text-brand-300" />
              Explainable Matching
            </div>
            <h1 class="mt-5 text-[31px] font-bold leading-[1.25] tracking-[-0.028em] sm:text-[41px]">
              你的物品，<br />
              正在被<span class="text-[#c8c0ff]">认真寻找。</span>
            </h1>
            <p class="mt-4 max-w-[540px] text-[13px] leading-6 text-white/65">
              FindIt 只展示 50 分以上的匹配线索。每条线索都附带综合评分、五个维度的明细和可解释理由。
              分数是起点，线下核验才是确认所有权的关键。
            </p>
            <div class="mt-6 flex flex-wrap items-center gap-3">
              <button
                type="button"
                class="flex items-center gap-2 rounded-full bg-white px-5 py-3 text-[12px] font-semibold text-slate-700 transition hover:-translate-y-0.5 hover:bg-brand-50 disabled:cursor-wait disabled:opacity-60"
                :disabled="recalculating"
                @click="recalculate"
              >
                <RefreshCw class="h-3.5 w-3.5" :class="{ 'animate-spin': recalculating }" />
                {{ recalculating ? '正在重新分析…' : '重新计算匹配' }}
              </button>
              <RouterLink
                to="/publish"
                class="flex items-center gap-2 rounded-full border border-white/15 px-5 py-3 text-[12px] font-semibold text-white/80 transition hover:bg-white/10"
              >
                <Plus class="h-3.5 w-3.5" /> 发布新线索
              </RouterLink>
            </div>
          </div>

          <div class="relative mx-auto w-full max-w-[360px]">
            <div class="rounded-[26px] border border-white/10 bg-white/[0.06] p-5 backdrop-blur-md">
              <div class="flex items-center justify-between">
                <div class="flex items-center gap-2">
                  <div class="flex h-7 w-7 items-center justify-center rounded-lg bg-brand-500/80">
                    <ScanSearch class="h-3.5 w-3.5" />
                  </div>
                  <div>
                    <p class="text-[12px] font-semibold text-white/85">评分维度</p>
                    <p class="text-[10px] text-white/45">当前算法权重</p>
                  </div>
                </div>
                <span class="text-[10px] text-white/40">WEIGHTS</span>
              </div>
              <div v-if="configLoading" class="mt-4 space-y-3">
                <div v-for="index in 5" :key="index" class="h-6 animate-pulse rounded-lg bg-white/5" />
              </div>
              <div v-else class="mt-4 space-y-3">
                <div v-for="weight in weights" :key="weight.label" class="flex items-center gap-3">
                  <span class="w-[64px] text-[11px] text-white/60">{{ weight.label }}</span>
                  <div class="h-1.5 flex-1 overflow-hidden rounded-full bg-white/10">
                    <div class="h-full rounded-full bg-gradient-to-r from-brand-400 to-sky-300" :style="{ width: `${weight.percent}%` }" />
                  </div>
                  <span class="w-7 text-right text-[11px] font-semibold text-white/70">{{ weight.percent }}%</span>
                </div>
              </div>
              <div class="mt-4 flex items-center justify-between rounded-xl border border-white/[0.07] bg-black/10 px-3 py-2.5">
                <span class="text-[10px] text-white/45">高度匹配门槛</span>
                <span class="text-[11.5px] font-semibold text-emerald-300">{{ config?.highThreshold || '—' }} 分</span>
              </div>
            </div>
            <div class="absolute -bottom-4 -left-4 hidden items-center gap-2 rounded-xl bg-white px-3 py-2 text-slate-600 shadow-xl sm:flex">
              <ShieldCheck class="h-3.5 w-3.5 text-emerald-500" />
              <span class="text-[11px] font-semibold text-slate-600">评分不构成所有权证明</span>
            </div>
          </div>
        </div>
      </section>

      <div class="mt-5 grid gap-3 sm:grid-cols-3">
        <div v-for="level in levelGuide" :key="level.key" class="flex items-center gap-3 rounded-2xl border border-slate-100 bg-white px-4 py-3.5">
          <span class="h-8 w-1 rounded-full" :style="{ background: level.color }" />
          <div>
            <p class="text-[12px] font-semibold text-slate-700">{{ level.label }}</p>
            <p class="mt-0.5 text-[11px] text-slate-400">{{ level.range }}</p>
          </div>
          <span class="ml-auto rounded-full px-2 py-0.5 text-[10px] font-semibold" :class="level.soft">{{ level.hint }}</span>
        </div>
      </div>

      <div class="mt-9 flex flex-wrap items-end justify-between gap-4">
        <div>
          <p class="text-[11.5px] font-bold uppercase tracking-[0.13em] text-brand-400">Your matches</p>
          <h2 class="mt-1.5 text-[22px] font-bold tracking-[-0.035em] text-ink">为你发现的匹配线索</h2>
          <p class="mt-1.5 text-[12px] text-slate-400">仅展示与你发布的信息相关的匹配记录</p>
        </div>
        <div class="flex items-center gap-2 rounded-full border border-slate-200/80 bg-white px-3.5 py-2 text-[11.5px] text-slate-400">
          <span class="h-1.5 w-1.5 rounded-full bg-emerald-400" />
          共 {{ total }} 条匹配线索
        </div>
      </div>

      <div v-if="loading" class="mt-5 space-y-4">
        <div v-for="index in 3" :key="index" class="surface-card p-6">
          <div class="skeleton mb-5 h-4 w-1/4" />
          <div class="grid gap-5 sm:grid-cols-[1fr_120px_1fr]">
            <div class="skeleton h-28" />
            <div class="skeleton mx-auto h-20 w-20 !rounded-full" />
            <div class="skeleton h-28" />
          </div>
        </div>
      </div>

      <div v-else-if="error" class="surface-card mt-5">
        <EmptyState icon="inbox" title="匹配线索加载失败" :description="error">
          <el-button type="primary" plain @click="loadMatches">重新加载</el-button>
        </EmptyState>
      </div>

      <div v-else-if="!matches.length" class="surface-card mt-5">
        <EmptyState
          icon="sparkles"
          title="暂时还没有匹配线索"
          description="发布失物或招领信息后，系统会自动从五个维度分析已有记录。若已有信息尚未产生匹配，可以点击上方重新计算。"
        >
          <div class="flex flex-wrap justify-center gap-2">
            <el-button type="primary" @click="router.push('/publish')">发布一条线索</el-button>
            <el-button plain @click="router.push('/lost')">浏览失物广场</el-button>
          </div>
        </EmptyState>
      </div>

      <div v-else class="mt-5 space-y-4">
        <article
          v-for="match in matches"
          :key="match.id"
          class="surface-card group overflow-hidden transition hover:border-brand-100 hover:shadow-[0_22px_55px_-38px_rgba(61,54,130,.35)]"
        >
          <div class="flex flex-wrap items-center justify-between gap-2 border-b border-slate-100/80 bg-slate-50/45 px-5 py-3">
            <div class="flex items-center gap-2">
              <span class="rounded-full px-2.5 py-1 text-[11px] font-bold" :class="levelMeta(match.level).soft">
                {{ match.levelLabel }}
              </span>
              <span class="flex items-center gap-1 text-[11px] text-slate-400">
                <Clock3 class="h-3 w-3" /> {{ relativeTime(match.createdAt) }}更新
              </span>
            </div>
            <div class="flex items-center gap-3 text-[11px] text-slate-400">
              <span class="flex items-center gap-1"><ShieldCheck class="h-3 w-3 text-emerald-400" /> 仅作线索参考</span>
              <span class="hidden text-slate-200 sm:inline">|</span>
              <span class="hidden sm:inline">匹配记录 #{{ match.id }}</span>
            </div>
          </div>

          <div class="p-5 sm:p-6">
            <div class="grid items-center gap-5 sm:grid-cols-[1fr_110px_1fr]">
              <button type="button" class="group/item min-w-0 rounded-2xl border border-slate-100 bg-slate-50/40 p-3.5 text-left transition hover:bg-brand-50/40" @click="openItem(match.lostItem)">
                <div class="flex items-center gap-2">
                  <span class="rounded-full bg-brand-50 px-2 py-0.5 text-[11px] font-semibold text-brand-500">失物</span>
                  <span v-if="match.involvesMyLost" class="rounded-full bg-rose-50 px-2 py-0.5 text-[11px] font-semibold text-rose-400">我的信息</span>
                </div>
                <div class="mt-2.5 flex items-center gap-3">
                  <div class="h-[62px] w-[72px] shrink-0 overflow-hidden rounded-xl bg-white">
                    <ItemVisual :item="match.lostItem" />
                  </div>
                  <div class="min-w-0 flex-1">
                    <p class="line-clamp-1 text-[13px] font-semibold text-slate-700 group-hover/item:text-brand-600">{{ match.lostItem?.name }}</p>
                    <p class="mt-1 flex items-center gap-1 text-[11.5px] text-slate-500">
                      <MapPin class="h-3 w-3" /> {{ match.lostItem?.location }}
                    </p>
                    <p class="mt-1 text-[11.5px] text-slate-500">{{ formatDateTime(match.lostItem?.eventTime) }}</p>
                  </div>
                </div>
              </button>

              <div class="flex flex-col items-center gap-1.5">
                <ScoreRing :score="match.totalScore" :size="84" :thickness="5" :color="levelMeta(match.level).color" show-label />
                <span class="text-[10px] font-medium text-slate-400">综合匹配度</span>
              </div>

              <button type="button" class="group/item min-w-0 rounded-2xl border border-slate-100 bg-slate-50/40 p-3.5 text-left transition hover:bg-sky-50/40" @click="openItem(match.foundItem)">
                <div class="flex items-center gap-2">
                  <span class="rounded-full bg-sky-50 px-2 py-0.5 text-[11px] font-semibold text-sky-500">招领</span>
                  <span v-if="match.involvesMyFound" class="rounded-full bg-rose-50 px-2 py-0.5 text-[11px] font-semibold text-rose-400">我的信息</span>
                </div>
                <div class="mt-2.5 flex items-center gap-3">
                  <div class="h-[62px] w-[72px] shrink-0 overflow-hidden rounded-xl bg-white">
                    <ItemVisual :item="match.foundItem" />
                  </div>
                  <div class="min-w-0 flex-1">
                    <p class="line-clamp-1 text-[13px] font-semibold text-slate-700 group-hover/item:text-sky-600">{{ match.foundItem?.name }}</p>
                    <p class="mt-1 flex items-center gap-1 text-[11.5px] text-slate-500">
                      <MapPin class="h-3 w-3" /> {{ match.foundItem?.location }}
                    </p>
                    <p class="mt-1 text-[11.5px] text-slate-500">{{ formatDateTime(match.foundItem?.eventTime) }}</p>
                  </div>
                </div>
              </button>
            </div>

            <div class="mt-5 rounded-2xl border border-slate-100 bg-white p-4">
              <div class="mb-3 flex items-center justify-between">
                <p class="flex items-center gap-1.5 text-[11.5px] font-semibold text-slate-500">
                  <SlidersHorizontal class="h-3 w-3 text-brand-400" /> 五维评分明细
                </p>
                <span class="text-[11px] text-slate-400">加权综合得分 {{ match.totalScore }}</span>
              </div>
              <div class="grid gap-x-6 gap-y-3 sm:grid-cols-2 lg:grid-cols-5">
                <div v-for="dimension in dimensionsOf(match)" :key="dimension.label">
                  <div class="mb-1 flex items-center justify-between text-[11px]">
                    <span class="text-slate-500">{{ dimension.label }}</span>
                    <span class="font-bold text-slate-700">{{ dimension.value }}</span>
                  </div>
                  <div class="h-1.5 overflow-hidden rounded-full bg-slate-100">
                    <div class="h-full rounded-full" :style="{ width: `${dimension.value}%`, background: dimension.color }" />
                  </div>
                </div>
              </div>
              <div class="mt-4 flex flex-wrap gap-1.5 border-t border-slate-100 pt-3">
                <span
                  v-for="reason in match.reasons"
                  :key="reason"
                  class="inline-flex items-center gap-1 rounded-full bg-slate-50 px-2.5 py-1 text-[11px] text-slate-600"
                >
                  <CheckCircle2 class="h-2.5 w-2.5 text-emerald-400" />
                  {{ reason }}
                </span>
              </div>
            </div>

            <div class="mt-4 flex flex-wrap items-center justify-between gap-2">
              <p class="flex items-center gap-1.5 text-[11px] text-slate-500">
                <Info class="h-3.5 w-3.5" /> 若匹配属实，建议先通过详情查看双方信息，再发起认领。
              </p>
              <div class="flex items-center gap-2">
                <button type="button" class="min-h-[32px] rounded-full border border-slate-200 px-3.5 py-1.5 text-[11px] font-medium text-slate-600 transition hover:border-brand-200 hover:text-brand-600" @click="openItem(match.lostItem)">查看失物详情</button>
                <button type="button" class="min-h-[32px] rounded-full bg-brand-50 px-3.5 py-1.5 text-[11px] font-semibold text-brand-600 transition hover:bg-brand-100" @click="openItem(match.foundItem)">查看招领详情</button>
              </div>
            </div>
          </div>
        </article>

        <PaginationBar :total="total" :current="page" :size="pageSize" :pages="pages" @change="changePage" />
      </div>

      <div class="mt-10 flex items-start gap-3 rounded-2xl border border-amber-100/80 bg-amber-50/50 p-4 sm:p-5">
        <ShieldCheck class="mt-0.5 h-4 w-4 shrink-0 text-amber-500" />
        <p class="text-[11.5px] leading-5 text-amber-700/70">
          智能匹配只根据公开信息进行文本和数值相似度分析，不会读取招领私密验证特征，也不代表物品所有权。
          认领过程中请遵循平台审核流程，并在校内公共场所完成核验和交接。
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  CheckCircle2,
  Clock3,
  Info,
  MapPin,
  Plus,
  RefreshCw,
  ScanSearch,
  ShieldCheck,
  SlidersHorizontal,
  Sparkles
} from 'lucide-vue-next'
import ScoreRing from '@/components/ScoreRing.vue'
import ItemVisual from '@/components/ItemVisual.vue'
import EmptyState from '@/components/EmptyState.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import { getMatches, getMatchConfig, recalculateMatches } from '@/api/matches'
import { formatDateTime, levelMap, relativeTime } from '@/utils/format'

const router = useRouter()

const matches = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 8
const pages = ref(0)
const loading = ref(true)
const error = ref('')
const recalculating = ref(false)
const config = ref(null)
const configLoading = ref(true)

const levelGuide = computed(() => {
  const high = config.value?.highThreshold ?? 85
  const medium = config.value?.mediumThreshold ?? 70
  const possible = config.value?.possibleThreshold ?? 50
  return [
    { key: 'HIGH', label: '高度匹配', range: `${high}–100 分`, hint: '优先核验', color: '#7568e8', soft: 'bg-brand-50 text-brand-600' },
    { key: 'MEDIUM', label: '较高匹配', range: `${medium}–${high - 1} 分`, hint: '值得关注', color: '#6b9fe4', soft: 'bg-sky-50 text-sky-600' },
    { key: 'POSSIBLE', label: '可能匹配', range: `${possible}–${medium - 1} 分`, hint: '谨慎判断', color: '#dca55e', soft: 'bg-amber-50 text-amber-600' }
  ]
})

const weights = computed(() => {
  if (!config.value) return []
  return [
    { label: '名称与分类', percent: Math.round(config.value.nameWeight * 100) },
    { label: '地点', percent: Math.round(config.value.locationWeight * 100) },
    { label: '时间', percent: Math.round(config.value.timeWeight * 100) },
    { label: '颜色', percent: Math.round(config.value.colorWeight * 100) },
    { label: '详细特征', percent: Math.round(config.value.featureWeight * 100) }
  ]
})

function levelMeta(level) {
  const map = {
    HIGH: { color: levelMap.HIGH.color, soft: 'bg-brand-50 text-brand-600' },
    MEDIUM: { color: levelMap.MEDIUM.color, soft: 'bg-sky-50 text-sky-600' },
    POSSIBLE: { color: levelMap.POSSIBLE.color, soft: 'bg-amber-50 text-amber-600' },
    LOW: { color: levelMap.LOW.color, soft: 'bg-slate-100 text-slate-500' }
  }
  return map[level] || map.LOW
}

function dimensionsOf(match) {
  const name = Math.round((config.value?.nameWeight ?? 0.3) * 100)
  const location = Math.round((config.value?.locationWeight ?? 0.25) * 100)
  const time = Math.round((config.value?.timeWeight ?? 0.2) * 100)
  const color = Math.round((config.value?.colorWeight ?? 0.15) * 100)
  const feature = Math.round((config.value?.featureWeight ?? 0.1) * 100)
  return [
    { label: `名称与分类 · ${name}%`, value: match.nameScore, color: 'linear-gradient(90deg,#7568e8,#aa9ff4)' },
    { label: `地点 · ${location}%`, value: match.locationScore, color: 'linear-gradient(90deg,#6f9fe4,#9dc7f7)' },
    { label: `时间 · ${time}%`, value: match.timeScore, color: 'linear-gradient(90deg,#68b599,#9fd6c3)' },
    { label: `颜色 · ${color}%`, value: match.colorScore, color: 'linear-gradient(90deg,#d7a35e,#efcc90)' },
    { label: `详细特征 · ${feature}%`, value: match.featureScore, color: 'linear-gradient(90deg,#dc8da4,#edb9c9)' }
  ]
}

function openItem(brief) {
  if (!brief) return
  router.push(`/${brief.type === 'FOUND' ? 'found' : 'lost'}/${brief.id}`)
}

async function loadMatches() {
  loading.value = true
  error.value = ''
  try {
    const data = await getMatches({ page: page.value, size: pageSize })
    matches.value = data.records || []
    total.value = data.total || 0
    pages.value = data.pages || 0
  } catch (err) {
    error.value = err.message || '匹配线索加载失败'
    matches.value = []
  } finally {
    loading.value = false
  }
}

async function loadConfig() {
  configLoading.value = true
  try {
    config.value = await getMatchConfig()
  } catch {
    config.value = null
  } finally {
    configLoading.value = false
  }
}

async function recalculate() {
  if (recalculating.value) return
  recalculating.value = true
  try {
    await recalculateMatches()
    ElMessage.success('匹配结果已重新分析')
    page.value = 1
    await loadMatches()
  } catch {
    // HTTP 层已提示
  } finally {
    recalculating.value = false
  }
}

function changePage(nextPage) {
  page.value = nextPage
  loadMatches()
  window.scrollTo({ top: 320, behavior: 'smooth' })
}

onMounted(() => {
  loadConfig()
  loadMatches()
})
</script>

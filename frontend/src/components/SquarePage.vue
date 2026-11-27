<template>
  <div class="page-space">
    <div class="site-container">
      <section
        class="relative overflow-hidden rounded-[26px] border border-white/70 px-5 py-7 shadow-soft sm:rounded-[32px] sm:px-10 sm:py-10 lg:px-14 lg:py-11"
        :class="config.heroClass"
      >
        <div class="pointer-events-none absolute -right-20 -top-28 h-80 w-80 rounded-full bg-white/55 blur-2xl" />
        <div class="pointer-events-none absolute -bottom-32 left-1/3 h-64 w-64 rounded-full bg-white/35 blur-3xl" />
        <div class="relative grid items-center gap-8 lg:grid-cols-[1.3fr_.7fr]">
          <div>
            <span class="inline-flex items-center gap-2 rounded-full border border-white/80 bg-white/65 px-3 py-1.5 text-[10.5px] font-bold uppercase tracking-[0.14em]" :class="config.accentText">
              <span class="h-1.5 w-1.5 rounded-full bg-current" />
              {{ config.eyebrow }}
            </span>
            <h1 class="mt-3.5 text-balance text-[26px] font-bold leading-[1.26] tracking-[-0.025em] text-ink sm:text-[36px] lg:text-[42px]">
              {{ config.title }}
            </h1>
            <p class="mt-2.5 max-w-[500px] text-[12.5px] leading-6 text-slate-500 sm:text-[13.5px] sm:leading-7">
              {{ config.description }}
            </p>
            <div class="mt-5 flex flex-wrap items-center gap-2.5 sm:mt-6 sm:gap-3">
              <button
                type="button"
                class="flex items-center gap-2 rounded-full bg-white px-4 py-2.5 text-[12px] font-semibold text-ink shadow-sm transition hover:-translate-y-0.5 hover:shadow-md sm:px-5 sm:py-3 sm:text-[12.5px]"
                @click="goPublish"
              >
                <Plus class="h-4 w-4" :class="config.accentText" />
                {{ config.publishLabel }}
              </button>
              <div class="flex items-center gap-2 rounded-full border border-white/70 bg-white/35 px-3 py-2 text-[10.5px] font-medium text-slate-500 backdrop-blur sm:px-3.5 sm:py-2.5 sm:text-[11.5px]">
                <Sparkles class="h-3.5 w-3.5" :class="config.accentText" />
                平台已收录 <strong class="font-bold text-ink">{{ total }}</strong> 条公开信息
              </div>
            </div>
          </div>

          <div class="relative hidden h-[178px] lg:block">
            <div class="absolute right-4 top-1 h-[140px] w-[230px] rotate-[5deg] rounded-[24px] border border-white/70 bg-white/35 backdrop-blur-sm" />
            <div class="absolute right-9 top-5 h-[140px] w-[230px] -rotate-[2deg] rounded-[24px] border border-white/80 bg-white/65 shadow-xl shadow-slate-400/10 backdrop-blur">
              <div class="flex items-center justify-between border-b border-slate-100/80 px-4 py-3">
                <div class="flex items-center gap-2">
                  <div class="h-2 w-2 rounded-full bg-rose-300" />
                  <div class="h-2 w-2 rounded-full bg-amber-300" />
                  <div class="h-2 w-2 rounded-full bg-emerald-300" />
                </div>
                <span class="text-[10px] font-semibold uppercase tracking-[0.12em] text-slate-400">Live Feed</span>
              </div>
              <div class="px-4 py-3">
                <div class="flex gap-3">
                  <div class="flex h-11 w-11 items-center justify-center rounded-2xl" :class="config.softBlock">
                    <component :is="config.icon" class="h-5 w-5" :class="config.accentText" />
                  </div>
                  <div class="flex-1 space-y-2 pt-1">
                    <div class="h-2 w-3/4 rounded-full bg-slate-200/90" />
                    <div class="h-1.5 w-1/2 rounded-full bg-slate-100" />
                  </div>
                </div>
                <div class="mt-3 flex items-center justify-between rounded-xl bg-slate-50/80 px-3 py-2">
                  <div class="flex items-center gap-1.5 text-[10px] text-slate-400">
                    <MapPin class="h-2.5 w-2.5" /> 校园内
                  </div>
                  <span class="text-[10px] font-semibold" :class="config.accentText">正在寻找线索</span>
                </div>
              </div>
            </div>
            <div class="absolute -bottom-1 left-0 flex h-12 w-12 items-center justify-center rounded-2xl bg-white shadow-lg shadow-slate-400/15">
              <Search class="h-5 w-5" :class="config.accentText" />
            </div>
            <div class="absolute bottom-8 left-12 h-2 w-2 rounded-full bg-white" />
          </div>
        </div>
      </section>

      <section ref="listTop" class="surface-card relative z-10 mt-5 p-4 sm:p-5">
        <div class="scroll-fade-x">
          <div class="no-scrollbar flex gap-2 overflow-x-auto pb-1">
            <button
              type="button"
              class="shrink-0 rounded-full px-3.5 py-2 text-[12px] font-semibold transition"
              :class="!filters.categoryId ? 'bg-brand-500 text-white shadow-md shadow-brand-500/20' : 'bg-slate-50 text-slate-500 hover:bg-brand-50 hover:text-brand-600'"
              @click="selectCategory('')"
            >
              全部分类
            </button>
            <button
              v-for="category in categories"
              :key="category.id"
              type="button"
              class="flex shrink-0 items-center gap-1.5 rounded-full px-3 py-2 text-[12px] font-semibold transition"
              :class="
                String(filters.categoryId) === String(category.id)
                  ? 'bg-brand-500 text-white shadow-md shadow-brand-500/20'
                  : 'bg-slate-50 text-slate-500 hover:bg-brand-50 hover:text-brand-600'
              "
              @click="selectCategory(category.id)"
            >
              <CategoryIcon
                :icon="category.icon"
                :color="String(filters.categoryId) === String(category.id) ? '#ffffff' : category.color"
                :size="22"
              />
              {{ category.name }}
            </button>
          </div>
        </div>

        <div class="mt-4 border-t border-slate-100 pt-4">
          <div class="flex gap-2.5">
            <el-input
              v-model="filters.keyword"
              placeholder="搜索物品名称、描述或地点…"
              clearable
              size="large"
              class="min-w-0 flex-1"
              @keyup.enter="search"
            >
              <template #prefix><Search class="h-4 w-4 text-slate-400" /></template>
            </el-input>
            <el-button type="primary" size="large" class="w-[88px] shrink-0 lg:w-[112px]" :loading="loading" @click="search">
              搜索
            </el-button>
          </div>

          <div class="mt-2 flex items-center justify-between lg:hidden">
            <button
              type="button"
              class="flex min-h-[34px] items-center gap-1.5 rounded-full px-1 text-[12px] font-semibold text-slate-600"
              @click="showAdvancedFilters = !showAdvancedFilters"
            >
              <SlidersHorizontal class="h-3.5 w-3.5 text-brand-500" />
              {{ showAdvancedFilters ? '收起筛选' : '更多筛选' }}
              <span v-if="activeFilterCount" class="rounded-full bg-brand-50 px-1.5 py-0.5 text-[10px] font-bold text-brand-600">
                {{ activeFilterCount }}
              </span>
            </button>
            <button
              type="button"
              class="flex min-h-[34px] items-center gap-1 rounded-full px-2 text-[11px] font-medium text-slate-400"
              @click="resetFilters"
            >
              <RotateCcw class="h-3.5 w-3.5" /> 重置
            </button>
          </div>

          <div
            class="mt-2.5 grid-cols-2 gap-2.5 lg:grid lg:grid-cols-[1fr_1fr_1fr_1.2fr_auto]"
            :class="showAdvancedFilters ? 'grid' : 'hidden'"
          >
            <el-select v-model="filters.categoryId" size="large" placeholder="全部分类" clearable @change="search">
              <el-option
                v-for="category in categories"
                :key="category.id"
                :label="category.name"
                :value="category.id"
              />
            </el-select>
            <el-select v-model="filters.color" size="large" placeholder="物品颜色" clearable @change="search">
              <el-option v-for="color in colorOptions" :key="color.name" :label="color.name" :value="color.name">
                <span class="flex items-center gap-2">
                  <span class="inline-block h-2.5 w-2.5 rounded-full border border-slate-200" :style="{ background: color.hex }" />
                  {{ color.name }}
                </span>
              </el-option>
            </el-select>
            <el-select v-model="filters.sort" size="large" placeholder="排序方式" @change="search">
              <el-option label="最新发布" value="latest" />
              <el-option label="时间最近" value="event_desc" />
              <el-option label="时间最早" value="event_asc" />
            </el-select>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              size="large"
              value-format="YYYY-MM-DD"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              range-separator="至"
              class="col-span-2 !w-full lg:col-span-1"
              @change="search"
            />
            <div class="col-span-2 flex gap-2 lg:col-span-1">
              <el-input v-model="filters.location" size="large" placeholder="筛选地点" clearable @keyup.enter="search" @clear="search">
                <template #prefix><MapPin class="h-3.5 w-3.5 text-slate-400" /></template>
              </el-input>
              <button
                type="button"
                class="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl border border-slate-200 text-slate-400 transition hover:border-brand-200 hover:bg-brand-50 hover:text-brand-500"
                title="重置筛选"
                @click="resetFilters"
              >
                <RotateCcw class="h-4 w-4" />
              </button>
            </div>
          </div>
        </div>
      </section>

      <div class="mt-9 flex items-center justify-between">
        <div>
          <p class="text-[12px] font-bold uppercase tracking-[0.11em] text-brand-500">Discover</p>
          <h2 class="mt-1 text-[21px] font-bold tracking-[-0.02em] text-ink">{{ config.listTitle }}</h2>
        </div>
        <div class="hidden items-center gap-2 rounded-full border border-slate-200/80 bg-white px-3.5 py-2 text-[12px] text-slate-500 sm:flex">
          <span class="h-1.5 w-1.5 rounded-full bg-emerald-400" />
          共 {{ total }} 条结果
        </div>
      </div>

      <div v-if="loading" class="mt-5 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
        <div v-for="index in 6" :key="index" class="skeleton-card overflow-hidden p-0">
          <div class="skeleton aspect-[4/3] !rounded-none" />
          <div class="space-y-3 p-5">
            <div class="skeleton h-3 w-1/3" />
            <div class="skeleton h-4 w-3/4" />
            <div class="skeleton h-3 w-2/3" />
            <div class="skeleton h-3 w-1/2" />
          </div>
        </div>
      </div>

      <div v-else-if="error" class="surface-card mt-5">
        <EmptyState
          icon="inbox"
          title="暂时无法加载信息"
          :description="error"
        >
          <el-button type="primary" plain @click="loadItems">重新加载</el-button>
        </EmptyState>
      </div>

      <div v-else-if="!items.length" class="surface-card mt-5">
        <EmptyState
          icon="search"
          :title="hasFilters ? '没有找到符合条件的物品' : config.emptyTitle"
          :description="hasFilters ? '试试减少筛选条件，或者换一个关键词。' : config.emptyDescription"
        >
          <el-button v-if="hasFilters" plain @click="resetFilters">清空筛选条件</el-button>
          <el-button v-else type="primary" @click="goPublish">{{ config.publishLabel }}</el-button>
        </EmptyState>
      </div>

      <div v-else class="mt-5 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
        <ItemCard v-for="item in items" :key="`${item.type}-${item.id}`" :item="item" />
      </div>

      <PaginationBar
        v-if="!loading && !error"
        :total="total"
        :current="page"
        :size="pageSize"
        :pages="pages"
        @change="changePage"
      />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  HandHeart,
  MapPin,
  PackageSearch,
  Plus,
  RotateCcw,
  Search,
  SlidersHorizontal,
  Sparkles
} from 'lucide-vue-next'
import ItemCard from './ItemCard.vue'
import CategoryIcon from './CategoryIcon.vue'
import EmptyState from './EmptyState.vue'
import PaginationBar from './PaginationBar.vue'
import { listItems } from '@/api/items'
import { getCategories } from '@/api/home'
import { useAuthStore } from '@/stores/auth'
import { colorOptions } from '@/utils/format'

const props = defineProps({
  type: { type: String, required: true }
})

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const isFound = computed(() => props.type === 'FOUND')
const config = computed(() =>
  isFound.value
    ? {
        eyebrow: 'Found · 招领广场',
        title: '这些物品，正在等待主人',
        description: '热心同学拾获的物品集中在这里。发现你的物品？查看公开特征并提交认领申请。',
        publishLabel: '发布招领',
        listTitle: '最新招领信息',
        emptyTitle: '还没有招领信息',
        emptyDescription: '如果你捡到了物品，发布一条招领信息，让失主更快找到它。',
        icon: HandHeart,
        heroClass: 'bg-gradient-to-br from-[#eef7ff] via-[#f1f4ff] to-[#ede9ff]',
        accentText: 'text-sky-600',
        softBlock: 'bg-sky-50'
      }
    : {
        eyebrow: 'Lost · 失物广场',
        title: '让每一份遗失，都有迹可循',
        description: '按名称、地点、颜色或时间筛选失物信息。你发布的线索，也许正被某位同学看见。',
        publishLabel: '发布失物',
        listTitle: '最新失物信息',
        emptyTitle: '还没有失物信息',
        emptyDescription: '如果物品不慎遗失，发布一条失物信息，智能匹配会帮你持续寻找线索。',
        icon: PackageSearch,
        heroClass: 'bg-gradient-to-br from-[#f2efff] via-[#f5f2ff] to-[#eaf1ff]',
        accentText: 'text-brand-600',
        softBlock: 'bg-brand-50'
      }
)

const filters = reactive({
  keyword: route.query.keyword || '',
  categoryId: route.query.categoryId ? Number(route.query.categoryId) : '',
  color: '',
  location: '',
  sort: 'latest'
})
const dateRange = ref([])
const showAdvancedFilters = ref(false)
const categories = ref([])
const items = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 6
const pages = ref(0)
const loading = ref(true)
const error = ref('')
const listTop = ref(null)
let requestSequence = 0

const hasFilters = computed(
  () =>
    Boolean(filters.keyword) ||
    Boolean(filters.categoryId) ||
    Boolean(filters.color) ||
    Boolean(filters.location) ||
    Boolean(dateRange.value?.length)
)

const activeFilterCount = computed(() => {
  let count = 0
  if (filters.categoryId) count += 1
  if (filters.color) count += 1
  if (filters.location) count += 1
  if (filters.sort && filters.sort !== 'latest') count += 1
  if (dateRange.value?.length) count += 1
  return count
})

async function loadCategories() {
  try {
    categories.value = await getCategories({ silentError: true })
  } catch {
    categories.value = []
  }
}

async function loadItems() {
  loading.value = true
  error.value = ''
  const sequence = ++requestSequence
  try {
    const data = await listItems(
      props.type,
      {
        keyword: filters.keyword,
        categoryId: filters.categoryId,
        color: filters.color,
        location: filters.location,
        sort: filters.sort,
        startTime: dateRange.value?.[0] ? `${dateRange.value[0]}T00:00:00` : undefined,
        endTime: dateRange.value?.[1] ? `${dateRange.value[1]}T23:59:59` : undefined,
        page: page.value,
        size: pageSize
      },
      { silentError: true }
    )
    if (sequence !== requestSequence) return
    items.value = data.records || []
    total.value = data.total || 0
    pages.value = data.pages || 0
  } catch (err) {
    if (sequence !== requestSequence) return
    error.value = err.message || '加载失败，请稍后再试'
    items.value = []
  } finally {
    if (sequence === requestSequence) loading.value = false
  }
}

function search() {
  page.value = 1
  loadItems()
}

function selectCategory(id) {
  filters.categoryId = id
  search()
}

function resetFilters() {
  filters.keyword = ''
  filters.categoryId = ''
  filters.color = ''
  filters.location = ''
  filters.sort = 'latest'
  dateRange.value = []
  search()
}

function changePage(nextPage) {
  page.value = nextPage
  loadItems()
  listTop.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

function goPublish() {
  const target = { path: '/publish', query: { type: props.type } }
  if (!authStore.isLoggedIn) {
    ElMessage.info('登录后即可发布信息')
    router.push({ name: 'login', query: { redirect: `${target.path}?type=${props.type}` } })
    return
  }
  router.push(target)
}

watch(
  () => route.query.keyword,
  (value) => {
    const next = value || ''
    if (next !== filters.keyword) {
      filters.keyword = next
      search()
    }
  }
)

onMounted(() => {
  loadCategories()
  loadItems()
})
</script>

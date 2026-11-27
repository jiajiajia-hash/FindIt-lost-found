<template>
  <div class="space-y-5">
    <section class="surface-card overflow-hidden">
      <div class="flex flex-wrap items-center justify-between gap-4 border-b border-slate-100 px-5 py-4">
        <div>
          <p class="text-[11px] font-bold uppercase tracking-[0.13em] text-brand-400">Content moderation</p>
          <h2 class="mt-1 text-[18px] font-bold tracking-[-0.025em] text-ink">全部公开信息</h2>
          <p class="mt-1 text-[11.5px] text-slate-400">搜索、查看与维护平台公开信息，违规信息可逻辑删除。</p>
        </div>
        <div class="flex items-center gap-2">
          <span class="rounded-full bg-slate-50 px-3 py-1.5 text-[11px] text-slate-400">共 {{ total }} 条</span>
          <button
            type="button"
            class="flex h-8 w-8 items-center justify-center rounded-lg border border-slate-200 bg-white text-slate-400 transition hover:text-brand-600"
            title="刷新"
            @click="loadItems"
          >
            <RefreshCw class="h-3.5 w-3.5" :class="{ 'animate-spin': loading }" />
          </button>
        </div>
      </div>

      <div class="flex flex-col gap-2.5 px-5 py-4 lg:flex-row">
        <el-input v-model="filters.keyword" placeholder="搜索物品名称、地点…" clearable class="flex-1" @keyup.enter="search">
          <template #prefix><Search class="h-3.5 w-3.5 text-slate-400" /></template>
        </el-input>
        <el-select v-model="filters.categoryId" placeholder="全部分类" clearable class="lg:!w-[150px]" @change="search">
          <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
        </el-select>
        <el-select v-model="filters.status" placeholder="全部状态" clearable class="lg:!w-[140px]" @change="search">
          <el-option v-for="option in statusOptions" :key="option.value" :label="option.label" :value="option.value" />
        </el-select>
        <el-button type="primary" plain @click="search">查询</el-button>
      </div>

      <p v-if="!error" class="flex items-center gap-1.5 border-t border-slate-100 px-5 py-2 text-[11px] text-slate-400 md:hidden">
        <MoveHorizontal class="h-3.5 w-3.5" /> 左右滑动查看完整表格
      </p>

      <div v-if="error" class="border-t border-slate-100">
        <EmptyState icon="inbox" title="信息加载失败" :description="error">
          <el-button plain @click="loadItems">重新加载</el-button>
        </EmptyState>
      </div>

      <div v-else class="overflow-x-auto border-t border-slate-100">
        <el-table v-loading="loading" :data="items" style="width: 100%" :min-width="980" row-key="id">
          <el-table-column label="物品信息" min-width="240">
            <template #default="{ row }">
              <button type="button" class="flex items-center gap-3 text-left" @click="openDetail(row)">
                <div class="h-[46px] w-[54px] shrink-0 overflow-hidden rounded-lg bg-slate-50">
                  <ItemVisual :item="row" :hover-zoom="false" />
                </div>
                <div class="min-w-0">
                  <p class="line-clamp-1 text-[11px] font-semibold text-slate-700">{{ row.name }}</p>
                  <p class="mt-1 text-[11px] text-slate-400">{{ row.categoryName }} · {{ row.color }}</p>
                </div>
              </button>
            </template>
          </el-table-column>
          <el-table-column label="发布者" min-width="120">
            <template #default="{ row }">
              <div class="flex items-center gap-2">
                <UserAvatar :user="row.publisher" :size="24" />
                <span class="truncate text-[11.5px] text-slate-500">{{ row.publisher?.nickname || '—' }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="地点 / 时间" min-width="190">
            <template #default="{ row }">
              <p class="flex items-center gap-1 text-[11.5px] text-slate-500"><MapPin class="h-2.5 w-2.5" /> {{ row.location }}</p>
              <p class="mt-1 text-[11px] text-slate-400">{{ formatDateTime(row.eventTime) }}</p>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="112">
            <template #default="{ row }"><StatusTag :status="row.status" :type="props.type" /></template>
          </el-table-column>
          <el-table-column label="发布时间" width="120">
            <template #default="{ row }"><span class="text-[11px] text-slate-400">{{ formatDate(row.createdAt, 'YYYY.MM.DD HH:mm') }}</span></template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="182">
            <template #default="{ row }">
              <div class="flex items-center gap-1">
                <button type="button" class="rounded-md px-2 py-1.5 text-[11px] font-medium text-slate-500 transition hover:bg-brand-50 hover:text-brand-600" @click="openDetail(row)">查看</button>
                <el-dropdown trigger="click" @command="(status) => changeStatus(row, status)">
                  <button type="button" class="rounded-md px-2 py-1.5 text-[11px] font-medium text-slate-500 transition hover:bg-sky-50 hover:text-sky-600">
                    改状态
                  </button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item v-for="option in statusOptions" :key="option.value" :command="option.value" :disabled="row.status === option.value">
                        {{ option.label }}
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
                <button type="button" class="rounded-md px-2 py-1.5 text-[11px] font-medium text-rose-400 transition hover:bg-rose-50" @click="removeItem(row)">删除</button>
              </div>
            </template>
          </el-table-column>
          <template #empty>
            <EmptyState icon="search" title="没有找到匹配的信息" description="尝试更换关键词或清空筛选条件。" />
          </template>
        </el-table>
      </div>

      <div v-if="items.length" class="px-5">
        <PaginationBar :total="total" :current="page" :size="pageSize" :pages="pages" @change="changePage" />
      </div>
    </section>

    <el-drawer v-model="detailOpen" :title="isFound ? '招领信息详情' : '失物信息详情'" size="520px">
      <div v-if="detailLoading" class="space-y-4">
        <div class="skeleton h-40 w-full" />
        <div class="skeleton h-5 w-1/2" />
        <div class="skeleton h-20 w-full" />
      </div>
      <div v-else-if="detail" class="space-y-4">
        <div class="h-52 overflow-hidden rounded-2xl bg-slate-50">
          <ItemVisual :item="detail" :hover-zoom="false" />
        </div>
        <div class="flex flex-wrap items-center gap-2">
          <StatusTag :status="detail.status" :type="detail.type" />
          <span class="rounded-full bg-slate-50 px-2.5 py-1 text-[11px] text-slate-500">{{ detail.categoryName }}</span>
          <span class="flex items-center gap-1.5 rounded-full bg-slate-50 px-2.5 py-1 text-[11px] text-slate-500">
            <span class="h-2 w-2 rounded-full border border-slate-200" :style="{ backgroundColor: colorHex(detail.color) }" />{{ detail.color }}
          </span>
        </div>
        <h3 class="text-[20px] font-bold tracking-[-0.03em] text-ink">{{ detail.name }}</h3>
        <div class="grid grid-cols-2 gap-2.5">
          <div class="rounded-xl bg-slate-50 p-3">
            <p class="text-[10px] text-slate-400">{{ isFound ? '拾获地点' : '丢失地点' }}</p>
            <p class="mt-1 text-[11.5px] font-medium text-slate-600">{{ detail.location }}</p>
          </div>
          <div class="rounded-xl bg-slate-50 p-3">
            <p class="text-[10px] text-slate-400">{{ isFound ? '拾获时间' : '丢失时间' }}</p>
            <p class="mt-1 text-[11.5px] font-medium text-slate-600">{{ formatFullDateTime(detail.eventTime) }}</p>
          </div>
        </div>
        <div class="flex items-center gap-2 rounded-xl border border-slate-100 p-3">
          <UserAvatar :user="detail.publisher" :size="32" />
          <div>
            <p class="text-[11.5px] font-semibold text-slate-600">{{ detail.publisher?.nickname }}</p>
            <p class="text-[11px] text-slate-400">发布者 · 联系方式：{{ detail.contact || '未填写' }}</p>
          </div>
        </div>
        <div>
          <p class="text-[11px] font-bold uppercase tracking-wider text-slate-400">公开描述</p>
          <p class="mt-1.5 whitespace-pre-line text-[11px] leading-6 text-slate-600">{{ detail.description || '未填写' }}</p>
        </div>
        <div v-if="detail.features">
          <p class="text-[11px] font-bold uppercase tracking-wider text-slate-400">公开特征</p>
          <p class="mt-1.5 whitespace-pre-line text-[11px] leading-6 text-slate-600">{{ detail.features }}</p>
        </div>
        <div v-if="isFound && detail.privateFeatures" class="rounded-2xl border border-amber-100 bg-amber-50/60 p-3.5">
          <p class="flex items-center gap-1.5 text-[11px] font-bold uppercase tracking-wider text-amber-600">
            <LockKeyhole class="h-3 w-3" /> 私密验证特征（管理员可见）
          </p>
          <p class="mt-1.5 whitespace-pre-line text-[11px] leading-6 text-amber-800/80">{{ detail.privateFeatures }}</p>
        </div>
        <div v-if="detail.images?.length > 1" class="flex gap-2 overflow-x-auto">
          <img v-for="image in detail.images" :key="image.id" :src="image.url" alt="物品图片" class="h-16 w-20 rounded-xl object-cover" />
        </div>
        <div class="flex flex-wrap gap-2 border-t border-slate-100 pt-4">
          <el-button plain size="small" @click="router.push(`/${isFound ? 'found' : 'lost'}/${detail.id}`)">打开公开详情</el-button>
          <el-button type="danger" plain size="small" @click="removeItem(detail)">删除此信息</el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { LockKeyhole, MapPin, MoveHorizontal, RefreshCw, Search } from 'lucide-vue-next'
import ItemVisual from '@/components/ItemVisual.vue'
import StatusTag from '@/components/StatusTag.vue'
import UserAvatar from '@/components/UserAvatar.vue'
import EmptyState from '@/components/EmptyState.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import {
  deleteAdminFound,
  deleteAdminLost,
  getAdminFound,
  getAdminLost,
  updateAdminFoundStatus,
  updateAdminLostStatus
} from '@/api/admin'
import { getCategories } from '@/api/home'
import { getItem } from '@/api/items'
import { colorHex, formatDate, formatDateTime, formatFullDateTime } from '@/utils/format'

const props = defineProps({
  type: { type: String, required: true }
})
const router = useRouter()

const isFound = computed(() => props.type === 'FOUND')
const items = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const pages = ref(0)
const loading = ref(true)
const error = ref('')
const categories = ref([])
const filters = reactive({ keyword: '', categoryId: '', status: '' })

const detailOpen = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const statusOptions = computed(() =>
  isFound.value
    ? [
        { value: 'ACTIVE', label: '进行中' },
        { value: 'PENDING_HANDOVER', label: '等待交接' },
        { value: 'RETURNED', label: '已归还' },
        { value: 'CLOSED', label: '已关闭' }
      ]
    : [
        { value: 'ACTIVE', label: '寻找中' },
        { value: 'FOUND', label: '已找回' },
        { value: 'CLOSED', label: '已关闭' }
      ]
)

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
  try {
    const fn = isFound.value ? getAdminFound : getAdminLost
    const data = await fn({
      keyword: filters.keyword,
      categoryId: filters.categoryId,
      status: filters.status,
      page: page.value,
      size: pageSize
    })
    items.value = data.records || []
    total.value = data.total || 0
    pages.value = data.pages || 0
  } catch (err) {
    error.value = err.message || '加载失败'
    items.value = []
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  loadItems()
}

function changePage(nextPage) {
  page.value = nextPage
  loadItems()
}

async function openDetail(row) {
  detailOpen.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await getItem(props.type, row.id, { silentError: true })
  } catch (err) {
    ElMessage.error(err.message || '详情加载失败')
    detailOpen.value = false
  } finally {
    detailLoading.value = false
  }
}

async function changeStatus(row, status) {
  if (row.status === status) return
  const label = statusOptions.value.find((option) => option.value === status)?.label || status
  try {
    await ElMessageBox.confirm(
      `确定将「${row.name}」的状态调整为“${label}”吗？系统会向发布者发送状态通知。`,
      '状态变更确认',
      { type: 'warning', confirmButtonText: '确认调整', cancelButtonText: '取消' }
    )
    const fn = isFound.value ? updateAdminFoundStatus : updateAdminLostStatus
    await fn(row.id, status)
    ElMessage.success('状态已更新')
    await loadItems()
    if (detail.value?.id === row.id) {
      detail.value.status = status
    }
  } catch (err) {
    if (err !== 'cancel' && err !== 'close' && err?.message) {
      // HTTP 层已提示
    }
  }
}

async function removeItem(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除「${row.name}」吗？这是一次逻辑删除，公开页面和匹配中将不再显示该信息。若存在进行中的认领，需要先处理认领申请。`,
      '删除信息',
      { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
    )
    const fn = isFound.value ? deleteAdminFound : deleteAdminLost
    await fn(row.id)
    ElMessage.success('信息已删除')
    detailOpen.value = false
    await loadItems()
  } catch (err) {
    if (err !== 'cancel' && err !== 'close' && err?.message) {
      // HTTP 层已提示
    }
  }
}

onMounted(() => {
  loadCategories()
  loadItems()
})
</script>

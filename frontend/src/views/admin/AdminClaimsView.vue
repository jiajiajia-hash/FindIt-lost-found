<template>
  <div class="space-y-5">
    <section class="surface-card overflow-hidden">
      <div class="flex flex-wrap items-center justify-between gap-4 border-b border-slate-100 px-5 py-4">
        <div>
          <p class="text-[11px] font-bold uppercase tracking-[0.13em] text-brand-400">Claim workflow</p>
          <h2 class="mt-1 text-[18px] font-bold tracking-[-0.025em] text-ink">认领申请记录</h2>
          <p class="mt-1 text-[11.5px] text-slate-400">查看认领流程记录、核验申请人信息并处理争议。</p>
        </div>
        <div class="flex items-center gap-2">
          <span class="rounded-full bg-slate-50 px-3 py-1.5 text-[11px] text-slate-400">共 {{ total }} 条申请</span>
          <button type="button" class="flex h-8 w-8 items-center justify-center rounded-lg border border-slate-200 text-slate-400 transition hover:text-brand-600" title="刷新" @click="loadClaims">
            <RefreshCw class="h-3.5 w-3.5" :class="{ 'animate-spin': loading }" />
          </button>
        </div>
      </div>

      <div class="flex flex-wrap items-center gap-2.5 px-5 py-4">
        <el-select v-model="statusFilter" placeholder="全部状态" clearable class="!w-[150px]" @change="search">
          <el-option v-for="option in statusOptions" :key="option.value" :label="option.label" :value="option.value" />
        </el-select>
        <span class="text-[11px] text-slate-300">管理员处理操作会写入操作日志</span>
        <span class="ml-auto flex items-center gap-1.5 text-[11px] text-slate-400 md:hidden">
          <MoveHorizontal class="h-3.5 w-3.5" /> 左右滑动查看完整表格
        </span>
      </div>

      <div v-if="error" class="border-t border-slate-100">
        <EmptyState icon="inbox" title="认领申请加载失败" :description="error">
          <el-button plain @click="loadClaims">重新加载</el-button>
        </EmptyState>
      </div>

      <div v-else class="overflow-x-auto border-t border-slate-100">
        <el-table v-loading="loading" :data="claims" row-key="id" style="width: 100%" :min-width="940">
          <el-table-column label="申请人" min-width="160">
            <template #default="{ row }">
              <div class="flex items-center gap-2.5">
                <UserAvatar :user="row.claimant" :size="30" />
                <div>
                  <p class="text-[11.5px] font-semibold text-slate-700">{{ row.claimant?.nickname || '—' }}</p>
                  <p class="mt-0.5 text-[10px] text-slate-400">申请 #{{ row.id }}</p>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="招领物品" min-width="200">
            <template #default="{ row }">
              <button type="button" class="flex items-center gap-2 text-left" @click="openDetail(row)">
                <div class="h-9 w-11 shrink-0 overflow-hidden rounded-lg">
                  <ItemVisual :item="row.foundItem" :hover-zoom="false" />
                </div>
                <div class="min-w-0">
                  <p class="line-clamp-1 text-[11.5px] font-medium text-slate-600">{{ row.foundItem?.name || '信息已删除' }}</p>
                  <p class="mt-0.5 text-[10px] text-slate-400">{{ row.foundItem?.location }}</p>
                </div>
              </button>
            </template>
          </el-table-column>
          <el-table-column label="招领发布者" min-width="130">
            <template #default="{ row }">
              <div class="flex items-center gap-2">
                <UserAvatar :user="row.owner" :size="22" />
                <span class="text-[11px] text-slate-500">{{ row.owner?.nickname }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }"><ClaimStatusTag :status="row.status" /></template>
          </el-table-column>
          <el-table-column label="提交时间" width="130">
            <template #default="{ row }"><span class="text-[11px] text-slate-400">{{ formatDate(row.createdAt, 'YYYY.MM.DD HH:mm') }}</span></template>
          </el-table-column>
          <el-table-column label="处理记录" min-width="160">
            <template #default="{ row }">
              <p class="line-clamp-2 text-[11px] leading-4 text-slate-400">{{ row.reviewNote || '暂无处理备注' }}</p>
            </template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="100">
            <template #default="{ row }">
              <button type="button" class="rounded-md px-2.5 py-1.5 text-[11px] font-medium text-slate-500 transition hover:bg-brand-50 hover:text-brand-600" @click="openDetail(row)">查看处理</button>
            </template>
          </el-table-column>
          <template #empty>
            <EmptyState icon="inbox" title="没有找到认领申请" description="当前筛选条件下没有记录。" />
          </template>
        </el-table>
      </div>

      <div v-if="claims.length" class="px-5">
        <PaginationBar :total="total" :current="page" :size="pageSize" :pages="pages" @change="changePage" />
      </div>
    </section>

    <el-drawer v-model="detailOpen" title="认领申请详情" size="540px">
      <div v-if="detailLoading" class="space-y-4">
        <div class="skeleton h-28 w-full" />
        <div class="skeleton h-5 w-2/3" />
        <div class="skeleton h-36 w-full" />
      </div>
      <div v-else-if="selectedClaim" class="space-y-4">
        <div class="flex items-center justify-between">
          <ClaimStatusTag :status="selectedClaim.status" />
          <span class="text-[11px] text-slate-300">认领申请 #{{ selectedClaim.id }}</span>
        </div>

        <div class="rounded-2xl border border-slate-100 bg-slate-50/60 p-4">
          <div class="flex items-center gap-3">
            <div class="h-16 w-20 shrink-0 overflow-hidden rounded-xl">
              <ItemVisual :item="selectedClaim.foundItem" :hover-zoom="false" />
            </div>
            <div class="min-w-0">
              <p class="text-[11px] text-slate-400">被认领物品</p>
              <p class="mt-0.5 line-clamp-1 text-[13px] font-semibold text-slate-700">{{ selectedClaim.foundItem?.name || '信息已删除' }}</p>
              <p class="mt-1 text-[11px] text-slate-400">{{ selectedClaim.foundItem?.location }} · {{ formatDateTime(selectedClaim.foundItem?.eventTime) }}</p>
            </div>
          </div>
        </div>

        <div class="grid gap-2.5 sm:grid-cols-2">
          <div class="rounded-2xl border border-slate-100 p-4">
            <p class="text-[10px] font-bold uppercase tracking-wider text-slate-400">申请人</p>
            <div class="mt-2 flex items-center gap-2">
              <UserAvatar :user="selectedClaim.claimant" :size="30" />
              <div>
                <p class="text-[11.5px] font-semibold text-slate-600">{{ selectedClaim.claimant?.nickname }}</p>
                <p class="text-[10px] text-slate-400">{{ formatDateTime(selectedClaim.createdAt) }}提交</p>
              </div>
            </div>
          </div>
          <div class="rounded-2xl border border-slate-100 p-4">
            <p class="text-[10px] font-bold uppercase tracking-wider text-slate-400">招领发布者</p>
            <div class="mt-2 flex items-center gap-2">
              <UserAvatar :user="selectedClaim.owner" :size="30" />
              <div>
                <p class="text-[11.5px] font-semibold text-slate-600">{{ selectedClaim.owner?.nickname }}</p>
                <p class="text-[10px] text-slate-400">物品当前保管人</p>
              </div>
            </div>
          </div>
        </div>

        <div>
          <p class="text-[11px] font-bold uppercase tracking-wider text-slate-400">认领说明</p>
          <p class="mt-1.5 whitespace-pre-line rounded-xl bg-slate-50 p-3.5 text-[11.5px] leading-5 text-slate-600">{{ selectedClaim.statement }}</p>
        </div>
        <div>
          <p class="flex items-center justify-between text-[11px] font-bold uppercase tracking-wider text-slate-400">
            所有权证明
            <span class="rounded-full bg-amber-50 px-2 py-0.5 text-[10px] font-medium normal-case tracking-normal text-amber-600">敏感信息 · 管理员可核验</span>
          </p>
          <p class="mt-1.5 whitespace-pre-line rounded-xl border border-amber-100 bg-amber-50/50 p-3.5 text-[11.5px] leading-5 text-amber-800/80">{{ selectedClaim.proof }}</p>
        </div>
        <div v-if="selectedClaim.lostItem" class="rounded-xl bg-brand-50/50 p-3.5">
          <p class="text-[11px] font-semibold text-brand-500">关联失物信息</p>
          <p class="mt-1 text-[11.5px] text-slate-600">{{ selectedClaim.lostItem.name }} · {{ selectedClaim.lostItem.location }}</p>
        </div>
        <div class="rounded-xl border border-slate-100 p-3.5">
          <p class="text-[11px] font-bold uppercase tracking-wider text-slate-400">处理记录</p>
          <p class="mt-1.5 text-[11.5px] leading-5 text-slate-500">{{ selectedClaim.reviewNote || '暂无处理备注' }}</p>
          <p v-if="selectedClaim.reviewedAt" class="mt-1 text-[10px] text-slate-300">{{ formatDateTime(selectedClaim.reviewedAt) }} 处理</p>
          <p v-if="selectedClaim.completedAt" class="mt-1 text-[10px] text-emerald-500">{{ formatDateTime(selectedClaim.completedAt) }} 完成交接</p>
        </div>

        <div v-if="availableActions.length" class="rounded-2xl border border-slate-100 p-4">
          <p class="text-[11px] font-bold uppercase tracking-wider text-slate-400">管理员处理</p>
          <div class="mt-3 flex flex-wrap gap-2">
            <button
              v-for="action in availableActions"
              :key="action.value"
              type="button"
              class="rounded-lg px-3 py-2 text-[11px] font-semibold transition"
              :class="action.primary ? 'bg-brand-500 text-white hover:bg-brand-600' : 'bg-slate-50 text-slate-500 hover:bg-slate-100'"
              @click="openResolve(selectedClaim, action.value)"
            >
              {{ action.label }}
            </button>
          </div>
          <p class="mt-2 text-[10px] leading-4 text-slate-400">管理员操作会通知相关用户，并写入后台操作日志。</p>
        </div>
        <p v-else class="rounded-xl bg-slate-50 px-3 py-2.5 text-center text-[11px] text-slate-400">当前状态无需管理员介入。</p>
      </div>
    </el-drawer>

    <el-dialog v-model="resolveOpen" :title="resolveLabel" width="500px">
      <p class="mb-4 rounded-xl bg-slate-50 p-3.5 text-[11.5px] leading-5 text-slate-500">
        {{ resolveDescription }}
      </p>
      <label class="mb-1.5 block text-[11px] font-semibold text-slate-600">处理说明（必填）</label>
      <el-input v-model="resolveNote" type="textarea" :rows="4" maxlength="500" show-word-limit placeholder="请填写处理依据和结论…" />
      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="resolveOpen = false">取消</el-button>
          <el-button type="primary" :loading="resolving" @click="submitResolve">确认处理</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { MoveHorizontal, RefreshCw } from 'lucide-vue-next'
import UserAvatar from '@/components/UserAvatar.vue'
import ItemVisual from '@/components/ItemVisual.vue'
import ClaimStatusTag from '@/components/ClaimStatusTag.vue'
import EmptyState from '@/components/EmptyState.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import { getAdminClaim, getAdminClaims, resolveAdminClaim } from '@/api/admin'
import { formatDate, formatDateTime } from '@/utils/format'

const claims = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const pages = ref(0)
const loading = ref(true)
const error = ref('')
const statusFilter = ref('')

const detailOpen = ref(false)
const detailLoading = ref(false)
const selectedClaim = ref(null)

const resolveOpen = ref(false)
const resolving = ref(false)
const resolveTarget = ref(null)
const resolveAction = ref('')
const resolveNote = ref('')

const statusOptions = [
  { value: 'PENDING', label: '待审核' },
  { value: 'APPROVED', label: '待交接' },
  { value: 'REJECTED', label: '已拒绝' },
  { value: 'CANCELLED', label: '已取消' },
  { value: 'COMPLETED', label: '已完成' }
]

const availableActions = computed(() => {
  if (!selectedClaim.value) return []
  if (selectedClaim.value.status === 'PENDING') {
    return [
      { label: '拒绝申请', value: 'REJECT', primary: false },
      { label: '取消申请', value: 'CANCEL', primary: false }
    ]
  }
  if (selectedClaim.value.status === 'APPROVED') {
    return [{ label: '标记交接完成', value: 'COMPLETE', primary: true }]
  }
  return []
})

const resolveLabel = computed(() => {
  const map = { REJECT: '拒绝认领申请', CANCEL: '取消认领申请', COMPLETE: '标记交接完成' }
  return map[resolveAction.value] || '处理认领申请'
})

const resolveDescription = computed(() => {
  if (resolveAction.value === 'REJECT') return '拒绝后申请人会收到站内通知，申请状态将变为已拒绝。此操作不可撤销。'
  if (resolveAction.value === 'CANCEL') return '取消后本次认领申请将结束，申请人会收到通知。仅待审核申请可取消。'
  return '确认物品已完成线下核验和交接。完成后招领物品会标记为已归还，关联失物标记为已找回，操作不可撤销。'
})

async function loadClaims() {
  loading.value = true
  error.value = ''
  try {
    const data = await getAdminClaims({ status: statusFilter.value, page: page.value, size: pageSize })
    claims.value = data.records || []
    total.value = data.total || 0
    pages.value = data.pages || 0
  } catch (err) {
    error.value = err.message || '加载失败'
    claims.value = []
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  loadClaims()
}

function changePage(nextPage) {
  page.value = nextPage
  loadClaims()
}

async function openDetail(row) {
  detailOpen.value = true
  detailLoading.value = true
  selectedClaim.value = null
  try {
    selectedClaim.value = await getAdminClaim(row.id)
  } catch (err) {
    ElMessage.error(err.message || '详情加载失败')
    detailOpen.value = false
  } finally {
    detailLoading.value = false
  }
}

function openResolve(claim, action) {
  resolveTarget.value = claim
  resolveAction.value = action
  resolveNote.value = ''
  resolveOpen.value = true
}

async function submitResolve() {
  if (!resolveTarget.value || resolving.value) return
  if (!resolveNote.value.trim()) {
    ElMessage.warning('请填写处理说明')
    return
  }
  resolving.value = true
  try {
    await resolveAdminClaim(resolveTarget.value.id, {
      action: resolveAction.value,
      note: resolveNote.value.trim()
    })
    resolveOpen.value = false
    ElMessage.success('认领申请已处理')
    await loadClaims()
    if (detailOpen.value) {
      selectedClaim.value = await getAdminClaim(resolveTarget.value.id)
    }
  } catch {
    // HTTP 层已提示
  } finally {
    resolving.value = false
  }
}

onMounted(loadClaims)
</script>

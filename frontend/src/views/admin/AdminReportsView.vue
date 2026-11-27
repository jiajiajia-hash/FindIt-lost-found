<template>
  <div class="space-y-5">
    <section class="surface-card overflow-hidden">
      <div class="flex flex-wrap items-center justify-between gap-4 border-b border-slate-100 px-5 py-4">
        <div>
          <p class="text-[11px] font-bold uppercase tracking-[0.13em] text-brand-400">Content reports</p>
          <h2 class="mt-1 text-[18px] font-bold tracking-[-0.025em] text-ink">举报记录</h2>
          <p class="mt-1 text-[11.5px] text-slate-400">处理用户举报，维护公开信息的内容质量与真实性。</p>
        </div>
        <div class="flex items-center gap-2">
          <span class="rounded-full bg-slate-50 px-3 py-1.5 text-[11px] text-slate-400">共 {{ total }} 条举报</span>
          <button type="button" class="flex h-8 w-8 items-center justify-center rounded-lg border border-slate-200 text-slate-400 transition hover:text-brand-600" title="刷新" @click="loadReports">
            <RefreshCw class="h-3.5 w-3.5" :class="{ 'animate-spin': loading }" />
          </button>
        </div>
      </div>

      <div class="flex flex-wrap items-center gap-2.5 px-5 py-4">
        <el-select v-model="statusFilter" placeholder="全部状态" clearable class="!w-[150px]" @change="search">
          <el-option label="待处理" value="PENDING" />
          <el-option label="已处理" value="HANDLED" />
          <el-option label="未通过" value="REJECTED" />
        </el-select>
        <span class="ml-auto flex items-center gap-1.5 text-[11px] text-slate-400 md:hidden">
          <MoveHorizontal class="h-3.5 w-3.5" /> 左右滑动查看完整表格
        </span>
      </div>

      <div v-if="error" class="border-t border-slate-100">
        <EmptyState icon="inbox" title="举报记录加载失败" :description="error">
          <el-button plain @click="loadReports">重新加载</el-button>
        </EmptyState>
      </div>

      <div v-else class="overflow-x-auto border-t border-slate-100">
        <el-table v-loading="loading" :data="reports" row-key="id" style="width: 100%" :min-width="880">
          <el-table-column label="举报人" min-width="130">
            <template #default="{ row }">
              <div class="flex items-center gap-2">
                <UserAvatar :user="row.reporter" :size="28" />
                <span class="text-[11.5px] font-medium text-slate-600">{{ row.reporter?.nickname }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="被举报内容" min-width="200">
            <template #default="{ row }">
              <p class="text-[11.5px] font-medium text-slate-600">{{ row.itemTitle }}</p>
              <p class="mt-0.5 text-[10px] text-slate-400">{{ row.itemType === 'LOST' ? '失物信息' : '招领信息' }} #{{ row.itemId }}</p>
            </template>
          </el-table-column>
          <el-table-column prop="reason" label="举报原因" min-width="140">
            <template #default="{ row }"><span class="rounded-full bg-rose-50 px-2 py-1 text-[10px] font-medium text-rose-500">{{ row.reason }}</span></template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <span class="inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-[11px] font-semibold" :class="reportTone(row.status).class">
                <span class="h-1.5 w-1.5 rounded-full bg-current opacity-75" /> {{ reportTone(row.status).label }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="提交时间" width="130">
            <template #default="{ row }"><span class="text-[11px] text-slate-400">{{ formatDate(row.createdAt, 'YYYY.MM.DD HH:mm') }}</span></template>
          </el-table-column>
          <el-table-column label="处理结果" min-width="160">
            <template #default="{ row }"><p class="line-clamp-2 text-[11px] leading-4 text-slate-400">{{ row.handleNote || '待管理员处理' }}</p></template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="100">
            <template #default="{ row }">
              <button type="button" class="rounded-md px-2.5 py-1.5 text-[11px] font-medium text-slate-500 transition hover:bg-brand-50 hover:text-brand-600" @click="openDetail(row)">
                {{ row.status === 'PENDING' ? '处理' : '查看' }}
              </button>
            </template>
          </el-table-column>
          <template #empty>
            <EmptyState icon="flag" title="没有举报记录" description="当前筛选条件下暂无举报。" />
          </template>
        </el-table>
      </div>

      <div v-if="reports.length" class="px-5">
        <PaginationBar :total="total" :current="page" :size="pageSize" :pages="pages" @change="changePage" />
      </div>
    </section>

    <el-dialog v-model="dialogOpen" title="举报详情与处理" width="560px">
      <div v-if="selected">
        <div class="rounded-2xl bg-slate-50 p-4">
          <div class="flex items-start justify-between gap-3">
            <div>
              <p class="text-[11px] text-slate-400">被举报内容</p>
              <p class="mt-1 text-[13px] font-semibold text-slate-700">{{ selected.itemTitle }}</p>
              <p class="mt-1 text-[11px] text-slate-400">
                {{ selected.itemType === 'LOST' ? '失物信息' : '招领信息' }} #{{ selected.itemId }} · {{ formatDateTime(selected.createdAt) }}被举报
              </p>
            </div>
            <span class="shrink-0 rounded-full px-2.5 py-1 text-[10px] font-semibold" :class="reportTone(selected.status).class">
              {{ reportTone(selected.status).label }}
            </span>
          </div>
          <div class="mt-3 border-t border-slate-200/70 pt-3">
            <p class="text-[11px] text-slate-400">举报人：{{ selected.reporter?.nickname }}</p>
            <p class="mt-1.5 text-[11.5px] font-medium text-slate-600">原因：{{ selected.reason }}</p>
            <p class="mt-2 whitespace-pre-line text-[11.5px] leading-5 text-slate-500">{{ selected.description || '未填写补充说明' }}</p>
          </div>
        </div>

        <div v-if="selected.status !== 'PENDING'" class="mt-4 rounded-xl border border-slate-100 p-4">
          <p class="text-[11px] font-bold uppercase tracking-wider text-slate-400">处理记录</p>
          <p class="mt-2 text-[11.5px] leading-5 text-slate-600">{{ selected.handleNote }}</p>
          <p class="mt-1.5 text-[10px] text-slate-300">{{ selected.handledByName }} · {{ formatDateTime(selected.handledAt) }}</p>
        </div>

        <template v-else>
          <div class="mt-5">
            <label class="mb-1.5 block text-[11px] font-semibold text-slate-600">处理结果</label>
            <el-radio-group v-model="handleStatus" class="!flex gap-2">
              <el-radio-button value="HANDLED">举报成立</el-radio-button>
              <el-radio-button value="REJECTED">举报不成立</el-radio-button>
            </el-radio-group>
          </div>
          <div class="mt-4">
            <label class="mb-1.5 block text-[11px] font-semibold text-slate-600">处理说明（必填）</label>
            <el-input v-model="handleNote" type="textarea" :rows="4" maxlength="500" show-word-limit placeholder="填写核实情况和处理结论，举报人会收到通知…" />
          </div>
        </template>
      </div>
      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="dialogOpen = false">关闭</el-button>
          <el-button v-if="selected?.status === 'PENDING'" type="primary" :loading="handling" @click="submitHandle">提交处理结果</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { MoveHorizontal, RefreshCw } from 'lucide-vue-next'
import UserAvatar from '@/components/UserAvatar.vue'
import EmptyState from '@/components/EmptyState.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import { getAdminReports, handleAdminReport } from '@/api/admin'
import { formatDate, formatDateTime, reportStatusMap } from '@/utils/format'

const reports = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const pages = ref(0)
const loading = ref(true)
const error = ref('')
const statusFilter = ref('')

const dialogOpen = ref(false)
const selected = ref(null)
const handleStatus = ref('HANDLED')
const handleNote = ref('')
const handling = ref(false)

function reportTone(status) {
  const tone = reportStatusMap[status] || { label: status, tone: 'gray' }
  const classes = {
    amber: 'bg-amber-50 text-amber-600',
    green: 'bg-emerald-50 text-emerald-600',
    gray: 'bg-slate-100 text-slate-500'
  }
  return { label: tone.label, class: classes[tone.tone] || classes.gray }
}

async function loadReports() {
  loading.value = true
  error.value = ''
  try {
    const data = await getAdminReports({ status: statusFilter.value, page: page.value, size: pageSize })
    reports.value = data.records || []
    total.value = data.total || 0
    pages.value = data.pages || 0
  } catch (err) {
    error.value = err.message || '加载失败'
    reports.value = []
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  loadReports()
}

function changePage(nextPage) {
  page.value = nextPage
  loadReports()
}

function openDetail(row) {
  selected.value = row
  handleStatus.value = 'HANDLED'
  handleNote.value = ''
  dialogOpen.value = true
}

async function submitHandle() {
  if (!selected.value || handling.value) return
  if (!handleNote.value.trim()) {
    ElMessage.warning('请填写处理说明')
    return
  }
  handling.value = true
  try {
    await handleAdminReport(selected.value.id, {
      status: handleStatus.value,
      handleNote: handleNote.value.trim()
    })
    dialogOpen.value = false
    ElMessage.success('举报已处理')
    await loadReports()
  } catch {
    // HTTP 层已提示
  } finally {
    handling.value = false
  }
}

onMounted(loadReports)
</script>

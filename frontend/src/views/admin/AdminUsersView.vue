<template>
  <div class="space-y-5">
    <section class="surface-card overflow-hidden">
      <div class="flex flex-wrap items-center justify-between gap-4 border-b border-slate-100 px-5 py-4">
        <div>
          <p class="text-[11px] font-bold uppercase tracking-[0.13em] text-brand-400">User management</p>
          <h2 class="mt-1 text-[18px] font-bold tracking-[-0.025em] text-ink">全部用户</h2>
          <p class="mt-1 text-[11.5px] text-slate-400">查看校园用户注册信息与账号状态，管理员账号状态受保护。</p>
        </div>
        <div class="flex items-center gap-2">
          <span class="rounded-full bg-slate-50 px-3 py-1.5 text-[11px] text-slate-400">共 {{ total }} 位用户</span>
          <button type="button" class="flex h-8 w-8 items-center justify-center rounded-lg border border-slate-200 text-slate-400 transition hover:text-brand-600" title="刷新" @click="loadUsers">
            <RefreshCw class="h-3.5 w-3.5" :class="{ 'animate-spin': loading }" />
          </button>
        </div>
      </div>

      <div class="flex flex-col gap-2.5 px-5 py-4 sm:flex-row">
        <el-input v-model="filters.keyword" placeholder="搜索用户名、昵称或邮箱…" clearable class="flex-1" @keyup.enter="search">
          <template #prefix><Search class="h-3.5 w-3.5 text-slate-400" /></template>
        </el-input>
        <el-select v-model="filters.status" placeholder="全部状态" clearable class="sm:!w-[140px]" @change="search">
          <el-option label="已启用" :value="1" />
          <el-option label="已禁用" :value="0" />
        </el-select>
        <el-button type="primary" plain @click="search">查询</el-button>
      </div>

      <p v-if="!error" class="flex items-center gap-1.5 border-t border-slate-100 px-5 py-2 text-[11px] text-slate-400 md:hidden">
        <MoveHorizontal class="h-3.5 w-3.5" /> 左右滑动查看完整表格
      </p>

      <div v-if="error" class="border-t border-slate-100">
        <EmptyState icon="inbox" title="用户列表加载失败" :description="error">
          <el-button plain @click="loadUsers">重新加载</el-button>
        </EmptyState>
      </div>

      <div v-else class="overflow-x-auto border-t border-slate-100">
        <el-table v-loading="loading" :data="users" row-key="id" style="width: 100%" :min-width="960">
          <el-table-column label="用户" min-width="210">
            <template #default="{ row }">
              <button type="button" class="flex items-center gap-2.5 text-left" @click="openDetail(row)">
                <UserAvatar :user="row" :size="34" />
                <div class="min-w-0">
                  <div class="flex items-center gap-1.5">
                    <p class="truncate text-[11px] font-semibold text-slate-700">{{ row.nickname }}</p>
                    <span v-if="row.role === 'ADMIN'" class="rounded-full bg-brand-50 px-1.5 py-0.5 text-[9px] font-bold uppercase tracking-wider text-brand-500">Admin</span>
                  </div>
                  <p class="mt-0.5 text-[11px] text-slate-400">@{{ row.username }}</p>
                </div>
              </button>
            </template>
          </el-table-column>
          <el-table-column prop="email" label="邮箱" min-width="190">
            <template #default="{ row }"><span class="text-[11.5px] text-slate-500">{{ row.email }}</span></template>
          </el-table-column>
          <el-table-column label="发布数量" width="120">
            <template #default="{ row }">
              <span class="text-[11.5px] text-slate-500">失物 {{ row.lostCount }}</span>
              <span class="mx-1 text-slate-200">/</span>
              <span class="text-[11.5px] text-slate-500">招领 {{ row.foundCount }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <span class="inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-[11px] font-medium" :class="row.status === 1 ? 'bg-emerald-50 text-emerald-600' : 'bg-slate-100 text-slate-500'">
                <span class="h-1.5 w-1.5 rounded-full bg-current" /> {{ row.status === 1 ? '已启用' : '已禁用' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="注册时间" width="120">
            <template #default="{ row }"><span class="text-[11px] text-slate-400">{{ formatDate(row.createdAt, 'YYYY.MM.DD') }}</span></template>
          </el-table-column>
          <el-table-column label="最近登录" width="130">
            <template #default="{ row }"><span class="text-[11px] text-slate-400">{{ row.lastLoginAt ? relativeTime(row.lastLoginAt) : '从未登录' }}</span></template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="140">
            <template #default="{ row }">
              <div class="flex items-center gap-1">
                <button type="button" class="rounded-md px-2 py-1.5 text-[11px] font-medium text-slate-500 transition hover:bg-brand-50 hover:text-brand-600" @click="openDetail(row)">查看</button>
                <button
                  v-if="row.role !== 'ADMIN'"
                  type="button"
                  class="rounded-md px-2 py-1.5 text-[11px] font-medium transition"
                  :class="row.status === 1 ? 'text-rose-400 hover:bg-rose-50' : 'text-emerald-500 hover:bg-emerald-50'"
                  @click="toggleStatus(row)"
                >
                  {{ row.status === 1 ? '禁用' : '启用' }}
                </button>
                <span v-else class="text-[10px] text-slate-300">受保护</span>
              </div>
            </template>
          </el-table-column>
          <template #empty>
            <EmptyState icon="search" title="没有找到匹配的用户" description="尝试更换搜索关键词或状态筛选。" />
          </template>
        </el-table>
      </div>

      <div v-if="users.length" class="px-5">
        <PaginationBar :total="total" :current="page" :size="pageSize" :pages="pages" @change="changePage" />
      </div>
    </section>

    <el-drawer v-model="detailOpen" title="用户详情" size="430px">
      <div v-if="detailLoading" class="space-y-4">
        <div class="skeleton h-24 w-full" />
        <div class="skeleton h-4 w-2/3" />
        <div class="skeleton h-32 w-full" />
      </div>
      <div v-else-if="selectedUser" class="space-y-5">
        <div class="flex items-center gap-4 rounded-2xl bg-slate-50 p-4">
          <UserAvatar :user="selectedUser" :size="58" />
          <div>
            <div class="flex items-center gap-2">
              <p class="text-[15px] font-bold text-ink">{{ selectedUser.nickname }}</p>
              <span class="rounded-full bg-white px-2 py-0.5 text-[10px] font-bold uppercase tracking-wider text-brand-500">{{ selectedUser.role }}</span>
            </div>
            <p class="mt-1 text-[11.5px] text-slate-400">@{{ selectedUser.username }}</p>
            <p class="mt-0.5 text-[11.5px] text-slate-400">{{ selectedUser.email }}</p>
          </div>
        </div>
        <div class="grid grid-cols-2 gap-2.5">
          <div class="rounded-xl border border-slate-100 p-3">
            <p class="text-[10px] text-slate-400">发布失物</p>
            <p class="mt-1 text-[20px] font-bold text-ink">{{ selectedUser.lostCount }}</p>
          </div>
          <div class="rounded-xl border border-slate-100 p-3">
            <p class="text-[10px] text-slate-400">发布招领</p>
            <p class="mt-1 text-[20px] font-bold text-ink">{{ selectedUser.foundCount }}</p>
          </div>
        </div>
        <div class="space-y-3 rounded-xl border border-slate-100 p-4 text-[11.5px]">
          <div class="flex justify-between gap-4"><span class="text-slate-400">账号状态</span><span class="font-medium text-slate-600">{{ selectedUser.status === 1 ? '已启用' : '已禁用' }}</span></div>
          <div class="flex justify-between gap-4"><span class="text-slate-400">公开联系方式</span><span class="text-right font-medium text-slate-600">{{ selectedUser.contact || '未填写' }}</span></div>
          <div class="flex justify-between gap-4"><span class="text-slate-400">注册时间</span><span class="font-medium text-slate-600">{{ formatFullDateTime(selectedUser.createdAt) }}</span></div>
          <div class="flex justify-between gap-4"><span class="text-slate-400">最近登录</span><span class="font-medium text-slate-600">{{ selectedUser.lastLoginAt ? formatDateTime(selectedUser.lastLoginAt) : '从未登录' }}</span></div>
        </div>
        <div v-if="selectedUser.role !== 'ADMIN'" class="flex justify-end">
          <el-button :type="selectedUser.status === 1 ? 'danger' : 'primary'" plain @click="toggleStatus(selectedUser)">
            {{ selectedUser.status === 1 ? '禁用该账号' : '启用该账号' }}
          </el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { MoveHorizontal, RefreshCw, Search } from 'lucide-vue-next'
import UserAvatar from '@/components/UserAvatar.vue'
import EmptyState from '@/components/EmptyState.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import { getAdminUsers, updateAdminUserStatus } from '@/api/admin'
import { formatDate, formatDateTime, formatFullDateTime, relativeTime } from '@/utils/format'

const users = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const pages = ref(0)
const loading = ref(true)
const error = ref('')
const filters = reactive({ keyword: '', status: '' })

const detailOpen = ref(false)
const detailLoading = ref(false)
const selectedUser = ref(null)

async function loadUsers() {
  loading.value = true
  error.value = ''
  try {
    const data = await getAdminUsers({
      keyword: filters.keyword,
      status: filters.status,
      page: page.value,
      size: pageSize
    })
    users.value = data.records || []
    total.value = data.total || 0
    pages.value = data.pages || 0
  } catch (err) {
    error.value = err.message || '加载失败'
    users.value = []
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  loadUsers()
}

function changePage(nextPage) {
  page.value = nextPage
  loadUsers()
}

function openDetail(row) {
  selectedUser.value = row
  detailLoading.value = false
  detailOpen.value = true
}

async function toggleStatus(user) {
  const nextStatus = user.status === 1 ? 0 : 1
  try {
    if (nextStatus === 0) {
      await ElMessageBox.confirm(
        `确定禁用用户「${user.nickname}」吗？禁用后该用户无法登录平台，但历史发布信息仍会保留。`,
        '禁用账号',
        { type: 'warning', confirmButtonText: '确认禁用', cancelButtonText: '取消' }
      )
    }
    await updateAdminUserStatus(user.id, nextStatus)
    ElMessage.success(nextStatus === 1 ? '用户已启用' : '用户已禁用')
    if (selectedUser.value?.id === user.id) {
      selectedUser.value = { ...selectedUser.value, status: nextStatus }
    }
    await loadUsers()
  } catch (err) {
    if (err !== 'cancel' && err !== 'close' && err?.message) {
      // HTTP 层已提示
    }
  }
}

onMounted(loadUsers)
</script>

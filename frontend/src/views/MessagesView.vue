<template>
  <div class="page-space">
    <div class="site-container">
      <section class="relative overflow-hidden rounded-[30px] border border-white bg-gradient-to-br from-[#f1efff] via-[#f7f5ff] to-[#eef5ff] px-6 py-7 sm:px-9 sm:py-8">
        <div class="pointer-events-none absolute -right-14 -top-16 h-56 w-56 rounded-full bg-brand-200/30 blur-3xl" />
        <div class="relative flex flex-wrap items-center justify-between gap-5">
          <div class="flex items-center gap-4">
            <div class="relative flex h-[58px] w-[58px] items-center justify-center rounded-[20px] bg-white text-brand-500 shadow-lg shadow-brand-500/10">
              <Bell class="h-6 w-6" />
              <span v-if="notificationStore.unread > 0" class="absolute -right-1 -top-1 flex h-5 min-w-[20px] items-center justify-center rounded-full bg-rose-500 px-1 text-[11px] font-bold text-white ring-2 ring-[#f4f2ff]">
                {{ notificationStore.unread > 99 ? '99+' : notificationStore.unread }}
              </span>
            </div>
            <div>
              <p class="text-[11px] font-bold uppercase tracking-[0.14em] text-brand-400">Notification Center</p>
              <h1 class="mt-1 text-[25px] font-bold tracking-[-0.04em] text-ink">消息中心</h1>
              <p class="mt-1 text-[12px] text-slate-400">
                {{ notificationStore.unread > 0 ? `你有 ${notificationStore.unread} 条未读消息` : '所有消息都已处理，保持清爽' }}
              </p>
            </div>
          </div>
          <div class="flex gap-2">
            <button
              type="button"
              class="flex items-center gap-1.5 rounded-full border border-white bg-white/70 px-3.5 py-2 text-[11.5px] font-semibold text-slate-500 backdrop-blur transition hover:text-brand-600 disabled:cursor-not-allowed disabled:opacity-50"
              :disabled="!notificationStore.unread || markingAll"
              @click="markAllRead"
            >
              <CheckCheck class="h-3.5 w-3.5" :class="{ 'animate-pulse': markingAll }" />
              全部标为已读
            </button>
            <button
              type="button"
              class="flex h-9 w-9 items-center justify-center rounded-full border border-white bg-white/70 text-slate-500 backdrop-blur transition hover:text-brand-600"
              title="刷新"
              @click="loadNotifications"
            >
              <RefreshCw class="h-3.5 w-3.5" :class="{ 'animate-spin': loading }" />
            </button>
          </div>
        </div>
      </section>

      <div class="mt-5 surface-card overflow-hidden">
        <div class="flex items-center justify-between border-b border-slate-100 px-5 py-3">
          <div class="flex items-center gap-1.5 rounded-full bg-slate-50 p-1">
            <button
              type="button"
              class="rounded-full px-4 py-2 text-[12px] font-semibold transition"
              :class="!unreadOnly ? 'bg-white text-brand-600 shadow-sm' : 'text-slate-500 hover:text-slate-700'"
              @click="changeTab(false)"
            >
              全部消息
            </button>
            <button
              type="button"
              class="flex items-center gap-1 rounded-full px-4 py-2 text-[12px] font-semibold transition"
              :class="unreadOnly ? 'bg-white text-brand-600 shadow-sm' : 'text-slate-500 hover:text-slate-700'"
              @click="changeTab(true)"
            >
              未读
              <span v-if="notificationStore.unread" class="flex h-4 min-w-[16px] items-center justify-center rounded-full bg-rose-500 px-1 text-[10px] font-bold text-white">
                {{ notificationStore.unread }}
              </span>
            </button>
          </div>
          <span class="hidden items-center gap-1.5 text-[11px] text-slate-400 sm:flex">
            <ShieldCheck class="h-3 w-3" /> 重要通知会保留在这里
          </span>
        </div>

        <div v-if="loading" class="divide-y divide-slate-100">
          <div v-for="index in 5" :key="index" class="flex gap-4 p-5">
            <div class="skeleton h-11 w-11 shrink-0 !rounded-2xl" />
            <div class="flex-1 space-y-2.5">
              <div class="skeleton h-3.5 w-1/3" />
              <div class="skeleton h-3 w-4/5" />
              <div class="skeleton h-2.5 w-1/4" />
            </div>
          </div>
        </div>

        <div v-else-if="error" class="py-4">
          <EmptyState icon="bell" title="消息加载失败" :description="error">
            <el-button type="primary" plain @click="loadNotifications">重新加载</el-button>
          </EmptyState>
        </div>

        <div v-else-if="!notifications.length">
          <EmptyState
            icon="bell"
            :title="unreadOnly ? '没有未读消息' : '还没有收到消息'"
            :description="unreadOnly ? '所有通知都已查看，去看看最新的失物和招领线索吧。' : '当你收到匹配提醒、认领审核结果或平台公告时，消息会出现在这里。'"
          >
            <el-button type="primary" plain @click="router.push('/lost')">去失物广场看看</el-button>
          </EmptyState>
        </div>

        <div v-else class="divide-y divide-slate-100">
          <button
            v-for="notice in notifications"
            :key="notice.id"
            type="button"
            class="group flex w-full items-start gap-4 px-5 py-4 text-left transition hover:bg-slate-50/80"
            :class="notice.isRead === 0 ? 'bg-brand-50/25 shadow-[inset_3px_0_0_#8a7ced]' : ''"
            @click="openNotification(notice)"
          >
            <div class="relative flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl" :class="typeMeta(notice.type).soft">
              <component :is="typeMeta(notice.type).icon" class="h-[18px] w-[18px]" />
              <span v-if="notice.isRead === 0" class="absolute -right-0.5 -top-0.5 h-2.5 w-2.5 rounded-full bg-rose-500 ring-2 ring-white" />
            </div>
            <div class="min-w-0 flex-1">
              <div class="flex flex-wrap items-center gap-2">
                <p class="text-[13px] font-semibold" :class="notice.isRead === 0 ? 'text-slate-800' : 'text-slate-600'">
                  {{ notice.title }}
                </p>
                <span class="rounded-full px-2 py-0.5 text-[10px] font-medium" :class="typeMeta(notice.type).badge">
                  {{ typeMeta(notice.type).label }}
                </span>
              </div>
              <p class="mt-1.5 line-clamp-2 text-[12.5px] leading-6 text-slate-500">{{ notice.content }}</p>
              <p class="mt-2 text-[11px] text-slate-400">{{ relativeTime(notice.createdAt) }}</p>
            </div>
            <div class="flex shrink-0 items-center gap-1.5 self-center">
              <span v-if="notice.link" class="hidden text-[11px] font-medium text-slate-400 transition group-hover:text-brand-500 sm:inline">
                查看详情
              </span>
              <ChevronRight class="h-4 w-4 text-slate-300 transition group-hover:translate-x-0.5 group-hover:text-brand-400" />
            </div>
          </button>
        </div>

        <div v-if="notifications.length" class="border-t border-slate-100 px-5">
          <PaginationBar :total="total" :current="page" :size="pageSize" :pages="pages" @change="changePage" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Bell,
  CheckCheck,
  ChevronRight,
  ClipboardCheck,
  Flag,
  Megaphone,
  PackageCheck,
  RefreshCw,
  ShieldCheck,
  Sparkles
} from 'lucide-vue-next'
import EmptyState from '@/components/EmptyState.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import {
  getNotifications,
  markAllNotificationsRead,
  markNotificationRead
} from '@/api/notifications'
import { useNotificationStore } from '@/stores/notifications'
import { relativeTime } from '@/utils/format'

const router = useRouter()
const notificationStore = useNotificationStore()

const notifications = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const pages = ref(0)
const unreadOnly = ref(false)
const loading = ref(true)
const error = ref('')
const markingAll = ref(false)

function typeMeta(type) {
  const map = {
    MATCH: { icon: Sparkles, label: '智能匹配', soft: 'bg-brand-50 text-brand-500', badge: 'bg-brand-50 text-brand-500' },
    CLAIM: { icon: ClipboardCheck, label: '认领进度', soft: 'bg-sky-50 text-sky-500', badge: 'bg-sky-50 text-sky-500' },
    ITEM: { icon: PackageCheck, label: '物品状态', soft: 'bg-emerald-50 text-emerald-500', badge: 'bg-emerald-50 text-emerald-600' },
    ANNOUNCEMENT: { icon: Megaphone, label: '平台公告', soft: 'bg-amber-50 text-amber-500', badge: 'bg-amber-50 text-amber-600' },
    REPORT: { icon: Flag, label: '举报处理', soft: 'bg-rose-50 text-rose-400', badge: 'bg-rose-50 text-rose-500' }
  }
  return map[type] || { icon: Bell, label: '系统消息', soft: 'bg-slate-100 text-slate-500', badge: 'bg-slate-100 text-slate-500' }
}

async function loadNotifications() {
  loading.value = true
  error.value = ''
  try {
    const data = await getNotifications({
      page: page.value,
      size: pageSize,
      unreadOnly: unreadOnly.value || undefined
    })
    notifications.value = data.records || []
    total.value = data.total || 0
    pages.value = data.pages || 0
    notificationStore.refreshUnread()
  } catch (err) {
    error.value = err.message || '消息加载失败'
    notifications.value = []
  } finally {
    loading.value = false
  }
}

function changeTab(nextUnreadOnly) {
  if (unreadOnly.value === nextUnreadOnly) return
  unreadOnly.value = nextUnreadOnly
  page.value = 1
  loadNotifications()
}

function changePage(nextPage) {
  page.value = nextPage
  loadNotifications()
}

function safeInternalLink(link) {
  return typeof link === 'string' && link.startsWith('/') && !link.startsWith('//')
}

async function openNotification(notice) {
  try {
    if (notice.isRead === 0) {
      await markNotificationRead(notice.id)
      notice.isRead = 1
      notificationStore.setUnread(notificationStore.unread - 1)
    }
    if (safeInternalLink(notice.link)) {
      router.push(notice.link)
    }
  } catch {
    // HTTP 层已提示
  }
}

async function markAllRead() {
  if (markingAll.value) return
  markingAll.value = true
  try {
    await markAllNotificationsRead()
    notifications.value = notifications.value.map((item) => ({ ...item, isRead: 1 }))
    notificationStore.setUnread(0)
    ElMessage.success('所有消息已标为已读')
    if (unreadOnly.value) {
      await loadNotifications()
    }
  } catch {
    // HTTP 层已提示
  } finally {
    markingAll.value = false
  }
}

onMounted(loadNotifications)
</script>

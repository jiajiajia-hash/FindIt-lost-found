<template>
  <div class="admin-shell">
    <div
      v-if="mobileOpen"
      class="fixed inset-0 z-20 bg-slate-900/25 backdrop-blur-sm lg:hidden"
      @click="mobileOpen = false"
    />

    <aside class="admin-sidebar" :class="{ 'is-open': mobileOpen }">
      <div class="flex items-center justify-between px-2">
        <RouterLink to="/admin/dashboard" @click="mobileOpen = false">
          <BrandLogo :show-tagline="false" />
        </RouterLink>
        <button
          type="button"
          class="flex h-8 w-8 items-center justify-center rounded-lg text-slate-400 hover:bg-slate-100 lg:hidden"
          @click="mobileOpen = false"
        >
          <X class="h-4 w-4" />
        </button>
      </div>
      <div class="mx-2 mt-5 rounded-2xl bg-gradient-to-br from-brand-50 to-sky-50/70 p-3.5">
        <p class="flex items-center gap-1.5 text-[11px] font-bold uppercase tracking-[0.13em] text-brand-500">
          <ShieldCheck class="h-3 w-3" /> Admin Console
        </p>
        <p class="mt-1.5 text-[11px] leading-5 text-slate-500">
          管理公开信息、认领流程与平台配置
        </p>
      </div>

      <nav class="mt-5 flex-1 space-y-5 overflow-y-auto px-1">
        <div v-for="group in menuGroups" :key="group.title">
          <p class="mb-1.5 px-3 text-[11px] font-bold uppercase tracking-[0.15em] text-slate-400">
            {{ group.title }}
          </p>
          <div class="space-y-0.5">
            <RouterLink
              v-for="item in group.items"
              :key="item.to"
              :to="item.to"
              class="admin-side-link"
              @click="mobileOpen = false"
            >
              <component :is="item.icon" />
              <span>{{ item.label }}</span>
              <span
                v-if="item.to === '/admin/claims' && pendingClaims > 0"
                class="ml-auto rounded-full bg-amber-50 px-1.5 py-0.5 text-[11px] font-bold text-amber-600"
              >
                {{ pendingClaims }}
              </span>
            </RouterLink>
          </div>
        </div>
      </nav>

      <div class="mt-4 rounded-2xl border border-slate-100 bg-slate-50/70 p-3">
        <div class="flex items-center gap-2">
          <UserAvatar :user="authStore.user" :size="32" />
          <div class="min-w-0 flex-1">
            <p class="truncate text-[11px] font-semibold text-slate-700">{{ authStore.displayName }}</p>
            <p class="truncate text-[11px] text-slate-400">平台管理员</p>
          </div>
        </div>
        <div class="mt-3 grid grid-cols-2 gap-1.5">
          <RouterLink
            to="/"
            class="flex items-center justify-center gap-1 rounded-lg bg-white py-2 text-[11px] font-semibold text-slate-500 shadow-sm transition hover:text-brand-600"
          >
            <House class="h-3 w-3" /> 前台
          </RouterLink>
          <button
            type="button"
            class="flex items-center justify-center gap-1 rounded-lg bg-white py-2 text-[11px] font-semibold text-slate-500 shadow-sm transition hover:text-rose-500"
            @click="logout"
          >
            <LogOut class="h-3 w-3" /> 退出
          </button>
        </div>
      </div>
    </aside>

    <div class="admin-main">
      <header class="admin-topbar">
        <div class="flex min-w-0 items-center gap-3">
          <button
            type="button"
            class="flex h-9 w-9 items-center justify-center rounded-xl text-slate-500 transition hover:bg-white lg:hidden"
            aria-label="打开菜单"
            @click="mobileOpen = true"
          >
            <Menu class="h-5 w-5" />
          </button>
          <div class="min-w-0">
            <div class="flex items-center gap-1.5 text-[11px] font-medium uppercase tracking-[0.1em] text-slate-400">
              <span>Admin</span>
              <ChevronRight class="h-2.5 w-2.5" />
              <span class="truncate">{{ route.meta.title }}</span>
            </div>
            <h1 class="admin-page-title truncate !text-[20px]">{{ route.meta.title }}</h1>
          </div>
        </div>

        <div class="flex items-center gap-1.5">
          <button
            type="button"
            class="flex h-9 items-center gap-2 rounded-xl border border-slate-200/80 bg-white px-3 text-[11px] font-medium text-slate-500 transition hover:border-brand-200 hover:text-brand-600"
            @click="router.push('/')"
          >
            <ExternalLink class="h-3.5 w-3.5" />
            <span class="hidden sm:inline">返回前台</span>
          </button>
          <button
            type="button"
            class="relative flex h-9 w-9 items-center justify-center rounded-xl text-slate-500 transition hover:bg-white"
            aria-label="消息"
            @click="router.push('/messages')"
          >
            <Bell class="h-4 w-4" />
            <span
              v-if="notificationStore.unread > 0"
              class="absolute right-1.5 top-1.5 h-1.5 w-1.5 rounded-full bg-rose-500 ring-2 ring-white"
            />
          </button>
          <div class="ml-1 flex items-center gap-2 rounded-xl border border-slate-200/80 bg-white py-1 pl-1 pr-2.5">
            <UserAvatar :user="authStore.user" :size="27" />
            <span class="hidden max-w-[90px] truncate text-[11px] font-semibold text-slate-600 sm:block">
              {{ authStore.displayName }}
            </span>
          </div>
        </div>
      </header>

      <main class="admin-content">
        <router-view v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Bell,
  ChevronRight,
  ClipboardList,
  ExternalLink,
  Flag,
  HandHeart,
  House,
  LayoutDashboard,
  LogOut,
  Megaphone,
  Menu,
  PackageSearch,
  ShieldCheck,
  Tags,
  Users,
  X
} from 'lucide-vue-next'
import BrandLogo from '@/components/BrandLogo.vue'
import UserAvatar from '@/components/UserAvatar.vue'
import { useAuthStore } from '@/stores/auth'
import { useNotificationStore } from '@/stores/notifications'
import { getDashboard } from '@/api/admin'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const notificationStore = useNotificationStore()

const mobileOpen = ref(false)
const pendingClaims = ref(0)

const menuGroups = [
  {
    title: '工作台',
    items: [{ label: '数据概览', to: '/admin/dashboard', icon: LayoutDashboard }]
  },
  {
    title: '内容与流程',
    items: [
      { label: '用户管理', to: '/admin/users', icon: Users },
      { label: '失物管理', to: '/admin/lost', icon: PackageSearch },
      { label: '招领管理', to: '/admin/found', icon: HandHeart },
      { label: '认领管理', to: '/admin/claims', icon: ClipboardList },
      { label: '举报管理', to: '/admin/reports', icon: Flag }
    ]
  },
  {
    title: '平台配置',
    items: [
      { label: '分类管理', to: '/admin/categories', icon: Tags },
      { label: '公告管理', to: '/admin/notices', icon: Megaphone }
    ]
  }
]

function logout() {
  authStore.logout()
  notificationStore.reset()
  ElMessage.success('已退出管理后台')
  router.push('/login')
}

async function loadPending() {
  try {
    const data = await getDashboard()
    pendingClaims.value = data?.totals?.pendingClaimCount || 0
  } catch {
    pendingClaims.value = 0
  }
}

watch(
  () => route.path,
  () => {
    mobileOpen.value = false
  }
)

onMounted(() => {
  notificationStore.refreshUnread()
  loadPending()
})
</script>

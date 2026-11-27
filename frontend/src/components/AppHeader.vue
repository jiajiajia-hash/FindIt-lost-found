<template>
  <header class="sticky top-0 z-40 border-b border-slate-200/60 bg-white/78 backdrop-blur-xl">
    <div class="site-container flex h-[72px] items-center justify-between gap-6">
      <RouterLink to="/" class="shrink-0">
        <BrandLogo />
      </RouterLink>

      <nav class="hidden items-center gap-1 lg:flex" aria-label="主导航">
        <RouterLink
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="relative rounded-full px-3.5 py-2 text-[13.5px] font-medium transition"
          :class="
            isActive(item.to)
              ? 'bg-brand-50 text-brand-600'
              : 'text-slate-500 hover:bg-slate-50 hover:text-ink'
          "
        >
          {{ item.label }}
        </RouterLink>
      </nav>

      <div class="hidden items-center gap-2.5 md:flex">
        <button
          v-if="authStore.isLoggedIn"
          type="button"
          class="relative flex h-10 w-10 items-center justify-center rounded-full text-slate-500 transition hover:bg-brand-50 hover:text-brand-600"
          aria-label="消息中心"
          @click="router.push('/messages')"
        >
          <Bell class="h-[19px] w-[19px]" :stroke-width="1.8" />
          <span
            v-if="notificationStore.unread > 0"
            class="absolute right-1.5 top-1.5 flex min-w-[16px] items-center justify-center rounded-full bg-rose-500 px-1 text-[9px] font-bold leading-[16px] text-white ring-2 ring-white"
          >
            {{ notificationStore.unread > 99 ? '99+' : notificationStore.unread }}
          </span>
        </button>

        <template v-if="authStore.isLoggedIn">
          <el-dropdown trigger="click" @command="handleCommand">
            <button
              type="button"
              class="flex items-center gap-2 rounded-full border border-slate-200/80 bg-white py-1.5 pl-1.5 pr-2.5 text-left transition hover:border-brand-200 hover:shadow-sm"
            >
              <UserAvatar :user="authStore.user" :size="30" />
              <span class="max-w-[94px] truncate text-[12.5px] font-semibold text-slate-600">
                {{ authStore.displayName }}
              </span>
              <ChevronDown class="h-3.5 w-3.5 text-slate-400" />
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <div class="mb-1 border-b border-slate-100 px-3 py-2">
                  <p class="max-w-[160px] truncate text-xs font-semibold text-ink">
                    {{ authStore.displayName }}
                  </p>
                  <p class="mt-0.5 max-w-[160px] truncate text-[10px] text-muted">
                    {{ authStore.user?.email }}
                  </p>
                </div>
                <el-dropdown-item command="profile">
                  <UserRound class="mr-2 h-3.5 w-3.5" /> 个人中心
                </el-dropdown-item>
                <el-dropdown-item command="messages">
                  <MessageCircle class="mr-2 h-3.5 w-3.5" /> 消息中心
                  <span
                    v-if="notificationStore.unread"
                    class="ml-1 rounded-full bg-rose-50 px-1.5 py-0.5 text-[9px] font-bold text-rose-500"
                  >
                    {{ notificationStore.unread }}
                  </span>
                </el-dropdown-item>
                <el-dropdown-item v-if="authStore.isAdmin" command="admin">
                  <LayoutDashboard class="mr-2 h-3.5 w-3.5" /> 管理后台
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <LogOut class="mr-2 h-3.5 w-3.5" /> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>

        <template v-else>
          <button
            type="button"
            class="rounded-full px-3 py-2 text-[13px] font-semibold text-slate-500 transition hover:text-brand-600"
            @click="router.push('/login')"
          >
            登录
          </button>
          <button
            type="button"
            class="rounded-full border border-brand-200 bg-white px-4 py-2 text-[13px] font-semibold text-brand-600 transition hover:bg-brand-50"
            @click="router.push('/register')"
          >
            注册
          </button>
        </template>

        <button
          type="button"
          class="ml-1 flex items-center gap-1.5 rounded-full primary-gradient px-4 py-2.5 text-[12.5px] font-semibold text-white shadow-lg shadow-brand-500/20 transition hover:-translate-y-0.5 hover:shadow-brand-500/30"
          @click="goPublish"
        >
          <Plus class="h-4 w-4" />
          发布信息
        </button>
      </div>

      <button
        type="button"
        class="flex h-10 w-10 items-center justify-center rounded-xl text-slate-600 transition hover:bg-slate-100 lg:hidden"
        aria-label="打开导航菜单"
        :aria-expanded="mobileOpen"
        @click="mobileOpen = !mobileOpen"
      >
        <X v-if="mobileOpen" class="h-5 w-5" />
        <Menu v-else class="h-5 w-5" />
      </button>
    </div>
  </header>

  <Teleport to="body">
    <Transition name="mobile-menu">
      <div v-if="mobileOpen" class="fixed inset-0 z-30 lg:hidden">
        <div class="absolute inset-0 bg-slate-900/20 backdrop-blur-sm" @click="mobileOpen = false" />
        <div class="absolute inset-x-3 top-[80px] rounded-3xl border border-slate-100 bg-white p-4 shadow-2xl">
          <nav class="space-y-1">
            <RouterLink
              v-for="item in navItems"
              :key="item.to"
              :to="item.to"
              class="flex items-center justify-between rounded-xl px-4 py-3 text-sm font-medium"
              :class="isActive(item.to) ? 'bg-brand-50 text-brand-600' : 'text-slate-600'"
              @click="mobileOpen = false"
            >
              {{ item.label }}
              <ChevronRight class="h-4 w-4 opacity-50" />
            </RouterLink>
          </nav>
          <div class="mt-4 border-t border-slate-100 pt-4">
            <div v-if="authStore.isLoggedIn" class="space-y-1">
              <div class="mb-3 flex items-center gap-3 rounded-2xl bg-slate-50 px-4 py-3">
                <UserAvatar :user="authStore.user" :size="38" />
                <div class="min-w-0">
                  <p class="truncate text-sm font-semibold text-ink">{{ authStore.displayName }}</p>
                  <p class="truncate text-[10px] text-muted">{{ authStore.user?.email }}</p>
                </div>
              </div>
              <button
                type="button"
                class="flex w-full items-center gap-3 rounded-xl px-4 py-3 text-sm font-medium text-slate-600"
                @click="mobileNavigate('/profile')"
              >
                <UserRound class="h-4 w-4" /> 个人中心
              </button>
              <button
                type="button"
                class="flex w-full items-center gap-3 rounded-xl px-4 py-3 text-sm font-medium text-slate-600"
                @click="mobileNavigate('/messages')"
              >
                <Bell class="h-4 w-4" /> 消息中心
                <span
                  v-if="notificationStore.unread"
                  class="rounded-full bg-rose-50 px-2 py-0.5 text-[10px] font-bold text-rose-500"
                >
                  {{ notificationStore.unread }}
                </span>
              </button>
              <button
                v-if="authStore.isAdmin"
                type="button"
                class="flex w-full items-center gap-3 rounded-xl px-4 py-3 text-sm font-medium text-slate-600"
                @click="mobileNavigate('/admin/dashboard')"
              >
                <LayoutDashboard class="h-4 w-4" /> 管理后台
              </button>
              <button
                type="button"
                class="flex w-full items-center gap-3 rounded-xl px-4 py-3 text-sm font-medium text-rose-500"
                @click="handleCommand('logout')"
              >
                <LogOut class="h-4 w-4" /> 退出登录
              </button>
            </div>
            <div v-else class="grid grid-cols-2 gap-2">
              <button
                type="button"
                class="rounded-xl border border-slate-200 py-3 text-sm font-semibold text-slate-600"
                @click="mobileNavigate('/login')"
              >
                登录
              </button>
              <button
                type="button"
                class="rounded-xl bg-brand-50 py-3 text-sm font-semibold text-brand-600"
                @click="mobileNavigate('/register')"
              >
                注册
              </button>
            </div>
            <button
              type="button"
              class="mt-2 flex w-full items-center justify-center gap-2 rounded-xl primary-gradient py-3.5 text-sm font-semibold text-white"
              @click="goPublish"
            >
              <Plus class="h-4 w-4" /> 发布信息
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Bell,
  ChevronDown,
  ChevronRight,
  LayoutDashboard,
  LogOut,
  Menu,
  MessageCircle,
  Plus,
  UserRound,
  X
} from 'lucide-vue-next'
import BrandLogo from './BrandLogo.vue'
import UserAvatar from './UserAvatar.vue'
import { useAuthStore } from '@/stores/auth'
import { useNotificationStore } from '@/stores/notifications'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const notificationStore = useNotificationStore()

const mobileOpen = ref(false)

const navItems = [
  { label: '首页', to: '/' },
  { label: '失物广场', to: '/lost' },
  { label: '招领广场', to: '/found' },
  { label: '智能匹配', to: '/matching' }
]

function isActive(path) {
  if (path === '/') return route.path === '/'
  return route.path === path || route.path.startsWith(`${path}/`)
}

function refreshUnread() {
  if (authStore.isLoggedIn) {
    notificationStore.refreshUnread()
  }
}

function goPublish() {
  mobileOpen.value = false
  if (!authStore.isLoggedIn) {
    ElMessage.info('登录后即可发布失物或招领信息')
    router.push({ name: 'login', query: { redirect: '/publish' } })
    return
  }
  router.push('/publish')
}

function mobileNavigate(path) {
  mobileOpen.value = false
  router.push(path)
}

function handleCommand(command) {
  mobileOpen.value = false
  if (command === 'profile') router.push('/profile')
  if (command === 'messages') router.push('/messages')
  if (command === 'admin') router.push('/admin/dashboard')
  if (command === 'logout') {
    authStore.logout()
    notificationStore.reset()
    ElMessage.success('已退出登录')
    router.push('/')
  }
}

watch(
  () => route.fullPath,
  () => {
    mobileOpen.value = false
    refreshUnread()
  }
)

watch(
  () => authStore.isLoggedIn,
  (loggedIn) => {
    if (loggedIn) refreshUnread()
    else notificationStore.reset()
  }
)

let timer = null
onMounted(() => {
  refreshUnread()
  timer = window.setInterval(refreshUnread, 60000)
})

onBeforeUnmount(() => {
  if (timer) window.clearInterval(timer)
})
</script>

<style scoped>
.mobile-menu-enter-active,
.mobile-menu-leave-active {
  transition: opacity 0.18s ease;
}
.mobile-menu-enter-active > div:last-child,
.mobile-menu-leave-active > div:last-child {
  transition: transform 0.24s cubic-bezier(0.22, 0.8, 0.35, 1), opacity 0.2s ease;
}
.mobile-menu-enter-from,
.mobile-menu-leave-to {
  opacity: 0;
}
.mobile-menu-enter-from > div:last-child,
.mobile-menu-leave-to > div:last-child {
  transform: translateY(-8px);
  opacity: 0;
}
</style>

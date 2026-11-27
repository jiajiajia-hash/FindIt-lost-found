<template>
  <el-config-provider :locale="zhCn">
    <router-view />
  </el-config-provider>
</template>

<script setup>
import { onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

function handleUnauthorized() {
  const wasLoggedIn = Boolean(authStore.token)
  authStore.clearSession()
  if (wasLoggedIn) {
    ElMessage.warning('登录状态已失效，请重新登录')
  }
  if (route.meta.requiresAuth || route.meta.requiresAdmin) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
  }
}

onMounted(() => {
  window.addEventListener('findit:unauthorized', handleUnauthorized)
  if (authStore.token) {
    authStore.ensureSession().catch(() => {})
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('findit:unauthorized', handleUnauthorized)
})
</script>

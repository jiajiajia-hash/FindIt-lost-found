<template>
  <div class="auth-page">
    <AuthBrandPanel />
    <div class="auth-form-panel">
      <div class="absolute right-5 top-5 hidden items-center gap-2 text-[12px] text-slate-400 sm:flex">
        还没有账号？
        <RouterLink to="/register" class="font-semibold text-brand-600 transition hover:text-brand-700">立即注册</RouterLink>
      </div>
      <div class="absolute left-5 top-5 sm:hidden">
        <RouterLink to="/" aria-label="返回首页" class="flex h-9 w-9 items-center justify-center rounded-xl bg-white text-slate-500 shadow-sm">
          <ArrowLeft class="h-4 w-4" />
        </RouterLink>
      </div>

      <div class="auth-card">
        <div class="mb-9">
          <div class="eyebrow">Welcome back</div>
          <h2 class="mt-4 text-[30px] font-bold tracking-[-0.045em] text-ink">欢迎回来</h2>
          <p class="mt-2 text-[13px] text-slate-500">登录 FindIt，继续寻找你的物品线索。</p>
        </div>

        <div
          v-if="successMessage"
          class="mb-5 flex items-start gap-2 rounded-2xl border border-emerald-100 bg-emerald-50/70 px-4 py-3 text-[12px] leading-5 text-emerald-700"
        >
          <CheckCircle2 class="mt-0.5 h-4 w-4 shrink-0" />
          {{ successMessage }}
        </div>

        <div
          v-if="errorMessage"
          class="mb-5 flex items-start gap-2 rounded-2xl border border-rose-100 bg-rose-50/70 px-4 py-3 text-[12px] leading-5 text-rose-600"
        >
          <CircleAlert class="mt-0.5 h-4 w-4 shrink-0" />
          {{ errorMessage }}
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
          <el-form-item label="用户名或邮箱" prop="identifier">
            <el-input v-model="form.identifier" size="large" placeholder="请输入用户名或校园邮箱" autocomplete="username">
              <template #prefix><UserRound class="h-4 w-4 text-slate-400" /></template>
            </el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              size="large"
              placeholder="请输入登录密码"
              show-password
              autocomplete="current-password"
            >
              <template #prefix><LockKeyhole class="h-4 w-4 text-slate-400" /></template>
            </el-input>
          </el-form-item>

          <div class="mb-5 flex items-center justify-between">
            <el-checkbox v-model="form.remember" class="!text-[12px]">保持登录状态</el-checkbox>
            <span class="text-[11px] text-slate-400">账号由校园用户自行注册</span>
          </div>

          <el-button
            type="primary"
            size="large"
            class="!h-[48px] w-full !rounded-[14px] text-[13px]"
            :loading="submitting"
            @click="submit"
          >
            登录 FindIt
            <ArrowRight v-if="!submitting" class="ml-1.5 h-4 w-4" />
          </el-button>
        </el-form>

        <div class="relative my-7 flex items-center gap-3">
          <div class="h-px flex-1 bg-slate-200/80" />
          <span class="text-[10.5px] uppercase tracking-wider text-slate-400">Course Demo</span>
          <div class="h-px flex-1 bg-slate-200/80" />
        </div>

        <div class="rounded-2xl border border-slate-100 bg-white/70 p-4">
          <div class="flex items-center justify-between gap-3">
            <div>
              <p class="text-[11px] font-semibold text-slate-600">课程演示账号</p>
              <p class="mt-1 text-[10.5px] text-slate-500">xiaoman@findit.edu.cn / 123456</p>
            </div>
            <button
              type="button"
              class="shrink-0 rounded-full bg-brand-50 px-3 py-1.5 text-[10.5px] font-semibold text-brand-600 transition hover:bg-brand-100"
              @click="fillDemo"
            >
              一键填入
            </button>
          </div>
        </div>

        <div class="mt-6 flex items-center justify-between text-[11px] text-slate-400">
          <RouterLink to="/" class="flex items-center gap-1 transition hover:text-brand-600">
            <ArrowLeft class="h-3 w-3" /> 返回首页
          </RouterLink>
          <span class="sm:hidden">
            没有账号？
            <RouterLink to="/register" class="font-semibold text-brand-600">注册</RouterLink>
          </span>
          <span class="hidden items-center gap-1 sm:flex">
            <ShieldCheck class="h-3 w-3 text-emerald-500" /> JWT 安全认证
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  ArrowRight,
  CheckCircle2,
  CircleAlert,
  LockKeyhole,
  ShieldCheck,
  UserRound
} from 'lucide-vue-next'
import AuthBrandPanel from '@/components/AuthBrandPanel.vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const submitting = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

const form = reactive({
  identifier: typeof route.query.identifier === 'string' ? route.query.identifier : '',
  password: '',
  remember: true
})

const rules = {
  identifier: [{ required: true, message: '请输入用户名或邮箱', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少为 6 位', trigger: 'blur' }
  ]
}

function safeRedirect(value) {
  if (typeof value !== 'string') return ''
  if (!value.startsWith('/') || value.startsWith('//')) return ''
  return value
}

function fillDemo() {
  form.identifier = 'xiaoman@findit.edu.cn'
  form.password = '123456'
  formRef.value?.clearValidate()
}

async function submit() {
  if (submitting.value) return
  errorMessage.value = ''
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  submitting.value = true
  try {
    await authStore.login({ identifier: form.identifier.trim(), password: form.password }, form.remember)
    ElMessage.success('登录成功，欢迎回来')
    const redirect = safeRedirect(route.query.redirect)
    if (redirect) {
      router.push(redirect)
    } else if (authStore.isAdmin) {
      router.push('/admin/dashboard')
    } else {
      router.push('/')
    }
  } catch (error) {
    errorMessage.value = error.message || '登录失败，请检查账号和密码'
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  if (route.query.registered === '1') {
    successMessage.value = '注册成功，请使用新账号登录。'
  }
})
</script>

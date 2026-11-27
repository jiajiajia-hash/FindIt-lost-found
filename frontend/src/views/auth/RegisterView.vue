<template>
  <div class="auth-page">
    <AuthBrandPanel />
    <div class="auth-form-panel">
      <div class="absolute right-5 top-5 hidden items-center gap-2 text-[12px] text-slate-400 sm:flex">
        已经有账号？
        <RouterLink to="/login" class="font-semibold text-brand-600 transition hover:text-brand-700">直接登录</RouterLink>
      </div>
      <div class="absolute left-5 top-5 sm:hidden">
        <RouterLink to="/" aria-label="返回首页" class="flex h-9 w-9 items-center justify-center rounded-xl bg-white text-slate-500 shadow-sm">
          <ArrowLeft class="h-4 w-4" />
        </RouterLink>
      </div>

      <div class="auth-card">
        <div class="mb-7">
          <div class="eyebrow">Join FindIt</div>
          <h2 class="mt-4 text-[30px] font-bold tracking-[-0.045em] text-ink">创建校园账号</h2>
          <p class="mt-2 text-[13px] text-slate-500">加入 FindIt，为遗失的物品留下一份寻找的可能。</p>
        </div>

        <div
          v-if="errorMessage"
          class="mb-5 flex items-start gap-2 rounded-2xl border border-rose-100 bg-rose-50/70 px-4 py-3 text-[12px] leading-5 text-rose-600"
        >
          <CircleAlert class="mt-0.5 h-4 w-4 shrink-0" />
          {{ errorMessage }}
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <div class="grid gap-x-4 sm:grid-cols-2">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="form.username" size="large" placeholder="字母、数字或下划线" autocomplete="username">
                <template #prefix><AtSign class="h-4 w-4 text-slate-400" /></template>
              </el-input>
            </el-form-item>
            <el-form-item label="昵称（选填）" prop="nickname">
              <el-input v-model="form.nickname" size="large" placeholder="同学们怎么称呼你" maxlength="30">
                <template #prefix><Smile class="h-4 w-4 text-slate-400" /></template>
              </el-input>
            </el-form-item>
          </div>
          <el-form-item label="校园邮箱" prop="email">
            <el-input v-model="form.email" size="large" placeholder="name@example.com" autocomplete="email">
              <template #prefix><Mail class="h-4 w-4 text-slate-400" /></template>
            </el-input>
          </el-form-item>
          <el-form-item label="设置密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              size="large"
              placeholder="至少 8 位，需包含字母和数字"
              show-password
              autocomplete="new-password"
            >
              <template #prefix><LockKeyhole class="h-4 w-4 text-slate-400" /></template>
            </el-input>
            <div class="mt-2 flex w-full gap-1.5">
              <span
                v-for="index in 3"
                :key="index"
                class="h-1 flex-1 rounded-full transition-colors"
                :class="index <= strength.level ? strength.color : 'bg-slate-100'"
              />
            </div>
            <p class="mt-1.5 flex justify-between text-[10.5px] text-slate-500">
              <span>{{ form.password ? strength.hint : '建议使用 8-32 位字母、数字组合' }}</span>
              <span v-if="form.password">{{ strength.label }}</span>
            </p>
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              size="large"
              placeholder="请再次输入密码"
              show-password
              autocomplete="new-password"
            >
              <template #prefix><ShieldCheck class="h-4 w-4 text-slate-400" /></template>
            </el-input>
          </el-form-item>

          <div class="mb-5 flex items-start gap-2 rounded-xl bg-slate-50 px-3.5 py-3">
            <ShieldCheck class="mt-0.5 h-3.5 w-3.5 shrink-0 text-emerald-500" />
            <p class="text-[10.5px] leading-4 text-slate-500">
              密码经 BCrypt 加密保存。FindIt 不会在公开页面展示你的联系方式，也不会向普通用户透露招领私密特征。
            </p>
          </div>

          <el-button
            type="primary"
            size="large"
            class="!h-[48px] w-full !rounded-[14px] text-[13px]"
            :loading="submitting"
            @click="submit"
          >
            完成注册
            <ArrowRight v-if="!submitting" class="ml-1.5 h-4 w-4" />
          </el-button>
        </el-form>

        <div class="mt-6 flex items-center justify-between text-[11px] text-slate-400">
          <RouterLink to="/" class="flex items-center gap-1 transition hover:text-brand-600">
            <ArrowLeft class="h-3 w-3" /> 返回首页
          </RouterLink>
          <span class="sm:hidden">
            已有账号？
            <RouterLink to="/login" class="font-semibold text-brand-600">登录</RouterLink>
          </span>
          <span class="hidden sm:block">注册即代表遵守校园平台使用规范</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  ArrowRight,
  AtSign,
  CircleAlert,
  LockKeyhole,
  Mail,
  ShieldCheck,
  Smile
} from 'lucide-vue-next'
import AuthBrandPanel from '@/components/AuthBrandPanel.vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const submitting = ref(false)
const errorMessage = ref('')

const form = reactive({
  username: '',
  nickname: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const strength = computed(() => {
  const value = form.password
  if (!value) return { level: 0, label: '', hint: '', color: 'bg-slate-200' }
  let score = 0
  if (value.length >= 8) score += 1
  if (/[A-Za-z]/.test(value) && /\d/.test(value)) score += 1
  if (value.length >= 12 || /[^A-Za-z0-9]/.test(value)) score += 1
  if (score <= 1) return { level: 1, label: '弱', hint: '建议增加长度并混合字母与数字', color: 'bg-rose-400' }
  if (score === 2) return { level: 2, label: '中等', hint: '可以再加入符号或提升长度', color: 'bg-amber-400' }
  return { level: 3, label: '较强', hint: '密码强度良好', color: 'bg-emerald-400' }
})

const validateConfirm = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 30, message: '用户名长度需在 3-30 个字符之间', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请设置密码', trigger: 'blur' },
    { min: 8, max: 32, message: '密码长度需在 8-32 个字符之间', trigger: 'blur' },
    { pattern: /^(?=.*[A-Za-z])(?=.*\d).+$/, message: '密码必须同时包含字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [{ validator: validateConfirm, trigger: 'blur' }]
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
    await authStore.register({
      username: form.username.trim(),
      nickname: form.nickname.trim() || undefined,
      email: form.email.trim(),
      password: form.password,
      confirmPassword: form.confirmPassword
    })
    ElMessage.success('注册成功，请登录')
    router.push({
      name: 'login',
      query: { registered: '1', identifier: form.email.trim() }
    })
  } catch (error) {
    errorMessage.value = error.message || '注册失败，请稍后再试'
  } finally {
    submitting.value = false
  }
}
</script>

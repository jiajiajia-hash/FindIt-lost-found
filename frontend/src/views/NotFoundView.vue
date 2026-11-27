<template>
  <div class="flex min-h-screen flex-col items-center justify-center bg-[#f7f8fc] px-6 py-16 text-center">
    <div class="relative">
      <div class="pointer-events-none absolute inset-0 -z-10 scale-150 rounded-full bg-brand-100/50 blur-3xl" />
      <div class="flex items-center gap-3">
        <div class="flex h-16 w-16 rotate-[-8deg] items-center justify-center rounded-[22px] border border-white bg-white shadow-xl shadow-brand-500/10">
          <Compass class="h-7 w-7 text-brand-400" />
        </div>
        <div class="flex h-24 w-24 items-center justify-center rounded-[30px] border border-white bg-white shadow-2xl shadow-brand-500/15">
          <MapPinOff class="h-10 w-10 text-brand-500" stroke-width="1.6" />
        </div>
        <div class="flex h-16 w-16 rotate-[8deg] items-center justify-center rounded-[22px] border border-white bg-white shadow-xl shadow-brand-500/10">
          <SearchX class="h-7 w-7 text-sky-400" />
        </div>
      </div>
    </div>
    <p class="mt-8 text-[11px] font-bold uppercase tracking-[0.2em] text-brand-400">Lost in FindIt?</p>
    <h1 class="mt-3 text-[56px] font-bold leading-none tracking-[-0.07em] text-ink">404</h1>
    <h2 class="mt-4 text-[20px] font-bold text-ink">这条路径似乎走丢了</h2>
    <p class="mt-2 max-w-sm text-[12px] leading-6 text-slate-400">
      你要找的页面不存在，或者已经被移动。别担心，我们带你回到熟悉的校园线索里。
    </p>
    <div class="mt-7 flex flex-wrap justify-center gap-3">
      <el-button type="primary" size="large" @click="router.push('/')">返回首页</el-button>
      <el-button size="large" plain @click="router.push('/lost')">失物广场</el-button>
      <el-button size="large" text @click="router.back()">返回上一页</el-button>
    </div>
    <RouterLink to="/" class="mt-10 flex items-center gap-2 text-[10px] text-slate-300 transition hover:text-brand-500">
      FindIt · 让每一份遗失，都有重逢的机会
    </RouterLink>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { Compass, MapPinOff, SearchX } from 'lucide-vue-next'

const router = useRouter()
</script>

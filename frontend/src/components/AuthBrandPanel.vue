<template>
  <div class="auth-brand-panel relative flex min-h-full flex-col justify-between p-7 sm:p-10 lg:p-12 xl:p-16">
    <div class="pointer-events-none absolute -right-24 -top-24 h-80 w-80 rounded-full border border-white/10" />
    <div class="pointer-events-none absolute -right-10 -top-10 h-52 w-52 rounded-full border border-white/10" />
    <div class="pointer-events-none absolute bottom-20 right-10 h-20 w-20 rounded-[24px] border border-white/10 rotate-12" />
    <div class="pointer-events-none absolute left-1/2 top-1/3 h-52 w-52 rounded-full bg-white/10 blur-3xl" />

    <div class="relative z-10">
      <RouterLink to="/" class="inline-flex">
        <BrandLogo light />
      </RouterLink>
    </div>

    <div class="auth-brand-copy relative z-10 my-10 max-w-[480px] lg:my-6">
      <div class="inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/10 px-3 py-1.5 text-[11px] font-semibold uppercase tracking-[0.16em] text-white/75 backdrop-blur">
        <Sparkles class="h-3 w-3" />
        A little lost, a lot of care
      </div>
      <h1 class="mt-5 text-[30px] font-bold leading-[1.22] tracking-[-0.045em] text-white sm:text-[38px] xl:text-[44px]">
        让每一件物品，<br />
        都能找到<span class="text-[#dcd6ff]">回家的路。</span>
      </h1>
      <p class="auth-brand-description mt-4 max-w-[400px] text-[12px] leading-6 text-white/60">
        FindIt 用智能匹配连接每一份遗失与拾获，为校园里的重逢多创造一点可能。
      </p>

      <div class="relative mt-8 hidden h-[192px] max-w-[410px] sm:block">
        <div class="absolute left-5 top-2 h-[130px] w-[280px] rotate-[-4deg] rounded-[22px] border border-white/25 bg-white/10 backdrop-blur-sm" />
        <div class="absolute left-10 top-7 w-[300px] rotate-[2deg] rounded-[22px] border border-white/30 bg-white/15 p-4 shadow-2xl shadow-indigo-950/20 backdrop-blur-md">
          <div class="flex items-center justify-between">
            <span class="text-[10px] font-bold uppercase tracking-[0.15em] text-white/55">Match Preview</span>
            <span class="flex items-center gap-1 rounded-full bg-emerald-300/15 px-2 py-1 text-[9px] font-semibold text-emerald-100">
              <span class="h-1 w-1 rounded-full bg-emerald-300" /> 五维分析
            </span>
          </div>
          <div class="mt-3 flex items-center gap-3">
            <div class="flex h-10 w-10 items-center justify-center rounded-xl bg-white/15 text-white">
              <PackageSearch class="h-4 w-4" />
            </div>
            <div class="flex-1 space-y-1.5">
              <div class="h-2 w-3/5 rounded-full bg-white/45" />
              <div class="h-1.5 w-2/5 rounded-full bg-white/20" />
            </div>
            <span class="text-[10px] text-white/50">失物</span>
          </div>
          <div class="my-2 flex items-center gap-2 pl-[52px]">
            <div class="h-px flex-1 border-t border-dashed border-white/25" />
            <span class="text-[9px] font-semibold text-[#dcd6ff]">92% 匹配</span>
          </div>
          <div class="flex items-center gap-3">
            <div class="flex h-10 w-10 items-center justify-center rounded-xl bg-white/15 text-white">
              <HandHeart class="h-4 w-4" />
            </div>
            <div class="flex-1 space-y-1.5">
              <div class="h-2 w-2/3 rounded-full bg-white/45" />
              <div class="h-1.5 w-1/2 rounded-full bg-white/20" />
            </div>
            <span class="text-[10px] text-white/50">招领</span>
          </div>
        </div>
        <div class="absolute -bottom-3 right-0 flex items-center gap-2 rounded-xl bg-white/90 px-3 py-2 text-slate-600 shadow-lg">
          <ShieldCheck class="h-3.5 w-3.5 text-emerald-500" />
          <span class="text-[10px] font-semibold">私密特征受到保护</span>
        </div>
      </div>
    </div>

    <div class="relative z-10 hidden items-center gap-5 text-[11px] text-white/45 md:flex">
      <span class="flex items-center gap-1.5"><MapPin class="h-3 w-3" /> 校园场景</span>
      <span class="h-3 w-px bg-white/20" />
      <span class="flex items-center gap-1.5"><ShieldCheck class="h-3 w-3" /> 安全认领</span>
      <span class="h-3 w-px bg-white/20" />
      <span class="flex items-center gap-1.5"><Heart class="h-3 w-3" /> 温柔连接</span>
    </div>
  </div>
</template>

<script setup>
import { HandHeart, Heart, MapPin, PackageSearch, ShieldCheck, Sparkles } from 'lucide-vue-next'
import BrandLogo from './BrandLogo.vue'
</script>

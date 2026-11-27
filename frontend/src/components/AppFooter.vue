<template>
  <footer class="relative overflow-hidden border-t border-slate-200/60 bg-[#f3f4fa] pt-16">
    <div class="pointer-events-none absolute -left-32 top-10 h-72 w-72 rounded-full bg-brand-100/40 blur-3xl" />
    <div class="site-container relative">
      <div class="grid gap-10 pb-14 md:grid-cols-[1.45fr_1fr_1fr_1fr]">
        <div>
          <BrandLogo />
          <p class="mt-5 max-w-[284px] text-[13px] leading-6 text-slate-500">
            用智能匹配连接遗失与重逢。愿每一件丢失的物品，都能沿着线索回到主人身边。
          </p>
          <div class="mt-5 inline-flex items-center gap-2 rounded-full border border-white bg-white/70 px-3 py-2 text-[11px] font-medium text-slate-500 shadow-sm">
            <span class="h-1.5 w-1.5 rounded-full bg-emerald-400" />
            校园失物招领服务
          </div>
        </div>

        <div>
          <h4 class="mb-4 text-[13px] font-bold tracking-wide text-slate-700">探索 FindIt</h4>
          <ul class="space-y-2.5 text-[12.5px] text-slate-500">
            <li><RouterLink to="/lost" class="transition hover:text-brand-600">失物广场</RouterLink></li>
            <li><RouterLink to="/found" class="transition hover:text-brand-600">招领广场</RouterLink></li>
            <li><RouterLink to="/matching" class="transition hover:text-brand-600">智能匹配</RouterLink></li>
            <li><RouterLink to="/publish" class="transition hover:text-brand-600">发布信息</RouterLink></li>
          </ul>
        </div>

        <div>
          <h4 class="mb-4 text-[13px] font-bold tracking-wide text-slate-700">我的空间</h4>
          <ul class="space-y-2.5 text-[12.5px] text-slate-500">
            <template v-if="authStore.isLoggedIn">
              <li><RouterLink to="/profile" class="transition hover:text-brand-600">个人中心</RouterLink></li>
              <li><RouterLink to="/messages" class="transition hover:text-brand-600">消息中心</RouterLink></li>
              <li><RouterLink to="/profile?tab=favorites" class="transition hover:text-brand-600">我的收藏</RouterLink></li>
              <li><RouterLink to="/publish" class="transition hover:text-brand-600">发布线索</RouterLink></li>
            </template>
            <template v-else>
              <li><RouterLink to="/login" class="transition hover:text-brand-600">登录账号</RouterLink></li>
              <li><RouterLink to="/register" class="transition hover:text-brand-600">创建账号</RouterLink></li>
              <li><RouterLink to="/matching" class="transition hover:text-brand-600">智能匹配</RouterLink></li>
              <li><RouterLink to="/publish" class="transition hover:text-brand-600">发布线索</RouterLink></li>
            </template>
          </ul>
        </div>

        <div>
          <h4 class="mb-4 text-[13px] font-bold tracking-wide text-slate-700">平台说明</h4>
          <ul class="space-y-2.5 text-[12px] leading-5 text-slate-500">
            <li class="flex gap-2"><ShieldCheck class="mt-0.5 h-3.5 w-3.5 shrink-0 text-emerald-500" /> 联系信息仅对登录用户展示</li>
            <li class="flex gap-2"><Heart class="mt-0.5 h-3.5 w-3.5 shrink-0 text-rose-400" /> 匹配结果仅作为线索</li>
            <li class="flex gap-2"><MapPin class="mt-0.5 h-3.5 w-3.5 shrink-0 text-brand-400" /> 建议在校内公共场所交接</li>
          </ul>
        </div>
      </div>

      <div class="flex flex-col items-center justify-between gap-3 border-t border-slate-200/80 py-6 text-[11px] text-slate-400 sm:flex-row">
        <p>© 2026 FindIt · 校园智能失物招领平台</p>
        <div class="flex items-center gap-4">
          <span>让遗失有迹可循</span>
          <button type="button" class="rounded-full px-2 py-1 transition hover:text-brand-600" @click="scrollToTop">回到顶部 ↑</button>
        </div>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { Heart, MapPin, ShieldCheck } from 'lucide-vue-next'
import BrandLogo from './BrandLogo.vue'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

function scrollToTop() {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
</script>

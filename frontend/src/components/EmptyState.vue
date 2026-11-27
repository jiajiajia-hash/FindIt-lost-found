<template>
  <div class="flex flex-col items-center justify-center px-6 py-16 text-center">
    <div class="relative mb-5">
      <span class="absolute -left-7 top-4 h-3 w-3 rounded-full bg-brand-100" />
      <span class="absolute -right-6 bottom-3 h-2 w-2 rounded-full bg-sky-200" />
      <div class="flex h-[74px] w-[74px] items-center justify-center rounded-[25px] bg-brand-50 text-brand-400">
        <component :is="iconComponent" class="h-8 w-8" :stroke-width="1.6" />
      </div>
    </div>
    <h3 class="text-[16px] font-semibold text-ink">{{ title }}</h3>
    <p class="mt-2 max-w-sm text-[13px] leading-6 text-muted">{{ description }}</p>
    <div v-if="$slots.default" class="mt-5">
      <slot />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Inbox, SearchX, Heart, Sparkles, PackageOpen, BellOff, Flag } from 'lucide-vue-next'

const props = defineProps({
  icon: { type: String, default: 'inbox' },
  title: { type: String, default: '暂时没有内容' },
  description: { type: String, default: '换个条件试试，或稍后再来看看。' }
})

const map = {
  inbox: Inbox,
  search: SearchX,
  heart: Heart,
  sparkles: Sparkles,
  package: PackageOpen,
  bell: BellOff,
  flag: Flag
}

const iconComponent = computed(() => map[props.icon] || Inbox)
</script>

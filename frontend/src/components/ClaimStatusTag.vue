<template>
  <span class="inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-[11px] font-semibold" :class="toneClass">
    <span class="h-1.5 w-1.5 rounded-full bg-current opacity-75" />
    {{ meta.label }}
  </span>
</template>

<script setup>
import { computed } from 'vue'
import { claimStatusMap } from '@/utils/format'

const props = defineProps({
  status: { type: String, default: 'PENDING' }
})

const classes = {
  green: 'bg-emerald-50 text-emerald-600',
  amber: 'bg-amber-50 text-amber-600',
  blue: 'bg-sky-50 text-sky-600',
  gray: 'bg-slate-100 text-slate-500',
  red: 'bg-rose-50 text-rose-500'
}

const meta = computed(() => claimStatusMap[props.status] || { label: props.status || '未知', tone: 'gray' })
const toneClass = computed(() => classes[meta.value.tone] || classes.gray)
</script>

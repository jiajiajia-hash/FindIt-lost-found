<template>
  <span class="inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-[11px] font-semibold leading-none" :class="toneClass">
    <span class="h-1.5 w-1.5 rounded-full bg-current opacity-75" />
    {{ label }}
  </span>
</template>

<script setup>
import { computed } from 'vue'
import { statusMap } from '@/utils/format'

const props = defineProps({
  status: { type: String, default: 'ACTIVE' },
  type: { type: String, default: '' }
})

const classes = {
  green: 'bg-emerald-50 text-emerald-600',
  amber: 'bg-amber-50 text-amber-600',
  blue: 'bg-sky-50 text-sky-600',
  gray: 'bg-slate-100 text-slate-500',
  violet: 'bg-brand-50 text-brand-600',
  red: 'bg-rose-50 text-rose-500'
}

const meta = computed(() => statusMap[props.status] || { label: props.status || '未知', tone: 'gray' })
const label = computed(() => {
  if (props.status !== 'ACTIVE') return meta.value.label
  if (props.type === 'LOST') return '寻找中'
  if (props.type === 'FOUND') return '待认领'
  return meta.value.label
})
const toneClass = computed(() => classes[meta.value.tone] || classes.gray)
</script>

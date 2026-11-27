<template>
  <div
    class="relative inline-flex shrink-0 items-center justify-center rounded-full"
    :style="{
      width: `${size}px`,
      height: `${size}px`,
      background: `conic-gradient(${color} ${safeScore * 3.6}deg, #eeedf6 0deg)`
    }"
  >
    <div class="flex flex-col items-center justify-center rounded-full bg-white" :style="{ width: `${size - thickness * 2}px`, height: `${size - thickness * 2}px` }">
      <span class="font-bold leading-none tracking-[-0.06em] text-ink" :style="{ fontSize: `${Math.round(size * 0.27)}px` }">
        {{ displayScore }}
      </span>
      <span v-if="showLabel" class="mt-1 text-[10px] font-medium text-slate-500">匹配分</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  score: { type: Number, default: 0 },
  size: { type: Number, default: 76 },
  thickness: { type: Number, default: 5 },
  color: { type: String, default: '#7568e8' },
  showLabel: { type: Boolean, default: false }
})

const safeScore = computed(() => Math.max(0, Math.min(100, Number(props.score) || 0)))
const displayScore = computed(() => Math.round(safeScore.value))
</script>

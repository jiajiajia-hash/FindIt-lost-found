<template>
  <div
    class="relative isolate flex h-full w-full items-center justify-center overflow-hidden"
    :style="{ background: failed || !item?.coverImage ? fallbackBackground : '#eef0f7' }"
  >
    <img
      v-if="item?.coverImage && !failed"
      :src="item.coverImage"
      :alt="item.name || '物品图片'"
      class="h-full w-full object-cover transition duration-500"
      :class="hoverZoom ? 'group-hover:scale-[1.035]' : ''"
      loading="lazy"
      @error="failed = true"
    />
    <template v-else>
      <div class="pointer-events-none absolute inset-0 dot-grid opacity-[0.22]" />
      <div class="absolute -right-7 -top-7 h-24 w-24 rounded-full bg-white/40 blur-2xl" />
      <div class="absolute -bottom-10 -left-6 h-28 w-28 rounded-full bg-white/35 blur-2xl" />
      <span class="pointer-events-none absolute -right-1 top-1 select-none text-[86px] font-bold leading-none text-white/25">
        {{ (item?.categoryName || 'F').slice(0, 1) }}
      </span>
      <div class="relative flex flex-col items-center gap-3">
        <div class="rounded-[24px] border border-white/75 bg-white/78 p-4 shadow-[0_14px_36px_-24px_rgba(58,54,118,.35)] backdrop-blur">
          <CategoryIcon
            :icon="item?.categoryIcon || 'Package'"
            :color="item?.categoryColor || '#7568E8'"
            :size="54"
          />
        </div>
        <div class="flex flex-col items-center gap-1.5">
          <span class="text-[11px] font-semibold tracking-[0.03em] text-slate-500">
            {{ item?.categoryName || 'FindIt' }}
          </span>
          <span class="rounded-full border border-white/70 bg-white/55 px-2.5 py-1 text-[9.5px] font-medium text-slate-400">
            暂无图片
          </span>
        </div>
      </div>
    </template>
    <span
      class="pointer-events-none absolute inset-x-0 bottom-0 h-16 bg-gradient-to-t from-black/[0.05] to-transparent"
    />
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import CategoryIcon from './CategoryIcon.vue'

const props = defineProps({
  item: { type: Object, default: null },
  hoverZoom: { type: Boolean, default: true }
})

const failed = ref(false)

const fallbackBackground = computed(() => {
  const color = props.item?.categoryColor || '#7568E8'
  return `linear-gradient(145deg, ${color}22, ${color}0d 48%, #f7f8fc)`
})

watch(
  () => props.item?.coverImage,
  () => {
    failed.value = false
  }
)
</script>

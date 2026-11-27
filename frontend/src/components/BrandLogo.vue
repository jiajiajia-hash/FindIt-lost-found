<template>
  <div class="inline-flex select-none items-center gap-2.5" aria-label="FindIt">
    <div
      class="relative flex h-9 w-9 items-center justify-center overflow-hidden rounded-[13px] primary-gradient shadow-lg shadow-brand-500/20"
    >
      <svg viewBox="0 0 28 28" class="h-[22px] w-[22px]" fill="none">
        <path
          d="M14 3.8c-4.45 0-7.9 3.33-7.9 7.63 0 5.6 7.9 12.2 7.9 12.2s7.9-6.6 7.9-12.2c0-4.3-3.45-7.63-7.9-7.63Z"
          fill="white"
          fill-opacity=".96"
        />
        <circle cx="14" cy="11.5" r="3.15" fill="#7568E8" />
        <path d="M9.2 25h9.6" stroke="white" stroke-width="1.7" stroke-linecap="round" stroke-opacity=".5" />
      </svg>
      <span class="absolute -right-1 -top-1 h-3 w-3 rounded-full bg-white/20 blur-[2px]" />
    </div>
    <div class="leading-none">
      <div class="flex items-baseline text-[21px] font-bold tracking-[-0.05em]">
        <span :class="light ? 'text-white' : 'text-ink'">Find</span>
        <span :class="light ? 'text-brand-200' : 'text-brand-500'">It</span>
        <span
          class="mb-[11px] ml-1 h-1.5 w-1.5 rounded-full"
          :class="light ? 'bg-brand-200' : 'bg-brand-400'"
        />
      </div>
      <div
        v-if="showTagline"
        class="mt-1.5 text-[9px] font-semibold uppercase tracking-[0.13em]"
        :class="light ? 'text-white/60' : 'text-muted/90'"
      >
        Campus Lost &amp; Found
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  light: { type: Boolean, default: false },
  showTagline: { type: Boolean, default: true }
})
</script>

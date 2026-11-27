<template>
  <div v-if="total > 0" class="mt-9 flex flex-col items-center gap-3 sm:flex-row sm:justify-between">
    <p class="text-[12px] text-muted">
      共 <span class="font-semibold text-ink">{{ total }}</span> 条记录
    </p>
    <el-pagination
      v-if="pages > 1"
      background
      :current-page="current"
      :page-size="size"
      :total="total"
      :pager-count="isMobile ? 5 : 7"
      layout="prev, pager, next"
      @current-change="handleChange"
    />
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'

const props = defineProps({
  total: { type: Number, default: 0 },
  current: { type: Number, default: 1 },
  size: { type: Number, default: 12 },
  pages: { type: Number, default: 0 }
})

const emit = defineEmits(['change'])
const isMobile = ref(false)

function syncViewport() {
  isMobile.value = window.innerWidth < 640
}

function handleChange(page) {
  emit('change', page)
}

onMounted(() => {
  syncViewport()
  window.addEventListener('resize', syncViewport)
})

onBeforeUnmount(() => window.removeEventListener('resize', syncViewport))
</script>

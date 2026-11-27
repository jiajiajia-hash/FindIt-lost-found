<template>
  <span
    class="inline-flex shrink-0 items-center justify-center overflow-hidden rounded-full font-semibold text-white ring-2 ring-white/80"
    :style="avatarStyle"
  >
    <img
      v-if="user?.avatar && !failed"
      :src="user.avatar"
      :alt="displayName"
      class="h-full w-full object-cover"
      @error="failed = true"
    />
    <span v-else>{{ initials }}</span>
  </span>
</template>

<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  user: { type: Object, default: null },
  size: { type: Number, default: 36 }
})

const failed = ref(false)
const displayName = computed(() => props.user?.nickname || props.user?.username || '校园用户')
const initials = computed(() => displayName.value.trim().slice(0, 1).toUpperCase())

const palette = [
  'linear-gradient(135deg,#8b7cf0,#6a5adb)',
  'linear-gradient(135deg,#7fb5ea,#5f8ed8)',
  'linear-gradient(135deg,#edacbe,#d386a4)',
  'linear-gradient(135deg,#7cc5a8,#58a787)',
  'linear-gradient(135deg,#e7b475,#cd9152)',
  'linear-gradient(135deg,#a5a2e7,#7d78cc)'
]

const avatarStyle = computed(() => {
  const name = displayName.value
  let hash = 0
  for (let i = 0; i < name.length; i += 1) {
    hash = (hash * 31 + name.charCodeAt(i)) % 997
  }
  return {
    width: `${props.size}px`,
    height: `${props.size}px`,
    fontSize: `${Math.max(11, Math.round(props.size * 0.38))}px`,
    background: palette[hash % palette.length]
  }
})

watch(
  () => props.user?.avatar,
  () => {
    failed.value = false
  }
)
</script>

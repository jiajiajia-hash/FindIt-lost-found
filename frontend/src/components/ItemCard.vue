<template>
  <article
    class="group surface-card hover-lift relative cursor-pointer overflow-hidden"
    role="link"
    tabindex="0"
    :aria-label="`查看${isFound ? '招领' : '失物'}：${item.name}`"
    @click="goDetail"
    @keydown.enter="goDetail"
    @keydown.space.prevent="goDetail"
  >
    <div class="relative aspect-[4/3] overflow-hidden bg-slate-50">
      <ItemVisual :item="item" />
      <div class="absolute left-3.5 top-3.5 flex items-center gap-2">
        <span
          class="inline-flex items-center rounded-full border border-white/70 bg-white/85 px-2.5 py-1 text-[10.5px] font-bold tracking-wide text-slate-600 shadow-sm backdrop-blur-md"
        >
          {{ isFound ? '招领' : '失物' }}
        </span>
        <StatusTag :status="item.status" :type="item.type" />
      </div>
      <button
        type="button"
        class="absolute right-3.5 top-3.5 flex h-10 w-10 items-center justify-center rounded-full border border-white/70 bg-white/82 text-slate-500 shadow-sm backdrop-blur-md transition hover:scale-105 hover:text-rose-500 disabled:cursor-wait disabled:opacity-60"
        :aria-label="favorited ? '取消收藏' : '收藏'"
        :disabled="toggling"
        @click.stop="toggleFavorite"
      >
        <LoaderCircle v-if="toggling" class="h-4 w-4 animate-spin" />
        <Heart v-else class="h-4 w-4" :class="favorited ? 'fill-rose-500 text-rose-500' : ''" />
      </button>
    </div>

    <div class="p-5">
      <div class="mb-2.5 flex items-center gap-2 text-[12px] text-muted">
        <span class="h-1.5 w-1.5 rounded-full" :style="{ backgroundColor: item.categoryColor || '#7568E8' }" />
        <span>{{ item.categoryName || '未分类' }}</span>
        <span class="text-slate-300">/</span>
        <span class="inline-flex items-center gap-1">
          <span
            class="inline-block h-2 w-2 rounded-full border"
            :style="{ backgroundColor: colorHex(item.color), borderColor: '#dfe2ec' }"
          />
          {{ item.color || '颜色未填' }}
        </span>
      </div>

      <h3
        class="line-clamp-2 min-h-[45px] text-[16px] font-bold leading-[1.42] tracking-[-0.015em] text-ink transition group-hover:text-brand-600"
      >
        {{ item.name }}
      </h3>

      <div class="mt-3 space-y-2 text-[12.5px] text-muted">
        <p class="flex items-center gap-2">
          <MapPin class="h-4 w-4 shrink-0 text-slate-400" />
          <span class="line-clamp-1">{{ item.location || '地点未填写' }}</span>
        </p>
        <p class="flex items-center gap-2">
          <Clock3 class="h-4 w-4 shrink-0 text-slate-400" />
          <span>{{ formatDateTime(item.eventTime) }}</span>
          <span class="ml-auto text-[11px] text-slate-400">{{ relativeTime(item.createdAt) }}</span>
        </p>
      </div>

      <div class="mt-4 flex items-center justify-between border-t border-slate-100 pt-3.5">
        <div class="flex min-w-0 items-center gap-2">
          <UserAvatar :user="item.publisher" :size="26" />
          <span class="truncate text-[12px] font-medium text-slate-500">
            {{ item.publisher?.nickname || '校园用户' }}
          </span>
        </div>
        <span class="flex items-center gap-1 text-[11.5px] font-semibold text-brand-500 opacity-0 transition group-hover:opacity-100">
          查看详情
          <ArrowUpRight class="h-4 w-4" />
        </span>
      </div>
    </div>
  </article>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Heart, MapPin, Clock3, ArrowUpRight, LoaderCircle } from 'lucide-vue-next'
import ItemVisual from './ItemVisual.vue'
import StatusTag from './StatusTag.vue'
import UserAvatar from './UserAvatar.vue'
import { addFavorite, removeFavorite } from '@/api/favorites'
import { useAuthStore } from '@/stores/auth'
import { colorHex, formatDateTime, relativeTime } from '@/utils/format'

const props = defineProps({
  item: { type: Object, required: true }
})

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const favorited = ref(Boolean(props.item.favorited))
const favoriteId = ref(props.item.favoriteId || null)
const toggling = ref(false)

const isFound = computed(() => props.item.type === 'FOUND')

watch(
  () => [props.item.favorited, props.item.favoriteId],
  ([nextFavorited, nextId]) => {
    favorited.value = Boolean(nextFavorited)
    favoriteId.value = nextId || null
  }
)

function goDetail() {
  const type = props.item.type === 'FOUND' ? 'found' : 'lost'
  router.push(`/${type}/${props.item.id}`)
}

async function toggleFavorite() {
  if (!authStore.isLoggedIn) {
    ElMessage.info('登录后即可收藏喜欢的物品')
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  if (toggling.value) return
  toggling.value = true
  try {
    if (favorited.value && favoriteId.value) {
      await removeFavorite(favoriteId.value)
      favorited.value = false
      favoriteId.value = null
      ElMessage.success('已取消收藏')
    } else {
      const data = await addFavorite(props.item.type, props.item.id)
      favorited.value = true
      favoriteId.value = data.id
      ElMessage.success('已加入收藏')
    }
  } catch {
    // 全局请求拦截器已提示错误。
  } finally {
    toggling.value = false
  }
}
</script>

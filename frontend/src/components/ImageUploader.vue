<template>
  <div>
    <div class="grid grid-cols-2 gap-3 sm:grid-cols-4">
      <div
        v-for="(image, index) in modelValue"
        :key="image.id || image.url"
        class="group relative aspect-square overflow-hidden rounded-2xl border border-slate-200 bg-slate-50"
      >
        <img :src="image.url" :alt="`已上传图片 ${index + 1}`" class="h-full w-full object-cover" />
        <div class="absolute inset-0 bg-gradient-to-t from-black/25 via-transparent to-transparent opacity-0 transition group-hover:opacity-100" />
        <button
          type="button"
          class="absolute right-2 top-2 flex h-7 w-7 items-center justify-center rounded-full bg-white/90 text-slate-500 shadow-sm backdrop-blur transition hover:bg-white hover:text-rose-500"
          aria-label="移除图片"
          @click="removeImage(index, image)"
        >
          <X class="h-3.5 w-3.5" />
        </button>
        <span
          v-if="index === 0"
          class="absolute bottom-2 left-2 rounded-full bg-black/35 px-2 py-1 text-[9px] font-semibold text-white backdrop-blur"
        >
          封面图
        </span>
      </div>

      <button
        v-if="modelValue.length < max"
        type="button"
        class="group relative flex aspect-square flex-col items-center justify-center gap-2 rounded-2xl border border-dashed border-slate-300 bg-slate-50/60 text-slate-400 transition hover:border-brand-300 hover:bg-brand-50/50 hover:text-brand-500"
        :class="{ 'border-brand-400 bg-brand-50': dragging }"
        :disabled="uploading > -1"
        @click="openPicker"
        @dragover.prevent="dragging = true"
        @dragleave.prevent="dragging = false"
        @drop.prevent="handleDrop"
      >
        <template v-if="uploading > -1">
          <div class="relative flex h-11 w-11 items-center justify-center">
            <svg viewBox="0 0 44 44" class="absolute inset-0 -rotate-90">
              <circle cx="22" cy="22" r="19" fill="none" stroke="#e8e7f9" stroke-width="3" />
              <circle
                cx="22"
                cy="22"
                r="19"
                fill="none"
                stroke="#7568e8"
                stroke-width="3"
                stroke-linecap="round"
                :stroke-dasharray="119.4"
                :stroke-dashoffset="119.4 - (119.4 * progress) / 100"
              />
            </svg>
            <span class="text-[10px] font-bold text-brand-600">{{ progress }}%</span>
          </div>
          <span class="text-[11px] font-medium">正在上传</span>
        </template>
        <template v-else>
          <div class="flex h-10 w-10 items-center justify-center rounded-xl bg-white shadow-sm transition group-hover:scale-105">
            <ImagePlus class="h-5 w-5" />
          </div>
          <span class="text-[11px] font-medium">添加图片</span>
          <span class="text-[10.5px] text-slate-400">{{ modelValue.length }} / {{ max }}</span>
        </template>
      </button>
    </div>
    <p class="mt-2.5 text-[11px] leading-5 text-slate-400">
      支持 JPG、PNG、WEBP、GIF，单张不超过 5MB，最多 {{ max }} 张。第一张作为封面。
    </p>
    <input
      ref="inputRef"
      type="file"
      class="hidden"
      accept=".jpg,.jpeg,.png,.webp,.gif,image/jpeg,image/png,image/webp,image/gif"
      multiple
      @change="handleInput"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { ImagePlus, X } from 'lucide-vue-next'
import { uploadImage, deleteUpload } from '@/api/upload'

const props = defineProps({
  modelValue: { type: Array, default: () => [] },
  max: { type: Number, default: 4 }
})

const emit = defineEmits(['update:modelValue'])

const inputRef = ref(null)
const uploading = ref(-1)
const progress = ref(0)
const dragging = ref(false)

const allowedTypes = ['image/jpeg', 'image/png', 'image/webp', 'image/gif']
const maxSize = 5 * 1024 * 1024

function openPicker() {
  if (uploading.value > -1) return
  inputRef.value?.click()
}

function handleInput(event) {
  const files = Array.from(event.target.files || [])
  event.target.value = ''
  processFiles(files)
}

function handleDrop(event) {
  dragging.value = false
  const files = Array.from(event.dataTransfer?.files || []).filter((file) => file.type.startsWith('image/'))
  processFiles(files)
}

async function processFiles(files) {
  if (!files.length) return
  const remaining = props.max - props.modelValue.length
  if (remaining <= 0) {
    ElMessage.warning(`最多上传 ${props.max} 张图片`)
    return
  }
  const queue = files.slice(0, remaining)
  if (files.length > remaining) {
    ElMessage.warning(`最多上传 ${props.max} 张图片，已忽略多余文件`)
  }
  let next = [...props.modelValue]
  for (const file of queue) {
    if (!allowedTypes.includes(file.type)) {
      ElMessage.warning(`${file.name} 的格式不受支持`)
      continue
    }
    if (file.size > maxSize) {
      ElMessage.warning(`${file.name} 超过 5MB`)
      continue
    }
    uploading.value = next.length
    progress.value = 0
    try {
      const data = await uploadImage(file, (value) => {
        progress.value = value
      })
      next = [...next, { id: data.id, url: data.url, _new: true }]
      emit('update:modelValue', next)
    } catch {
      // 全局错误提示已展示
    }
  }
  uploading.value = -1
  progress.value = 0
}

async function removeImage(index, image) {
  const next = [...props.modelValue]
  next.splice(index, 1)
  emit('update:modelValue', next)
  if (image._new && image.id) {
    try {
      await deleteUpload(image.id)
    } catch {
      // 清理失败不影响表单编辑；后端会在保存时同步图片归属。
    }
  }
}
</script>

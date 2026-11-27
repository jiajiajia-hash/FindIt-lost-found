<template>
  <div class="space-y-5">
    <section class="surface-card p-5">
      <div class="flex flex-wrap items-center justify-between gap-4">
        <div>
          <p class="text-[11px] font-bold uppercase tracking-[0.13em] text-brand-400">Category settings</p>
          <h2 class="mt-1 text-[18px] font-bold tracking-[-0.025em] text-ink">分类配置</h2>
          <p class="mt-1 text-[11.5px] text-slate-400">新增、编辑分类，调整排序与启用状态。启用的分类会出现在发布表单和筛选器中。</p>
        </div>
        <div class="flex items-center gap-2">
          <span class="rounded-full bg-slate-50 px-3 py-1.5 text-[11px] text-slate-400">{{ categories.length }} 个分类</span>
          <el-button type="primary" size="small" @click="openCreate">
            <Plus class="mr-1 h-3.5 w-3.5" /> 新增分类
          </el-button>
        </div>
      </div>
    </section>

    <div v-if="loading" class="grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
      <div v-for="index in 6" :key="index" class="skeleton h-[126px]" />
    </div>

    <div v-else-if="error" class="surface-card">
      <EmptyState icon="inbox" title="分类加载失败" :description="error">
        <el-button plain @click="loadCategories">重新加载</el-button>
      </EmptyState>
    </div>

    <div v-else class="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
      <article
        v-for="category in categories"
        :key="category.id"
        class="group relative overflow-hidden rounded-2xl border border-slate-100 bg-white p-4 transition hover:border-brand-100 hover:shadow-[0_16px_36px_-30px_rgba(60,54,130,.35)]"
      >
        <div class="pointer-events-none absolute right-0 top-0 h-20 w-20 rounded-full opacity-30 blur-2xl" :style="{ backgroundColor: category.color }" />
        <div class="relative flex items-start justify-between">
          <div class="flex items-center gap-3">
            <CategoryIcon :icon="category.icon" :color="category.color" :size="44" />
            <div>
              <p class="text-[12px] font-semibold text-slate-700">{{ category.name }}</p>
              <p class="mt-1 text-[10px] text-slate-400">排序值 {{ category.sortOrder }} · ID {{ category.id }}</p>
            </div>
          </div>
          <span class="rounded-full px-2 py-1 text-[10px] font-medium" :class="category.status === 1 ? 'bg-emerald-50 text-emerald-600' : 'bg-slate-100 text-slate-400'">
            {{ category.status === 1 ? '已启用' : '已停用' }}
          </span>
        </div>
        <div class="relative mt-4 flex items-center justify-between border-t border-slate-100 pt-3">
          <span class="flex items-center gap-1.5 text-[10px] text-slate-400">
            <span class="h-2.5 w-2.5 rounded-full border border-white shadow-sm" :style="{ backgroundColor: category.color }" />
            {{ category.icon }}
          </span>
          <div class="flex items-center gap-1">
            <button type="button" class="rounded-lg px-2.5 py-1.5 text-[11px] font-medium text-slate-500 transition hover:bg-slate-50 hover:text-brand-600" @click="openEdit(category)">编辑</button>
            <button
              type="button"
              class="rounded-lg px-2.5 py-1.5 text-[11px] font-medium transition"
              :class="category.status === 1 ? 'text-slate-400 hover:bg-rose-50 hover:text-rose-500' : 'text-emerald-500 hover:bg-emerald-50'"
              @click="toggleStatus(category)"
            >
              {{ category.status === 1 ? '停用' : '启用' }}
            </button>
          </div>
        </div>
      </article>
    </div>

    <el-dialog v-model="dialogOpen" :title="editingId ? '编辑分类' : '新增分类'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="mb-4 flex items-center gap-3 rounded-2xl bg-slate-50 p-3.5">
          <CategoryIcon :icon="form.icon" :color="form.color" :size="44" />
          <div>
            <p class="text-[11px] font-semibold text-slate-600">{{ form.name || '分类预览' }}</p>
            <p class="mt-0.5 text-[11px] text-slate-400">图标与主题色会显示在前台分类入口</p>
          </div>
        </div>
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" maxlength="50" placeholder="例如：电子产品" />
        </el-form-item>
        <div class="grid gap-x-4 sm:grid-cols-2">
          <el-form-item label="图标">
            <el-select v-model="form.icon" filterable class="w-full">
              <el-option v-for="icon in iconOptions" :key="icon" :label="icon" :value="icon">
                <span class="flex items-center gap-2">
                  <CategoryIcon :icon="icon" :color="form.color" :size="22" />
                  {{ icon }}
                </span>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="主题色">
            <div class="flex w-full items-center gap-2">
              <el-color-picker v-model="form.color" />
              <el-input v-model="form.color" maxlength="7" class="flex-1" />
            </div>
          </el-form-item>
          <el-form-item label="排序值" prop="sortOrder">
            <el-input-number v-model="form.sortOrder" :min="0" :max="9999" controls-position="right" class="!w-full" />
          </el-form-item>
          <el-form-item label="状态">
            <el-switch v-model="form.enabled" active-text="启用" inactive-text="停用" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="dialogOpen = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="saveCategory">保存分类</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from 'lucide-vue-next'
import CategoryIcon from '@/components/CategoryIcon.vue'
import EmptyState from '@/components/EmptyState.vue'
import {
  createAdminCategory,
  getAdminCategories,
  updateAdminCategory
} from '@/api/admin'

const categories = ref([])
const loading = ref(true)
const error = ref('')
const dialogOpen = ref(false)
const saving = ref(false)
const editingId = ref(null)
const formRef = ref(null)

const iconOptions = [
  'IdCard',
  'Laptop',
  'BookOpen',
  'KeyRound',
  'WalletCards',
  'Umbrella',
  'Shirt',
  'Dumbbell',
  'Package',
  'Headphones',
  'Smartphone',
  'Glasses',
  'Backpack',
  'CreditCard',
  'Bike'
]

const form = reactive({
  name: '',
  icon: 'Package',
  color: '#7568E8',
  sortOrder: 100,
  enabled: true
})

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  sortOrder: [{ required: true, message: '请输入排序值', trigger: 'change' }]
}

async function loadCategories() {
  loading.value = true
  error.value = ''
  try {
    categories.value = await getAdminCategories()
  } catch (err) {
    error.value = err.message || '加载失败'
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.name = ''
  form.icon = 'Package'
  form.color = '#7568E8'
  form.sortOrder = 100
  form.enabled = true
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogOpen.value = true
}

function openEdit(category) {
  editingId.value = category.id
  form.name = category.name
  form.icon = category.icon || 'Package'
  form.color = category.color || '#7568E8'
  form.sortOrder = category.sortOrder ?? 100
  form.enabled = category.status === 1
  dialogOpen.value = true
}

function payloadFromForm(enabled) {
  return {
    name: form.name.trim(),
    icon: form.icon,
    color: form.color,
    sortOrder: form.sortOrder,
    status: enabled ? 1 : 0
  }
}

async function saveCategory() {
  if (!formRef.value || saving.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  if (!/^#[0-9a-fA-F]{6}$/.test(form.color)) {
    ElMessage.warning('主题色需使用 #RRGGBB 格式')
    return
  }
  saving.value = true
  try {
    if (editingId.value) {
      await updateAdminCategory(editingId.value, payloadFromForm(form.enabled))
      ElMessage.success('分类已更新')
    } else {
      await createAdminCategory(payloadFromForm(form.enabled))
      ElMessage.success('分类已创建')
    }
    dialogOpen.value = false
    await loadCategories()
  } catch {
    // HTTP 层已提示
  } finally {
    saving.value = false
  }
}

async function toggleStatus(category) {
  try {
    await updateAdminCategory(category.id, {
      name: category.name,
      icon: category.icon,
      color: category.color,
      sortOrder: category.sortOrder,
      status: category.status === 1 ? 0 : 1
    })
    ElMessage.success(category.status === 1 ? '分类已停用' : '分类已启用')
    await loadCategories()
  } catch {
    // HTTP 层已提示
  }
}

onMounted(loadCategories)
</script>

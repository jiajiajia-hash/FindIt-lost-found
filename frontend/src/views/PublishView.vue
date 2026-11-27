<template>
  <div class="page-space">
    <div class="site-container">
      <div class="mb-5 flex items-center gap-2 text-[12px] text-slate-400">
        <RouterLink to="/" class="transition hover:text-brand-600">首页</RouterLink>
        <ChevronRight class="h-3 w-3 text-slate-300" />
        <span class="text-slate-500">{{ isEdit ? '编辑信息' : '发布信息' }}</span>
      </div>

      <section class="relative overflow-hidden rounded-[30px] border border-white bg-gradient-to-br from-[#f2efff] via-[#f6f4ff] to-[#eef5ff] px-6 py-8 sm:px-9 sm:py-10">
        <div class="pointer-events-none absolute -right-16 -top-20 h-64 w-64 rounded-full bg-brand-200/30 blur-3xl" />
        <div class="pointer-events-none absolute -bottom-20 left-1/4 h-48 w-48 rounded-full bg-sky-200/30 blur-3xl" />
        <div class="relative flex flex-wrap items-end justify-between gap-6">
          <div>
            <div class="eyebrow">
              <Sparkles class="h-3 w-3" />
              {{ isEdit ? 'Refine the clue' : 'Share a clue' }}
            </div>
            <h1 class="mt-4 text-[30px] font-bold tracking-[-0.05em] text-ink sm:text-[38px]">
              {{ isEdit ? '编辑你的物品线索' : '发布一条物品线索' }}
            </h1>
            <p class="mt-2 max-w-[560px] text-[13px] leading-6 text-slate-500 sm:text-[13px]">
              尽量填写准确的名称、地点、时间与特征，信息越完整，智能匹配越容易找到相关线索。
            </p>
          </div>
          <div class="hidden items-center gap-4 text-[11px] text-slate-400 sm:flex">
            <span class="flex items-center gap-1.5"><ShieldCheck class="h-3.5 w-3.5 text-emerald-500" /> 私密特征受保护</span>
            <span class="h-3 w-px bg-slate-300/70" />
            <span class="flex items-center gap-1.5"><Sparkles class="h-3.5 w-3.5 text-brand-400" /> 自动参与智能匹配</span>
          </div>
        </div>
      </section>

      <div v-if="loadingEdit" class="mt-5 grid gap-5 lg:grid-cols-[minmax(0,1fr)_320px]">
        <div class="surface-card space-y-4 p-6">
          <div class="skeleton h-8 w-1/3" />
          <div class="skeleton h-11 w-full" />
          <div class="skeleton h-11 w-full" />
          <div class="skeleton h-28 w-full" />
          <div class="skeleton h-11 w-1/2" />
        </div>
        <div class="skeleton h-72" />
      </div>

      <div v-else-if="loadError" class="surface-card mt-5">
        <EmptyState icon="package" title="无法编辑这条信息" :description="loadError">
          <el-button type="primary" plain @click="router.push('/profile')">返回个人中心</el-button>
        </EmptyState>
      </div>

      <div v-else class="mt-6 grid items-start gap-5 lg:grid-cols-[minmax(0,1fr)_320px]">
        <div class="min-w-0 space-y-5">
          <section class="surface-card p-5 sm:p-6">
            <div class="mb-4 flex items-center justify-between">
              <div>
                <p class="text-[11.5px] font-bold uppercase tracking-[0.13em] text-brand-400">Choose a type</p>
                <h2 class="mt-1 text-[16px] font-bold text-ink">这条信息属于哪种情况？</h2>
              </div>
              <span v-if="isEdit" class="rounded-full bg-slate-50 px-2.5 py-1 text-[11px] text-slate-400">编辑时不可更改类型</span>
            </div>
            <div class="grid gap-3 sm:grid-cols-2">
              <button
                type="button"
                class="group relative overflow-hidden rounded-2xl border p-4 text-left transition"
                :class="type === 'LOST' ? 'border-brand-300 bg-brand-50/60 shadow-sm' : 'border-slate-200 bg-white hover:border-brand-200'"
                :disabled="isEdit && type !== 'LOST'"
                @click="switchType('LOST')"
              >
                <div class="flex items-center gap-3">
                  <div class="flex h-11 w-11 items-center justify-center rounded-2xl" :class="type === 'LOST' ? 'bg-brand-500 text-white' : 'bg-brand-50 text-brand-500'">
                    <PackageSearch class="h-5 w-5" />
                  </div>
                  <div>
                    <p class="text-[13px] font-bold text-slate-700">我丢失了物品</p>
                    <p class="mt-0.5 text-[11px] text-slate-400">发布失物信息，寻找相关招领线索</p>
                  </div>
                </div>
                <span v-if="type === 'LOST'" class="absolute right-3 top-3 flex h-5 w-5 items-center justify-center rounded-full bg-brand-500 text-white">
                  <Check class="h-3 w-3" />
                </span>
              </button>
              <button
                type="button"
                class="group relative overflow-hidden rounded-2xl border p-4 text-left transition"
                :class="type === 'FOUND' ? 'border-sky-300 bg-sky-50/60 shadow-sm' : 'border-slate-200 bg-white hover:border-sky-200'"
                :disabled="isEdit && type !== 'FOUND'"
                @click="switchType('FOUND')"
              >
                <div class="flex items-center gap-3">
                  <div class="flex h-11 w-11 items-center justify-center rounded-2xl" :class="type === 'FOUND' ? 'bg-sky-500 text-white' : 'bg-sky-50 text-sky-500'">
                    <HandHeart class="h-5 w-5" />
                  </div>
                  <div>
                    <p class="text-[13px] font-bold text-slate-700">我捡到了物品</p>
                    <p class="mt-0.5 text-[11px] text-slate-400">发布招领信息，等待失主认领</p>
                  </div>
                </div>
                <span v-if="type === 'FOUND'" class="absolute right-3 top-3 flex h-5 w-5 items-center justify-center rounded-full bg-sky-500 text-white">
                  <Check class="h-3 w-3" />
                </span>
              </button>
            </div>
          </section>

          <el-form ref="formRef" :model="activeForm" :rules="activeRules" label-position="top" class="surface-card p-5 sm:p-7">
            <div class="mb-6 flex items-center gap-2.5">
              <span class="text-[11.5px] font-bold tracking-wider text-brand-300">01</span>
              <h2 class="text-[15px] font-bold text-ink">基本信息</h2>
              <span class="h-px flex-1 bg-slate-100" />
            </div>

            <div class="grid gap-x-4 sm:grid-cols-2">
              <el-form-item label="物品名称" prop="name" class="sm:col-span-2">
                <el-input v-model="activeForm.name" size="large" maxlength="100" show-word-limit :placeholder="type === 'LOST' ? '例如：校园一卡通、AirPods 耳机' : '例如：白色蓝牙耳机、黑色雨伞'" />
              </el-form-item>
              <el-form-item label="物品分类" prop="categoryId">
                <el-select v-model="activeForm.categoryId" size="large" placeholder="请选择分类" class="w-full" :loading="categoriesLoading">
                  <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id">
                    <span class="flex items-center gap-2">
                      <span class="h-2 w-2 rounded-full" :style="{ backgroundColor: category.color }" />
                      {{ category.name }}
                    </span>
                  </el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="颜色" prop="color">
                <el-select
                  v-model="activeForm.color"
                  size="large"
                  filterable
                  allow-create
                  default-first-option
                  placeholder="选择或输入颜色"
                  class="w-full"
                >
                  <el-option v-for="color in colorOptions" :key="color.name" :label="color.name" :value="color.name">
                    <span class="flex items-center gap-2">
                      <span class="inline-block h-2.5 w-2.5 rounded-full border border-slate-200" :style="{ background: color.hex }" />
                      {{ color.name }}
                    </span>
                  </el-option>
                </el-select>
              </el-form-item>
              <el-form-item :label="type === 'LOST' ? '丢失时间' : '拾获时间'" prop="eventTime">
                <el-date-picker
                  v-model="activeForm.eventTime"
                  type="datetime"
                  value-format="YYYY-MM-DDTHH:mm:ss"
                  placeholder="请选择具体时间"
                  :disabled-date="disableFuture"
                  class="!w-full"
                  size="large"
                />
              </el-form-item>
              <el-form-item :label="type === 'LOST' ? '丢失地点' : '拾获地点'" prop="location">
                <el-input v-model="activeForm.location" size="large" maxlength="150" placeholder="例如：图书馆一楼大厅">
                  <template #prefix><MapPin class="h-4 w-4 text-slate-400" /></template>
                </el-input>
              </el-form-item>
              <el-form-item label="联系方式" prop="contact" class="sm:col-span-2">
                <el-input v-model="activeForm.contact" size="large" maxlength="100" placeholder="微信、QQ 或手机号，仅登录用户可在详情中查看">
                  <template #prefix><Phone class="h-4 w-4 text-slate-400" /></template>
                </el-input>
                <p class="mt-1 text-[11px] text-slate-400">请填写真实可联系的方式，便于线下核验和交接。</p>
              </el-form-item>
            </div>

            <div class="my-6 h-px bg-slate-100" />
            <div class="mb-6 flex items-center gap-2.5">
              <span class="text-[11.5px] font-bold tracking-wider text-brand-300">02</span>
              <h2 class="text-[15px] font-bold text-ink">细节描述</h2>
              <span class="h-px flex-1 bg-slate-100" />
            </div>

            <template v-if="type === 'LOST'">
              <el-form-item label="详细描述">
                <el-input v-model="activeForm.description" type="textarea" :rows="4" maxlength="2000" show-word-limit placeholder="描述物品的用途、外观、丢失经过等，帮助他人判断是否是同一件物品…" />
              </el-form-item>
              <el-form-item label="物品特征">
                <el-input v-model="activeForm.features" type="textarea" :rows="3" maxlength="1000" show-word-limit placeholder="例如：卡套背面有黄色小猫贴纸、钥匙扣是灰色猫头。这些特征会用于智能匹配和身份核验…" />
              </el-form-item>
            </template>

            <template v-else>
              <el-form-item label="公开描述">
                <el-input v-model="activeForm.publicDescription" type="textarea" :rows="4" maxlength="2000" show-word-limit placeholder="描述拾获物品的公开外观、拾获经过等。请不要在这里填写只有失主才知道的细节…" />
              </el-form-item>
              <el-form-item label="公开特征">
                <el-input v-model="activeForm.publicFeatures" type="textarea" :rows="3" maxlength="1000" show-word-limit placeholder="例如：白色充电盒、透明保护壳。公开特征会用于智能匹配…" />
              </el-form-item>
              <el-form-item label="私密验证特征" prop="privateFeatures">
                <el-input v-model="activeForm.privateFeatures" type="textarea" :rows="4" maxlength="1000" show-word-limit placeholder="例如：盒盖内侧蓝色贴纸、左耳有电流声、卡号尾号 0421。只有你和管理员可见，用于核验认领人…" />
                <div class="mt-2 flex items-start gap-2 rounded-xl bg-amber-50/70 px-3.5 py-3">
                  <LockKeyhole class="mt-0.5 h-3.5 w-3.5 shrink-0 text-amber-500" />
                  <p class="text-[11px] leading-4 text-amber-700">
                    私密特征不会出现在公开页面、公开 API 或匹配理由中。请务必填写只有真正失主才知道的细节。
                  </p>
                </div>
              </el-form-item>
            </template>

            <div class="my-6 h-px bg-slate-100" />
            <div class="mb-5 flex items-center gap-2.5">
              <span class="text-[11.5px] font-bold tracking-wider text-brand-300">03</span>
              <h2 class="text-[15px] font-bold text-ink">物品图片</h2>
              <span class="h-px flex-1 bg-slate-100" />
            </div>
            <ImageUploader v-model="activeForm.images" :max="4" />

            <div class="mt-7 flex flex-col-reverse gap-3 border-t border-slate-100 pt-5 sm:flex-row sm:items-center sm:justify-end">
              <button type="button" class="rounded-xl px-5 py-2.5 text-[13px] font-semibold text-slate-400 transition hover:bg-slate-50" @click="cancel">
                取消
              </button>
              <el-button type="primary" size="large" :loading="submitting" class="sm:min-w-[150px]" @click="submit">
                <Send v-if="!submitting" class="mr-1.5 h-4 w-4" />
                {{ isEdit ? '保存修改' : type === 'LOST' ? '发布失物信息' : '发布招领信息' }}
              </el-button>
            </div>
          </el-form>
        </div>

        <aside class="space-y-4 lg:sticky lg:top-[92px]">
          <div class="surface-card p-5">
            <div class="flex h-9 w-9 items-center justify-center rounded-xl bg-brand-50 text-brand-500">
              <Sparkles class="h-4 w-4" />
            </div>
            <h3 class="mt-3 text-[13px] font-bold text-ink">更完整的信息，更容易被找到</h3>
            <ul class="mt-3 space-y-2.5">
              <li v-for="tip in tips" :key="tip" class="flex items-start gap-2 text-[11.5px] leading-5 text-slate-500">
                <CheckCircle2 class="mt-0.5 h-3 w-3 shrink-0 text-emerald-400" />
                {{ tip }}
              </li>
            </ul>
          </div>

          <div class="relative overflow-hidden rounded-[22px] bg-[#2c2b44] p-5 text-white">
            <div class="pointer-events-none absolute -right-6 -top-6 h-24 w-24 rounded-full bg-brand-500/30 blur-2xl" />
            <div class="relative">
              <div class="flex items-center gap-2">
                <ScanSearch class="h-4 w-4 text-brand-300" />
                <p class="text-[12px] font-semibold">发布后自动匹配</p>
              </div>
              <p class="mt-2 text-[11px] leading-5 text-white/50">
                系统会从名称、地点、时间、颜色与公开特征五个维度，自动分析已有信息并保存匹配结果。
              </p>
              <div class="mt-4 grid grid-cols-3 gap-1.5 text-center">
                <div v-for="item in ['30% 名称', '25% 地点', '20% 时间']" :key="item" class="rounded-lg bg-white/10 py-2 text-[10px] text-white/65">
                  {{ item }}
                </div>
              </div>
            </div>
          </div>

          <div v-if="type === 'FOUND'" class="rounded-[22px] border border-sky-100 bg-sky-50/60 p-5">
            <div class="flex items-center gap-2 text-sky-700">
              <ShieldCheck class="h-4 w-4" />
              <p class="text-[12px] font-semibold">关于私密验证特征</p>
            </div>
            <p class="mt-2 text-[11px] leading-5 text-sky-700/60">
              认领审核时，你可以要求申请人先描述这些特征，再决定是否通过。审核通过后仍需线下核验才算完成交接。
            </p>
          </div>

          <div class="rounded-[22px] border border-slate-100 bg-white p-5">
            <div class="flex items-center gap-2 text-slate-600">
              <ImagePlus class="h-4 w-4 text-brand-400" />
              <p class="text-[12px] font-semibold">图片上传说明</p>
            </div>
            <p class="mt-2 text-[11px] leading-5 text-slate-400">
              支持 JPG、PNG、WEBP、GIF，单张不超过 5MB。请勿上传包含身份证号、银行卡号等敏感信息的图片。
            </p>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import {
  Check,
  CheckCircle2,
  ChevronRight,
  HandHeart,
  ImagePlus,
  LockKeyhole,
  MapPin,
  PackageSearch,
  Phone,
  ScanSearch,
  Send,
  ShieldCheck,
  Sparkles
} from 'lucide-vue-next'
import ImageUploader from '@/components/ImageUploader.vue'
import EmptyState from '@/components/EmptyState.vue'
import { getCategories } from '@/api/home'
import { getItem, createItem, updateItem } from '@/api/items'
import { colorOptions } from '@/utils/format'

const route = useRoute()
const router = useRouter()

const initialType = route.query.type === 'FOUND' ? 'FOUND' : 'LOST'
const type = ref(initialType)
const editId = route.query.edit ? Number(route.query.edit) : null
const isEdit = computed(() => Boolean(editId))

const categories = ref([])
const categoriesLoading = ref(true)
const loadingEdit = ref(false)
const loadError = ref('')
const submitting = ref(false)
const formRef = ref(null)

const createEmptyLost = () => ({
  name: '',
  categoryId: '',
  color: '',
  eventTime: '',
  location: '',
  description: '',
  features: '',
  contact: '',
  images: []
})
const createEmptyFound = () => ({
  name: '',
  categoryId: '',
  color: '',
  eventTime: '',
  location: '',
  publicDescription: '',
  publicFeatures: '',
  privateFeatures: '',
  contact: '',
  images: []
})

const lostForm = reactive(createEmptyLost())
const foundForm = reactive(createEmptyFound())
const activeForm = computed(() => (type.value === 'LOST' ? lostForm : foundForm))

const commonRules = {
  name: [
    { required: true, message: '请填写物品名称', trigger: 'blur' },
    { max: 100, message: '物品名称不能超过 100 个字符', trigger: 'blur' }
  ],
  categoryId: [{ required: true, message: '请选择物品分类', trigger: 'change' }],
  color: [{ required: true, message: '请选择或输入颜色', trigger: 'change' }],
  eventTime: [{ required: true, message: '请选择时间', trigger: 'change' }],
  location: [{ required: true, message: '请填写地点', trigger: 'blur' }],
  contact: [{ required: true, message: '请填写联系方式', trigger: 'blur' }]
}

const activeRules = computed(() =>
  type.value === 'LOST'
    ? { ...commonRules }
    : {
        ...commonRules,
        privateFeatures: [
          { required: true, message: '请填写私密验证特征', trigger: 'blur' },
          { min: 5, message: '请填写更具体的验证特征', trigger: 'blur' }
        ]
      }
)

const tips = computed(() =>
  type.value === 'LOST'
    ? [
        '名称和地点尽量使用校园内常见的说法',
        '准确选择丢失时间，时间线会影响匹配评分',
        '描述只有你和物品之间知道的细节',
        '上传清晰图片，避免暴露学号等隐私',
        '收到认领申请后，先核验再确认交接'
      ]
    : [
        '公开描述不要包含只有失主才知道的细节',
        '私密验证特征越具体，越能防止冒领',
        '选择拾获的准确地点与时间',
        '认领审核通过后，仍要线下核验物品',
        '完成交接后再确认状态，避免误操作'
      ]
)

function disableFuture(date) {
  return dayjs(date).isAfter(dayjs(), 'day')
}

function switchType(nextType) {
  if (isEdit.value && type.value !== nextType) return
  if (type.value === nextType) return
  const source = activeForm.value
  type.value = nextType
  const target = nextType === 'LOST' ? lostForm : foundForm
  target.name = source.name
  target.categoryId = source.categoryId
  target.color = source.color
  target.eventTime = source.eventTime
  target.location = source.location
  target.contact = source.contact
  target.images = [...source.images]
  nextTick(() => formRef.value?.clearValidate())
}

async function loadCategories() {
  categoriesLoading.value = true
  try {
    categories.value = await getCategories({ silentError: true })
  } catch {
    categories.value = []
  } finally {
    categoriesLoading.value = false
  }
}

async function loadEditItem() {
  loadingEdit.value = true
  loadError.value = ''
  try {
    const requestedType = route.query.type === 'FOUND' ? 'FOUND' : 'LOST'
    let data
    try {
      data = await getItem(requestedType, editId, { silentError: true })
    } catch (error) {
      const otherType = requestedType === 'LOST' ? 'FOUND' : 'LOST'
      data = await getItem(otherType, editId, { silentError: true })
    }
    if (!data.owner) {
      loadError.value = '只能编辑自己发布的信息。'
      return
    }
    type.value = data.type
    const target = data.type === 'LOST' ? lostForm : foundForm
    target.name = data.name || ''
    target.categoryId = data.categoryId || ''
    target.color = data.color || ''
    target.eventTime = data.eventTime || ''
    target.location = data.location || ''
    target.contact = data.contact || ''
    target.images = data.images || []
    if (data.type === 'LOST') {
      target.description = data.description || ''
      target.features = data.features || ''
    } else {
      target.publicDescription = data.description || ''
      target.publicFeatures = data.features || ''
      target.privateFeatures = data.privateFeatures || ''
    }
    if (data.categoryId && !categories.value.some((category) => category.id === data.categoryId)) {
      categories.value.push({
        id: data.categoryId,
        name: data.categoryName,
        icon: data.categoryIcon,
        color: data.categoryColor,
        status: 1
      })
    }
    document.title = `编辑 ${data.name} · FindIt`
  } catch (error) {
    loadError.value = error.message || '信息加载失败，可能已被删除。'
  } finally {
    loadingEdit.value = false
  }
}

function buildPayload() {
  const form = activeForm.value
  const base = {
    name: form.name.trim(),
    categoryId: form.categoryId,
    color: form.color.trim(),
    contact: form.contact.trim(),
    imageIds: form.images.map((image) => image.id)
  }
  if (type.value === 'LOST') {
    return {
      ...base,
      lostTime: form.eventTime,
      lostLocation: form.location.trim(),
      description: form.description?.trim() || null,
      features: form.features?.trim() || null
    }
  }
  return {
    ...base,
    foundTime: form.eventTime,
    foundLocation: form.location.trim(),
    publicDescription: form.publicDescription?.trim() || null,
    publicFeatures: form.publicFeatures?.trim() || null,
    privateFeatures: form.privateFeatures.trim()
  }
}

async function submit() {
  if (submitting.value) return
  try {
    await formRef.value.validate()
  } catch {
    ElMessage.warning('请先完善必填信息')
    return
  }
  submitting.value = true
  try {
    const payload = buildPayload()
    let data
    if (isEdit.value) {
      data = await updateItem(type.value, editId, payload)
      ElMessage.success('信息已更新，匹配结果已重新计算')
    } else {
      data = await createItem(type.value, payload)
      ElMessage.success('发布成功，系统已开始分析匹配线索')
    }
    router.push(`/${data.type === 'FOUND' ? 'found' : 'lost'}/${data.id}`)
  } catch {
    // HTTP 层已提示
  } finally {
    submitting.value = false
  }
}

function cancel() {
  if (isEdit.value) {
    router.push(`/${type.value === 'FOUND' ? 'found' : 'lost'}/${editId}`)
  } else {
    router.back()
  }
}

onMounted(async () => {
  await loadCategories()
  if (isEdit.value && Number.isFinite(editId)) {
    await loadEditItem()
  } else if (isEdit.value) {
    loadError.value = '编辑信息编号不合法'
  }
})
</script>

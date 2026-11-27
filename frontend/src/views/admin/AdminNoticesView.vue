<template>
  <div class="space-y-5">
    <section class="surface-card p-5">
      <div class="flex flex-wrap items-center justify-between gap-4">
        <div>
          <p class="text-[11px] font-bold uppercase tracking-[0.13em] text-brand-400">Announcement settings</p>
          <h2 class="mt-1 text-[18px] font-bold tracking-[-0.025em] text-ink">公告列表</h2>
          <p class="mt-1 text-[11.5px] text-slate-400">发布平台公告，公告上架时会向所有启用的校园用户发送站内通知。</p>
        </div>
        <div class="flex items-center gap-2">
          <span class="rounded-full bg-slate-50 px-3 py-1.5 text-[11px] text-slate-400">{{ notices.length }} 条公告</span>
          <el-button type="primary" size="small" @click="openCreate">
            <Plus class="mr-1 h-3.5 w-3.5" /> 发布公告
          </el-button>
        </div>
      </div>
    </section>

    <div v-if="loading" class="space-y-3">
      <div v-for="index in 3" :key="index" class="skeleton h-[148px]" />
    </div>
    <div v-else-if="error" class="surface-card">
      <EmptyState icon="inbox" title="公告加载失败" :description="error">
        <el-button plain @click="loadNotices">重新加载</el-button>
      </EmptyState>
    </div>
    <div v-else-if="!notices.length" class="surface-card">
      <EmptyState icon="sparkles" title="还没有发布过公告" description="公告可用于发布安全提醒、功能更新与校园活动通知。">
        <el-button type="primary" @click="openCreate">发布第一条公告</el-button>
      </EmptyState>
    </div>
    <div v-else class="space-y-3">
      <article v-for="notice in notices" :key="notice.id" class="surface-card p-5">
        <div class="flex flex-wrap items-start justify-between gap-3">
          <div class="flex min-w-0 items-start gap-3">
            <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl" :class="notice.status === 'PUBLISHED' ? 'bg-brand-50 text-brand-500' : 'bg-slate-100 text-slate-400'">
              <Megaphone class="h-4 w-4" />
            </div>
            <div class="min-w-0">
              <div class="flex flex-wrap items-center gap-2">
                <h3 class="text-[13px] font-bold text-slate-700">{{ notice.title }}</h3>
                <span class="rounded-full px-2 py-0.5 text-[10px] font-medium" :class="notice.status === 'PUBLISHED' ? 'bg-emerald-50 text-emerald-600' : 'bg-slate-100 text-slate-400'">
                  {{ notice.status === 'PUBLISHED' ? '已发布' : '已下架' }}
                </span>
              </div>
              <p class="mt-2 line-clamp-2 whitespace-pre-line text-[11.5px] leading-5 text-slate-500">{{ notice.content }}</p>
              <p class="mt-2 text-[10px] text-slate-300">{{ notice.authorName }} · {{ formatDate(notice.updatedAt || notice.createdAt, 'YYYY.MM.DD HH:mm') }} 更新</p>
            </div>
          </div>
          <div class="flex shrink-0 items-center gap-1">
            <button type="button" class="rounded-lg px-2.5 py-1.5 text-[11px] font-medium text-slate-500 transition hover:bg-slate-50 hover:text-brand-600" @click="openEdit(notice)">编辑</button>
            <button
              type="button"
              class="rounded-lg px-2.5 py-1.5 text-[11px] font-medium transition"
              :class="notice.status === 'PUBLISHED' ? 'text-slate-400 hover:bg-amber-50 hover:text-amber-600' : 'text-emerald-500 hover:bg-emerald-50'"
              @click="toggleStatus(notice)"
            >
              {{ notice.status === 'PUBLISHED' ? '下架' : '重新上架' }}
            </button>
            <button type="button" class="rounded-lg px-2.5 py-1.5 text-[11px] font-medium text-rose-400 transition hover:bg-rose-50" @click="removeNotice(notice)">删除</button>
          </div>
        </div>
      </article>
    </div>

    <el-dialog v-model="dialogOpen" :title="editingId ? '编辑公告' : '发布公告'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" maxlength="120" show-word-limit placeholder="简明描述公告主题" />
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="7" maxlength="10000" show-word-limit placeholder="填写公告正文。请避免包含敏感个人信息。" />
        </el-form-item>
        <el-form-item label="发布状态">
          <el-radio-group v-model="form.status">
            <el-radio value="PUBLISHED">立即发布</el-radio>
            <el-radio value="OFFLINE">保存为下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <div class="flex items-start gap-2 rounded-xl bg-amber-50/70 px-3.5 py-3">
          <BellRing class="mt-0.5 h-3.5 w-3.5 shrink-0 text-amber-500" />
          <p class="text-[11px] leading-4 text-amber-700/80">
            公告首次发布或从下架状态重新上架时，系统会向所有启用的普通用户发送站内通知。编辑已发布公告不会重复通知。
          </p>
        </div>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="dialogOpen = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="saveNotice">{{ form.status === 'PUBLISHED' ? '保存并发布' : '保存' }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { BellRing, Megaphone, Plus } from 'lucide-vue-next'
import EmptyState from '@/components/EmptyState.vue'
import {
  createAdminAnnouncement,
  deleteAdminAnnouncement,
  getAdminAnnouncements,
  updateAdminAnnouncement,
  updateAdminAnnouncementStatus
} from '@/api/admin'
import { formatDate } from '@/utils/format'

const notices = ref([])
const loading = ref(true)
const error = ref('')
const dialogOpen = ref(false)
const saving = ref(false)
const editingId = ref(null)
const formRef = ref(null)

const form = reactive({
  title: '',
  content: '',
  status: 'PUBLISHED'
})

const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

async function loadNotices() {
  loading.value = true
  error.value = ''
  try {
    notices.value = await getAdminAnnouncements()
  } catch (err) {
    error.value = err.message || '加载失败'
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  form.title = ''
  form.content = ''
  form.status = 'PUBLISHED'
  dialogOpen.value = true
}

function openEdit(notice) {
  editingId.value = notice.id
  form.title = notice.title
  form.content = notice.content
  form.status = notice.status
  dialogOpen.value = true
}

async function saveNotice() {
  if (!formRef.value || saving.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  saving.value = true
  try {
    const payload = { title: form.title.trim(), content: form.content.trim(), status: form.status }
    if (editingId.value) {
      await updateAdminAnnouncement(editingId.value, payload)
      ElMessage.success('公告已更新')
    } else {
      await createAdminAnnouncement(payload)
      ElMessage.success(form.status === 'PUBLISHED' ? '公告已发布并发送通知' : '公告已保存为下架状态')
    }
    dialogOpen.value = false
    await loadNotices()
  } catch {
    // HTTP 层已提示
  } finally {
    saving.value = false
  }
}

async function toggleStatus(notice) {
  const nextStatus = notice.status === 'PUBLISHED' ? 'OFFLINE' : 'PUBLISHED'
  try {
    if (nextStatus === 'PUBLISHED') {
      await ElMessageBox.confirm(
        '重新上架后，所有启用中的普通用户会收到一次新的公告通知。确定继续吗？',
        '重新上架公告',
        { type: 'info', confirmButtonText: '上架并通知', cancelButtonText: '取消' }
      )
    }
    await updateAdminAnnouncementStatus(notice.id, nextStatus)
    ElMessage.success(nextStatus === 'PUBLISHED' ? '公告已上架' : '公告已下架')
    await loadNotices()
  } catch (err) {
    if (err !== 'cancel' && err !== 'close' && err?.message) {
      // HTTP 层已提示
    }
  }
}

async function removeNotice(notice) {
  try {
    await ElMessageBox.confirm(
      `确定删除公告「${notice.title}」吗？删除后前台与后台均不再显示。`,
      '删除公告',
      { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
    )
    await deleteAdminAnnouncement(notice.id)
    ElMessage.success('公告已删除')
    await loadNotices()
  } catch (err) {
    if (err !== 'cancel' && err !== 'close' && err?.message) {
      // HTTP 层已提示
    }
  }
}

onMounted(loadNotices)
</script>

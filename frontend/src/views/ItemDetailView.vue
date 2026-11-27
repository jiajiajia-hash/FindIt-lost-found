<template>
  <div class="page-space">
    <div class="site-container">
      <nav class="mb-5 flex items-center gap-2 text-[12px] text-slate-400">
        <RouterLink to="/" class="transition hover:text-brand-600">首页</RouterLink>
        <ChevronRight class="h-3 w-3 text-slate-300" />
        <RouterLink :to="isFound ? '/found' : '/lost'" class="transition hover:text-brand-600">
          {{ isFound ? '招领广场' : '失物广场' }}
        </RouterLink>
        <ChevronRight class="h-3 w-3 text-slate-300" />
        <span class="line-clamp-1 text-slate-500">详情</span>
      </nav>

      <div v-if="loading" class="grid gap-5 lg:grid-cols-[1.08fr_390px]">
        <div class="space-y-5">
          <div class="surface-card overflow-hidden">
            <div class="skeleton aspect-[4/3] !rounded-none" />
          </div>
          <div class="surface-card space-y-3 p-6">
            <div class="skeleton h-4 w-1/4" />
            <div class="skeleton h-3 w-full" />
            <div class="skeleton h-3 w-5/6" />
            <div class="skeleton h-3 w-2/3" />
          </div>
        </div>
        <div class="surface-card space-y-4 p-6">
          <div class="skeleton h-5 w-1/3" />
          <div class="skeleton h-8 w-3/4" />
          <div class="skeleton h-3 w-full" />
          <div class="skeleton h-3 w-5/6" />
          <div class="skeleton h-24 w-full" />
          <div class="skeleton h-11 w-full" />
        </div>
      </div>

      <div v-else-if="error" class="surface-card">
        <EmptyState icon="package" title="没有找到这条信息" :description="error">
          <el-button type="primary" plain @click="router.push(isFound ? '/found' : '/lost')">
            返回{{ isFound ? '招领' : '失物' }}广场
          </el-button>
        </EmptyState>
      </div>

      <template v-else-if="item">
        <div class="grid grid-cols-1 items-start gap-5 lg:grid-cols-[minmax(0,1.08fr)_390px]">
          <div class="contents lg:block lg:min-w-0 lg:space-y-5">
            <section class="order-1 surface-card overflow-hidden">
              <div class="relative aspect-[4/3] overflow-hidden bg-slate-50">
                <ItemVisual :item="galleryItem" :hover-zoom="false" />
                <div class="absolute left-4 top-4 flex items-center gap-2">
                  <span class="rounded-full border border-white/70 bg-white/85 px-3 py-1.5 text-[11.5px] font-bold text-slate-600 shadow-sm backdrop-blur-md">
                    {{ isFound ? '招领信息' : '失物信息' }}
                  </span>
                  <StatusTag :status="item.status" :type="item.type" />
                </div>
                <button
                  type="button"
                  class="absolute right-4 top-4 flex h-10 w-10 items-center justify-center rounded-full border border-white/70 bg-white/85 text-slate-500 shadow-sm backdrop-blur-md transition hover:text-brand-600"
                  :aria-label="favorited ? '取消收藏' : '收藏'
                  "
                  :disabled="favoriteLoading"
                  @click="toggleFavorite"
                >
                  <LoaderCircle v-if="favoriteLoading" class="h-4 w-4 animate-spin" />
                  <Heart v-else class="h-[18px] w-[18px]" :class="favorited ? 'fill-rose-500 text-rose-500' : ''" />
                </button>
              </div>
              <div v-if="item.images?.length > 1" class="no-scrollbar flex gap-2.5 overflow-x-auto border-t border-slate-100 p-3.5">
                <button
                  v-for="(image, index) in item.images"
                  :key="image.id"
                  type="button"
                  class="relative h-16 w-20 shrink-0 overflow-hidden rounded-xl border-2 transition"
                  :class="activeImage === index ? 'border-brand-400' : 'border-transparent opacity-65 hover:opacity-100'"
                  @click="activeImage = index"
                >
                  <img :src="image.url" :alt="`图片 ${index + 1}`" class="h-full w-full object-cover" />
                </button>
              </div>
            </section>

            <section class="order-3 surface-card p-6 sm:p-7">
              <div class="flex items-center gap-2.5">
                <div class="flex h-8 w-8 items-center justify-center rounded-xl bg-slate-50 text-slate-500">
                  <AlignLeft class="h-4 w-4" />
                </div>
                <h2 class="text-[16px] font-bold text-ink">物品描述</h2>
              </div>
              <p class="mt-4 whitespace-pre-line text-[13.5px] leading-7 text-slate-600">
                {{ item.description || '发布者暂未填写更多描述。' }}
              </p>

              <div v-if="item.features" class="mt-6 rounded-2xl border border-brand-100/60 bg-brand-50/50 p-4">
                <div class="flex items-center gap-2 text-[12px] font-semibold text-brand-600">
                  <Fingerprint class="h-3.5 w-3.5" />
                  {{ isFound ? '公开特征' : '物品特征' }}
                </div>
                <p class="mt-2 whitespace-pre-line text-[13px] leading-6 text-slate-600">{{ item.features }}</p>
              </div>

              <div
                v-if="isFound && item.privateFeatures"
                class="mt-4 rounded-2xl border border-amber-100 bg-amber-50/60 p-4"
              >
                <div class="flex items-center justify-between">
                  <div class="flex items-center gap-2 text-[12px] font-semibold text-amber-700">
                    <LockKeyhole class="h-3.5 w-3.5" />
                    私密验证特征
                  </div>
                  <span class="rounded-full bg-white/80 px-2 py-1 text-[10px] font-semibold text-amber-500">仅发布者与管理员可见</span>
                </div>
                <p class="mt-2 whitespace-pre-line text-[13px] leading-6 text-amber-800/80">{{ item.privateFeatures }}</p>
                <p class="mt-2 text-[11px] leading-4 text-amber-600/70">该信息仅提供给你和管理员用于核验认领人，不会出现在公开页面或匹配理由中。</p>
              </div>
            </section>

            <section class="order-4 surface-card flex items-start gap-3 p-5">
              <div class="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-emerald-50 text-emerald-500">
                <ShieldCheck class="h-[18px] w-[18px]" />
              </div>
              <div>
                <p class="text-[13px] font-semibold text-slate-700">安全交接提醒</p>
                <p class="mt-1 text-[11.5px] leading-5 text-slate-500">
                  建议在校内公共场所见面，先核验物品特征再完成交接。请勿向陌生人提前转账，也不要一次性透露全部私密特征。
                </p>
              </div>
            </section>
          </div>

          <aside class="order-2 lg:sticky lg:top-[92px]">
            <div class="surface-card overflow-hidden">
              <div class="p-6">
                <div class="flex flex-wrap items-center gap-2">
                  <span class="rounded-full px-2.5 py-1 text-[11.5px] font-semibold" :style="{ backgroundColor: `${item.categoryColor}18`, color: item.categoryColor || '#7568E8' }">
                    {{ item.categoryName }}
                  </span>
                  <span class="flex items-center gap-1.5 rounded-full bg-slate-50 px-2.5 py-1 text-[11.5px] font-medium text-slate-500">
                    <span class="h-2 w-2 rounded-full border border-slate-200" :style="{ backgroundColor: colorHex(item.color) }" />
                    {{ item.color || '颜色未填' }}
                  </span>
                  <StatusTag :status="item.status" :type="item.type" />
                </div>

                <h1 class="mt-4 text-[26px] font-bold leading-[1.32] tracking-[-0.028em] text-ink">
                  {{ item.name }}
                </h1>

                <div class="mt-5 space-y-3.5">
                  <div class="flex items-start gap-3">
                    <div class="flex h-8 w-8 shrink-0 items-center justify-center rounded-xl bg-brand-50 text-brand-500">
                      <Clock3 class="h-4 w-4" />
                    </div>
                    <div>
                      <p class="text-[11px] font-medium text-slate-400">{{ isFound ? '拾获时间' : '丢失时间' }}</p>
                      <p class="mt-0.5 text-[13px] font-semibold text-slate-600">{{ formatFullDateTime(item.eventTime) }}</p>
                    </div>
                  </div>
                  <div class="flex items-start gap-3">
                    <div class="flex h-8 w-8 shrink-0 items-center justify-center rounded-xl bg-sky-50 text-sky-500">
                      <MapPin class="h-4 w-4" />
                    </div>
                    <div>
                      <p class="text-[11px] font-medium text-slate-400">{{ isFound ? '拾获地点' : '丢失地点' }}</p>
                      <p class="mt-0.5 text-[13px] font-semibold text-slate-600">{{ item.location }}</p>
                    </div>
                  </div>
                  <div class="flex items-start gap-3">
                    <div class="flex h-8 w-8 shrink-0 items-center justify-center rounded-xl bg-slate-50 text-slate-500">
                      <CalendarDays class="h-4 w-4" />
                    </div>
                    <div>
                      <p class="text-[11px] font-medium text-slate-400">发布时间</p>
                      <p class="mt-0.5 text-[13px] font-semibold text-slate-600">{{ formatFullDateTime(item.createdAt) }}</p>
                    </div>
                  </div>
                </div>

                <div class="my-6 h-px bg-slate-100" />

                <div class="flex items-center gap-3">
                  <UserAvatar :user="item.publisher" :size="42" />
                  <div class="min-w-0 flex-1">
                    <p class="text-[12px] text-slate-400">{{ isFound ? '拾获者' : '发布者' }}</p>
                    <p class="mt-0.5 truncate text-[13px] font-semibold text-slate-700">
                      {{ item.publisher?.nickname || '校园用户' }}
                    </p>
                  </div>
                  <span v-if="item.owner" class="rounded-full bg-brand-50 px-2 py-1 text-[10px] font-semibold text-brand-500">我发布的</span>
                </div>

                <div class="mt-4 rounded-2xl bg-slate-50/80 p-3.5">
                  <div class="flex items-center gap-1.5 text-[11px] font-semibold text-slate-400">
                    <Phone class="h-3 w-3" /> 联系方式
                  </div>
                  <template v-if="authStore.isLoggedIn">
                    <p class="mt-1.5 break-all text-[12px] font-medium text-slate-600">
                      {{ item.contact || '发布者暂未填写联系方式' }}
                    </p>
                    <p class="mt-1.5 text-[11px] leading-4 text-slate-500">仅登录用户可见，请注意保护个人隐私</p>
                  </template>
                  <template v-else>
                    <button type="button" class="mt-1.5 text-[11.5px] font-semibold text-brand-500" @click="goLogin">
                      登录后查看联系方式
                    </button>
                  </template>
                </div>

                <div class="mt-5 grid grid-cols-2 gap-2">
                  <button
                    type="button"
                    class="flex h-10 items-center justify-center gap-1.5 rounded-xl border border-slate-200 text-[12px] font-semibold text-slate-500 transition hover:border-brand-200 hover:bg-brand-50 hover:text-brand-600"
                    :disabled="favoriteLoading"
                    @click="toggleFavorite"
                  >
                    <Heart class="h-3.5 w-3.5" :class="favorited ? 'fill-rose-500 text-rose-500' : ''" />
                    {{ favorited ? '已收藏' : '收藏' }}
                  </button>
                  <button
                    type="button"
                    class="flex h-10 items-center justify-center gap-1.5 rounded-xl border border-slate-200 text-[12px] font-semibold text-slate-500 transition hover:border-brand-200 hover:bg-brand-50 hover:text-brand-600"
                    @click="share"
                  >
                    <Share2 class="h-3.5 w-3.5" /> 分享
                  </button>
                </div>

                <div v-if="item.owner" class="mt-2.5 grid grid-cols-2 gap-2">
                  <el-button plain @click="editItem">
                    <PencilLine class="mr-1.5 h-3.5 w-3.5" /> 编辑信息
                  </el-button>
                  <el-button type="danger" plain @click="confirmDelete">
                    <Trash2 class="mr-1.5 h-3.5 w-3.5" /> 删除
                  </el-button>
                </div>

                <template v-if="isFound && !item.owner">
                  <button
                    v-if="!authStore.isLoggedIn"
                    type="button"
                    class="mt-3 flex h-12 w-full items-center justify-center gap-2 rounded-[14px] primary-gradient text-[13px] font-semibold text-white shadow-lg shadow-brand-500/20 transition hover:-translate-y-0.5"
                    @click="goLogin"
                  >
                    <HandHeart class="h-4 w-4" /> 登录后发起认领
                  </button>
                  <button
                    v-else-if="item.status === 'ACTIVE'"
                    type="button"
                    class="mt-3 flex h-12 w-full items-center justify-center gap-2 rounded-[14px] primary-gradient text-[13px] font-semibold text-white shadow-lg shadow-brand-500/20 transition hover:-translate-y-0.5"
                    @click="openClaim"
                  >
                    <HandHeart class="h-4 w-4" /> 这是我的物品，申请认领
                  </button>
                  <div v-else class="mt-3 flex items-center justify-center gap-2 rounded-[14px] bg-slate-50 py-3.5 text-[11.5px] text-slate-400">
                    <Info class="h-3.5 w-3.5" />
                    {{ item.status === 'PENDING_HANDOVER' ? '该物品已有认领申请通过，等待交接' : '该物品当前不可申请认领' }}
                  </div>
                </template>

                <button
                  v-if="authStore.isLoggedIn && !item.owner"
                  type="button"
                  class="mx-auto mt-4 flex min-h-[32px] items-center gap-1.5 rounded-full px-3 text-[11px] font-medium text-slate-500 transition hover:bg-rose-50 hover:text-rose-500"
                  @click="openReport"
                >
                  <Flag class="h-3.5 w-3.5" /> 举报不实或违规信息
                </button>
              </div>

              <div class="border-t border-slate-100 bg-slate-50/50 px-6 py-3 text-center text-[11px] text-slate-400">
                <span class="inline-flex items-center gap-1.5"><Sparkles class="h-3 w-3 text-brand-400" /> 匹配分数仅作线索，不构成所有权证明</span>
              </div>
            </div>
          </aside>
        </div>

        <section class="mt-5 overflow-hidden rounded-[26px] border border-slate-100 bg-white">
          <div class="flex flex-wrap items-center justify-between gap-3 border-b border-slate-100 px-5 py-4 sm:px-6">
            <div class="flex items-center gap-2.5">
              <div class="flex h-9 w-9 items-center justify-center rounded-xl bg-brand-50 text-brand-500">
                <Sparkles class="h-4 w-4" />
              </div>
              <div>
                <h2 class="text-[15px] font-bold text-ink">智能匹配线索</h2>
                <p class="mt-0.5 text-[11.5px] text-slate-500">五维加权评分与可解释理由</p>
              </div>
            </div>
            <RouterLink
              v-if="canSeeMatches"
              to="/matching"
              class="flex items-center gap-1 text-[11.5px] font-semibold text-brand-500 transition hover:text-brand-700"
            >
              进入智能匹配 <ChevronRight class="h-3 w-3" />
            </RouterLink>
          </div>

          <div v-if="canSeeMatches">
            <div v-if="matchesLoading" class="grid gap-3 p-5 sm:grid-cols-2">
              <div v-for="index in 2" :key="index" class="skeleton h-28" />
            </div>
            <div v-else-if="matchesError" class="px-6 py-10 text-center text-[12px] text-slate-400">
              匹配线索加载失败。
              <button type="button" class="ml-1 font-semibold text-brand-500" @click="loadMatches">重试</button>
            </div>
            <div v-else-if="!matches.length" class="px-6">
              <EmptyState
                icon="sparkles"
                title="暂时没有匹配线索"
                description="平台会在新的失物或招领信息发布后自动重新分析，请稍后再来看看。"
              />
            </div>
            <div v-else class="grid gap-3 p-4 sm:grid-cols-2">
              <button
                v-for="match in matches.slice(0, 4)"
                :key="match.id"
                type="button"
                class="group flex items-center gap-3.5 rounded-2xl border border-slate-100 bg-slate-50/40 p-3.5 text-left transition hover:border-brand-100 hover:bg-brand-50/30"
                @click="openMatch(match)"
              >
                <ScoreRing :score="match.totalScore" :size="62" :thickness="4" :color="levelMap[match.level]?.color" />
                <div class="min-w-0 flex-1">
                  <div class="flex items-center gap-2">
                    <span class="rounded-full px-2 py-0.5 text-[10px] font-semibold" :class="levelToneClass(match.level)">
                      {{ match.levelLabel }}
                    </span>
                    <span class="text-[10px] text-slate-400">{{ isFound ? '失物' : '招领' }}</span>
                  </div>
                  <p class="mt-1 line-clamp-1 text-[13px] font-semibold text-slate-700 group-hover:text-brand-600">
                    {{ counterpart(match)?.name || '关联物品' }}
                  </p>
                  <p class="mt-1 line-clamp-1 text-[11px] text-slate-400">
                    {{ match.reasons?.[0] || '综合特征相似' }}
                  </p>
                </div>
                <ChevronRight class="h-4 w-4 shrink-0 text-slate-300 transition group-hover:translate-x-0.5 group-hover:text-brand-400" />
              </button>
            </div>
          </div>

          <div v-else class="relative overflow-hidden px-6 py-7">
            <div class="pointer-events-none absolute right-0 top-0 h-40 w-40 rounded-full bg-brand-50 blur-2xl" />
            <div class="relative flex flex-col items-center gap-2.5 text-center sm:flex-row sm:text-left">
              <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-2xl bg-slate-50 text-slate-400">
                <Lock class="h-4 w-4" />
              </div>
              <div class="flex-1">
                <h3 class="text-[13.5px] font-semibold text-slate-600">匹配线索仅对信息发布者开放</h3>
                <p class="mx-auto mt-1 max-w-md text-[11.5px] leading-5 text-slate-500 sm:mx-0">
                  为避免隐私信息被拼接推断，只有该条信息的发布者可以查看完整匹配结果和匹配理由。
                </p>
              </div>
              <button
                v-if="!authStore.isLoggedIn"
                type="button"
                class="mt-1 rounded-full bg-brand-50 px-4 py-2 text-[11.5px] font-semibold text-brand-600 transition hover:bg-brand-100"
                @click="goLogin"
              >
                登录并查看自己的信息
              </button>
            </div>
          </div>
        </section>
      </template>
    </div>

    <!-- Claim dialog -->
    <el-dialog v-model="claimOpen" title="发起认领申请" width="620px" destroy-on-close>
      <div class="mb-5 flex items-center gap-3 rounded-2xl bg-brand-50/70 p-3.5">
        <div class="h-12 w-12 overflow-hidden rounded-xl">
          <ItemVisual :item="item" :hover-zoom="false" />
        </div>
        <div>
          <p class="text-[12px] font-semibold text-slate-700">{{ item?.name }}</p>
          <p class="mt-1 text-[11px] text-slate-400">请如实填写信息，发布者将根据证明内容进行核验。</p>
        </div>
      </div>
      <el-form ref="claimFormRef" :model="claimForm" :rules="claimRules" label-position="top">
        <el-form-item label="关联我发布的失物（选填）">
          <el-select
            v-model="claimForm.lostItemId"
            clearable
            placeholder="选择一条失物信息作为佐证"
            :loading="myLostLoading"
            class="w-full"
          >
            <el-option
              v-for="lost in myLostItems"
              :key="lost.id"
              :label="`${lost.name} · ${lost.location}`"
              :value="lost.id"
            />
          </el-select>
          <p class="mt-1 text-[11px] text-slate-400">选择后可帮助发布者理解物品与你的关联。</p>
        </el-form-item>
        <el-form-item label="认领说明" prop="statement">
          <el-input
            v-model="claimForm.statement"
            type="textarea"
            :rows="3"
            maxlength="1000"
            show-word-limit
            placeholder="描述你丢失物品的情况，以及你能提供的线索…"
          />
        </el-form-item>
        <el-form-item label="所有权证明" prop="proof">
          <el-input
            v-model="claimForm.proof"
            type="textarea"
            :rows="4"
            maxlength="1500"
            show-word-limit
            placeholder="请描述只有真正失主才知道的特征，例如物品内部标记、编号、购买记录等。该内容仅招领发布者和管理员可见。"
          />
        </el-form-item>
        <div class="rounded-xl bg-amber-50/70 px-3.5 py-3 text-[11px] leading-5 text-amber-700">
          提交申请不代表认领成功。审核通过后仍需线下核验物品并完成交接。
        </div>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="claimOpen = false">取消</el-button>
          <el-button type="primary" :loading="claimSubmitting" @click="submitClaim">提交认领申请</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- Report dialog -->
    <el-dialog v-model="reportOpen" title="举报信息" width="520px">
      <p class="mb-5 text-[12px] leading-5 text-slate-400">
        如果该信息涉嫌虚假、冒领、隐私泄露或其他违规内容，请告诉管理员。恶意举报将可能影响账号使用。
      </p>
      <el-form ref="reportFormRef" :model="reportForm" :rules="reportRules" label-position="top">
        <el-form-item label="举报原因" prop="reason">
          <el-select v-model="reportForm.reason" placeholder="请选择举报原因" class="w-full">
            <el-option label="信息描述不实" value="信息描述不实" />
            <el-option label="疑似冒领或诈骗" value="疑似冒领或诈骗" />
            <el-option label="包含隐私信息" value="包含隐私信息" />
            <el-option label="广告或垃圾内容" value="广告或垃圾内容" />
            <el-option label="其他违规内容" value="其他违规内容" />
          </el-select>
        </el-form-item>
        <el-form-item label="补充说明">
          <el-input
            v-model="reportForm.description"
            type="textarea"
            :rows="4"
            maxlength="1000"
            show-word-limit
            placeholder="请补充你认为违规的具体情况…"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="reportOpen = false">取消</el-button>
          <el-button type="danger" :loading="reportSubmitting" @click="submitReport">提交举报</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  AlignLeft,
  CalendarDays,
  ChevronRight,
  Clock3,
  Fingerprint,
  Flag,
  HandHeart,
  Heart,
  Info,
  LoaderCircle,
  Lock,
  LockKeyhole,
  MapPin,
  PencilLine,
  Phone,
  Share2,
  ShieldCheck,
  Sparkles,
  Trash2
} from 'lucide-vue-next'
import ItemVisual from '@/components/ItemVisual.vue'
import StatusTag from '@/components/StatusTag.vue'
import UserAvatar from '@/components/UserAvatar.vue'
import ScoreRing from '@/components/ScoreRing.vue'
import EmptyState from '@/components/EmptyState.vue'
import { addFavorite, removeFavorite } from '@/api/favorites'
import { getItem, deleteItem, listMyItems } from '@/api/items'
import { getMatchesForItem } from '@/api/matches'
import { createClaim } from '@/api/claims'
import { createReport } from '@/api/reports'
import { useAuthStore } from '@/stores/auth'
import { colorHex, formatFullDateTime, levelMap } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const isFound = computed(() => route.path.startsWith('/found'))
const item = ref(null)
const loading = ref(true)
const error = ref('')
const activeImage = ref(0)

const favorited = ref(false)
const favoriteId = ref(null)
const favoriteLoading = ref(false)

const matches = ref([])
const matchesLoading = ref(false)
const matchesError = ref(false)

const claimOpen = ref(false)
const claimSubmitting = ref(false)
const claimFormRef = ref(null)
const myLostItems = ref([])
const myLostLoading = ref(false)
const claimForm = reactive({
  lostItemId: null,
  statement: '',
  proof: ''
})

const claimRules = {
  statement: [
    { required: true, message: '请填写认领说明', trigger: 'blur' },
    { min: 5, message: '请补充更多认领说明', trigger: 'blur' }
  ],
  proof: [
    { required: true, message: '请填写所有权证明', trigger: 'blur' },
    { min: 10, message: '请尽量提供可核验的证明信息', trigger: 'blur' }
  ]
}

const reportOpen = ref(false)
const reportSubmitting = ref(false)
const reportFormRef = ref(null)
const reportForm = reactive({
  reason: '',
  description: ''
})

const reportRules = {
  reason: [{ required: true, message: '请选择举报原因', trigger: 'change' }]
}

const galleryItem = computed(() => {
  if (!item.value) return null
  const image = item.value.images?.[activeImage.value]
  return { ...item.value, coverImage: image?.url || item.value.coverImage }
})

const canSeeMatches = computed(
  () => Boolean(item.value?.owner) || (authStore.isAdmin && authStore.isLoggedIn)
)

const levelToneClass = (level) => {
  const map = {
    HIGH: 'bg-brand-50 text-brand-600',
    MEDIUM: 'bg-sky-50 text-sky-600',
    POSSIBLE: 'bg-amber-50 text-amber-600',
    LOW: 'bg-slate-100 text-slate-500'
  }
  return map[level] || map.LOW
}

function counterpart(match) {
  if (!match) return null
  return isFound.value ? match.lostItem : match.foundItem
}

function goLogin() {
  router.push({ name: 'login', query: { redirect: route.fullPath } })
}

async function loadPage() {
  loading.value = true
  error.value = ''
  item.value = null
  matches.value = []
  activeImage.value = 0
  claimOpen.value = false
  reportOpen.value = false
  const id = Number(route.params.id)
  if (!id || Number.isNaN(id)) {
    error.value = '物品信息编号不合法'
    loading.value = false
    return
  }
  const type = isFound.value ? 'FOUND' : 'LOST'
  try {
    const data = await getItem(type, id, { silentError: true })
    item.value = data
    favorited.value = Boolean(data.favorited)
    favoriteId.value = data.favoriteId || null
    document.title = `${data.name} · FindIt`
    if (canSeeMatches.value) {
      loadMatches()
    }
  } catch (err) {
    error.value = err.message || '物品信息加载失败'
  } finally {
    loading.value = false
  }
}

async function loadMatches() {
  if (!item.value) return
  matchesLoading.value = true
  matchesError.value = false
  try {
    matches.value = await getMatchesForItem(item.value.type, item.value.id, { silentError: true })
  } catch {
    matchesError.value = true
    matches.value = []
  } finally {
    matchesLoading.value = false
  }
}

async function toggleFavorite() {
  if (!authStore.isLoggedIn) {
    ElMessage.info('登录后即可收藏物品')
    goLogin()
    return
  }
  if (!item.value || favoriteLoading.value) return
  favoriteLoading.value = true
  try {
    if (favorited.value && favoriteId.value) {
      await removeFavorite(favoriteId.value)
      favorited.value = false
      favoriteId.value = null
      ElMessage.success('已取消收藏')
    } else {
      const data = await addFavorite(item.value.type, item.value.id)
      favorited.value = true
      favoriteId.value = data.id
      ElMessage.success('已加入收藏')
    }
  } catch {
    // HTTP 层已提示
  } finally {
    favoriteLoading.value = false
  }
}

async function share() {
  try {
    await navigator.clipboard.writeText(window.location.href)
    ElMessage.success('页面链接已复制')
  } catch {
    ElMessage.info('请手动复制浏览器地址栏中的链接')
  }
}

function editItem() {
  router.push({
    name: 'publish',
    query: { type: item.value.type, edit: item.value.id }
  })
}

async function confirmDelete() {
  try {
    await ElMessageBox.confirm(
      '删除后该信息将不再公开展示，相关匹配线索也会被移除，确定继续吗？',
      '删除确认',
      {
        type: 'warning',
        confirmButtonText: '确认删除',
        cancelButtonText: '再想想',
        confirmButtonClass: 'el-button--danger'
      }
    )
    await deleteItem(item.value.type, item.value.id)
    ElMessage.success('信息已删除')
    router.push(isFound.value ? '/found' : '/lost')
  } catch (err) {
    if (err !== 'cancel' && err !== 'close') {
      // 请求错误已统一提示
    }
  }
}

async function loadMyLostItems() {
  if (!authStore.isLoggedIn) return
  myLostLoading.value = true
  try {
    const data = await listMyItems('LOST', { status: 'ACTIVE', page: 1, size: 50 }, { silentError: true })
    myLostItems.value = data.records || []
  } catch {
    myLostItems.value = []
  } finally {
    myLostLoading.value = false
  }
}

function openClaim() {
  if (!authStore.isLoggedIn) {
    goLogin()
    return
  }
  claimForm.lostItemId = null
  claimForm.statement = ''
  claimForm.proof = ''
  claimOpen.value = true
  loadMyLostItems()
}

async function submitClaim() {
  if (!claimFormRef.value || claimSubmitting.value) return
  try {
    await claimFormRef.value.validate()
  } catch {
    return
  }
  claimSubmitting.value = true
  try {
    await createClaim({
      foundItemId: item.value.id,
      lostItemId: claimForm.lostItemId || null,
      statement: claimForm.statement.trim(),
      proof: claimForm.proof.trim()
    })
    claimOpen.value = false
    ElMessage.success('认领申请已提交，请等待发布者审核')
    router.push({ path: '/profile', query: { tab: 'claims' } })
  } catch {
    // HTTP 层已提示
  } finally {
    claimSubmitting.value = false
  }
}

function openReport() {
  if (!authStore.isLoggedIn) {
    goLogin()
    return
  }
  reportForm.reason = ''
  reportForm.description = ''
  reportOpen.value = true
}

async function submitReport() {
  if (!reportFormRef.value || reportSubmitting.value) return
  try {
    await reportFormRef.value.validate()
  } catch {
    return
  }
  reportSubmitting.value = true
  try {
    await createReport({
      itemType: item.value.type,
      itemId: item.value.id,
      reason: reportForm.reason,
      description: reportForm.description.trim()
    })
    reportOpen.value = false
    ElMessage.success('举报已提交，管理员会尽快处理')
  } catch {
    // HTTP 层已提示
  } finally {
    reportSubmitting.value = false
  }
}

function openMatch(match) {
  const target = counterpart(match)
  if (!target) return
  router.push(`/${target.type === 'FOUND' ? 'found' : 'lost'}/${target.id}`)
}

watch(
  () => route.fullPath,
  () => {
    loadPage()
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
)

onMounted(loadPage)
</script>

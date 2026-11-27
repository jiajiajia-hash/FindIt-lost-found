<template>
  <div class="page-space">
    <div class="site-container">
      <section class="relative overflow-hidden rounded-[30px] border border-white bg-gradient-to-br from-[#f2efff] via-[#f8f6ff] to-[#eef5ff] p-6 sm:p-8">
        <div class="pointer-events-none absolute -right-20 -top-24 h-72 w-72 rounded-full bg-brand-200/30 blur-3xl" />
        <div class="pointer-events-none absolute bottom-0 left-1/3 h-32 w-64 rounded-full bg-sky-200/20 blur-3xl" />
        <div class="relative flex flex-col gap-6 lg:flex-row lg:items-center lg:justify-between">
          <div class="flex items-center gap-4 sm:gap-5">
            <div class="relative">
              <UserAvatar :user="authStore.user" :size="76" class="!ring-4 !ring-white/80 shadow-xl shadow-brand-500/15" />
              <span class="absolute -bottom-0.5 -right-0.5 flex h-5 w-5 items-center justify-center rounded-full border-2 border-white bg-emerald-400">
                <Check class="h-2.5 w-2.5 text-white" />
              </span>
            </div>
            <div>
              <div class="flex flex-wrap items-center gap-2">
                <h1 class="text-[24px] font-bold tracking-[-0.04em] text-ink">{{ authStore.displayName }}</h1>
                <span class="rounded-full bg-white/75 px-2.5 py-1 text-[10px] font-bold uppercase tracking-wider text-brand-500 backdrop-blur">
                  {{ authStore.isAdmin ? 'Admin' : 'Campus Member' }}
                </span>
              </div>
              <p class="mt-1 text-[12px] text-slate-500">@{{ authStore.user?.username }} · {{ authStore.user?.email }}</p>
              <p class="mt-2 text-[11.5px] text-slate-400">
                {{ authStore.user?.contact || '还没有填写公开联系方式' }}
              </p>
            </div>
          </div>

          <div class="flex flex-wrap gap-2">
            <button
              type="button"
              class="flex items-center gap-1.5 rounded-full border border-white bg-white/70 px-3.5 py-2 text-[11.5px] font-semibold text-slate-500 backdrop-blur transition hover:text-brand-600"
              @click="router.push('/messages')"
            >
              <Bell class="h-3.5 w-3.5" />
              消息中心
              <span v-if="stats?.unreadCount" class="rounded-full bg-rose-500 px-1.5 py-0.5 text-[10px] text-white">{{ stats.unreadCount }}</span>
            </button>
            <button
              type="button"
              class="flex items-center gap-1.5 rounded-full bg-[#2c2b44] px-4 py-2 text-[11.5px] font-semibold text-white transition hover:bg-[#222137]"
              @click="router.push('/publish')"
            >
              <Plus class="h-3.5 w-3.5" /> 发布信息
            </button>
          </div>
        </div>

        <div class="relative mt-6 grid grid-cols-2 gap-2.5 sm:grid-cols-4">
          <div
            v-for="stat in statCards"
            :key="stat.label"
            class="rounded-2xl border border-white/80 bg-white/55 px-4 py-3 backdrop-blur"
          >
            <div class="flex items-center justify-between">
              <span class="text-[11px] text-slate-400">{{ stat.label }}</span>
              <component :is="stat.icon" class="h-3.5 w-3.5" :class="stat.color" />
            </div>
            <p class="mt-2 text-[20px] font-bold tracking-[-0.04em] text-ink">
              <span v-if="statsLoading" class="skeleton inline-block h-5 w-8 align-middle !rounded" />
              <template v-else>{{ stats?.[stat.key] ?? '—' }}</template>
            </p>
          </div>
        </div>
      </section>

      <div class="mt-5 grid items-start gap-5 lg:grid-cols-[236px_minmax(0,1fr)]">
        <aside class="surface-card relative overflow-hidden p-2.5 lg:sticky lg:top-[84px] lg:overflow-visible">
          <span class="pointer-events-none absolute bottom-3 right-2.5 top-2.5 z-10 w-9 bg-gradient-to-l from-white via-white/85 to-transparent lg:hidden" />
          <div class="no-scrollbar flex gap-1 overflow-x-auto lg:block lg:space-y-0.5">
            <button
              v-for="tab in tabs"
              :key="tab.key"
              type="button"
              class="flex shrink-0 items-center gap-2.5 rounded-xl px-3 py-2.5 text-left text-[12.5px] font-medium transition lg:w-full"
              :class="activeTab === tab.key ? 'bg-brand-50 text-brand-600' : 'text-slate-500 hover:bg-slate-50'"
              @click="changeTab(tab.key)"
            >
              <component :is="tab.icon" class="h-4 w-4 stroke-[1.8]" />
              <span>{{ tab.label }}</span>
              <span
                v-if="tab.badge && stats?.[tab.badge]"
                class="ml-auto flex h-4 min-w-[16px] items-center justify-center rounded-full bg-rose-500 px-1 text-[10px] font-bold text-white"
              >
                {{ stats[tab.badge] }}
              </span>
            </button>
            <div class="hidden px-3 py-2 lg:block">
              <div class="h-px bg-slate-100" />
            </div>
            <RouterLink
              to="/messages"
              class="flex shrink-0 items-center gap-2.5 rounded-xl px-3 py-2.5 text-left text-[12.5px] font-medium text-slate-500 transition hover:bg-slate-50 lg:w-full"
            >
              <Bell class="h-4 w-4 stroke-[1.8]" />
              我的消息
              <span v-if="stats?.unreadCount" class="ml-auto rounded-full bg-rose-500 px-1.5 py-0.5 text-[10px] font-bold text-white">{{ stats.unreadCount }}</span>
            </RouterLink>
          </div>
        </aside>

        <main class="min-w-0">
          <!-- Profile -->
          <section v-if="activeTab === 'profile'" class="space-y-5">
            <div class="surface-card p-5 sm:p-7">
              <div class="mb-6">
                <p class="text-[11px] font-bold uppercase tracking-[0.13em] text-brand-400">Personal profile</p>
                <h2 class="mt-1.5 text-[18px] font-bold text-ink">个人资料</h2>
                <p class="mt-1 text-[11.5px] text-slate-500">完善昵称与联系方式，方便认领流程中的沟通。</p>
              </div>

              <div class="mb-7 flex flex-wrap items-center gap-4 rounded-2xl bg-slate-50/70 p-4">
                <UserAvatar :user="avatarPreviewUser" :size="64" />
                <div class="min-w-0 flex-1">
                  <p class="text-[12px] font-semibold text-slate-600">个人头像</p>
                  <p class="mt-1 text-[11px] text-slate-500">支持 JPG、PNG、WEBP、GIF，不超过 5MB</p>
                  <div class="mt-2 flex flex-wrap gap-2">
                    <button
                      type="button"
                      class="min-h-[32px] rounded-full border border-slate-200 bg-white px-3.5 py-1.5 text-[11px] font-semibold text-brand-600 shadow-sm transition hover:border-brand-200 hover:bg-brand-50 disabled:opacity-50"
                      :disabled="avatarUploading"
                      @click="avatarInput?.click()"
                    >
                      {{ avatarUploading ? '上传中…' : '更换头像' }}
                    </button>
                    <button
                      v-if="profileForm.avatar"
                      type="button"
                      class="min-h-[32px] rounded-full px-3 py-1.5 text-[11px] font-medium text-slate-500 transition hover:bg-rose-50 hover:text-rose-500"
                      @click="profileForm.avatar = ''"
                    >
                      移除头像
                    </button>
                  </div>
                </div>
                <input ref="avatarInput" type="file" class="hidden" accept="image/jpeg,image/png,image/webp,image/gif" @change="uploadAvatar" />
              </div>

              <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-position="top">
                <div class="grid gap-x-4 sm:grid-cols-2">
                  <el-form-item label="用户名">
                    <el-input :model-value="authStore.user?.username" size="large" disabled>
                      <template #prefix><AtSign class="h-4 w-4 text-slate-400" /></template>
                    </el-input>
                    <p class="mt-1 text-[11px] text-slate-500">用户名用于登录，暂不支持修改。</p>
                  </el-form-item>
                  <el-form-item label="邮箱">
                    <el-input :model-value="authStore.user?.email" size="large" disabled>
                      <template #prefix><Mail class="h-4 w-4 text-slate-400" /></template>
                    </el-input>
                    <p class="mt-1 text-[11px] text-slate-500">邮箱作为唯一账号标识，暂不支持修改。</p>
                  </el-form-item>
                  <el-form-item label="昵称" prop="nickname">
                    <el-input v-model="profileForm.nickname" size="large" maxlength="30" placeholder="展示给其他同学的名字">
                      <template #prefix><Smile class="h-4 w-4 text-slate-400" /></template>
                    </el-input>
                  </el-form-item>
                  <el-form-item label="公开联系方式" prop="contact">
                    <el-input v-model="profileForm.contact" size="large" maxlength="100" placeholder="微信、QQ 或手机号">
                      <template #prefix><Phone class="h-4 w-4 text-slate-400" /></template>
                    </el-input>
                  </el-form-item>
                </div>
                <div class="mt-2 flex justify-end">
                  <el-button type="primary" :loading="profileSaving" @click="saveProfile">保存个人资料</el-button>
                </div>
              </el-form>
            </div>

            <div class="surface-card flex flex-wrap items-center justify-between gap-4 p-5">
              <div class="flex items-center gap-3">
                <div class="flex h-9 w-9 items-center justify-center rounded-xl bg-emerald-50 text-emerald-500">
                  <ShieldCheck class="h-4 w-4" />
                </div>
                <div>
                  <p class="text-[12px] font-semibold text-slate-600">账号安全</p>
                  <p class="text-[11px] text-slate-400">定期修改密码，保护账号与个人信息</p>
                </div>
              </div>
              <el-button plain size="small" @click="changeTab('security')">前往修改密码</el-button>
            </div>
          </section>

          <!-- My lost -->
          <section v-else-if="activeTab === 'lost' || activeTab === 'found'" class="surface-card p-5 sm:p-6">
            <div class="flex flex-wrap items-center justify-between gap-3">
              <div>
                <p class="text-[11px] font-bold uppercase tracking-[0.13em] text-brand-400">{{ activeTab === 'lost' ? 'Lost posts' : 'Found posts' }}</p>
                <h2 class="mt-1.5 text-[18px] font-bold text-ink">我的{{ activeTab === 'lost' ? '失物' : '招领' }}</h2>
                <p class="mt-1 text-[11.5px] text-slate-400">仅你本人可以编辑或删除这些信息。</p>
              </div>
              <el-button type="primary" plain size="small" @click="router.push(`/publish?type=${activeTab === 'lost' ? 'LOST' : 'FOUND'}`)">
                <Plus class="mr-1 h-3.5 w-3.5" /> 发布{{ activeTab === 'lost' ? '失物' : '招领' }}
              </el-button>
            </div>

            <div v-if="myItems.loading" class="mt-5 space-y-3">
              <div v-for="index in 3" :key="index" class="skeleton h-[108px]" />
            </div>
            <div v-else-if="myItems.error" class="mt-4">
              <EmptyState icon="inbox" title="信息加载失败" :description="myItems.error">
                <el-button plain @click="loadMyItems(activeTab)">重新加载</el-button>
              </EmptyState>
            </div>
            <div v-else-if="!myItems.records.length" class="mt-4">
              <EmptyState
                icon="package"
                :title="`还没有发布过${activeTab === 'lost' ? '失物' : '招领'}信息`"
                :description="activeTab === 'lost' ? '发布丢失物品的详细信息，智能匹配会帮你寻找相关招领线索。' : '发布拾获物品的招领信息，帮助失主找到你。'"
              >
                <el-button type="primary" @click="router.push(`/publish?type=${activeTab === 'lost' ? 'LOST' : 'FOUND'}`)">立即发布</el-button>
              </EmptyState>
            </div>
            <div v-else class="mt-4 space-y-3">
              <article
                v-for="item in myItems.records"
                :key="item.id"
                class="flex flex-col gap-3 rounded-2xl border border-slate-100 bg-slate-50/30 p-3 transition hover:border-brand-100 hover:bg-white sm:flex-row sm:items-center"
              >
                <button type="button" class="h-[82px] w-full shrink-0 overflow-hidden rounded-xl sm:w-[104px]" @click="router.push(itemPath(item))">
                  <ItemVisual :item="item" />
                </button>
                <div class="min-w-0 flex-1">
                  <div class="flex flex-wrap items-center gap-2">
                    <StatusTag :status="item.status" :type="item.type" />
                    <span class="text-[11px] text-slate-400">{{ item.categoryName }}</span>
                    <span class="text-[11px] text-slate-300">·</span>
                    <span class="text-[11px] text-slate-400">{{ relativeTime(item.createdAt) }}发布</span>
                  </div>
                  <button type="button" class="mt-1.5 block text-left text-[13px] font-semibold text-slate-700 transition hover:text-brand-600" @click="router.push(itemPath(item))">
                    {{ item.name }}
                  </button>
                  <div class="mt-1.5 flex flex-wrap gap-x-4 gap-y-1 text-[11px] text-slate-400">
                    <span class="flex items-center gap-1"><MapPin class="h-2.5 w-2.5" /> {{ item.location }}</span>
                    <span>{{ formatDateTime(item.eventTime) }}</span>
                  </div>
                </div>
                <div class="flex shrink-0 items-center gap-1.5">
                  <button type="button" class="rounded-lg px-2.5 py-1.5 text-[11px] font-medium text-slate-500 transition hover:bg-brand-50 hover:text-brand-600" @click="router.push(itemPath(item))">查看</button>
                  <button type="button" class="rounded-lg px-2.5 py-1.5 text-[11px] font-medium text-slate-500 transition hover:bg-brand-50 hover:text-brand-600" @click="editMyItem(item)">编辑</button>
                  <button type="button" class="rounded-lg px-2.5 py-1.5 text-[11px] font-medium text-slate-400 transition hover:bg-rose-50 hover:text-rose-500" @click="deleteMyItem(item)">删除</button>
                </div>
              </article>
            </div>
            <PaginationBar
              v-if="!myItems.loading && myItems.records.length"
              :total="myItems.total"
              :current="myItems.page"
              :size="6"
              :pages="myItems.pages"
              @change="changeMyItemsPage"
            />
          </section>

          <!-- My claims -->
          <section v-else-if="activeTab === 'claims'" class="surface-card p-5 sm:p-6">
            <div class="flex flex-wrap items-center justify-between gap-3">
              <div>
                <p class="text-[11px] font-bold uppercase tracking-[0.13em] text-brand-400">My applications</p>
                <h2 class="mt-1.5 text-[18px] font-bold text-ink">我的认领申请</h2>
                <p class="mt-1 text-[11.5px] text-slate-400">仅待审核的申请可以在审核前主动取消。</p>
              </div>
              <span class="rounded-full bg-slate-50 px-3 py-1.5 text-[11px] text-slate-400">共 {{ claimsData.total }} 条</span>
            </div>

            <div v-if="claimsData.loading" class="mt-5 space-y-3">
              <div v-for="index in 3" :key="index" class="skeleton h-[150px]" />
            </div>
            <div v-else-if="claimsData.error" class="mt-4">
              <EmptyState icon="inbox" title="申请记录加载失败" :description="claimsData.error">
                <el-button plain @click="loadMyClaims">重新加载</el-button>
              </EmptyState>
            </div>
            <div v-else-if="!claimsData.records.length" class="mt-4">
              <EmptyState icon="sparkles" title="还没有发起过认领" description="在招领广场发现自己的物品时，可以在详情页提交认领申请。">
                <el-button type="primary" @click="router.push('/found')">去招领广场</el-button>
              </EmptyState>
            </div>
            <div v-else class="mt-4 space-y-3">
              <article v-for="claim in claimsData.records" :key="claim.id" class="rounded-2xl border border-slate-100 bg-slate-50/30 p-4">
                <div class="flex flex-wrap items-start justify-between gap-3">
                  <button type="button" class="flex min-w-0 items-center gap-3 text-left" @click="openClaimItem(claim.foundItem)">
                    <div class="h-12 w-14 shrink-0 overflow-hidden rounded-xl">
                      <ItemVisual :item="claim.foundItem" />
                    </div>
                    <div class="min-w-0">
                      <p class="line-clamp-1 text-[13px] font-semibold text-slate-700">{{ claim.foundItem?.name || '招领信息已删除' }}</p>
                      <p class="mt-1 text-[11px] text-slate-400">发布者：{{ claim.owner?.nickname }} · {{ relativeTime(claim.createdAt) }}提交</p>
                    </div>
                  </button>
                  <ClaimStatusTag :status="claim.status" />
                </div>
                <div class="mt-3 rounded-xl bg-white p-3">
                  <p class="text-[11px] font-semibold text-slate-400">认领说明</p>
                  <p class="mt-1 line-clamp-2 whitespace-pre-line text-[11.5px] leading-5 text-slate-600">{{ claim.statement }}</p>
                </div>
                <div v-if="claim.reviewNote" class="mt-2 flex items-start gap-2 rounded-xl bg-amber-50/60 px-3 py-2.5">
                  <MessageSquareText class="mt-0.5 h-3 w-3 shrink-0 text-amber-500" />
                  <p class="text-[11px] leading-4 text-amber-700/75">审核备注：{{ claim.reviewNote }}</p>
                </div>
                <div class="mt-3 flex items-center justify-between">
                  <span class="text-[10px] text-slate-300">申请编号 #{{ claim.id }}</span>
                  <div class="flex gap-2">
                    <button type="button" class="rounded-lg px-2.5 py-1.5 text-[11px] font-medium text-slate-500 transition hover:bg-white" @click="openClaimItem(claim.foundItem)">查看物品</button>
                    <button
                      v-if="claim.status === 'PENDING'"
                      type="button"
                      class="rounded-lg bg-white px-2.5 py-1.5 text-[11px] font-medium text-rose-500 transition hover:bg-rose-50"
                      @click="cancelMyClaim(claim)"
                    >
                      取消申请
                    </button>
                  </div>
                </div>
              </article>
            </div>
            <PaginationBar
              v-if="!claimsData.loading && claimsData.records.length"
              :total="claimsData.total"
              :current="claimsData.page"
              :size="6"
              :pages="claimsData.pages"
              @change="changeClaimsPage"
            />
          </section>

          <!-- Received claims -->
          <section v-else-if="activeTab === 'received'" class="surface-card p-5 sm:p-6">
            <div class="flex flex-wrap items-center justify-between gap-3">
              <div>
                <p class="text-[11px] font-bold uppercase tracking-[0.13em] text-brand-400">Received applications</p>
                <h2 class="mt-1.5 text-[18px] font-bold text-ink">收到的认领申请</h2>
                <p class="mt-1 text-[11.5px] text-slate-400">核验所有权证明后，再决定通过或拒绝。</p>
              </div>
              <span v-if="stats?.receivedPendingCount" class="rounded-full bg-amber-50 px-3 py-1.5 text-[11px] font-semibold text-amber-600">
                {{ stats.receivedPendingCount }} 条待审核
              </span>
            </div>

            <div v-if="receivedData.loading" class="mt-5 space-y-3">
              <div v-for="index in 3" :key="index" class="skeleton h-[200px]" />
            </div>
            <div v-else-if="receivedData.error" class="mt-4">
              <EmptyState icon="inbox" title="申请记录加载失败" :description="receivedData.error">
                <el-button plain @click="loadReceivedClaims">重新加载</el-button>
              </EmptyState>
            </div>
            <div v-else-if="!receivedData.records.length" class="mt-4">
              <EmptyState icon="inbox" title="还没有收到认领申请" description="你发布的招领信息被认领时，申请会出现在这里。" />
            </div>
            <div v-else class="mt-4 space-y-3">
              <article v-for="claim in receivedData.records" :key="claim.id" class="rounded-2xl border border-slate-100 bg-slate-50/30 p-4">
                <div class="flex flex-wrap items-start justify-between gap-3">
                  <div class="flex min-w-0 items-center gap-3">
                    <UserAvatar :user="claim.claimant" :size="38" />
                    <div class="min-w-0">
                      <p class="text-[13px] font-semibold text-slate-700">{{ claim.claimant?.nickname || '校园用户' }}</p>
                      <p class="mt-1 text-[11px] text-slate-400">申请认领「{{ claim.foundItem?.name || '已删除信息' }}」 · {{ relativeTime(claim.createdAt) }}</p>
                    </div>
                  </div>
                  <ClaimStatusTag :status="claim.status" />
                </div>

                <div class="mt-3 grid gap-2 sm:grid-cols-2">
                  <div class="rounded-xl bg-white p-3">
                    <p class="text-[11px] font-semibold text-slate-400">认领说明</p>
                    <p class="mt-1 whitespace-pre-line text-[11.5px] leading-5 text-slate-600">{{ claim.statement }}</p>
                  </div>
                  <div class="rounded-xl bg-white p-3">
                    <p class="flex items-center justify-between text-[11px] font-semibold text-slate-400">
                      所有权证明
                      <span class="rounded-full bg-brand-50 px-1.5 py-0.5 text-[10px] font-medium text-brand-500">仅你可见</span>
                    </p>
                    <p class="mt-1 whitespace-pre-line text-[11.5px] leading-5 text-slate-600">{{ claim.proof }}</p>
                  </div>
                </div>

                <div v-if="claim.lostItem" class="mt-2 flex items-center gap-2 rounded-xl bg-brand-50/40 px-3 py-2 text-[11px] text-brand-600">
                  <Link2 class="h-3 w-3" /> 关联的失物信息：{{ claim.lostItem.name }}
                </div>

                <div v-if="claim.reviewNote" class="mt-2 rounded-xl bg-amber-50/60 px-3 py-2.5 text-[11px] leading-4 text-amber-700/75">
                  审核备注：{{ claim.reviewNote }}
                </div>

                <div class="mt-3 flex flex-wrap items-center justify-between gap-2">
                  <span class="text-[10px] text-slate-300">申请编号 #{{ claim.id }}</span>
                  <div class="flex flex-wrap gap-1.5">
                    <button type="button" class="rounded-lg px-2.5 py-1.5 text-[11px] font-medium text-slate-500 transition hover:bg-white" @click="openClaimItem(claim.foundItem)">查看招领</button>
                    <template v-if="claim.status === 'PENDING'">
                      <button type="button" class="rounded-lg bg-white px-2.5 py-1.5 text-[11px] font-medium text-slate-500 transition hover:bg-slate-100" @click="openReview(claim, 'REJECT')">拒绝</button>
                      <button type="button" class="rounded-lg bg-brand-500 px-3 py-1.5 text-[11px] font-semibold text-white transition hover:bg-brand-600" @click="openReview(claim, 'APPROVE')">通过申请</button>
                    </template>
                    <button
                      v-else-if="claim.status === 'APPROVED'"
                      type="button"
                      class="rounded-lg bg-emerald-500 px-3 py-1.5 text-[11px] font-semibold text-white transition hover:bg-emerald-600"
                      @click="completeHandover(claim)"
                    >
                      确认已交接
                    </button>
                  </div>
                </div>
              </article>
            </div>
            <PaginationBar
              v-if="!receivedData.loading && receivedData.records.length"
              :total="receivedData.total"
              :current="receivedData.page"
              :size="6"
              :pages="receivedData.pages"
              @change="changeReceivedPage"
            />
          </section>

          <!-- Favorites -->
          <section v-else-if="activeTab === 'favorites'" class="space-y-4">
            <div class="surface-card p-5 sm:p-6">
              <div class="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <p class="text-[11px] font-bold uppercase tracking-[0.13em] text-brand-400">Saved items</p>
                  <h2 class="mt-1.5 text-[18px] font-bold text-ink">我的收藏</h2>
                  <p class="mt-1 text-[11.5px] text-slate-400">收藏可能相关的失物或招领信息，方便随时回看。</p>
                </div>
                <span class="rounded-full bg-slate-50 px-3 py-1.5 text-[11px] text-slate-400">共 {{ favoritesData.total }} 条</span>
              </div>
            </div>

            <div v-if="favoritesData.loading" class="grid gap-4 sm:grid-cols-2">
              <div v-for="index in 4" :key="index" class="skeleton h-[140px]" />
            </div>
            <div v-else-if="favoritesData.error" class="surface-card">
              <EmptyState icon="inbox" title="收藏加载失败" :description="favoritesData.error">
                <el-button plain @click="loadFavorites">重新加载</el-button>
              </EmptyState>
            </div>
            <div v-else-if="!favoritesData.records.length" class="surface-card">
              <EmptyState icon="heart" title="还没有收藏任何信息" description="在失物或招领广场点击卡片右上角的心形按钮，就能收藏感兴趣的信息。">
                <el-button type="primary" plain @click="router.push('/lost')">去逛逛</el-button>
              </EmptyState>
            </div>
            <div v-else class="grid gap-4 sm:grid-cols-2">
              <article v-for="favorite in favoritesData.records" :key="favorite.id" class="surface-card group flex overflow-hidden">
                <button type="button" class="w-[116px] shrink-0 overflow-hidden bg-slate-50" @click="openBrief(favorite.item)">
                  <ItemVisual :item="favorite.item" />
                </button>
                <div class="flex min-w-0 flex-1 flex-col p-4">
                  <div class="flex items-start justify-between gap-2">
                    <span class="rounded-full bg-slate-50 px-2 py-0.5 text-[10px] font-semibold text-slate-400">{{ favorite.itemType === 'LOST' ? '失物' : '招领' }}</span>
                    <button type="button" class="text-slate-300 transition hover:text-rose-500" title="取消收藏" @click="removeMyFavorite(favorite)">
                      <Trash2 class="h-3.5 w-3.5" />
                    </button>
                  </div>
                  <button type="button" class="mt-1.5 line-clamp-1 text-left text-[13px] font-semibold text-slate-700 transition group-hover:text-brand-600" @click="openBrief(favorite.item)">
                    {{ favorite.item?.name }}
                  </button>
                  <p class="mt-1 flex items-center gap-1 text-[11px] text-slate-400">
                    <MapPin class="h-2.5 w-2.5" /> {{ favorite.item?.location }}
                  </p>
                  <div class="mt-auto flex items-center justify-between pt-2">
                    <StatusTag :status="favorite.item?.status" :type="favorite.item?.type" />
                    <span class="text-[10px] text-slate-300">{{ formatDate(favorite.createdAt, 'MM.DD') }}收藏</span>
                  </div>
                </div>
              </article>
            </div>
            <PaginationBar
              v-if="!favoritesData.loading && favoritesData.records.length"
              :total="favoritesData.total"
              :current="favoritesData.page"
              :size="8"
              :pages="favoritesData.pages"
              @change="changeFavoritesPage"
            />
          </section>

          <!-- Security -->
          <section v-else-if="activeTab === 'security'" class="surface-card p-5 sm:p-7">
            <div class="mb-6">
              <p class="text-[11px] font-bold uppercase tracking-[0.13em] text-brand-400">Account security</p>
              <h2 class="mt-1.5 text-[18px] font-bold text-ink">修改密码</h2>
              <p class="mt-1 text-[11.5px] text-slate-400">新密码需为 8-32 位，并同时包含字母与数字。</p>
            </div>
            <div class="mb-6 flex items-start gap-3 rounded-2xl border border-amber-100 bg-amber-50/60 p-4">
              <ShieldCheck class="mt-0.5 h-4 w-4 shrink-0 text-amber-500" />
              <p class="text-[11.5px] leading-5 text-amber-700/70">
                修改密码后当前登录状态仍然有效。如果发现账号异常，请同时修改关联邮箱或联系平台管理员。
              </p>
            </div>
            <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-position="top" class="max-w-[520px]">
              <el-form-item label="当前密码" prop="oldPassword">
                <el-input v-model="passwordForm.oldPassword" type="password" size="large" show-password placeholder="请输入当前密码" autocomplete="current-password" />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" size="large" show-password placeholder="8-32 位，字母和数字组合" autocomplete="new-password" />
              </el-form-item>
              <el-form-item label="确认新密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" size="large" show-password placeholder="请再次输入新密码" autocomplete="new-password" />
              </el-form-item>
              <el-button type="primary" :loading="passwordSaving" @click="savePassword">更新密码</el-button>
            </el-form>
          </section>
        </main>
      </div>
    </div>

    <el-dialog v-model="reviewOpen" :title="reviewAction === 'APPROVE' ? '通过认领申请' : '拒绝认领申请'" width="540px">
      <div v-if="reviewTarget" class="space-y-4">
        <div class="rounded-2xl bg-slate-50 p-4">
          <p class="text-[11.5px] text-slate-400">申请人</p>
          <p class="mt-1 text-[13px] font-semibold text-slate-700">{{ reviewTarget.claimant?.nickname }}</p>
          <p class="mt-3 text-[11.5px] text-slate-400">认领物品</p>
          <p class="mt-1 text-[13px] font-semibold text-slate-700">{{ reviewTarget.foundItem?.name }}</p>
          <p class="mt-3 text-[11.5px] text-slate-400">所有权证明</p>
          <p class="mt-1 whitespace-pre-line text-[12px] leading-5 text-slate-600">{{ reviewTarget.proof }}</p>
        </div>
        <div
          class="rounded-xl px-3.5 py-3 text-[11px] leading-5"
          :class="reviewAction === 'APPROVE' ? 'bg-sky-50 text-sky-700' : 'bg-rose-50 text-rose-600'"
        >
          <template v-if="reviewAction === 'APPROVE'">
            通过后，物品将进入“等待交接”状态，其他待审核申请会自动拒绝。审核通过不等于归还，请完成线下核验后再确认交接。
          </template>
          <template v-else>
            拒绝后申请人会收到站内通知。请填写清晰的拒绝原因。
          </template>
        </div>
        <div>
          <label class="mb-1.5 block text-[12px] font-semibold text-slate-600">
            审核备注{{ reviewAction === 'REJECT' ? '（必填）' : '（选填）' }}
          </label>
          <el-input v-model="reviewNote" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="填写核验情况或说明…" />
        </div>
      </div>
      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="reviewOpen = false">取消</el-button>
          <el-button :type="reviewAction === 'APPROVE' ? 'primary' : 'danger'" :loading="reviewSubmitting" @click="submitReview">
            {{ reviewAction === 'APPROVE' ? '确认通过' : '确认拒绝' }}
          </el-button>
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
  AtSign,
  Bell,
  Check,
  ClipboardList,
  Heart,
  Inbox,
  Link2,
  Mail,
  MapPin,
  MessageSquareText,
  PackageSearch,
  Phone,
  Plus,
  ShieldCheck,
  Smile,
  Trash2,
  UserRound,
  HandHeart
} from 'lucide-vue-next'
import UserAvatar from '@/components/UserAvatar.vue'
import EmptyState from '@/components/EmptyState.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import StatusTag from '@/components/StatusTag.vue'
import ClaimStatusTag from '@/components/ClaimStatusTag.vue'
import ItemVisual from '@/components/ItemVisual.vue'
import { updateProfile, changePassword, getMyStats } from '@/api/auth'
import { deleteItem, listMyItems } from '@/api/items'
import { getMyClaims, getReceivedClaims, reviewClaim, cancelClaim, completeClaim } from '@/api/claims'
import { getFavorites, removeFavorite } from '@/api/favorites'
import { uploadImage } from '@/api/upload'
import { useAuthStore } from '@/stores/auth'
import { formatDate, formatDateTime, relativeTime } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const tabs = [
  { key: 'profile', label: '个人资料', icon: UserRound },
  { key: 'lost', label: '我的失物', icon: PackageSearch },
  { key: 'found', label: '我的招领', icon: HandHeart },
  { key: 'claims', label: '我的认领', icon: ClipboardList },
  { key: 'received', label: '收到申请', icon: Inbox, badge: 'receivedPendingCount' },
  { key: 'favorites', label: '我的收藏', icon: Heart },
  { key: 'security', label: '账号安全', icon: ShieldCheck }
]
const validTabs = tabs.map((tab) => tab.key)
const activeTab = ref(validTabs.includes(route.query.tab) ? route.query.tab : 'profile')

const stats = ref(null)
const statsLoading = ref(true)
const statCards = computed(() => [
  { key: 'lostCount', label: '我的失物', icon: PackageSearch, color: 'text-brand-400' },
  { key: 'foundCount', label: '我的招领', icon: HandHeart, color: 'text-sky-400' },
  { key: 'claimCount', label: '认领申请', icon: ClipboardList, color: 'text-amber-400' },
  { key: 'favoriteCount', label: '我的收藏', icon: Heart, color: 'text-rose-400' }
])

const profileFormRef = ref(null)
const avatarInput = ref(null)
const avatarUploading = ref(false)
const profileSaving = ref(false)
const profileForm = reactive({
  nickname: authStore.user?.nickname || '',
  contact: authStore.user?.contact || '',
  avatar: authStore.user?.avatar || ''
})
const profileRules = {
  nickname: [
    { required: true, message: '昵称不能为空', trigger: 'blur' },
    { max: 30, message: '昵称不能超过 30 个字符', trigger: 'blur' }
  ],
  contact: [{ max: 100, message: '联系方式不能超过 100 个字符', trigger: 'blur' }]
}
const avatarPreviewUser = computed(() => ({ ...authStore.user, avatar: profileForm.avatar }))

const passwordFormRef = ref(null)
const passwordSaving = ref(false)
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const validatePasswordConfirm = (rule, value, callback) => {
  if (!value) callback(new Error('请再次输入新密码'))
  else if (value !== passwordForm.newPassword) callback(new Error('两次输入的新密码不一致'))
  else callback()
}
const passwordRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 8, max: 32, message: '密码长度需在 8-32 个字符之间', trigger: 'blur' },
    { pattern: /^(?=.*[A-Za-z])(?=.*\d).+$/, message: '新密码必须同时包含字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [{ validator: validatePasswordConfirm, trigger: 'blur' }]
}

const myItems = reactive({ loading: false, error: '', records: [], total: 0, page: 1, pages: 0 })
const claimsData = reactive({ loading: false, error: '', records: [], total: 0, page: 1, pages: 0 })
const receivedData = reactive({ loading: false, error: '', records: [], total: 0, page: 1, pages: 0 })
const favoritesData = reactive({ loading: false, error: '', records: [], total: 0, page: 1, pages: 0 })

const reviewOpen = ref(false)
const reviewAction = ref('APPROVE')
const reviewTarget = ref(null)
const reviewNote = ref('')
const reviewSubmitting = ref(false)

function itemPath(item) {
  if (!item) return '/'
  return `/${item.type === 'FOUND' ? 'found' : 'lost'}/${item.id}`
}

function openBrief(item) {
  if (item) router.push(itemPath(item))
}

function openClaimItem(item) {
  if (item) router.push(itemPath(item))
}

function editMyItem(item) {
  router.push({ path: '/publish', query: { type: item.type, edit: item.id } })
}

async function loadStats() {
  statsLoading.value = true
  try {
    stats.value = await getMyStats({ silentError: true })
  } catch {
    stats.value = null
  } finally {
    statsLoading.value = false
  }
}

async function loadMyItems(tabKey, page = 1) {
  const type = tabKey === 'lost' ? 'LOST' : 'FOUND'
  myItems.loading = true
  myItems.error = ''
  try {
    const data = await listMyItems(type, { page, size: 6 }, { silentError: true })
    myItems.records = data.records || []
    myItems.total = data.total || 0
    myItems.pages = data.pages || 0
    myItems.page = data.page || page
  } catch (error) {
    myItems.error = error.message || '加载失败'
    myItems.records = []
  } finally {
    myItems.loading = false
  }
}

async function loadMyClaims(page = 1) {
  claimsData.loading = true
  claimsData.error = ''
  try {
    const data = await getMyClaims({ page, size: 6 })
    claimsData.records = data.records || []
    claimsData.total = data.total || 0
    claimsData.pages = data.pages || 0
    claimsData.page = data.page || page
  } catch (error) {
    claimsData.error = error.message || '加载失败'
    claimsData.records = []
  } finally {
    claimsData.loading = false
  }
}

async function loadReceivedClaims(page = 1) {
  receivedData.loading = true
  receivedData.error = ''
  try {
    const data = await getReceivedClaims({ page, size: 6 })
    receivedData.records = data.records || []
    receivedData.total = data.total || 0
    receivedData.pages = data.pages || 0
    receivedData.page = data.page || page
  } catch (error) {
    receivedData.error = error.message || '加载失败'
    receivedData.records = []
  } finally {
    receivedData.loading = false
  }
}

async function loadFavorites(page = 1) {
  favoritesData.loading = true
  favoritesData.error = ''
  try {
    const data = await getFavorites({ page, size: 8 })
    favoritesData.records = data.records || []
    favoritesData.total = data.total || 0
    favoritesData.pages = data.pages || 0
    favoritesData.page = data.page || page
  } catch (error) {
    favoritesData.error = error.message || '加载失败'
    favoritesData.records = []
  } finally {
    favoritesData.loading = false
  }
}

function loadTabData(tabKey) {
  if (tabKey === 'lost' || tabKey === 'found') loadMyItems(tabKey)
  else if (tabKey === 'claims') loadMyClaims()
  else if (tabKey === 'received') loadReceivedClaims()
  else if (tabKey === 'favorites') loadFavorites()
}

function changeTab(tabKey) {
  if (!validTabs.includes(tabKey) || activeTab.value === tabKey) return
  activeTab.value = tabKey
  router.replace({ query: { ...route.query, tab: tabKey } })
  loadTabData(tabKey)
}

function changeMyItemsPage(page) {
  loadMyItems(activeTab.value, page)
}
function changeClaimsPage(page) {
  loadMyClaims(page)
}
function changeReceivedPage(page) {
  loadReceivedClaims(page)
}
function changeFavoritesPage(page) {
  loadFavorites(page)
}

async function uploadAvatar(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file) return
  if (!['image/jpeg', 'image/png', 'image/webp', 'image/gif'].includes(file.type)) {
    ElMessage.warning('仅支持 JPG、PNG、WEBP、GIF 图片')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('头像图片不能超过 5MB')
    return
  }
  avatarUploading.value = true
  try {
    const data = await uploadImage(file)
    profileForm.avatar = data.url
    ElMessage.success('头像上传成功，请点击保存个人资料')
  } catch {
    // HTTP 层已提示
  } finally {
    avatarUploading.value = false
  }
}

async function saveProfile() {
  if (!profileFormRef.value || profileSaving.value) return
  try {
    await profileFormRef.value.validate()
  } catch {
    return
  }
  profileSaving.value = true
  try {
    const user = await updateProfile({
      nickname: profileForm.nickname.trim(),
      contact: profileForm.contact.trim() || null,
      avatar: profileForm.avatar || null
    })
    authStore.setUser(user)
    ElMessage.success('个人资料已更新')
  } catch {
    // HTTP 层已提示
  } finally {
    profileSaving.value = false
  }
}

async function savePassword() {
  if (!passwordFormRef.value || passwordSaving.value) return
  try {
    await passwordFormRef.value.validate()
  } catch {
    return
  }
  passwordSaving.value = true
  try {
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
      confirmPassword: passwordForm.confirmPassword
    })
    ElMessage.success('密码已更新，请妥善保管新密码')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    passwordFormRef.value.resetFields()
  } catch {
    // HTTP 层已提示
  } finally {
    passwordSaving.value = false
  }
}

async function deleteMyItem(item) {
  try {
    await ElMessageBox.confirm(
      `确定删除「${item.name}」吗？删除后将不再公开，并移除关联匹配。`,
      '删除确认',
      { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
    )
    await deleteItem(item.type, item.id)
    ElMessage.success('信息已删除')
    await Promise.all([loadMyItems(activeTab.value), loadStats()])
  } catch (error) {
    if (error !== 'cancel' && error !== 'close' && error?.message) {
      // HTTP 层已提示
    }
  }
}

async function cancelMyClaim(claim) {
  try {
    await ElMessageBox.confirm('取消后本次申请将结束，确定取消吗？', '取消认领申请', {
      type: 'warning',
      confirmButtonText: '确认取消',
      cancelButtonText: '再想想'
    })
    await cancelClaim(claim.id)
    ElMessage.success('认领申请已取消')
    await Promise.all([loadMyClaims(claimsData.page), loadStats()])
  } catch (error) {
    if (error !== 'cancel' && error !== 'close' && error?.message) {
      // HTTP 层已提示
    }
  }
}

function openReview(claim, action) {
  reviewTarget.value = claim
  reviewAction.value = action
  reviewNote.value = ''
  reviewOpen.value = true
}

async function submitReview() {
  if (!reviewTarget.value || reviewSubmitting.value) return
  if (reviewAction.value === 'REJECT' && !reviewNote.value.trim()) {
    ElMessage.warning('拒绝认领时请填写审核备注')
    return
  }
  reviewSubmitting.value = true
  try {
    await reviewClaim(reviewTarget.value.id, {
      action: reviewAction.value,
      note: reviewNote.value.trim() || undefined
    })
    reviewOpen.value = false
    ElMessage.success(reviewAction.value === 'APPROVE' ? '认领申请已通过，等待线下交接' : '认领申请已拒绝')
    await Promise.all([loadReceivedClaims(receivedData.page), loadStats()])
  } catch {
    // HTTP 层已提示
  } finally {
    reviewSubmitting.value = false
  }
}

async function completeHandover(claim) {
  try {
    await ElMessageBox.confirm(
      '请确认你已与申请人当面核验物品并完成交接。确认后物品状态将更新为“已归还”，且无法撤销。',
      '确认完成交接',
      { type: 'warning', confirmButtonText: '已完成交接', cancelButtonText: '暂未完成' }
    )
    await completeClaim(claim.id)
    ElMessage.success('交接已完成，物品状态已更新')
    await Promise.all([loadReceivedClaims(receivedData.page), loadStats()])
  } catch (error) {
    if (error !== 'cancel' && error !== 'close' && error?.message) {
      // HTTP 层已提示
    }
  }
}

async function removeMyFavorite(favorite) {
  try {
    await ElMessageBox.confirm('确定取消收藏这条信息吗？', '取消收藏', {
      type: 'info',
      confirmButtonText: '取消收藏',
      cancelButtonText: '保留'
    })
    await removeFavorite(favorite.id)
    ElMessage.success('已取消收藏')
    await Promise.all([loadFavorites(favoritesData.page), loadStats()])
  } catch (error) {
    if (error !== 'cancel' && error !== 'close' && error?.message) {
      // HTTP 层已提示
    }
  }
}

watch(
  () => route.query.tab,
  (tab) => {
    const normalized = validTabs.includes(tab) ? tab : 'profile'
    if (normalized !== activeTab.value) {
      activeTab.value = normalized
      loadTabData(normalized)
    }
  }
)

watch(
  () => authStore.user,
  (user) => {
    if (user) {
      profileForm.nickname = user.nickname || ''
      profileForm.contact = user.contact || ''
      profileForm.avatar = user.avatar || ''
    }
  }
)

onMounted(() => {
  loadStats()
  loadTabData(activeTab.value)
})
</script>

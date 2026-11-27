<template>
  <div class="overflow-hidden">
    <!-- Hero -->
    <section class="relative border-b border-slate-100 bg-gradient-to-b from-[#f6f3ff] via-[#f8f7ff] to-[#f7f8fc]">
      <div class="pointer-events-none absolute -left-40 -top-32 h-[32rem] w-[32rem] rounded-full bg-brand-200/25 blur-[90px]" />
      <div class="pointer-events-none absolute right-[8%] top-14 h-80 w-80 rounded-full bg-sky-200/25 blur-[80px]" />
      <div class="dot-grid pointer-events-none absolute inset-y-0 right-0 w-[44%] opacity-35 [mask-image:linear-gradient(to_left,black,transparent)]" />
      <div class="site-container relative">
        <div class="grid items-center gap-12 py-10 sm:py-12 lg:grid-cols-[1.02fr_.98fr] lg:py-20 xl:gap-20">
          <div class="relative z-10">
            <div class="eyebrow animate-fade-up">
              <Sparkles class="h-3 w-3" />
              校园失物招领 · 多特征智能匹配
            </div>
            <h1 class="display-title mt-6 animate-fade-up [animation-delay:80ms]">
              让每一份遗失，<br />
              <span class="gradient-text">都有重逢的机会</span>
            </h1>
            <p class="mt-5 max-w-[540px] animate-fade-up text-[14px] leading-7 text-slate-500 [animation-delay:140ms] sm:text-[15px]">
              连接每一份遗失与拾获。FindIt 用名称、地点、时间、颜色与特征五个维度，
              为校园里的物品寻找最可能的归属。
            </p>

            <div class="mt-7 max-w-[570px] animate-fade-up [animation-delay:200ms]">
              <div class="flex rounded-[18px] border border-white bg-white p-1.5 shadow-[0_18px_50px_-25px_rgba(81,72,160,.35)] transition focus-within:shadow-[0_20px_55px_-24px_rgba(117,104,232,.45)]">
                <div class="flex min-w-0 flex-1 items-center gap-2.5 pl-3.5">
                  <Search class="h-5 w-5 shrink-0 text-slate-400" />
                  <input
                    v-model="searchKeyword"
                    type="text"
                    class="h-11 min-w-0 flex-1 border-0 bg-transparent text-[14px] text-ink outline-none placeholder:text-slate-400"
                    placeholder="搜索校园卡、耳机、钥匙或地点…"
                    @keyup.enter="search"
                  />
                </div>
                <button
                  type="button"
                  class="shrink-0 rounded-[13px] primary-gradient px-5 text-[13px] font-semibold text-white shadow-md shadow-brand-500/20 transition hover:-translate-y-0.5 sm:px-6"
                  @click="search"
                >
                  开始寻找
                </button>
              </div>
              <div class="mt-3 flex flex-wrap items-center gap-2">
                <span class="text-[12px] text-slate-400">大家常找：</span>
                <button
                  v-for="term in hotKeywords"
                  :key="term"
                  type="button"
                  class="rounded-full border border-white/80 bg-white/65 px-2.5 py-1 text-[12px] font-medium text-slate-500 backdrop-blur transition hover:border-brand-200 hover:text-brand-600"
                  @click="quickSearch(term)"
                >
                  {{ term }}
                </button>
              </div>
            </div>

            <div class="mt-6 flex animate-fade-up flex-wrap items-center gap-3 [animation-delay:260ms]">
              <button
                type="button"
                class="flex items-center gap-2 rounded-full bg-[#292a3e] px-5 py-3 text-[13px] font-semibold text-white shadow-lg shadow-slate-800/10 transition hover:-translate-y-0.5 hover:bg-[#202132]"
                @click="goPublish('LOST')"
              >
                <PackageSearch class="h-4 w-4" />
                发布失物
                <ArrowUpRight class="h-3.5 w-3.5 opacity-60" />
              </button>
              <button
                type="button"
                class="flex items-center gap-2 rounded-full border border-brand-200/80 bg-white px-5 py-3 text-[13px] font-semibold text-brand-600 shadow-sm transition hover:-translate-y-0.5 hover:bg-brand-50"
                @click="goPublish('FOUND')"
              >
                <HandHeart class="h-4 w-4" />
                发布招领
              </button>
              <span class="ml-1 hidden items-center gap-1.5 text-[12px] text-slate-400 sm:flex">
                <ShieldCheck class="h-3.5 w-3.5 text-emerald-500" />
                登录后可使用认领与收藏
              </span>
            </div>

            <div class="mt-7 flex animate-fade-up items-center gap-3 text-[12px] text-slate-400 [animation-delay:320ms]">
              <div class="flex -space-x-2">
                <span v-for="(initial, index) in ['F', 'I', 'T']" :key="initial" class="flex h-6 w-6 items-center justify-center rounded-full border-2 border-[#f8f7ff] text-[10.5px] font-bold text-white" :class="['bg-brand-400', 'bg-sky-400', 'bg-emerald-400'][index]">
                  {{ initial }}
                </span>
              </div>
              <span v-if="statsLoading" class="inline-flex items-center gap-1.5">
                <span class="h-1.5 w-1.5 animate-pulse rounded-full bg-brand-400" /> 正在读取平台数据
              </span>
              <span v-else-if="stats">
                已有 <strong class="font-semibold text-slate-600">{{ formatNumber(stats.totalUsers) }}</strong> 位校园用户加入 FindIt
              </span>
              <span v-else class="text-slate-400">实时数据暂不可用</span>
            </div>
          </div>

          <!-- Hero visual -->
          <div class="relative mx-auto hidden w-full max-w-[560px] animate-fade-up [animation-delay:180ms] lg:mx-0 lg:block">
            <div class="absolute left-[7%] top-[3%] h-[89%] w-[86%] rotate-[-5deg] rounded-[38px] border border-white/70 bg-white/35 backdrop-blur-sm" />
            <div class="relative rounded-[34px] border border-white/80 bg-white/68 p-4 shadow-[0_35px_90px_-45px_rgba(67,57,145,.48)] backdrop-blur-xl sm:p-5">
              <div class="mb-3 flex items-center justify-between px-1">
                <div class="flex items-center gap-2">
                  <span class="flex h-7 w-7 items-center justify-center rounded-xl bg-brand-500 text-white shadow-md shadow-brand-500/20">
                    <Sparkles class="h-3.5 w-3.5" />
                  </span>
                  <div>
                    <p class="text-[11px] font-bold text-slate-700">FindIt Match</p>
                    <p class="text-[10px] text-slate-400">算法示意 · 五维分析</p>
                  </div>
                </div>
                <span class="flex items-center gap-1.5 rounded-full bg-emerald-50 px-2 py-1 text-[10px] font-semibold text-emerald-600">
                  <span class="h-1 w-1 rounded-full bg-emerald-500" /> 可解释评分
                </span>
              </div>

              <div class="relative overflow-hidden rounded-[26px] bg-gradient-to-br from-[#f4f1ff] to-[#eef4ff] p-4">
                <div class="pointer-events-none absolute right-0 top-0 h-32 w-32 rounded-full bg-white/70 blur-2xl" />
                <div class="relative space-y-2.5">
                  <div class="flex items-center gap-3 rounded-2xl border border-white bg-white/85 p-3 shadow-sm">
                    <div class="flex h-11 w-11 shrink-0 items-center justify-center rounded-[14px] bg-brand-50 text-brand-500">
                      <PackageSearch class="h-5 w-5" />
                    </div>
                    <div class="min-w-0 flex-1">
                      <p class="text-[11px] font-bold text-slate-700">白色校园卡</p>
                      <p class="mt-0.5 flex items-center gap-1 text-[10px] text-slate-400">
                        <MapPin class="h-2.5 w-2.5" /> 图书馆一楼大厅
                      </p>
                    </div>
                    <span class="rounded-full bg-brand-50 px-2 py-1 text-[10px] font-semibold text-brand-500">失物</span>
                  </div>

                  <div class="relative flex items-center justify-center py-0.5">
                    <div class="absolute left-8 top-1/2 h-px w-[calc(100%-4rem)] border-t border-dashed border-brand-300/50" />
                    <span class="relative flex items-center gap-1 rounded-full border border-white bg-white px-2.5 py-1 text-[10px] font-semibold text-brand-500 shadow-sm">
                      <Sparkles class="h-2.5 w-2.5" /> 智能关联
                    </span>
                  </div>

                  <div class="flex items-center gap-3 rounded-2xl border border-white bg-white/85 p-3 shadow-sm">
                    <div class="flex h-11 w-11 shrink-0 items-center justify-center rounded-[14px] bg-sky-50 text-sky-500">
                      <HandHeart class="h-5 w-5" />
                    </div>
                    <div class="min-w-0 flex-1">
                      <p class="text-[11px] font-bold text-slate-700">白色卡套校园卡</p>
                      <p class="mt-0.5 flex items-center gap-1 text-[10px] text-slate-400">
                        <MapPin class="h-2.5 w-2.5" /> 图书馆一楼借阅台
                      </p>
                    </div>
                    <span class="rounded-full bg-sky-50 px-2 py-1 text-[10px] font-semibold text-sky-500">招领</span>
                  </div>

                  <div class="rounded-2xl border border-white/80 bg-white/75 p-3.5 backdrop-blur">
                    <div class="flex items-center gap-4">
                      <div class="relative flex h-[74px] w-[74px] shrink-0 items-center justify-center">
                        <svg viewBox="0 0 80 80" class="absolute inset-0 -rotate-90">
                          <circle cx="40" cy="40" r="32" fill="none" stroke="#ebe9fb" stroke-width="6" />
                          <circle cx="40" cy="40" r="32" fill="none" stroke="url(#scoreGradient)" stroke-width="6" stroke-linecap="round" stroke-dasharray="201" stroke-dashoffset="17" />
                          <defs>
                            <linearGradient id="scoreGradient" x1="0" y1="0" x2="1" y2="1">
                              <stop offset="0" stop-color="#7b6de9" /><stop offset="1" stop-color="#8db7f5" />
                            </linearGradient>
                          </defs>
                        </svg>
                        <div class="text-center">
                          <p class="text-[20px] font-bold leading-none tracking-[-0.05em] text-brand-600">92</p>
                          <p class="mt-1 text-[9px] font-medium text-slate-400">匹配分</p>
                        </div>
                      </div>
                      <div class="min-w-0 flex-1 space-y-2">
                        <div v-for="metric in demoMetrics" :key="metric.label" class="flex items-center gap-2">
                          <span class="w-[38px] shrink-0 text-[9px] text-slate-400">{{ metric.label }}</span>
                          <div class="h-1.5 flex-1 overflow-hidden rounded-full bg-slate-100">
                            <div class="h-full rounded-full" :style="{ width: `${metric.value}%`, background: metric.color }" />
                          </div>
                          <span class="w-4 text-right text-[9px] font-semibold text-slate-500">{{ metric.value }}</span>
                        </div>
                      </div>
                    </div>
                    <p class="mt-2.5 flex items-center gap-1 border-t border-slate-100 pt-2.5 text-[9px] leading-4 text-slate-400">
                      <ShieldCheck class="h-2.5 w-2.5 shrink-0 text-emerald-500" />
                      分数仅为辅助线索，认领需完成线下核验
                    </p>
                  </div>
                </div>
              </div>
            </div>

            <div class="absolute -left-4 bottom-[19%] flex items-center gap-2 rounded-2xl border border-white bg-white/90 px-3 py-2.5 shadow-xl shadow-slate-500/10 backdrop-blur sm:-left-8">
              <div class="flex h-7 w-7 items-center justify-center rounded-lg bg-emerald-50 text-emerald-500">
                <MapPin class="h-3.5 w-3.5" />
              </div>
              <div>
                <p class="text-[10px] font-bold text-slate-600">地点高度吻合</p>
                <p class="text-[9px] text-slate-400">同一建筑区域</p>
              </div>
            </div>
            <div class="absolute -right-3 top-[16%] rounded-2xl border border-white bg-white/90 px-3 py-2 text-center shadow-xl shadow-slate-500/10 backdrop-blur sm:-right-6">
              <p class="text-[15px] font-bold leading-none text-brand-500">5</p>
              <p class="mt-1 text-[9px] text-slate-400">匹配维度</p>
            </div>
          </div>
        </div>

        <!-- Real stats -->
        <div class="relative -mb-px grid grid-cols-2 overflow-hidden rounded-t-[26px] border border-b-0 border-white bg-white/65 shadow-[0_-15px_50px_-35px_rgba(60,60,110,.25)] backdrop-blur-md sm:grid-cols-4">
          <div
            v-for="(stat, index) in statItems"
            :key="stat.label"
            class="group flex items-center gap-3.5 border-slate-100 px-4 py-4 sm:px-5 lg:px-6"
            :class="[index < 2 ? 'border-b sm:border-b-0' : '', index % 2 === 0 ? 'border-r' : '', index < 3 ? 'sm:border-r' : '']"
          >
            <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-[14px]" :class="stat.soft">
              <component :is="stat.icon" class="h-[18px] w-[18px]" :class="stat.color" />
            </div>
            <div class="min-w-0">
              <div class="flex items-baseline gap-1">
                <span v-if="statsLoading" class="skeleton inline-block h-5 w-10 align-middle !rounded-md" />
                <span v-else class="text-[20px] font-bold tracking-[-0.04em] text-ink">
                  {{ stats ? formatNumber(stats[stat.key]) : '—' }}
                </span>
                <span v-if="stat.suffix" class="text-[11px] text-slate-400">{{ stat.suffix }}</span>
              </div>
              <p class="mt-0.5 text-[11px] font-medium text-slate-500">{{ stat.label }}</p>
            </div>
          </div>
        </div>
        <div v-if="statsError" class="flex items-center justify-between rounded-b-2xl border border-t-0 border-white bg-white/50 px-5 py-2 text-[11px] text-slate-400 backdrop-blur">
          <span>平台统计数据暂时无法获取，其余内容不受影响。</span>
          <button type="button" class="font-semibold text-brand-500" @click="loadStats">重试</button>
        </div>
      </div>
    </section>

    <!-- Categories -->
    <section class="site-container py-16 sm:py-20">
      <div class="section-heading">
        <div>
          <div class="eyebrow">Browse by category</div>
          <h2 class="section-title mt-4">从熟悉的分类开始寻找</h2>
          <p class="mt-2 text-[13px] text-slate-500">按物品类型快速缩小范围，每一条信息都来自真实发布。</p>
        </div>
        <RouterLink
          to="/lost"
          class="hidden items-center gap-1.5 rounded-full border border-slate-200 bg-white px-4 py-2.5 text-[12px] font-semibold text-slate-500 transition hover:border-brand-200 hover:text-brand-600 sm:flex"
        >
          浏览全部信息 <ArrowRight class="h-3.5 w-3.5" />
        </RouterLink>
      </div>

      <div v-if="categoriesLoading" class="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-5">
        <div v-for="index in 10" :key="index" class="skeleton h-[108px]" />
      </div>
      <div v-else-if="categories.length" class="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-5">
        <button
          v-for="category in categories"
          :key="category.id"
          type="button"
          class="group flex flex-col items-center rounded-[20px] border border-slate-100 bg-white px-2 py-5 text-center shadow-[0_10px_30px_-28px_rgba(40,43,80,.3)] transition hover:-translate-y-1 hover:border-brand-100 hover:shadow-[0_18px_40px_-28px_rgba(70,60,150,.35)]"
          @click="browseCategory(category)"
        >
          <CategoryIcon :icon="category.icon" :color="category.color" :size="46" class="transition group-hover:scale-105" />
          <span class="mt-3 text-[12px] font-semibold text-slate-600 group-hover:text-brand-600">{{ category.name }}</span>
        </button>
      </div>
      <div v-else class="surface-card flex items-center justify-between px-6 py-5 text-[13px] text-slate-500">
        <span>分类数据暂时无法加载。</span>
        <el-button plain size="small" @click="loadCategories">重新加载</el-button>
      </div>
    </section>

    <!-- Latest -->
    <section class="relative bg-[#f2f3f9]/70 py-16 sm:py-20">
      <div class="pointer-events-none absolute inset-0 dot-grid opacity-[0.18]" />
      <div class="site-container relative">
        <div class="section-heading">
          <div>
            <div class="eyebrow">Fresh on campus</div>
            <h2 class="section-title mt-4">校园里的最新线索</h2>
            <p class="mt-2 text-[13px] text-slate-500">每一次发布，都可能成为下一次重逢的开始。</p>
          </div>
          <div class="flex items-center gap-2">
            <RouterLink to="/lost" class="rounded-full border border-white bg-white px-3 py-2 text-[11px] font-semibold text-slate-500 shadow-sm transition hover:text-brand-600">失物广场</RouterLink>
            <RouterLink to="/found" class="rounded-full border border-white bg-white px-3 py-2 text-[11px] font-semibold text-slate-500 shadow-sm transition hover:text-brand-600">招领广场</RouterLink>
          </div>
        </div>

        <div class="grid gap-5 lg:grid-cols-2">
          <div
            v-for="block in latestBlocks"
            :key="block.type"
            class="overflow-hidden rounded-[26px] border border-white bg-white shadow-[0_18px_50px_-38px_rgba(40,42,80,.4)]"
          >
            <div class="flex items-center justify-between border-b border-slate-100 px-5 py-4">
              <div class="flex items-center gap-2.5">
                <span class="flex h-8 w-8 items-center justify-center rounded-xl" :class="block.soft">
                  <component :is="block.icon" class="h-4 w-4" :class="block.color" />
                </span>
                <div>
                  <h3 class="text-[13px] font-bold text-ink">{{ block.title }}</h3>
                  <p class="mt-0.5 text-[10.5px] text-slate-400">{{ block.subtitle }}</p>
                </div>
              </div>
              <RouterLink :to="block.link" class="flex items-center gap-1 text-[11px] font-semibold text-brand-500 transition hover:text-brand-700">
                查看全部 <ChevronRight class="h-3 w-3" />
              </RouterLink>
            </div>

            <div v-if="latestLoading" class="space-y-1 p-2.5">
              <div v-for="index in 3" :key="index" class="flex gap-3 p-2.5">
                <div class="skeleton h-[64px] w-[76px] shrink-0" />
                <div class="flex-1 space-y-2 pt-1.5">
                  <div class="skeleton h-3 w-2/3" />
                  <div class="skeleton h-2.5 w-1/2" />
                  <div class="skeleton h-2.5 w-1/3" />
                </div>
              </div>
            </div>
            <div v-else-if="latestError" class="px-5 py-10 text-center">
              <p class="text-[13px] text-slate-400">最新信息加载失败</p>
              <button type="button" class="mt-2 text-[12px] font-semibold text-brand-500" @click="loadLatest">重新加载</button>
            </div>
            <div v-else-if="!(latest?.[block.dataKey] || []).length" class="px-5 py-12 text-center">
              <EmptyState
                icon="package"
                :title="`还没有${block.short}信息`"
                :description="`成为第一个发布${block.short}线索的人吧。`"
              />
            </div>
            <div v-else class="divide-y divide-slate-100/80 p-2">
              <button
                v-for="item in (latest?.[block.dataKey] || []).slice(0, 3)"
                :key="item.id"
                type="button"
                class="group flex w-full items-center gap-3 rounded-2xl p-2.5 text-left transition hover:bg-slate-50"
                @click="openItem(item)"
              >
                <div class="h-[66px] w-[78px] shrink-0 overflow-hidden rounded-xl bg-slate-50">
                  <ItemVisual :item="item" />
                </div>
                <div class="min-w-0 flex-1">
                  <div class="flex items-center gap-1.5">
                    <span class="text-[10px] font-bold uppercase tracking-wider" :class="block.color">{{ block.badge }}</span>
                    <span class="h-0.5 w-0.5 rounded-full bg-slate-300" />
                    <span class="text-[10.5px] text-slate-400">{{ item.categoryName }}</span>
                  </div>
                  <p class="mt-1 line-clamp-1 text-[13px] font-semibold text-slate-700 transition group-hover:text-brand-600">{{ item.name }}</p>
                  <div class="mt-1.5 flex flex-wrap items-center gap-x-3 gap-y-1 text-[10.5px] text-slate-400">
                    <span class="flex items-center gap-1"><MapPin class="h-2.5 w-2.5" />{{ item.location }}</span>
                    <span>{{ formatDate(item.eventTime, 'M月D日') }}</span>
                  </div>
                </div>
                <span class="flex h-7 w-7 shrink-0 items-center justify-center rounded-full text-slate-300 transition group-hover:bg-brand-50 group-hover:text-brand-500">
                  <ArrowUpRight class="h-3.5 w-3.5" />
                </span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Intelligent matching -->
    <section class="site-container py-16 sm:py-24">
      <div class="relative overflow-hidden rounded-[32px] border border-white bg-gradient-to-br from-[#f0edff] via-[#f5f3ff] to-[#eef4ff] px-6 py-10 shadow-soft sm:px-10 lg:px-14 lg:py-14">
        <div class="pointer-events-none absolute -right-24 -top-24 h-80 w-80 rounded-full bg-brand-200/25 blur-3xl" />
        <div class="pointer-events-none absolute -bottom-32 left-1/3 h-80 w-80 rounded-full bg-sky-200/30 blur-3xl" />
        <div class="relative grid items-center gap-12 lg:grid-cols-[1.05fr_.95fr]">
          <div>
            <div class="eyebrow">Smart matching</div>
            <h2 class="section-title mt-4 max-w-[520px]">
              不是随机推荐，<br />
              而是<span class="gradient-text">有依据的线索</span>
            </h2>
            <p class="mt-4 max-w-[500px] text-[13px] leading-7 text-slate-500">
              每一条失物与招领信息都会接受五个维度的相似度分析。系统不仅给出分数，
              还会解释每一个判断，让匹配过程透明、可理解。
            </p>
            <div class="mt-6 grid grid-cols-2 gap-2.5 sm:grid-cols-3">
              <div v-for="(weight, index) in weights" :key="weight.label" class="rounded-2xl border border-white/80 bg-white/65 px-3.5 py-3 backdrop-blur">
                <div class="flex items-center justify-between">
                  <span class="flex h-6 w-6 items-center justify-center rounded-lg" :class="weight.soft">
                    <component :is="weight.icon" class="h-3 w-3" :class="weight.color" />
                  </span>
                  <span class="text-[14px] font-bold tracking-[-0.03em] text-slate-700">{{ weight.value }}<small class="text-[10px] font-medium text-slate-400">%</small></span>
                </div>
                <p class="mt-2 text-[11px] font-semibold text-slate-500">{{ weight.label }}</p>
              </div>
            </div>
            <div class="mt-7 flex flex-wrap items-center gap-3">
              <button
                type="button"
                class="flex items-center gap-2 rounded-full bg-[#2d2c45] px-5 py-3 text-[13px] font-semibold text-white shadow-lg shadow-slate-800/10 transition hover:-translate-y-0.5"
                @click="goMatching"
              >
                <ScanSearch class="h-4 w-4" /> 查看我的匹配线索
              </button>
              <RouterLink to="/found" class="flex items-center gap-1.5 px-2 text-[12px] font-semibold text-slate-500 transition hover:text-brand-600">
                先浏览招领信息 <ArrowRight class="h-3.5 w-3.5" />
              </RouterLink>
            </div>
          </div>

          <div class="relative">
            <div class="mx-auto max-w-[410px] rounded-[28px] border border-white bg-white/80 p-5 shadow-[0_30px_70px_-45px_rgba(64,56,134,.4)] backdrop-blur-xl">
              <div class="flex items-center justify-between">
                <div>
                  <p class="text-[10.5px] font-bold uppercase tracking-[0.14em] text-brand-500">Scoring Model</p>
                  <p class="mt-1 text-[15px] font-bold tracking-[-0.02em] text-ink">加权多维评分</p>
                </div>
                <span class="rounded-full bg-emerald-50 px-2 py-1 text-[10px] font-semibold text-emerald-600">规则透明</span>
              </div>
              <div class="my-5 rounded-2xl bg-[#f7f6fe] p-4">
                <code class="text-[11px] font-semibold leading-6 text-brand-600">S = 0.30N + 0.25L + 0.20T + 0.15C + 0.10D</code>
                <p class="mt-2 text-[10px] leading-4 text-slate-400">名称 · 地点 · 时间 · 颜色 · 详细特征</p>
              </div>
              <div class="space-y-3.5">
                <div v-for="metric in demoMetrics" :key="metric.label">
                  <div class="mb-1.5 flex items-center justify-between text-[10.5px]">
                    <span class="text-slate-500">{{ metric.label }}</span>
                    <span class="font-bold text-slate-600">{{ metric.value }}</span>
                  </div>
                  <div class="h-1.5 overflow-hidden rounded-full bg-slate-100">
                    <div class="h-full rounded-full transition-all duration-700" :style="{ width: `${metric.value}%`, background: metric.color }" />
                  </div>
                </div>
              </div>
              <div class="mt-5 flex items-center justify-between rounded-xl border border-amber-100 bg-amber-50/70 px-3 py-2.5">
                <p class="flex items-center gap-1.5 text-[10px] text-amber-700">
                  <ShieldCheck class="h-3 w-3" /> 匹配分数不等同于所有权证明
                </p>
                <span class="text-[10px] font-semibold text-amber-600">谨慎核验</span>
              </div>
            </div>
            <div class="absolute -left-4 top-12 hidden rounded-2xl border border-white bg-white/95 px-3.5 py-2.5 shadow-lg shadow-slate-500/10 sm:block">
              <p class="flex items-center gap-1 text-[10px] font-semibold text-slate-600"><Clock3 class="h-3 w-3 text-sky-500" /> 时间线校验</p>
              <p class="mt-1 text-[9px] text-slate-400">异常时间自动降权</p>
            </div>
            <div class="absolute -bottom-4 right-1 hidden rounded-2xl border border-white bg-white/95 px-3.5 py-2.5 shadow-lg shadow-slate-500/10 sm:block">
              <p class="flex items-center gap-1 text-[10px] font-semibold text-slate-600"><LockKeyhole class="h-3 w-3 text-brand-500" /> 私密特征保护</p>
              <p class="mt-1 text-[9px] text-slate-400">不进入公开匹配计算</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Flow -->
    <section class="site-container pb-16 sm:pb-24">
      <div class="section-heading">
        <div>
          <div class="eyebrow">How it works</div>
          <h2 class="section-title mt-4">四步，让物品回到主人身边</h2>
        </div>
        <p class="max-w-[330px] text-right text-[12px] leading-5 text-slate-400">
          从发布线索到线下交接，平台记录每一步状态，让认领过程清晰可追溯。
        </p>
      </div>
      <div class="relative grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div class="pointer-events-none absolute left-[12%] right-[12%] top-9 hidden border-t border-dashed border-brand-200 lg:block" />
        <div
          v-for="(step, index) in steps"
          :key="step.title"
          class="group relative rounded-[24px] border border-slate-100 bg-white p-5 shadow-[0_14px_36px_-32px_rgba(40,42,80,.28)] transition hover:-translate-y-1 hover:border-brand-100"
        >
          <div class="relative flex items-center justify-between">
            <div class="flex h-11 w-11 items-center justify-center rounded-2xl" :class="step.soft">
              <component :is="step.icon" class="h-5 w-5" :class="step.color" />
            </div>
            <span class="text-[28px] font-bold tracking-[-0.06em] text-slate-100 transition group-hover:text-brand-100">0{{ index + 1 }}</span>
          </div>
          <h3 class="mt-5 text-[13px] font-bold text-ink">{{ step.title }}</h3>
          <p class="mt-2 text-[12px] leading-5 text-slate-500">{{ step.description }}</p>
        </div>
      </div>
    </section>

    <!-- Announcements + CTA -->
    <section class="site-container pb-16">
      <div class="grid gap-5 lg:grid-cols-[1.15fr_.85fr]">
        <div class="overflow-hidden rounded-[26px] border border-slate-100 bg-white p-5 sm:p-6">
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-2.5">
              <div class="flex h-9 w-9 items-center justify-center rounded-xl bg-amber-50 text-amber-500">
                <Megaphone class="h-4 w-4" />
              </div>
              <div>
                <h3 class="text-[13px] font-bold text-ink">校园公告</h3>
                <p class="text-[10.5px] text-slate-400">来自 FindIt 平台的最新提醒</p>
              </div>
            </div>
            <span class="text-[10.5px] uppercase tracking-[0.12em] text-slate-300">Notice</span>
          </div>
          <div v-if="announcements.length" class="mt-4 divide-y divide-slate-100">
            <button
              v-for="notice in announcements.slice(0, 2)"
              :key="notice.id"
              type="button"
              class="flex w-full items-start gap-3 py-3 text-left transition hover:opacity-80"
              @click="router.push('/messages')"
            >
              <span class="mt-1.5 h-1.5 w-1.5 shrink-0 rounded-full bg-brand-400" />
              <div class="min-w-0">
                <p class="line-clamp-1 text-[12px] font-semibold text-slate-600">{{ notice.title }}</p>
                <p class="mt-1 line-clamp-1 text-[11px] text-slate-400">{{ notice.content }}</p>
              </div>
              <span class="ml-auto shrink-0 text-[10.5px] text-slate-300">{{ formatDate(notice.createdAt, 'MM.DD') }}</span>
            </button>
          </div>
          <p v-else class="py-8 text-center text-[12px] text-slate-400">暂时没有平台公告</p>
        </div>

        <div class="relative overflow-hidden rounded-[26px] bg-[#2c2b44] p-6 text-white sm:p-7">
          <div class="pointer-events-none absolute -right-10 -top-10 h-40 w-40 rounded-full bg-brand-500/25 blur-2xl" />
          <div class="pointer-events-none absolute -bottom-10 left-8 h-32 w-32 rounded-full bg-sky-500/15 blur-2xl" />
          <div class="relative">
            <p class="text-[10.5px] font-bold uppercase tracking-[0.15em] text-brand-300">A little help</p>
            <h3 class="mt-3 text-[21px] font-bold leading-8 tracking-[-0.03em]">
              你的一次发布，<br />可能让某件物品回家。
            </h3>
            <p class="mt-2 text-[12px] leading-5 text-white/50">丢失物品或拾获物品，都值得认真记录。</p>
            <div class="mt-5 flex flex-wrap gap-2">
              <button type="button" class="rounded-full bg-white px-4 py-2.5 text-[12px] font-semibold text-slate-700 transition hover:bg-brand-50" @click="goPublish('LOST')">发布失物</button>
              <button type="button" class="rounded-full border border-white/20 px-4 py-2.5 text-[12px] font-semibold text-white transition hover:bg-white/10" @click="goPublish('FOUND')">发布招领</button>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  ArrowRight,
  ArrowUpRight,
  BadgeCheck,
  BellRing,
  ChevronRight,
  Clock3,
  FileSearch,
  HandHeart,
  Handshake,
  LockKeyhole,
  MapPin,
  Megaphone,
  PackageCheck,
  PackageSearch,
  Palette,
  ScanSearch,
  Search,
  ShieldCheck,
  Sparkles,
  TextSearch,
  UsersRound,
  WandSparkles
} from 'lucide-vue-next'
import CategoryIcon from '@/components/CategoryIcon.vue'
import ItemVisual from '@/components/ItemVisual.vue'
import EmptyState from '@/components/EmptyState.vue'
import { getAnnouncements, getCategories, getHomeLatest, getHomeStats } from '@/api/home'
import { useAuthStore } from '@/stores/auth'
import { formatDate } from '@/utils/format'

const router = useRouter()
const authStore = useAuthStore()

const searchKeyword = ref('')
const hotKeywords = ['校园卡', '耳机', '钥匙', '教材']

const stats = ref(null)
const statsLoading = ref(true)
const statsError = ref(false)

const categories = ref([])
const categoriesLoading = ref(true)

const latest = ref(null)
const latestLoading = ref(true)
const latestError = ref(false)

const announcements = ref([])

const demoMetrics = [
  { label: '名称', value: 96, color: 'linear-gradient(90deg,#7568e8,#a99ef7)' },
  { label: '地点', value: 94, color: 'linear-gradient(90deg,#78a7ea,#9fc8fa)' },
  { label: '时间', value: 92, color: 'linear-gradient(90deg,#75bca0,#a5d8c5)' },
  { label: '颜色', value: 100, color: 'linear-gradient(90deg,#d7a35e,#efc989)' },
  { label: '特征', value: 71, color: 'linear-gradient(90deg,#df8fa7,#f0b7c8)' }
]

const weights = [
  { label: '名称与分类', value: 30, icon: TextSearch, soft: 'bg-brand-50', color: 'text-brand-500' },
  { label: '地点相似度', value: 25, icon: MapPin, soft: 'bg-sky-50', color: 'text-sky-500' },
  { label: '时间接近度', value: 20, icon: Clock3, soft: 'bg-emerald-50', color: 'text-emerald-500' },
  { label: '颜色相似度', value: 15, icon: Palette, soft: 'bg-amber-50', color: 'text-amber-500' },
  { label: '公开特征', value: 10, icon: FileSearch, soft: 'bg-rose-50', color: 'text-rose-400' }
]

const steps = [
  { title: '发布一条线索', description: '记录物品名称、地点、时间与特征，上传一张照片，让信息更完整。', icon: PackageSearch, soft: 'bg-brand-50', color: 'text-brand-500' },
  { title: '系统智能分析', description: '五个维度综合评分，并用可解释的理由展示匹配依据。', icon: WandSparkles, soft: 'bg-sky-50', color: 'text-sky-500' },
  { title: '提交认领核验', description: '申请人描述私密特征，招领发布者审核并安排线下见面。', icon: ShieldCheck, soft: 'bg-emerald-50', color: 'text-emerald-500' },
  { title: '完成线下交接', description: '核验物品后确认交接，双方收到通知，物品状态同步更新。', icon: Handshake, soft: 'bg-amber-50', color: 'text-amber-500' }
]

const statItems = computed(() => [
  { key: 'totalUsers', label: '注册师生', icon: UsersRound, soft: 'bg-brand-50', color: 'text-brand-500', suffix: '人' },
  { key: 'totalLost', label: '失物启事', icon: PackageSearch, soft: 'bg-sky-50', color: 'text-sky-500', suffix: '条' },
  { key: 'totalFound', label: '招领信息', icon: HandHeart, soft: 'bg-emerald-50', color: 'text-emerald-500', suffix: '条' },
  { key: 'returnedItems', label: '成功归还', icon: BadgeCheck, soft: 'bg-amber-50', color: 'text-amber-500', suffix: '件' }
])

const latestBlocks = [
  {
    type: 'LOST',
    title: '最新失物',
    subtitle: '也许其中就有你正在寻找的',
    short: '失物',
    badge: 'LOST',
    dataKey: 'latestLost',
    link: '/lost',
    icon: PackageSearch,
    soft: 'bg-brand-50',
    color: 'text-brand-500'
  },
  {
    type: 'FOUND',
    title: '最新招领',
    subtitle: '这些物品正在等待认领',
    short: '招领',
    badge: 'FOUND',
    dataKey: 'latestFound',
    link: '/found',
    icon: HandHeart,
    soft: 'bg-sky-50',
    color: 'text-sky-500'
  }
]

function formatNumber(value) {
  if (value === undefined || value === null) return '—'
  return new Intl.NumberFormat('zh-CN').format(value)
}

function search() {
  const keyword = searchKeyword.value.trim()
  router.push({ path: '/lost', query: keyword ? { keyword } : {} })
}

function quickSearch(term) {
  searchKeyword.value = term
  search()
}

function goPublish(type) {
  const target = `/publish?type=${type}`
  if (!authStore.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: target } })
    return
  }
  router.push(target)
}

function goMatching() {
  if (!authStore.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: '/matching' } })
    return
  }
  router.push('/matching')
}

function browseCategory(category) {
  router.push({ path: '/lost', query: { categoryId: category.id } })
}

function openItem(item) {
  router.push(`/${item.type === 'FOUND' ? 'found' : 'lost'}/${item.id}`)
}

async function loadStats() {
  statsLoading.value = true
  statsError.value = false
  try {
    stats.value = await getHomeStats({ silentError: true })
  } catch {
    stats.value = null
    statsError.value = true
  } finally {
    statsLoading.value = false
  }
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

async function loadLatest() {
  latestLoading.value = true
  latestError.value = false
  try {
    latest.value = await getHomeLatest({ silentError: true })
  } catch {
    latest.value = null
    latestError.value = true
  } finally {
    latestLoading.value = false
  }
}

async function loadAnnouncements() {
  try {
    announcements.value = await getAnnouncements(3, { silentError: true })
  } catch {
    announcements.value = []
  }
}

onMounted(() => {
  loadStats()
  loadCategories()
  loadLatest()
  loadAnnouncements()
})
</script>

import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import MainLayout from '@/layouts/MainLayout.vue'
import AdminLayout from '@/layouts/AdminLayout.vue'

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    if (to.hash) return { el: to.hash, behavior: 'smooth' }
    return { top: 0 }
  },
  routes: [
    {
      path: '/',
      component: MainLayout,
      children: [
        {
          path: '',
          name: 'home',
          component: () => import('@/views/HomeView.vue'),
          meta: { title: '首页' }
        },
        {
          path: 'lost',
          name: 'lost',
          component: () => import('@/views/LostSquareView.vue'),
          meta: { title: '失物广场' }
        },
        {
          path: 'found',
          name: 'found',
          component: () => import('@/views/FoundSquareView.vue'),
          meta: { title: '招领广场' }
        },
        {
          path: 'lost/:id',
          name: 'lost-detail',
          component: () => import('@/views/ItemDetailView.vue'),
          meta: { title: '失物详情' }
        },
        {
          path: 'found/:id',
          name: 'found-detail',
          component: () => import('@/views/ItemDetailView.vue'),
          meta: { title: '招领详情' }
        },
        {
          path: 'matching',
          name: 'matching',
          component: () => import('@/views/MatchingView.vue'),
          meta: { requiresAuth: true, title: '智能匹配' }
        },
        {
          path: 'publish',
          name: 'publish',
          component: () => import('@/views/PublishView.vue'),
          meta: { requiresAuth: true, title: '发布信息' }
        },
        {
          path: 'profile',
          name: 'profile',
          component: () => import('@/views/ProfileView.vue'),
          meta: { requiresAuth: true, title: '个人中心' }
        },
        {
          path: 'messages',
          name: 'messages',
          component: () => import('@/views/MessagesView.vue'),
          meta: { requiresAuth: true, title: '消息中心' }
        }
      ]
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/auth/LoginView.vue'),
      meta: { guestOnly: true, title: '登录' }
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/views/auth/RegisterView.vue'),
      meta: { guestOnly: true, title: '注册' }
    },
    {
      path: '/admin',
      component: AdminLayout,
      meta: { requiresAuth: true, requiresAdmin: true },
      redirect: '/admin/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'admin-dashboard',
          component: () => import('@/views/admin/AdminDashboardView.vue'),
          meta: { requiresAuth: true, requiresAdmin: true, title: '数据概览' }
        },
        {
          path: 'users',
          name: 'admin-users',
          component: () => import('@/views/admin/AdminUsersView.vue'),
          meta: { requiresAuth: true, requiresAdmin: true, title: '用户管理' }
        },
        {
          path: 'lost',
          name: 'admin-lost',
          component: () => import('@/views/admin/AdminLostView.vue'),
          meta: { requiresAuth: true, requiresAdmin: true, title: '失物管理' }
        },
        {
          path: 'found',
          name: 'admin-found',
          component: () => import('@/views/admin/AdminFoundView.vue'),
          meta: { requiresAuth: true, requiresAdmin: true, title: '招领管理' }
        },
        {
          path: 'claims',
          name: 'admin-claims',
          component: () => import('@/views/admin/AdminClaimsView.vue'),
          meta: { requiresAuth: true, requiresAdmin: true, title: '认领管理' }
        },
        {
          path: 'reports',
          name: 'admin-reports',
          component: () => import('@/views/admin/AdminReportsView.vue'),
          meta: { requiresAuth: true, requiresAdmin: true, title: '举报管理' }
        },
        {
          path: 'categories',
          name: 'admin-categories',
          component: () => import('@/views/admin/AdminCategoriesView.vue'),
          meta: { requiresAuth: true, requiresAdmin: true, title: '分类管理' }
        },
        {
          path: 'notices',
          name: 'admin-notices',
          component: () => import('@/views/admin/AdminNoticesView.vue'),
          meta: { requiresAuth: true, requiresAdmin: true, title: '公告管理' }
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('@/views/NotFoundView.vue'),
      meta: { title: '页面不存在' }
    }
  ]
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  await auth.ensureSession()

  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    return {
      name: 'login',
      query: { redirect: to.fullPath }
    }
  }
  if (to.meta.requiresAdmin && !auth.isAdmin) {
    ElMessage.error('你没有访问管理后台的权限')
    return { name: 'home' }
  }
  if (to.meta.guestOnly && auth.isLoggedIn) {
    return { name: 'home' }
  }
  document.title = to.meta.title ? `${to.meta.title} · FindIt` : 'FindIt · 校园智能失物招领平台'
  return true
})

export default router

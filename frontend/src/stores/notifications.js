import { defineStore } from 'pinia'
import { getUnreadCount } from '@/api/notifications'
import { useAuthStore } from '@/stores/auth'

export const useNotificationStore = defineStore('notifications', {
  state: () => ({
    unread: 0,
    loading: false
  }),

  actions: {
    async refreshUnread() {
      const auth = useAuthStore()
      if (!auth.isLoggedIn) {
        this.unread = 0
        return
      }
      this.loading = true
      try {
        const data = await getUnreadCount({ silentError: true })
        this.unread = Number(data?.count || 0)
      } catch {
        // 通知数量获取失败不影响主流程。
      } finally {
        this.loading = false
      }
    },

    setUnread(value) {
      this.unread = Math.max(0, Number(value) || 0)
    },

    reset() {
      this.unread = 0
    }
  }
})

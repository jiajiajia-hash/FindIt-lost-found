import http from '@/utils/http'
import { cleanParams } from './helpers'

export function getNotifications(params = {}) {
  return http.get('/notifications', { params: cleanParams(params) })
}

export function getUnreadCount(config = {}) {
  return http.get('/notifications/unread-count', config)
}

export function markNotificationRead(id) {
  return http.put(`/notifications/${id}/read`)
}

export function markAllNotificationsRead() {
  return http.put('/notifications/read-all')
}

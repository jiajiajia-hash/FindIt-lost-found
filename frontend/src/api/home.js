import http from '@/utils/http'

export function getHomeStats(config = {}) {
  return http.get('/home/stats', config)
}

export function getHomeLatest(config = {}) {
  return http.get('/home/latest', config)
}

export function getCategories(config = {}) {
  return http.get('/categories', config)
}

export function getAnnouncements(limit = 5, config = {}) {
  return http.get('/announcements', { params: { limit }, ...config })
}

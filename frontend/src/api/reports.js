import http from '@/utils/http'

export function createReport(payload) {
  return http.post('/reports', payload)
}

import http from '@/utils/http'

export function loginRequest(payload) {
  return http.post('/auth/login', payload, { silentError: true })
}

export function registerRequest(payload) {
  return http.post('/auth/register', payload, { silentError: true })
}

export function getMe(config = {}) {
  return http.get('/auth/me', config)
}

export function updateProfile(payload) {
  return http.put('/users/me', payload)
}

export function changePassword(payload) {
  return http.put('/users/me/password', payload)
}

export function getMyStats(config = {}) {
  return http.get('/users/me/stats', config)
}

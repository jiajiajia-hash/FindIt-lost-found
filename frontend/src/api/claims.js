import http from '@/utils/http'
import { cleanParams } from './helpers'

export function createClaim(payload) {
  return http.post('/claims', payload)
}

export function getMyClaims(params = {}) {
  return http.get('/claims/my', { params: cleanParams(params) })
}

export function getReceivedClaims(params = {}) {
  return http.get('/claims/received', { params: cleanParams(params) })
}

export function getClaimDetail(id) {
  return http.get(`/claims/${id}`)
}

export function reviewClaim(id, payload) {
  return http.put(`/claims/${id}/review`, payload)
}

export function cancelClaim(id) {
  return http.put(`/claims/${id}/cancel`)
}

export function completeClaim(id) {
  return http.put(`/claims/${id}/complete`)
}

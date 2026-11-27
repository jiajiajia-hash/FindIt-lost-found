import http from '@/utils/http'
import { cleanParams } from './helpers'

export function getDashboard() {
  return http.get('/admin/dashboard')
}

export function getAdminLogs(params = {}) {
  return http.get('/admin/logs', { params: cleanParams(params) })
}

export function getAdminUsers(params = {}) {
  return http.get('/admin/users', { params: cleanParams(params) })
}

export function getAdminUser(id) {
  return http.get(`/admin/users/${id}`)
}

export function updateAdminUserStatus(id, status) {
  return http.put(`/admin/users/${id}/status`, { status })
}

export function getAdminLost(params = {}) {
  return http.get('/admin/lost', { params: cleanParams(params) })
}

export function updateAdminLostStatus(id, status) {
  return http.put(`/admin/lost/${id}/status`, { status })
}

export function deleteAdminLost(id) {
  return http.delete(`/admin/lost/${id}`)
}

export function getAdminFound(params = {}) {
  return http.get('/admin/found', { params: cleanParams(params) })
}

export function updateAdminFoundStatus(id, status) {
  return http.put(`/admin/found/${id}/status`, { status })
}

export function deleteAdminFound(id) {
  return http.delete(`/admin/found/${id}`)
}

export function getAdminClaims(params = {}) {
  return http.get('/admin/claims', { params: cleanParams(params) })
}

export function getAdminClaim(id) {
  return http.get(`/admin/claims/${id}`)
}

export function resolveAdminClaim(id, payload) {
  return http.put(`/admin/claims/${id}/resolve`, payload)
}

export function getAdminReports(params = {}) {
  return http.get('/admin/reports', { params: cleanParams(params) })
}

export function handleAdminReport(id, payload) {
  return http.put(`/admin/reports/${id}/handle`, payload)
}

export function getAdminCategories() {
  return http.get('/admin/categories')
}

export function createAdminCategory(payload) {
  return http.post('/admin/categories', payload)
}

export function updateAdminCategory(id, payload) {
  return http.put(`/admin/categories/${id}`, payload)
}

export function getAdminAnnouncements() {
  return http.get('/admin/announcements')
}

export function createAdminAnnouncement(payload) {
  return http.post('/admin/announcements', payload)
}

export function updateAdminAnnouncement(id, payload) {
  return http.put(`/admin/announcements/${id}`, payload)
}

export function updateAdminAnnouncementStatus(id, status) {
  return http.put(`/admin/announcements/${id}/status`, null, { params: { status } })
}

export function deleteAdminAnnouncement(id) {
  return http.delete(`/admin/announcements/${id}`)
}

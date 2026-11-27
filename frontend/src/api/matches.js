import http from '@/utils/http'
import { cleanParams } from './helpers'

export function getMatches(params = {}) {
  return http.get('/matches', { params: cleanParams(params) })
}

export function getMatchDetail(id) {
  return http.get(`/matches/${id}`)
}

export function getMatchesForItem(type, itemId, config = {}) {
  return http.get(`/matches/item/${type}/${itemId}`, config)
}

export function getMatchConfig() {
  return http.get('/matches/config')
}

export function recalculateMatches() {
  return http.post('/matches/recalculate')
}

import http from '@/utils/http'
import { cleanParams } from './helpers'

export function addFavorite(itemType, itemId) {
  return http.post('/favorites', { itemType, itemId })
}

export function removeFavorite(favoriteId) {
  return http.delete(`/favorites/${favoriteId}`)
}

export function getFavorites(params = {}) {
  return http.get('/favorites', { params: cleanParams(params) })
}

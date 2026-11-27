import http from '@/utils/http'
import { cleanParams } from './helpers'

function pathOf(type) {
  return type === 'FOUND' ? '/found' : '/lost'
}

export function listItems(type, params = {}, config = {}) {
  return http.get(pathOf(type), {
    params: cleanParams(params),
    ...config
  })
}

export function getItem(type, id, config = {}) {
  return http.get(`${pathOf(type)}/${id}`, config)
}

export function createItem(type, payload) {
  return http.post(pathOf(type), payload)
}

export function updateItem(type, id, payload) {
  return http.put(`${pathOf(type)}/${id}`, payload)
}

export function deleteItem(type, id) {
  return http.delete(`${pathOf(type)}/${id}`)
}

export function listMyItems(type, params = {}, config = {}) {
  return http.get(`${pathOf(type)}/my`, {
    params: cleanParams(params),
    ...config
  })
}

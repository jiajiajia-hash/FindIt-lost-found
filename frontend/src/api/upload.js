import http from '@/utils/http'

export function uploadImage(file, onProgress) {
  const formData = new FormData()
  formData.append('file', file)
  return http.post('/upload', formData, {
    timeout: 60000,
    onUploadProgress: (event) => {
      if (onProgress && event.total) {
        onProgress(Math.round((event.loaded * 100) / event.total))
      }
    }
  })
}

export function deleteUpload(id) {
  return http.delete(`/upload/${id}`)
}

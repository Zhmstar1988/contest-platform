import api from './index'

export const authApi = {
  login: (body: { username: string; password: string; role: string }) =>
    api.post('/auth/login', body),
  oauthRedirect: (role: string) => `${import.meta.env.VITE_API_BASE ?? ''}/api/v1/auth/oauth2/xuexinwang?role=${role}`
}

export const projectApi = {
  upload: (contestId: number, file: File, onProgress?: (p: number) => void) => {
    const fd = new FormData()
    fd.append('file', file)
    fd.append('contestId', String(contestId))
    return api.post('/project/upload', fd, {
      headers: { 'Content-Type': 'multipart/form-data' },
      onUploadProgress: e => e.total && onProgress?.(Math.round((e.loaded / e.total) * 100))
    })
  },
  versions: (projectId: number) => api.get(`/project/${projectId}/versions`)
}

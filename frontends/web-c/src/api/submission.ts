import api from './index'

export const submissionApi = {
  create: (body: any) => api.post('/submission/create', body),
  listMine: () => api.get('/submission/mine'),
  detail: (id: number) => api.get(`/submission/detail/${id}`),
  similarityCheck: (id: number) => api.get(`/submission/${id}/similarity`),
  resubmit: (id: number, body: any) => api.post(`/submission/resubmit/${id}`, body)
}

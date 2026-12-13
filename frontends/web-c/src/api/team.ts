import api from './index'

export const teamApi = {
  create: (body: any) => api.post('/team/create', body),
  detail: (id: number) => api.get(`/team/detail/${id}`),
  invite: (body: any) => api.post('/team/invite', body),
  dissolve: (id: number) => api.post(`/team/dissolve/${id}`),
  listByContest: (contestId: number) => api.get('/team/list', { params: { contestId } })
}

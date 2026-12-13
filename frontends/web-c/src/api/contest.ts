import api from './index'

export const contestApi = {
  list: (params?: { category?: string; status?: string; page?: number; size?: number }) =>
    api.get('/contest/list', { params }),
  hot: () => api.get('/contest/hot'),
  detail: (id: number) => api.get(`/contest/detail/${id}`),
  categories: () => api.get('/contest/categories'),
  validateRegistration: (body: any) => api.post('/contest/validate-registration', body)
}

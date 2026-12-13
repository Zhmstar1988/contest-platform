import api from './index'

export const judgeApi = {
  listAssigned: (contestId: number) => api.get('/judge/assigned', { params: { contestId } }),
  submitScore: (body: any) => api.post('/judge/submit-score', body),
  queue: (contestId: number) => api.get('/judge/queue', { params: { contestId } })
}

export const leaderboardApi = {
  get: (contestId: number, trackId?: number, dimension?: string) =>
    api.get('/leaderboard/real-time', { params: { contestId, trackId, dimension } })
}

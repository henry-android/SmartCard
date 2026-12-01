import api from '../axiosConfigs'

export const spacedRepetitionService = {
  getDue: () => api.get('/api/spaced-repetitions/due'),
  getDueCount: () => api.get('/api/spaced-repetitions/due/count'),
  submitReview: (flashcardId, rating) => api.post(`/api/spaced-repetitions/${flashcardId}/review`, { rating }),
}

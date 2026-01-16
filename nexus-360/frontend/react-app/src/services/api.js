import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Request interceptor to add token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

export const authAPI = {
  register: (data) => api.post('/users/register', data),
  login: (data) => api.post('/users/login', data),
}

export const trustScoreAPI = {
  getTrustScore: (msmeId) => api.get(`/trust/${msmeId}`),
  calculateTrustScore: (msmeId) => api.post(`/trust/calculate/${msmeId}`),
}

export const userAPI = {
  getUser: (id) => api.get(`/users/${id}`),
}

export default api

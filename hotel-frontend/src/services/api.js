// src/services/api.js
import axios from 'axios';

const BASE_URL = process.env.REACT_APP_API_URL || '/api/v1';

const api = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

// Attach JWT token to every request
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken');
    if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
  },
  (error) => Promise.reject(error)
);

// Handle 401 — auto refresh
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const original = error.config;
    if (error.response?.status === 401 && !original._retry) {
      original._retry = true;
      try {
        const refresh = localStorage.getItem('refreshToken');
        const res = await axios.post(`${BASE_URL}/auth/refresh`, { refreshToken: refresh });
        const newToken = res.data.data.accessToken;
        localStorage.setItem('accessToken', newToken);
        original.headers.Authorization = `Bearer ${newToken}`;
        return api(original);
      } catch {
        localStorage.clear();
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

// ── Auth ──────────────────────────────────────────────────────────────────────
export const authService = {
  login:    (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
};

// ── Rooms ─────────────────────────────────────────────────────────────────────
export const roomService = {
  searchAvailable: (params) => api.get('/rooms/available', { params }),
  getAll:          ()       => api.get('/rooms'),
  getById:         (id)     => api.get(`/rooms/${id}`),
  create:          (data)   => api.post('/rooms', data),
  update:          (id, d)  => api.put(`/rooms/${id}`, d),
  updateStatus:    (id, s)  => api.patch(`/rooms/${id}/status`, null, { params: { status: s } }),
  delete:          (id)     => api.delete(`/rooms/${id}`),
};

// ── Bookings ──────────────────────────────────────────────────────────────────
export const bookingService = {
  create:   (data) => api.post('/bookings', data),
  myList:   ()     => api.get('/bookings/my'),
  getById:  (id)   => api.get(`/bookings/${id}`),
  cancel:   (id, reason) => api.patch(`/bookings/${id}/cancel`, { reason }),
  checkIn:  (id)   => api.patch(`/bookings/${id}/checkin`),
  checkOut: (id)   => api.patch(`/bookings/${id}/checkout`),
};

// ── Dashboard ─────────────────────────────────────────────────────────────────
export const dashboardService = {
  get: () => api.get('/dashboard'),
};

export default api;

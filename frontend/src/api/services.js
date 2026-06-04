import api from './client'

// Auth
export const authApi = {
  register: (data) => api.post('/auth/register', data),
  login:    (data) => api.post('/auth/login', data),
  logout:   ()     => api.post('/auth/logout'),
  refresh:  (token)=> api.post('/auth/refresh', {}, { headers: { 'X-Refresh-Token': token } })
}

// Stations
export const stationApi = {
  getAll:       ()        => api.get('/stations'),
  getById:      (id)      => api.get(`/stations/${id}`),
  search:       (q)       => api.get(`/stations/search?q=${q}`),
  getByLine:    (lineId)  => api.get(`/stations/line/${lineId}`),
  getInterchanges: ()     => api.get('/stations/interchanges')
}

// Routes
export const routeApi = {
  search: (data) => api.post('/routes/search', data)
}

// User
export const userApi = {
  profile:           ()         => api.get('/user/profile'),
  trips:             (page=0)   => api.get(`/user/trips?page=${page}`),
  favorites:         ()         => api.get('/user/favorites'),
  addFavorite:       (data)     => api.post('/user/favorites', data),
  deleteFavorite:    (id)       => api.delete(`/user/favorites/${id}`),
  notifications:     ()         => api.get('/user/notifications'),
  markRead:          (id)       => api.patch(`/user/notifications/${id}/read`),
  unreadCount:       ()         => api.get('/user/notifications/unread-count')
}

// Admin
export const adminApi = {
  stations:        ()           => api.get('/admin/stations'),
  setDelay:        (id, data)   => api.put(`/admin/stations/${id}/delay`, data),
  toggleStation:   (id)         => api.put(`/admin/stations/${id}/activate`),
  users:           ()           => api.get('/admin/users'),
  toggleUser:      (id)         => api.patch(`/admin/users/${id}/toggle`),
  broadcast:       (data)       => api.post('/admin/broadcast', data),
  analytics:       ()           => api.get('/admin/analytics'),
  topRoutes:       ()           => api.get('/admin/analytics/top-routes'),
  tripsByHour:     ()           => api.get('/admin/analytics/trips-by-hour'),
  logs:            ()           => api.get('/admin/logs')
}

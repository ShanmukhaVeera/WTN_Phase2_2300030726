import api from './client';

export const authApi = {
  register: (payload) => api.post('/api/auth/register', payload).then((r) => r.data),
  login: (payload) => api.post('/api/auth/login', payload).then((r) => r.data),
  me: () => api.get('/api/auth/me').then((r) => r.data),
  validate: (token) => api.get('/api/auth/validate', { params: { token } }).then((r) => r.data),
  adminListUsers: () => api.get('/api/auth/admin/users').then((r) => r.data),
  adminUpdateStatus: (id, active) =>
    api.patch(`/api/auth/admin/users/${id}/status`, { active }).then((r) => r.data),
};

export const userApi = {
  me: () => api.get('/api/users/me').then((r) => r.data),
  updateMe: (payload) => api.put('/api/users/me', payload).then((r) => r.data),
  agents: () => api.get('/api/users/agents').then((r) => r.data),
  getById: (authUserId) => api.get(`/api/users/${authUserId}`).then((r) => r.data),
  listAll: (role) => api.get('/api/users', { params: role ? { role } : {} }).then((r) => r.data),
  stats: () => api.get('/api/users/stats').then((r) => r.data),
  verify: (authUserId, value) => api.patch(`/api/users/${authUserId}/verify`, { value }).then((r) => r.data),
  setStatus: (authUserId, value) => api.patch(`/api/users/${authUserId}/status`, { value }).then((r) => r.data),
};

export const propertyApi = {
  listAll: () => api.get('/api/properties').then((r) => r.data),
  featured: () => api.get('/api/properties/featured').then((r) => r.data),
  mine: () => api.get('/api/properties/mine').then((r) => r.data),
  getById: (id) => api.get(`/api/properties/${id}`).then((r) => r.data),
  create: (payload) => api.post('/api/properties', payload).then((r) => r.data),
  update: (id, payload) => api.put(`/api/properties/${id}`, payload).then((r) => r.data),
  updateStatus: (id, status) => api.patch(`/api/properties/${id}/status`, { status }).then((r) => r.data),
  remove: (id) => api.delete(`/api/properties/${id}`),
  uploadImages: (id, files) => {
    const formData = new FormData();
    Array.from(files).forEach((file) => formData.append('files', file));
    return api
      .post(`/api/properties/${id}/images`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      .then((r) => r.data);
  },
  deleteImage: (propertyId, imageId) => api.delete(`/api/properties/${propertyId}/images/${imageId}`),
  adminStats: () => api.get('/api/properties/admin/stats').then((r) => r.data),
  adminVerify: (id, value) => api.patch(`/api/properties/admin/${id}/verify`, { value }).then((r) => r.data),
  adminFeatured: (id, value) => api.patch(`/api/properties/admin/${id}/featured`, { value }).then((r) => r.data),
  adminReindex: () => api.post('/api/properties/admin/reindex').then((r) => r.data),
};

export const transactionApi = {
  create: (payload) => api.post('/api/transactions', payload).then((r) => r.data),
  mine: () => api.get('/api/transactions/mine').then((r) => r.data),
  listAll: () => api.get('/api/transactions').then((r) => r.data),
  updateStatus: (id, payload) => api.patch(`/api/transactions/${id}/status`, payload).then((r) => r.data),
};

export const searchApi = {
  search: (params) => {
    const cleaned = Object.fromEntries(
      Object.entries(params).filter(([, v]) => v !== '' && v !== null && v !== undefined)
    );
    return api.get('/api/search', { params: cleaned }).then((r) => r.data);
  },
  cities: () => api.get('/api/search/cities').then((r) => r.data),
  sync: () => api.post('/api/search/sync').then((r) => r.data),
};

export const enquiryApi = {
  create: (payload) => api.post('/api/enquiries', payload).then((r) => r.data),
  mine: () => api.get('/api/enquiries/mine').then((r) => r.data),
  listAll: () => api.get('/api/enquiries').then((r) => r.data),
  stats: () => api.get('/api/enquiries/stats').then((r) => r.data),
  respond: (id, payload) => api.patch(`/api/enquiries/${id}/respond`, payload).then((r) => r.data),
  close: (id) => api.patch(`/api/enquiries/${id}/close`).then((r) => r.data),
};

export const visitApi = {
  schedule: (payload) => api.post('/api/visits', payload).then((r) => r.data),
  mine: () => api.get('/api/visits/mine').then((r) => r.data),
  listAll: () => api.get('/api/visits').then((r) => r.data),
  stats: () => api.get('/api/visits/stats').then((r) => r.data),
  updateStatus: (id, payload) => api.patch(`/api/visits/${id}/status`, payload).then((r) => r.data),
};

export const notificationApi = {
  mine: () => api.get('/api/notifications/mine').then((r) => r.data),
  unreadCount: () => api.get('/api/notifications/unread-count').then((r) => r.data),
  markRead: (id) => api.patch(`/api/notifications/${id}/read`).then((r) => r.data),
  markAllRead: () => api.patch('/api/notifications/read-all').then((r) => r.data),
  adminAll: () => api.get('/api/notifications/admin/all').then((r) => r.data),
};

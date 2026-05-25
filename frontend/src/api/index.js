import http from './http'
import axios from 'axios'

export const authApi = {
  login: (payload) => http.post('/auth/login', payload),
  register: (payload) => http.post('/auth/register', payload),
  me: () => http.get('/auth/me'),
  balanceLedgers: () => http.get('/auth/balance-ledgers'),
  updateProfile: (payload) => http.put('/auth/profile', payload),
  changePassword: (payload) => http.put('/auth/password', payload)
}

export const publicApi = {
  home: () => http.get('/public/home'),
  assets: (params) => http.get('/assets', { params }),
  assetDetail: (id) => http.get(`/assets/${id}`),
  categories: () => http.get('/categories'),
  licenses: () => http.get('/licenses')
}

export const cartApi = {
  list: () => http.get('/cart'),
  add: (payload) => http.post('/cart', payload),
  update: (payload) => http.put('/cart', payload),
  remove: (id) => http.delete(`/cart/${id}`)
}

export const orderApi = {
  create: (payload = {}) => http.post('/orders', payload),
  list: () => http.get('/orders'),
  purchases: () => http.get('/orders/purchases'),
  pay: (id) => http.post(`/orders/${id}/pay`),
  downloads: () => http.get('/orders/downloads'),
  requestRefund: (payload) => http.post('/orders/refund', payload)
}

export const sellerApi = {
  list: () => http.get('/seller/assets'),
  salesRecords: () => http.get('/seller/sales-records'),
  detail: (id) => http.get(`/seller/assets/${id}`),
  create: (payload) => http.post('/seller/assets', payload),
  update: (id, payload) => http.put(`/seller/assets/${id}`, payload)
}

export const adminApi = {
  users: () => http.get('/admin/users'),
  userBalanceLedgers: (userId) => http.get(`/admin/users/${userId}/balance-ledgers`),
  assets: () => http.get('/admin/assets'),
  assetDetail: (assetId) => http.get(`/admin/assets/${assetId}`),
  toggleUser: (userId, enabled) => http.put(`/admin/users/${userId}/enabled`, null, { params: { enabled } }),
  deleteUser: (userId) => http.delete(`/admin/users/${userId}`),
  reviewAsset: (assetId, payload) => http.post(`/admin/assets/${assetId}/review`, payload),
  toggleAssetStatus: (assetId, listed) => http.put(`/admin/assets/${assetId}/status`, null, { params: { listed } }),
  deleteAsset: (assetId) => http.delete(`/admin/assets/${assetId}`),
  orders: () => http.get('/admin/orders'),
  reviewRefund: (payload) => http.post('/admin/refunds/review', payload),
  notices: () => http.get('/admin/notices'),
  createNotice: (payload) => http.post('/admin/notices', payload),
  updateNotice: (id, payload) => http.put(`/admin/notices/${id}`, payload),
  stats: () => http.get('/admin/stats')
}

export const fileApi = {
  upload(file) {
    const formData = new FormData()
    formData.append('file', file)
    return http.post('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

export const downloadApi = {
  async asset(assetId) {
    const token = localStorage.getItem('asset-hub-token')
    const response = await axios.get(`/api/orders/download/${assetId}`, {
      responseType: 'blob',
      headers: token ? { Authorization: `Bearer ${token}` } : {}
    })
    return response
  }
}

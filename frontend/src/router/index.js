import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/HomeView.vue') },
  { path: '/assets', name: 'assets', component: () => import('../views/AssetListView.vue') },
  { path: '/assets/:id', name: 'asset-detail', component: () => import('../views/AssetDetailView.vue') },
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue'), meta: { guestOnly: true } },
  { path: '/register', name: 'register', component: () => import('../views/RegisterView.vue'), meta: { guestOnly: true } },
  { path: '/cart', name: 'cart', component: () => import('../views/CartView.vue'), meta: { auth: true } },
  { path: '/purchases', name: 'purchases', component: () => import('../views/PurchaseRecordsView.vue'), meta: { auth: true } },
  { path: '/orders', name: 'orders', component: () => import('../views/OrdersView.vue'), meta: { auth: true } },
  { path: '/downloads', name: 'downloads', component: () => import('../views/DownloadsView.vue'), meta: { auth: true } },
  { path: '/profile', name: 'profile', component: () => import('../views/ProfileView.vue'), meta: { auth: true } },
  { path: '/seller/assets', name: 'seller-assets', component: () => import('../views/SellerAssetsView.vue'), meta: { auth: true, artist: true } },
  { path: '/seller/sales', name: 'seller-sales', component: () => import('../views/SalesRecordsView.vue'), meta: { auth: true, artist: true } },
  { path: '/seller/assets/new', name: 'seller-new-asset', component: () => import('../views/AssetEditorView.vue'), meta: { auth: true, artist: true } },
  { path: '/seller/assets/:id/edit', name: 'seller-edit-asset', component: () => import('../views/AssetEditorView.vue'), meta: { auth: true, artist: true } },
  {
    path: '/admin',
    component: () => import('../views/admin/AdminLayoutView.vue'),
    meta: { auth: true, admin: true },
    children: [
      { path: '', name: 'admin-dashboard', component: () => import('../views/admin/AdminDashboardView.vue') },
      { path: 'users', name: 'admin-users', component: () => import('../views/admin/AdminUsersView.vue') },
      { path: 'assets', name: 'admin-assets', component: () => import('../views/admin/AdminAssetsView.vue') },
      { path: 'orders', name: 'admin-orders', component: () => import('../views/admin/AdminOrdersView.vue') },
      { path: 'notices', name: 'admin-notices', component: () => import('../views/admin/AdminNoticesView.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach(async (to) => {
  const authStore = useAuthStore()
  if (authStore.token && !authStore.user) {
    await authStore.fetchMe()
  }
  if (to.meta.auth && !authStore.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.guestOnly && authStore.isLoggedIn) {
    return { name: 'home' }
  }
  if (to.meta.admin && !authStore.isAdmin) {
    return { name: 'home' }
  }
  if (to.meta.artist && !(authStore.isArtist || authStore.isAdmin)) {
    return { name: 'home' }
  }
  return true
})

export default router

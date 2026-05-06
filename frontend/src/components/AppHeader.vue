<template>
  <header class="floating-header">
    <div class="header-row">
      <RouterLink class="brand" to="/">
        <span class="brand-mark">AH</span>
        <div>
          <div>独立游戏素材交易系统</div>
          <small style="color: var(--color-muted)">精选创作资源与授权交易</small>
        </div>
      </RouterLink>
      <nav class="nav-links">
        <RouterLink class="nav-link" to="/">首页</RouterLink>
        <RouterLink class="nav-link" to="/assets">素材市场</RouterLink>
        <RouterLink class="nav-link" to="/cart">购物车</RouterLink>
        <RouterLink class="nav-link" to="/orders">订单中心</RouterLink>
        <RouterLink v-if="authStore.isArtist" class="nav-link" to="/seller/assets">画师中心</RouterLink>
        <RouterLink v-if="authStore.isAdmin" class="nav-link" to="/admin">后台管理</RouterLink>
      </nav>
      <div class="nav-links">
        <el-badge :value="unreadCount" :hidden="!unreadCount">
          <el-button round @click="drawerVisible = true">通知</el-button>
        </el-badge>
        <RouterLink v-if="authStore.isLoggedIn" class="nav-link" to="/profile">{{ authStore.user?.displayName || '个人中心' }}</RouterLink>
        <RouterLink v-if="!authStore.isLoggedIn" class="nav-link" to="/login">登录</RouterLink>
        <RouterLink v-if="!authStore.isLoggedIn" class="nav-link" to="/register">注册</RouterLink>
        <el-button v-if="authStore.isLoggedIn" round @click="logout">退出</el-button>
      </div>
    </div>
  </header>

  <el-drawer v-model="drawerVisible" title="站内通知" size="420px" @open="loadNotifications">
    <div v-if="notifications.length" style="display: grid; gap: 12px">
      <div v-for="item in notifications" :key="item.id" class="section-card" style="padding: 16px">
        <strong>{{ item.title }}</strong>
        <p style="margin: 10px 0; color: var(--color-muted)">{{ item.content }}</p>
        <small style="color: var(--color-muted)">{{ formatDate(item.createdAt) }}</small>
      </div>
    </div>
    <el-empty v-else description="暂无通知" />
  </el-drawer>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { notificationApi } from '../api'

const authStore = useAuthStore()
const router = useRouter()
const drawerVisible = ref(false)
const notifications = ref([])
const unreadCount = ref(0)

const formatDate = (value) => dayjs(value).format('YYYY-MM-DD HH:mm')

const loadNotifications = async () => {
  if (!authStore.isLoggedIn) return
  notifications.value = await notificationApi.list()
  await notificationApi.markAllRead()
  notifications.value = notifications.value.map(item => ({ ...item, read: true }))
  unreadCount.value = 0
}

const refreshUnreadCount = async () => {
  if (!authStore.isLoggedIn) return
  const unread = await notificationApi.unreadCount()
  unreadCount.value = unread.unreadCount
}

const logout = () => {
  authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}

onMounted(async () => {
  if (authStore.isLoggedIn) {
    await refreshUnreadCount()
  }
})
</script>

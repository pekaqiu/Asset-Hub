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
        <RouterLink class="nav-link" to="/purchases">购买记录</RouterLink>
        <RouterLink class="nav-link" to="/downloads">下载中心</RouterLink>
        <RouterLink v-if="authStore.isArtist" class="nav-link" to="/seller/assets">画师中心</RouterLink>
        <RouterLink v-if="authStore.isArtist" class="nav-link" to="/seller/sales">出售记录</RouterLink>
        <RouterLink v-if="authStore.isAdmin" class="nav-link" to="/admin">后台管理</RouterLink>
      </nav>
      <div class="nav-links">
        <RouterLink v-if="authStore.isLoggedIn" class="nav-link" to="/profile">
          {{ authStore.user?.displayName || '个人中心' }}
        </RouterLink>
        <RouterLink v-if="!authStore.isLoggedIn" class="nav-link" to="/login">登录</RouterLink>
        <RouterLink v-if="!authStore.isLoggedIn" class="nav-link" to="/register">注册</RouterLink>
        <el-button v-if="authStore.isLoggedIn" round @click="logout">退出</el-button>
      </div>
    </div>
  </header>
</template>

<script setup>
import { useRouter, RouterLink } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()
const router = useRouter()

const logout = () => {
  authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

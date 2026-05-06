<template>
  <main class="page-shell" style="padding: 60px 0">
    <div class="section-card form-card" style="max-width: 480px; margin: 0 auto">
      <h1 style="margin: 0 0 10px">登录系统</h1>
      <p class="page-subtitle">可使用默认账号登录后台、画师中心或用户端。</p>
      <el-form :model="form" label-position="top" style="margin-top: 18px" @submit.prevent="submit">
        <el-form-item label="用户名">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-button type="primary" size="large" round style="width: 100%" @click="submit">立即登录</el-button>
      </el-form>
      <div style="margin-top: 18px; color: var(--color-muted)">
        还没有账号？<RouterLink to="/register" style="color: var(--color-primary)">去注册</RouterLink>
      </div>
    </div>
  </main>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter, useRoute, RouterLink } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()
const router = useRouter()
const route = useRoute()
const form = reactive({ username: 'player', password: '123456' })

const submit = async () => {
  await authStore.login(form)
  ElMessage.success('登录成功')
  router.push(route.query.redirect || '/')
}
</script>

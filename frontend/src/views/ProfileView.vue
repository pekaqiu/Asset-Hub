<template>
  <AppHeader />
  <main class="page-shell" style="padding: 18px 0 60px">
    <div class="split-layout">
      <section class="section-card form-card">
        <h1 style="margin: 0">个人信息</h1>
        <p class="page-subtitle">可维护账户资料，余额用于站内支付与订单流转。</p>
        <el-form :model="profile" label-position="top" style="margin-top: 18px">
          <el-form-item label="昵称"><el-input v-model="profile.displayName" /></el-form-item>
          <el-form-item label="真实姓名"><el-input v-model="profile.realName" /></el-form-item>
          <el-form-item label="手机号"><el-input v-model="profile.phone" /></el-form-item>
          <el-form-item label="简介"><el-input v-model="profile.bio" type="textarea" :rows="4" /></el-form-item>
          <el-button type="primary" round @click="saveProfile">保存资料</el-button>
        </el-form>
      </section>

      <section class="section-card form-card">
        <h2 style="margin: 0">账户概览</h2>
        <div class="stats-grid" style="margin-top: 18px">
          <div class="surface-card stat-card">
            <div style="color: var(--color-muted)">用户名</div>
            <div class="stat-value" style="font-size: 22px">{{ profile.username }}</div>
          </div>
          <div class="surface-card stat-card">
            <div style="color: var(--color-muted)">角色</div>
            <div class="stat-value" style="font-size: 22px">{{ profile.role }}</div>
          </div>
          <div class="surface-card stat-card">
            <div style="color: var(--color-muted)">余额</div>
            <div class="stat-value">¥{{ profile.balance || 0 }}</div>
          </div>
        </div>
        <el-divider />
        <h3>修改密码</h3>
        <el-form :model="passwordForm" label-position="top">
          <el-form-item label="旧密码"><el-input v-model="passwordForm.oldPassword" type="password" show-password /></el-form-item>
          <el-form-item label="新密码"><el-input v-model="passwordForm.newPassword" type="password" show-password /></el-form-item>
          <el-button round @click="changePassword">更新密码</el-button>
        </el-form>
      </section>
    </div>
  </main>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import AppHeader from '../components/AppHeader.vue'
import { authApi } from '../api'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()
const profile = reactive({})
const passwordForm = reactive({ oldPassword: '', newPassword: '' })

const loadProfile = async () => {
  Object.assign(profile, await authApi.me())
}

const saveProfile = async () => {
  const data = await authApi.updateProfile(profile)
  Object.assign(profile, data)
  await authStore.fetchMe()
  ElMessage.success('资料保存成功')
}

const changePassword = async () => {
  await authApi.changePassword(passwordForm)
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  ElMessage.success('密码修改成功')
}

onMounted(loadProfile)
</script>

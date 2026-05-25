<template>
  <AppHeader />
  <main class="page-shell" style="padding: 18px 0 60px">
    <div class="split-layout">
      <section class="section-card form-card">
        <h1 style="margin: 0">个人信息</h1>
        <p class="page-subtitle">可维护账户资料，余额可用于站内支付与退款返还。</p>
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
            <div class="stat-value">￥{{ profile.balance || 0 }}</div>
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

    <section class="section-card" style="padding: 24px; margin-top: 24px">
      <div style="display: flex; justify-content: space-between; align-items: center; gap: 12px; flex-wrap: wrap">
        <div>
          <h2 style="margin: 0">余额明细</h2>
          <p class="page-subtitle" style="margin: 8px 0 0">用户、画师和管理员登录自己的账号后都可以看到余额变动记录。</p>
        </div>
        <el-button round @click="loadBalanceLedgers">刷新</el-button>
      </div>
      <el-table :data="balanceLedgers" style="margin-top: 18px">
        <el-table-column prop="changeType" label="类型" width="160" />
        <el-table-column label="变动金额" width="140">
          <template #default="{ row }">
            <span :style="{ color: row.amount >= 0 ? '#1f8f5f' : '#c2410c' }">
              {{ row.amount >= 0 ? '+' : '' }}{{ row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="balanceAfter" label="变动后余额" width="140" />
        <el-table-column prop="orderNo" label="关联订单号" min-width="180" />
        <el-table-column prop="remark" label="备注" min-width="180" />
        <el-table-column label="时间" width="180">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!balanceLedgers.length" description="暂无余额变动记录" style="margin-top: 16px" />
    </section>
  </main>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import AppHeader from '../components/AppHeader.vue'
import { authApi } from '../api'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()
const profile = reactive({})
const passwordForm = reactive({ oldPassword: '', newPassword: '' })
const balanceLedgers = ref([])

const formatDate = (value) => (value ? dayjs(value).format('YYYY-MM-DD HH:mm') : '-')

const loadProfile = async () => {
  Object.assign(profile, await authApi.me())
}

const loadBalanceLedgers = async () => {
  balanceLedgers.value = await authApi.balanceLedgers()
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

onMounted(async () => {
  await Promise.all([loadProfile(), loadBalanceLedgers()])
})
</script>

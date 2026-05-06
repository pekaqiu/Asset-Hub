<template>
  <main class="page-shell" style="padding: 60px 0">
    <div class="section-card form-card" style="max-width: 560px; margin: 0 auto">
      <h1 style="margin: 0 0 10px">注册账号</h1>
      <p class="page-subtitle">支持注册普通用户或画师账号，满足素材购买与上传需求。</p>
      <el-form :model="form" label-position="top" style="margin-top: 18px" @submit.prevent="submit">
        <el-form-item label="用户名">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.displayName" />
        </el-form-item>
        <el-form-item label="注册角色">
          <el-radio-group v-model="form.role">
            <el-radio value="USER">普通用户</el-radio>
            <el-radio value="ARTIST">画师</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-button type="primary" size="large" round style="width: 100%" @click="submit">完成注册</el-button>
      </el-form>
    </div>
  </main>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()
const router = useRouter()
const form = reactive({
  username: '',
  email: '',
  displayName: '',
  role: 'USER',
  password: ''
})

const submit = async () => {
  await authStore.register(form)
  ElMessage.success('注册成功')
  router.push('/')
}
</script>

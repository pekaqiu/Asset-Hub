<template>
  <div class="split-layout">
    <section class="section-card form-card">
      <h2 style="margin-top: 0">{{ editingId ? '编辑公告' : '发布公告' }}</h2>
      <el-form :model="form" label-position="top" style="margin-top: 16px">
        <el-form-item label="公告标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="公告内容"><el-input v-model="form.content" type="textarea" :rows="5" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="已归档" value="ARCHIVED" />
          </el-select>
        </el-form-item>
        <el-button type="primary" round @click="submitNotice">保存公告</el-button>
      </el-form>
    </section>

    <section class="section-card" style="padding: 24px">
      <h2 style="margin-top: 0">公告列表</h2>
      <div style="display: grid; gap: 12px; margin-top: 16px">
        <div v-for="notice in notices" :key="notice.id" class="surface-card" style="padding: 18px; border-radius: 18px">
          <div style="display: flex; justify-content: space-between; gap: 12px; align-items: start">
            <div>
              <strong>{{ notice.title }}</strong>
              <p style="margin: 8px 0 0; color: var(--color-muted)">{{ notice.content }}</p>
            </div>
            <div style="display: flex; gap: 8px; align-items: center">
              <el-tag>{{ notice.status }}</el-tag>
              <el-button link type="primary" @click="editNotice(notice)">编辑</el-button>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '../../api'

const notices = ref([])
const editingId = ref(null)
const form = reactive({
  title: '',
  content: '',
  status: 'PUBLISHED'
})

const loadData = async () => {
  notices.value = await adminApi.notices()
}

const editNotice = (notice) => {
  editingId.value = notice.id
  form.title = notice.title
  form.content = notice.content
  form.status = notice.status
}

const submitNotice = async () => {
  if (editingId.value) {
    await adminApi.updateNotice(editingId.value, form)
  } else {
    await adminApi.createNotice(form)
  }
  ElMessage.success('公告保存成功')
  editingId.value = null
  form.title = ''
  form.content = ''
  form.status = 'PUBLISHED'
  await loadData()
}

onMounted(loadData)
</script>

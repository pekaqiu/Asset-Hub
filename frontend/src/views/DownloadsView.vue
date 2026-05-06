<template>
  <AppHeader />
  <main class="page-shell" style="padding: 18px 0 60px">
    <section class="section-card" style="padding: 24px">
      <h1 style="margin: 0">下载中心</h1>
      <p class="page-subtitle">只有已支付订单可以下载，系统会记录下载权限与下载记录。</p>
      <el-table :data="items" style="margin-top: 18px">
        <el-table-column label="素材">
          <template #default="{ row }">
            <div style="display: flex; gap: 12px; align-items: center">
              <img :src="row.coverImage" :alt="row.title" style="width: 88px; height: 56px; object-fit: cover; border-radius: 12px" />
              <div>
                <strong>{{ row.title }}</strong>
                <div style="color: var(--color-muted)">数量：{{ row.quantity }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="成交单价" width="120" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" round @click="download(row.assetId)">下载素材</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!items.length" description="暂无可下载素材" style="margin-top: 16px" />
    </section>
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import AppHeader from '../components/AppHeader.vue'
import { downloadApi, orderApi } from '../api'

const items = ref([])

const loadData = async () => {
  items.value = await orderApi.downloads()
}

const download = async (assetId) => {
  const response = await downloadApi.asset(assetId)
  const blobUrl = window.URL.createObjectURL(new Blob([response.data]))
  const link = document.createElement('a')
  const disposition = response.headers['content-disposition'] || ''
  const matched = disposition.match(/filename="(.+)"/)
  link.href = blobUrl
  link.download = matched?.[1] || `asset-${assetId}.bin`
  document.body.appendChild(link)
  link.click()
  link.remove()
  window.URL.revokeObjectURL(blobUrl)
  ElMessage.success('下载开始')
}

onMounted(loadData)
</script>

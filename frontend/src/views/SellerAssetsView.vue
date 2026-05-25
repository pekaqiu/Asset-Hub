<template>
  <AppHeader />
  <main class="page-shell" style="padding: 18px 0 60px">
    <section class="section-card" style="padding: 24px">
      <div style="display: flex; justify-content: space-between; align-items: center; gap: 16px; flex-wrap: wrap">
        <div>
          <h1 style="margin: 0">画师中心</h1>
          <p class="page-subtitle">上传原创素材、查看审核状态，并通过出售记录查看实际成交情况。</p>
        </div>
        <div style="display: flex; gap: 12px; flex-wrap: wrap">
          <el-button round @click="$router.push('/seller/sales')">查看出售记录</el-button>
          <el-button type="primary" round @click="$router.push('/seller/assets/new')">上传新素材</el-button>
        </div>
      </div>
      <el-table :data="assets" style="margin-top: 18px">
        <el-table-column prop="title" label="素材标题" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="licenseName" label="授权" width="120" />
        <el-table-column prop="status" label="状态" width="140" />
        <el-table-column prop="soldCount" label="已售" width="100" />
        <el-table-column prop="price" label="价格" width="100" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/seller/assets/${row.id}/edit`)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import AppHeader from '../components/AppHeader.vue'
import { sellerApi } from '../api'

const assets = ref([])

onMounted(async () => {
  assets.value = await sellerApi.list()
})
</script>

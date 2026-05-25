<template>
  <AppHeader />
  <main class="page-shell" style="padding: 18px 0 60px">
    <section class="section-card" style="padding: 24px">
      <h1 style="margin: 0">购买记录</h1>
      <p class="page-subtitle">这里仅展示已支付成功的购买记录，下载请前往下载中心统一处理。</p>
      <el-table :data="records" style="margin-top: 18px">
        <el-table-column label="素材">
          <template #default="{ row }">
            <div style="display: flex; gap: 12px; align-items: center">
              <img :src="row.coverImage" :alt="row.title" style="width: 88px; height: 56px; object-fit: cover; border-radius: 12px" />
              <div>
                <strong>{{ row.title }}</strong>
                <div style="color: var(--color-muted)">订单号：{{ row.orderNo }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="90" />
        <el-table-column prop="unitPrice" label="成交单价" width="120" />
        <el-table-column prop="totalAmount" label="成交总额" width="120" />
        <el-table-column prop="refundStatus" label="退款状态" width="120" />
        <el-table-column label="购买时间" width="180">
          <template #default="{ row }">{{ formatDate(row.paidAt) }}</template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!records.length" description="暂无购买记录" style="margin-top: 16px" />
    </section>
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import dayjs from 'dayjs'
import AppHeader from '../components/AppHeader.vue'
import { orderApi } from '../api'

const records = ref([])

const formatDate = (value) => dayjs(value).format('YYYY-MM-DD HH:mm')

const loadRecords = async () => {
  records.value = await orderApi.purchases()
}

onMounted(loadRecords)
</script>

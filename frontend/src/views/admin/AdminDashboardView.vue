<template>
  <div>
    <div class="stats-grid">
      <div class="section-card stat-card" v-for="item in statCards" :key="item.label">
        <div style="color: var(--color-muted)">{{ item.label }}</div>
        <div class="stat-value">{{ item.value }}</div>
      </div>
    </div>
    <div class="split-layout" style="margin-top: 22px">
      <div class="section-card" style="padding: 24px">
        <h3 style="margin-top: 0">管理端说明</h3>
        <ul style="line-height: 1.9; color: var(--color-muted)">
          <li>数据概览展示用户数、素材数、订单数、销售额和待审核数。</li>
          <li>后台聚焦审核、订单、公告与基础统计，信息结构清晰直观。</li>
          <li>与前台共用蓝橙主题，但布局更偏卡片化管理风格。</li>
        </ul>
      </div>
      <div class="section-card" style="padding: 24px">
        <h3 style="margin-top: 0">最新公告</h3>
        <div style="display: grid; gap: 12px">
          <div v-for="notice in stats.latestNotices || []" :key="notice.id" class="surface-card" style="padding: 16px; border-radius: 18px">
            <strong>{{ notice.title }}</strong>
            <p style="margin: 8px 0 0; color: var(--color-muted)">{{ notice.content }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from 'vue'
import { adminApi } from '../../api'

const stats = reactive({})

const statCards = computed(() => [
  { label: '用户总数', value: stats.userCount || 0 },
  { label: '素材总数', value: stats.assetCount || 0 },
  { label: '待审核素材', value: stats.pendingReviewCount || 0 },
  { label: '订单总数', value: stats.orderCount || 0 },
  { label: '销售总额', value: `¥${stats.salesAmount || 0}` }
])

onMounted(async () => {
  Object.assign(stats, await adminApi.stats())
})
</script>

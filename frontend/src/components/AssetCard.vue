<template>
  <div class="asset-card section-card">
    <img class="asset-cover" :src="asset.coverImage" :alt="asset.title" />
    <div class="asset-body">
      <div class="asset-meta">
        <span class="tag-chip">{{ asset.categoryName }}</span>
        <span>{{ asset.sellerName }}</span>
      </div>
      <h3 style="margin: 14px 0 10px; font-size: 20px">{{ asset.title }}</h3>
      <p style="margin: 0 0 16px; color: var(--color-muted); min-height: 44px">{{ asset.description }}</p>
      <div class="asset-meta">
        <span>{{ asset.licenseName }}</span>
        <span>{{ asset.engineTags || '通用资源' }}</span>
      </div>
      <div class="asset-meta" style="margin-top: 10px">
        <span>已售 {{ asset.soldCount ?? 0 }}</span>
      </div>
      <div style="display: flex; justify-content: space-between; align-items: center; margin-top: 18px">
        <div class="asset-price">¥{{ asset.price }}</div>
        <el-button type="primary" round @click="$router.push(`/assets/${asset.id}`)">查看详情</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  asset: {
    type: Object,
    required: true
  }
})
</script>

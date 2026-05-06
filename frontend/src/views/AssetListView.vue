<template>
  <AppHeader />
  <main class="page-shell" style="padding: 18px 0 60px">
    <section class="section-card" style="padding: 24px">
      <h1 class="page-title" style="font-size: 36px">素材市场</h1>
      <p class="page-subtitle">按分类、授权与素材类型筛选，快速定位符合项目需求的资源。</p>

      <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 14px; margin-top: 22px">
        <el-input v-model="filters.keyword" placeholder="搜索关键词" />
        <el-select v-model="filters.categoryId" placeholder="选择分类" clearable>
          <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
        <el-select v-model="filters.licenseTypeId" placeholder="授权类型" clearable>
          <el-option v-for="item in licenses" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
        <el-select v-model="filters.assetType" placeholder="素材类型" clearable>
          <el-option label="2D贴图" value="TEXTURE_2D" />
          <el-option label="3D模型" value="MODEL_3D" />
          <el-option label="图标UI" value="ICON_UI" />
          <el-option label="场景素材" value="SCENE" />
          <el-option label="角色素材" value="CHARACTER" />
        </el-select>
      </div>
      <div style="display: flex; gap: 12px; margin-top: 16px">
        <el-button type="primary" round @click="loadAssets">应用筛选</el-button>
        <el-button round @click="resetFilters">重置</el-button>
      </div>
    </section>

    <section style="margin-top: 26px">
      <div class="grid-cards assets">
        <AssetCard v-for="asset in assets" :key="asset.id" :asset="asset" />
      </div>
      <el-empty v-if="!assets.length" description="暂无符合条件的素材" style="margin-top: 28px" />
    </section>
  </main>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import AppHeader from '../components/AppHeader.vue'
import AssetCard from '../components/AssetCard.vue'
import { publicApi } from '../api'

const route = useRoute()
const assets = ref([])
const categories = ref([])
const licenses = ref([])
const filters = reactive({
  keyword: route.query.keyword || '',
  categoryId: route.query.categoryId ? Number(route.query.categoryId) : undefined,
  licenseTypeId: undefined,
  assetType: undefined
})

const loadAssets = async () => {
  assets.value = await publicApi.assets(filters)
}

const resetFilters = async () => {
  filters.keyword = ''
  filters.categoryId = undefined
  filters.licenseTypeId = undefined
  filters.assetType = undefined
  await loadAssets()
}

onMounted(async () => {
  categories.value = await publicApi.categories()
  licenses.value = await publicApi.licenses()
  await loadAssets()
})
</script>

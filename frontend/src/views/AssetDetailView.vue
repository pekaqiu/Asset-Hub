<template>
  <AppHeader />
  <main v-if="asset" class="page-shell" style="padding: 18px 0 60px">
    <section class="split-layout">
      <div class="section-card" style="padding: 24px">
        <img
          :src="asset.coverImage"
          :alt="asset.title"
          style="width: 100%; border-radius: 22px; aspect-ratio: 16/10; object-fit: cover"
        />
        <div
          v-if="asset.previewImages?.length"
          style="display: grid; grid-template-columns: repeat(auto-fit, minmax(120px, 1fr)); gap: 12px; margin-top: 16px"
        >
          <img
            v-for="(item, index) in asset.previewImages"
            :key="index"
            :src="item"
            :alt="`${asset.title} 预览图 ${index + 1}`"
            style="border-radius: 16px; aspect-ratio: 1/1; object-fit: cover"
          />
        </div>
      </div>
      <div class="section-card" style="padding: 24px">
        <span class="tag-chip">{{ asset.categoryName }}</span>
        <h1 style="margin: 18px 0 12px; font-size: 34px">{{ asset.title }}</h1>
        <p class="page-subtitle" style="margin: 0">{{ asset.description }}</p>
        <div style="display: flex; gap: 10px; flex-wrap: wrap; margin-top: 18px">
          <span class="tag-chip">{{ asset.licenseName }}</span>
          <span class="tag-chip">{{ asset.assetType }}</span>
          <span class="tag-chip">{{ asset.engineTags || '通用素材' }}</span>
        </div>
        <div
          v-if="asset.licenseName === '买断授权'"
          class="section-card"
          style="margin-top: 18px; padding: 14px 16px; background: rgba(255, 180, 60, 0.12)"
        >
          买断授权素材一旦成交，会立即在商城中自动下架。
        </div>
        <div class="asset-price" style="margin-top: 22px">￥{{ asset.price }}</div>
        <div style="display: flex; gap: 12px; margin-top: 20px; flex-wrap: wrap">
          <el-button type="primary" size="large" round @click="buyNow">立即购买</el-button>
          <el-button size="large" round @click="addToCart">加入购物车</el-button>
          <el-button size="large" round @click="$router.push('/cart')">去购物车</el-button>
        </div>
        <el-divider />
        <h3>授权说明</h3>
        <p style="color: var(--color-muted); line-height: 1.8">{{ asset.licenseDescription }}</p>
        <h3>技术参数</h3>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="格式">{{ asset.spec?.format || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="贴图尺寸">{{ asset.spec?.textureSize || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="模型面数">{{ asset.spec?.polygonCount || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="绑定支持">{{ asset.spec?.rigSupport || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="动画支持">{{ asset.spec?.animationSupport || '未填写' }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top: 18px; color: var(--color-muted)">
          作者：{{ asset.sellerName }}<br />
          简介：{{ asset.sellerBio || '该作者暂未填写简介' }}
        </div>
      </div>
    </section>
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '../components/AppHeader.vue'
import { cartApi, orderApi, publicApi } from '../api'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const asset = ref(null)

const ensureLogin = () => {
  if (authStore.isLoggedIn) {
    return true
  }
  router.push('/login')
  return false
}

const loadAsset = async () => {
  asset.value = await publicApi.assetDetail(route.params.id)
}

const addToCart = async () => {
  if (!ensureLogin()) {
    return
  }
  await cartApi.add({ assetId: asset.value.id, quantity: 1 })
  ElMessage.success('已加入购物车')
}

const buyNow = async () => {
  if (!ensureLogin()) {
    return
  }
  const order = await orderApi.create({ assetId: asset.value.id, quantity: 1 })
  ElMessage.success('订单已创建，请完成支付')
  router.push(`/orders?highlight=${order.id}`)
}

onMounted(loadAsset)
</script>

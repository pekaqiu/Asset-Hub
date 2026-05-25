<template>
  <AppHeader />
  <main class="page-shell" style="padding: 18px 0 60px">
    <section class="section-card hero-panel">
      <span class="tag-chip">原创素材上架与授权交易</span>
      <h1 class="page-title" style="max-width: 760px; margin-top: 18px">
        面向独立开发者与自由画师的
        <span style="color: var(--color-primary)">美术素材交易平台</span>
      </h1>
      <p class="page-subtitle" style="max-width: 760px">
        在一个页面里完成素材浏览、授权确认、下单支付与压缩包下载，
        让买家更快找到可用资源，也让卖家更顺畅地管理上架与审核进度。
      </p>
      <div class="hero-search">
        <el-input
          v-model="keyword"
          size="large"
          placeholder="搜索角色素材、场景素材、UI 图标..."
          @keyup.enter="goSearch"
        />
        <el-button type="primary" size="large" round @click="goSearch">搜索素材</el-button>
        <el-button size="large" round @click="$router.push('/seller/assets')">我要上传素材</el-button>
      </div>
      <div style="display: flex; gap: 12px; flex-wrap: wrap; margin-top: 22px">
        <span class="tag-chip">授权清晰</span>
        <span class="tag-chip">支持商业用途说明</span>
        <span class="tag-chip">支持站内余额支付</span>
        <span class="tag-chip">支持成交后 zip 下载</span>
      </div>
    </section>

    <section style="margin-top: 30px">
      <div style="display: flex; justify-content: space-between; align-items: end; margin-bottom: 18px">
        <div>
          <h2 style="margin: 0; font-size: 28px">热门分类</h2>
          <p class="page-subtitle">围绕独立游戏开发常见的创作场景做轻量分类</p>
        </div>
      </div>
      <div class="category-grid">
        <div
          v-for="item in homeData.categories"
          :key="item.id"
          class="category-tile"
          @click="$router.push(`/assets?categoryId=${item.id}`)"
        >
          <strong style="font-size: 18px">{{ item.name }}</strong>
          <p style="margin: 10px 0 0; color: var(--color-muted)">点击查看该分类下的素材与授权方案</p>
        </div>
      </div>
    </section>

    <section style="margin-top: 34px">
      <div style="display: flex; justify-content: space-between; align-items: end; margin-bottom: 18px">
        <div>
          <h2 style="margin: 0; font-size: 28px">精选素材</h2>
          <p class="page-subtitle">优先展示演示环境中最新上架、适合首页浏览的素材</p>
        </div>
        <el-button round @click="$router.push('/assets')">查看全部</el-button>
      </div>
      <div class="grid-cards assets">
        <AssetCard v-for="asset in homeData.featuredAssets" :key="asset.id" :asset="asset" />
      </div>
    </section>

    <section style="margin-top: 34px">
      <div style="display: flex; justify-content: space-between; align-items: end; margin-bottom: 18px">
        <div>
          <h2 style="margin: 0; font-size: 28px">热门素材</h2>
          <p class="page-subtitle">按售出数量排序，优先展示当前最受欢迎的可售素材</p>
        </div>
        <el-button round @click="$router.push('/assets')">查看全部</el-button>
      </div>
      <div class="grid-cards assets">
        <AssetCard v-for="asset in homeData.popularAssets" :key="`popular-${asset.id}`" :asset="asset" />
      </div>
    </section>
  </main>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import AppHeader from '../components/AppHeader.vue'
import AssetCard from '../components/AssetCard.vue'
import { publicApi } from '../api'

const router = useRouter()
const keyword = ref('')
const homeData = reactive({
  banners: [],
  categories: [],
  featuredAssets: [],
  popularAssets: [],
  notices: []
})

const goSearch = () => {
  router.push({ path: '/assets', query: { keyword: keyword.value } })
}

onMounted(async () => {
  const data = await publicApi.home()
  Object.assign(homeData, data)
})
</script>

<template>
  <section class="section-card" style="padding: 24px">
    <h2 style="margin-top: 0">素材审核与管理</h2>
    <el-table :data="assets" style="margin-top: 16px">
      <el-table-column prop="title" label="素材标题" />
      <el-table-column prop="categoryName" label="分类" width="120" />
      <el-table-column prop="sellerName" label="作者" width="140" />
      <el-table-column prop="status" label="状态" width="140" />
      <el-table-column prop="price" label="价格" width="100" />
      <el-table-column label="操作" width="320">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PENDING_REVIEW'" link type="primary" @click="openReview(row.id)">查看并审核</el-button>
          <el-button v-else link @click="openReview(row.id, true)">查看详情</el-button>
          <el-button v-if="row.status !== 'LISTED'" link @click="toggleStatus(row, true)">上架</el-button>
          <el-button v-if="row.status === 'LISTED'" link @click="toggleStatus(row, false)">下架</el-button>
          <el-button link type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </section>

  <el-dialog v-model="reviewVisible" title="素材详情与审核" width="860px">
    <div v-if="detailLoading" style="padding: 32px 0; text-align: center; color: var(--color-muted)">正在加载素材详情...</div>
    <div v-else-if="reviewDetail" style="display: grid; gap: 20px">
      <div style="display: grid; grid-template-columns: minmax(220px, 260px) 1fr; gap: 20px; align-items: start">
        <div class="surface-card" style="padding: 16px; border-radius: 18px">
          <strong>封面图</strong>
          <img :src="reviewDetail.coverImage" alt="封面图" style="width: 100%; margin-top: 12px; border-radius: 16px; object-fit: cover" />
        </div>
        <div class="surface-card" style="padding: 18px; border-radius: 18px">
          <div style="display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 14px">
            <div><strong>素材标题</strong><p style="margin: 8px 0 0; color: var(--color-muted)">{{ reviewDetail.title }}</p></div>
            <div><strong>当前状态</strong><p style="margin: 8px 0 0; color: var(--color-muted)">{{ reviewDetail.status }}</p></div>
            <div><strong>提交作者</strong><p style="margin: 8px 0 0; color: var(--color-muted)">{{ reviewDetail.sellerName }}</p></div>
            <div><strong>提交时间</strong><p style="margin: 8px 0 0; color: var(--color-muted)">{{ formatDate(reviewDetail.createdAt) }}</p></div>
            <div><strong>素材类型</strong><p style="margin: 8px 0 0; color: var(--color-muted)">{{ assetTypeLabel(reviewDetail.assetType) }}</p></div>
            <div><strong>价格</strong><p style="margin: 8px 0 0; color: var(--color-muted)">¥{{ reviewDetail.price }}</p></div>
            <div><strong>分类</strong><p style="margin: 8px 0 0; color: var(--color-muted)">{{ reviewDetail.categoryName }}</p></div>
            <div><strong>授权类型</strong><p style="margin: 8px 0 0; color: var(--color-muted)">{{ reviewDetail.licenseName }}</p></div>
          </div>
          <div style="margin-top: 16px">
            <strong>授权说明</strong>
            <p style="margin: 8px 0 0; color: var(--color-muted)">{{ reviewDetail.licenseDescription || '未填写授权说明' }}</p>
          </div>
          <div style="margin-top: 16px">
            <strong>引擎标签</strong>
            <p style="margin: 8px 0 0; color: var(--color-muted)">{{ reviewDetail.engineTags || '未填写' }}</p>
          </div>
          <div style="margin-top: 16px">
            <strong>素材简介</strong>
            <p style="margin: 8px 0 0; color: var(--color-muted)">{{ reviewDetail.description }}</p>
          </div>
          <div style="margin-top: 16px">
            <strong>作者简介</strong>
            <p style="margin: 8px 0 0; color: var(--color-muted)">{{ reviewDetail.sellerBio || '未填写' }}</p>
          </div>
          <div style="margin-top: 16px">
            <strong>素材包文件</strong>
            <p style="margin: 8px 0 0; color: var(--color-muted)">{{ extractFileName(reviewDetail.filePath) || '未上传' }}</p>
          </div>
        </div>
      </div>

      <div class="surface-card" style="padding: 18px; border-radius: 18px">
        <strong>素材图</strong>
        <div v-if="reviewDetail.previewImages?.length" style="display: grid; grid-template-columns: repeat(auto-fit, minmax(140px, 1fr)); gap: 12px; margin-top: 12px">
          <img
            v-for="(item, index) in reviewDetail.previewImages"
            :key="`${item}-${index}`"
            :src="item"
            alt="素材图"
            style="width: 100%; height: 120px; object-fit: cover; border-radius: 14px"
          />
        </div>
        <p v-else style="margin: 12px 0 0; color: var(--color-muted)">未上传素材图</p>
      </div>

      <div class="surface-card" style="padding: 18px; border-radius: 18px">
        <strong>技术参数</strong>
        <div style="display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 14px; margin-top: 12px">
          <div><span style="color: var(--color-muted)">文件格式：</span>{{ reviewDetail.spec?.format || '未填写' }}</div>
          <div><span style="color: var(--color-muted)">贴图尺寸：</span>{{ reviewDetail.spec?.textureSize || '未填写' }}</div>
          <div><span style="color: var(--color-muted)">模型面数：</span>{{ reviewDetail.spec?.polygonCount || '未填写' }}</div>
          <div><span style="color: var(--color-muted)">绑定支持：</span>{{ reviewDetail.spec?.rigSupport || '未填写' }}</div>
          <div><span style="color: var(--color-muted)">动画支持：</span>{{ reviewDetail.spec?.animationSupport || '未填写' }}</div>
        </div>
      </div>

      <div v-if="reviewDetail.status === 'PENDING_REVIEW'" class="surface-card" style="padding: 18px; border-radius: 18px">
        <strong>审核意见</strong>
        <el-input v-model="reviewComment" type="textarea" :rows="4" placeholder="请填写审核意见" style="margin-top: 12px" />
      </div>
    </div>
    <template #footer>
      <el-button @click="reviewVisible = false">取消</el-button>
      <template v-if="reviewDetail?.status === 'PENDING_REVIEW'">
        <el-button type="danger" @click="submitReview(false)">驳回</el-button>
        <el-button type="primary" @click="submitReview(true)">通过审核</el-button>
      </template>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import { adminApi } from '../../api'

const assets = ref([])
const reviewVisible = ref(false)
const detailLoading = ref(false)
const reviewComment = ref('')
const reviewAssetId = ref(null)
const reviewDetail = ref(null)

const formatDate = (value) => dayjs(value).format('YYYY-MM-DD HH:mm')
const extractFileName = (path) => path?.split('/').pop() || ''
const assetTypeLabel = (value) => ({
  TEXTURE_2D: '2D贴图',
  MODEL_3D: '3D模型',
  ICON_UI: '图标UI',
  SCENE: '场景素材',
  CHARACTER: '角色素材'
}[value] || value)

const loadData = async () => {
  assets.value = await adminApi.assets()
}

const openReview = async (assetId, readOnly = false) => {
  reviewAssetId.value = assetId
  reviewComment.value = '素材信息完整，审核通过。'
  detailLoading.value = true
  reviewVisible.value = true
  try {
    reviewDetail.value = await adminApi.assetDetail(assetId)
    if (readOnly || reviewDetail.value.status !== 'PENDING_REVIEW') {
      reviewComment.value = ''
    }
  } finally {
    detailLoading.value = false
  }
}

const submitReview = async (approved) => {
  await adminApi.reviewAsset(reviewAssetId.value, { approved, comment: reviewComment.value })
  reviewVisible.value = false
  reviewDetail.value = null
  ElMessage.success('审核完成')
  await loadData()
}

const toggleStatus = async (row, listed) => {
  await adminApi.toggleAssetStatus(row.id, listed)
  await loadData()
}

const remove = async (id) => {
  await adminApi.deleteAsset(id)
  ElMessage.success('素材已删除')
  await loadData()
}

onMounted(loadData)
</script>

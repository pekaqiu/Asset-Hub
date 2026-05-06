<template>
  <AppHeader />
  <main class="page-shell" style="padding: 18px 0 60px">
    <section class="section-card form-card">
      <h1 style="margin: 0">{{ isEdit ? '编辑素材' : '上传素材' }}</h1>
      <p class="page-subtitle">填写素材信息并上传封面图、素材图与素材包，提交后进入审核流程。</p>
      <el-form :model="form" label-position="top" style="margin-top: 18px">
        <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px">
          <el-form-item label="素材标题"><el-input v-model="form.title" /></el-form-item>
          <el-form-item label="素材价格"><el-input-number v-model="form.price" :min="1" :precision="2" style="width: 100%" /></el-form-item>
          <el-form-item label="素材类型">
            <el-select v-model="form.assetType">
              <el-option label="2D贴图" value="TEXTURE_2D" />
              <el-option label="3D模型" value="MODEL_3D" />
              <el-option label="图标UI" value="ICON_UI" />
              <el-option label="场景素材" value="SCENE" />
              <el-option label="角色素材" value="CHARACTER" />
            </el-select>
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="form.categoryId">
              <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="授权类型">
            <el-select v-model="form.licenseTypeId">
              <el-option v-for="item in licenses" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="引擎标签"><el-input v-model="form.engineTags" placeholder="例如 Unity, Unreal, Godot" /></el-form-item>
        </div>
        <el-form-item label="素材简介">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>

        <div class="split-layout">
          <div>
            <h3>资源上传</h3>
            <el-form-item label="封面图上传">
              <el-upload
                :show-file-list="false"
                accept="image/*"
                :http-request="uploadCoverImage"
              >
                <el-button round>上传封面图</el-button>
              </el-upload>
              <div v-if="form.coverImage" style="margin-top: 12px">
                <img :src="form.coverImage" alt="封面图" style="width: 180px; height: 180px; object-fit: cover; border-radius: 18px; border: 1px solid var(--color-border)" />
              </div>
            </el-form-item>
            <el-form-item label="素材图上传">
              <el-upload
                multiple
                accept="image/*"
                :show-file-list="false"
                :http-request="uploadPreviewImage"
              >
                <el-button round>上传素材图</el-button>
              </el-upload>
              <div v-if="previewImages.length" style="display: grid; grid-template-columns: repeat(auto-fit, minmax(120px, 1fr)); gap: 12px; margin-top: 12px">
                <div v-for="(item, index) in previewImages" :key="`${item}-${index}`" class="surface-card" style="padding: 12px; border-radius: 18px">
                  <img :src="item" alt="素材图" style="width: 100%; height: 110px; object-fit: cover; border-radius: 12px" />
                  <div style="display: flex; justify-content: space-between; gap: 8px; margin-top: 10px">
                    <el-button link :disabled="index === 0" @click="movePreview(index, -1)">前移</el-button>
                    <el-button link :disabled="index === previewImages.length - 1" @click="movePreview(index, 1)">后移</el-button>
                    <el-button link type="danger" @click="removePreview(index)">删除</el-button>
                  </div>
                </div>
              </div>
            </el-form-item>
            <el-form-item label="素材包上传">
              <el-upload :show-file-list="false" :http-request="uploadAssetFile">
                <el-button round>上传素材包</el-button>
              </el-upload>
              <div v-if="form.filePath" style="margin-top: 12px; color: var(--color-muted)">
                已上传：{{ extractFileName(form.filePath) }}
              </div>
            </el-form-item>
          </div>
          <div>
            <h3>技术参数</h3>
            <el-form-item label="文件格式"><el-input v-model="form.spec.format" /></el-form-item>
            <el-form-item label="贴图尺寸"><el-input v-model="form.spec.textureSize" /></el-form-item>
            <el-form-item label="模型面数"><el-input v-model="form.spec.polygonCount" /></el-form-item>
            <el-form-item label="绑定支持"><el-input v-model="form.spec.rigSupport" /></el-form-item>
            <el-form-item label="动画支持"><el-input v-model="form.spec.animationSupport" /></el-form-item>
          </div>
        </div>
        <div style="margin-top: 18px">
          <el-button type="primary" round @click="submit">提交审核</el-button>
        </div>
      </el-form>
    </section>
  </main>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '../components/AppHeader.vue'
import { fileApi, publicApi, sellerApi } from '../api'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const categories = ref([])
const licenses = ref([])
const previewImages = ref([])
const form = reactive({
  title: '',
  description: '',
  assetType: 'TEXTURE_2D',
  categoryId: undefined,
  licenseTypeId: undefined,
  price: 10,
  engineTags: '',
  coverImage: '',
  filePath: '',
  spec: {
    format: '',
    textureSize: '',
    polygonCount: '',
    rigSupport: '',
    animationSupport: ''
  }
})

const extractFileName = (path) => path?.split('/').pop() || ''

const uploadAssetFile = async ({ file }) => {
  const path = await fileApi.upload(file)
  form.filePath = path
  ElMessage.success('素材包上传成功')
}

const uploadCoverImage = async ({ file }) => {
  const path = await fileApi.upload(file)
  form.coverImage = path
  ElMessage.success('封面图上传成功')
}

const uploadPreviewImage = async ({ file }) => {
  const path = await fileApi.upload(file)
  previewImages.value = [...previewImages.value, path]
  ElMessage.success('素材图上传成功')
}

const movePreview = (index, offset) => {
  const targetIndex = index + offset
  if (targetIndex < 0 || targetIndex >= previewImages.value.length) return
  const next = [...previewImages.value]
  ;[next[index], next[targetIndex]] = [next[targetIndex], next[index]]
  previewImages.value = next
}

const removePreview = (index) => {
  previewImages.value = previewImages.value.filter((_, currentIndex) => currentIndex !== index)
}

const loadBaseData = async () => {
  categories.value = await publicApi.categories()
  licenses.value = await publicApi.licenses()
  if (!form.categoryId && categories.value.length) form.categoryId = categories.value[0].id
  if (!form.licenseTypeId && licenses.value.length) form.licenseTypeId = licenses.value[0].id
}

const loadDetail = async () => {
  if (!isEdit.value) return
  const data = await sellerApi.detail(route.params.id)
  Object.assign(form, {
    title: data.title,
    description: data.description,
    assetType: data.assetType,
    categoryId: categories.value.find(item => item.name === data.categoryName)?.id,
    licenseTypeId: licenses.value.find(item => item.name === data.licenseName)?.id,
    price: Number(data.price),
    engineTags: data.engineTags,
    coverImage: data.coverImage,
    filePath: data.filePath,
    spec: data.spec || form.spec
  })
  previewImages.value = data.previewImages || []
}

const submit = async () => {
  const payload = {
    ...form,
    previewImages: previewImages.value
  }
  if (isEdit.value) {
    await sellerApi.update(route.params.id, payload)
  } else {
    await sellerApi.create(payload)
  }
  ElMessage.success('素材已提交审核')
  router.push('/seller/assets')
}

onMounted(async () => {
  await loadBaseData()
  await loadDetail()
})
</script>

<template>
  <AppHeader />
  <main class="page-shell" style="padding: 18px 0 60px">
    <section class="section-card" style="padding: 24px">
      <div style="display: flex; justify-content: space-between; align-items: center; gap: 16px; flex-wrap: wrap">
        <div>
          <h1 style="margin: 0">购物车</h1>
          <p class="page-subtitle">加入购物车、修改数量、提交订单，完成下单前的交易流程。</p>
        </div>
        <div class="asset-price">总计 ¥{{ cart.totalAmount || 0 }}</div>
      </div>

      <el-table :data="cart.items || []" style="margin-top: 18px" v-if="cart.items?.length">
        <el-table-column label="素材">
          <template #default="{ row }">
            <div style="display: flex; gap: 12px; align-items: center">
              <img :src="row.coverImage" :alt="row.title" style="width: 80px; height: 56px; border-radius: 12px; object-fit: cover" />
              <strong>{{ row.title }}</strong>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" prop="price" width="120" />
        <el-table-column label="数量" width="160">
          <template #default="{ row }">
            <el-input-number :model-value="row.quantity" :min="1" @change="(val) => updateQuantity(row, val)" />
          </template>
        </el-table-column>
        <el-table-column label="小计" prop="subtotal" width="140" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link type="danger" @click="removeItem(row.cartItemId)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="购物车为空" style="margin-top: 16px" />

      <div style="display: flex; justify-content: end; margin-top: 20px">
        <el-button type="primary" size="large" round :disabled="!cart.items?.length" @click="createOrder">提交订单</el-button>
      </div>
    </section>
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '../components/AppHeader.vue'
import { cartApi, orderApi } from '../api'

const router = useRouter()
const cart = ref({ items: [], totalAmount: 0 })

const loadCart = async () => {
  cart.value = await cartApi.list()
}

const updateQuantity = async (row, value) => {
  await cartApi.update({ cartItemId: row.cartItemId, quantity: value })
  await loadCart()
}

const removeItem = async (id) => {
  await cartApi.remove(id)
  ElMessage.success('已移除')
  await loadCart()
}

const createOrder = async () => {
  await orderApi.create({})
  ElMessage.success('订单创建成功')
  router.push('/orders')
}

onMounted(loadCart)
</script>

<template>
  <AppHeader />
  <main class="page-shell" style="padding: 18px 0 60px">
    <section class="section-card" style="padding: 24px">
      <h1 style="margin: 0">订单中心</h1>
      <p class="page-subtitle">查看订单、执行模拟支付、提交退款申请。</p>
      <div style="display: grid; gap: 16px; margin-top: 20px">
        <div v-for="item in orders" :key="item.id" class="surface-card" style="padding: 20px; border-radius: 20px">
          <div style="display: flex; justify-content: space-between; gap: 16px; flex-wrap: wrap">
            <div>
              <strong>订单号：{{ item.orderNo }}</strong>
              <p style="margin: 8px 0 0; color: var(--color-muted)">
                订单状态：{{ item.orderStatus }} ｜ 支付状态：{{ item.paymentStatus }} ｜ 退款状态：{{ item.refundStatus }}
              </p>
            </div>
            <div class="asset-price">¥{{ item.totalAmount }}</div>
          </div>
          <el-table :data="item.items" size="small" style="margin-top: 14px">
            <el-table-column prop="title" label="素材名称" />
            <el-table-column prop="quantity" label="数量" width="90" />
            <el-table-column prop="price" label="单价" width="120" />
          </el-table>
          <div style="display: flex; gap: 10px; justify-content: end; margin-top: 14px; flex-wrap: wrap">
            <el-button v-if="item.paymentStatus !== 'SUCCESS'" type="primary" round @click="pay(item.id)">模拟支付</el-button>
            <el-button v-if="item.paymentStatus === 'SUCCESS' && item.refundStatus === 'NONE'" round @click="openRefund(item)">申请退款</el-button>
          </div>
        </div>
      </div>
    </section>

    <el-dialog v-model="refundVisible" title="提交退款申请" width="460px">
      <el-input v-model="refundReason" type="textarea" :rows="4" placeholder="请填写退款原因" />
      <template #footer>
        <el-button @click="refundVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRefund">提交申请</el-button>
      </template>
    </el-dialog>
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import AppHeader from '../components/AppHeader.vue'
import { orderApi } from '../api'

const orders = ref([])
const refundVisible = ref(false)
const refundReason = ref('')
const currentOrderId = ref(null)

const loadOrders = async () => {
  orders.value = await orderApi.list()
}

const pay = async (id) => {
  await orderApi.pay(id)
  ElMessage.success('支付成功')
  await loadOrders()
}

const openRefund = (order) => {
  currentOrderId.value = order.id
  refundVisible.value = true
}

const submitRefund = async () => {
  await orderApi.requestRefund({ orderId: currentOrderId.value, reason: refundReason.value })
  ElMessage.success('退款申请已提交')
  refundVisible.value = false
  refundReason.value = ''
  await loadOrders()
}

onMounted(loadOrders)
</script>


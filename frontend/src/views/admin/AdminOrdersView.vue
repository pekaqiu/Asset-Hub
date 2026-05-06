<template>
  <section class="section-card" style="padding: 24px">
    <h2 style="margin-top: 0">订单管理</h2>
    <el-table :data="orders" style="margin-top: 16px">
      <el-table-column prop="orderNo" label="订单号" width="220" />
      <el-table-column prop="orderStatus" label="订单状态" width="120" />
      <el-table-column prop="paymentStatus" label="支付状态" width="120" />
      <el-table-column prop="refundStatus" label="退款状态" width="120" />
      <el-table-column prop="totalAmount" label="订单金额" width="120" />
      <el-table-column label="退款处理" width="240">
        <template #default="{ row }">
          <el-button v-if="row.refundStatus === 'REQUESTED'" link type="primary" @click="openRefund(row, true)">同意退款</el-button>
          <el-button v-if="row.refundStatus === 'REQUESTED'" link type="danger" @click="openRefund(row, false)">拒绝退款</el-button>
          <span v-else style="color: var(--color-muted)">无待处理退款</span>
        </template>
      </el-table-column>
    </el-table>
  </section>

  <el-dialog v-model="refundVisible" title="退款处理意见" width="460px">
    <el-form label-position="top">
      <el-form-item label="退款记录 ID">
        <el-input v-model="refundForm.refundRecordId" />
      </el-form-item>
      <el-form-item label="处理意见">
        <el-input v-model="refundForm.reply" type="textarea" :rows="4" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="refundVisible = false">取消</el-button>
      <el-button type="primary" @click="submitRefundReview">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '../../api'

const orders = ref([])
const refundVisible = ref(false)
const refundForm = reactive({
  refundRecordId: '',
  approved: true,
  reply: ''
})

const loadData = async () => {
  orders.value = await adminApi.orders()
}

const openRefund = (row, approved) => {
  refundVisible.value = true
  refundForm.refundRecordId = row.refundRecordId || ''
  refundForm.approved = approved
  refundForm.reply = approved ? '符合退款条件，已原路退回站内余额。' : '当前订单已下载使用，不满足退款条件。'
}

const submitRefundReview = async () => {
  await adminApi.reviewRefund({
    refundRecordId: Number(refundForm.refundRecordId),
    approved: refundForm.approved,
    reply: refundForm.reply
  })
  refundVisible.value = false
  ElMessage.success('退款处理完成')
  await loadData()
}

onMounted(loadData)
</script>

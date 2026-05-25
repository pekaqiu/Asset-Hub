<template>
  <section class="section-card" style="padding: 24px">
    <h2 style="margin-top: 0">用户管理</h2>
    <el-table :data="users" style="margin-top: 16px">
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="displayName" label="昵称" />
      <el-table-column prop="role" label="角色" width="100" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="balance" label="余额" width="100" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.deleted ? 'info' : row.enabled ? 'success' : 'danger'">
            {{ row.deleted ? '已注销' : row.enabled ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300">
        <template #default="{ row }">
          <el-switch :model-value="row.enabled" :disabled="row.deleted" @change="(val) => toggle(row, val)" />
          <el-button link type="primary" @click="openLedger(row)">余额明细</el-button>
          <el-button
            link
            type="danger"
            :disabled="authStore.user?.id === row.id || row.deleted"
            @click="removeUser(row)"
          >
            注销
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="ledgerDialogVisible" :title="ledgerDialogTitle" width="860px">
      <el-table :data="selectedUserLedgers">
        <el-table-column prop="changeType" label="类型" width="160" />
        <el-table-column label="变动金额" width="140">
          <template #default="{ row }">
            <span :style="{ color: row.amount >= 0 ? '#1f8f5f' : '#c2410c' }">
              {{ row.amount >= 0 ? '+' : '' }}{{ row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="balanceAfter" label="变动后余额" width="140" />
        <el-table-column prop="orderNo" label="关联订单号" min-width="180" />
        <el-table-column prop="remark" label="备注" min-width="180" />
        <el-table-column label="时间" width="180">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!selectedUserLedgers.length" description="暂无余额明细" />
    </el-dialog>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import dayjs from 'dayjs'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '../../api'
import { useAuthStore } from '../../stores/auth'

const authStore = useAuthStore()
const users = ref([])
const ledgerDialogVisible = ref(false)
const selectedUser = ref(null)
const selectedUserLedgers = ref([])

const ledgerDialogTitle = computed(() => {
  if (!selectedUser.value) {
    return '余额明细'
  }
  return `${selectedUser.value.displayName || selectedUser.value.username} 的余额明细`
})

const formatDate = (value) => (value ? dayjs(value).format('YYYY-MM-DD HH:mm') : '-')

const loadData = async () => {
  users.value = await adminApi.users()
}

const toggle = async (row, enabled) => {
  await adminApi.toggleUser(row.id, enabled)
  await loadData()
}

const openLedger = async (row) => {
  selectedUser.value = row
  selectedUserLedgers.value = await adminApi.userBalanceLedgers(row.id)
  ledgerDialogVisible.value = true
}

const removeUser = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定注销用户“${row.displayName || row.username}”吗？注销后将无法登录，但历史业务数据会保留。`,
      '注销用户',
      {
        confirmButtonText: '确认注销',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    await adminApi.deleteUser(row.id)
    ElMessage.success('用户已注销')
    await loadData()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      throw error
    }
  }
}

onMounted(async () => {
  if (!authStore.user) {
    await authStore.fetchMe()
  }
  await loadData()
})
</script>

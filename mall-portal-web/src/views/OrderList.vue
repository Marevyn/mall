<template>
  <div class="order-page">
    <div class="loading-container" v-if="loading">
      <el-skeleton :rows="5" animated />
    </div>
    <template v-else>
      <el-card shadow="never">
        <template #header>
          <span class="card-title">My Orders</span>
        </template>
        <el-tabs v-model="activeStatus" @tab-change="handleTabChange">
          <el-tab-pane label="All" name="" />
          <el-tab-pane label="Pending Payment" name="0" />
          <el-tab-pane label="Pending Delivery" name="1" />
          <el-tab-pane label="Delivered" name="2" />
          <el-tab-pane label="Completed" name="3" />
          <el-tab-pane label="Cancelled" name="4" />
        </el-tabs>

        <div v-if="orderList.length > 0">
          <el-card
            v-for="order in orderList"
            :key="order.id"
            shadow="hover"
            class="order-card"
          >
            <div class="order-header">
              <span class="order-no">Order #{{ order.orderSn }}</span>
              <el-tag :type="statusTag(order.status)" size="small">
                {{ statusLabel(order.status) }}
              </el-tag>
            </div>
            <div class="order-body">
              <el-table :data="order.orderItemList || []" style="width:100%">
                <el-table-column label="Product" min-width="300">
                  <template #default="{ row: item }">
                    <div class="order-product">
                      <el-image :src="item.productPic" fit="contain" class="order-img">
                        <template #error>
                          <div class="img-placeholder-sm">No Image</div>
                        </template>
                      </el-image>
                      <span class="order-product-name">{{ item.productName }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="Price" width="100">
                  <template #default="{ row: item }">
                    &yen;{{ item.productPrice }}
                  </template>
                </el-table-column>
                <el-table-column label="Quantity" width="80" prop="productQuantity" />
              </el-table>
            </div>
            <div class="order-footer">
              <span class="order-total">
                Total: <em>&yen;{{ order.totalAmount }}</em>
              </span>
              <div class="order-actions">
                <el-button
                  v-if="order.status === 0"
                  type="danger"
                  size="small"
                  @click="handleCancel(order)"
                >
                  Cancel
                </el-button>
              </div>
            </div>
          </el-card>
          <!-- Pagination -->
          <div class="pagination-wrap" v-if="total > 0">
            <el-pagination
              v-model:current-page="pageNum"
              :page-size="pageSize"
              :total="total"
              layout="prev, pager, next"
              @current-change="fetchOrders"
            />
          </div>
        </div>
        <el-empty v-else description="No orders found" />
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOrderList, cancelOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const orderList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const activeStatus = ref('')

const statusMap = {
  0: { label: 'Pending Payment', tag: 'warning' },
  1: { label: 'Pending Delivery', tag: 'primary' },
  2: { label: 'Delivered', tag: 'info' },
  3: { label: 'Completed', tag: 'success' },
  4: { label: 'Cancelled', tag: 'danger' },
}

function statusLabel(status) {
  return statusMap[status]?.label || 'Unknown'
}

function statusTag(status) {
  return statusMap[status]?.tag || 'info'
}

async function fetchOrders() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    }
    if (activeStatus.value !== '') {
      params.status = activeStatus.value
    }
    const res = await getOrderList(params)
    orderList.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('Failed to load orders', e)
  } finally {
    loading.value = false
  }
}

function handleTabChange() {
  pageNum.value = 1
  fetchOrders()
}

async function handleCancel(order) {
  try {
    await ElMessageBox.confirm('Cancel this order?', 'Confirm', { type: 'warning' })
    await cancelOrder(order.id)
    ElMessage.success('Order cancelled')
    fetchOrders()
  } catch (e) {
    // cancelled
  }
}

onMounted(() => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('Please login first')
    router.push('/login')
    return
  }
  fetchOrders()
})
</script>

<style scoped>
.order-page {
  min-height: 400px;
}
.loading-container {
  padding: 40px;
}
.card-title {
  font-weight: 600;
  font-size: 16px;
}
.order-card {
  margin-bottom: 16px;
}
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 12px;
}
.order-no {
  font-size: 14px;
  color: #666;
}
.order-body {
  margin-bottom: 12px;
}
.order-product {
  display: flex;
  align-items: center;
  gap: 12px;
}
.order-img {
  width: 50px;
  height: 50px;
  border-radius: 4px;
  flex-shrink: 0;
}
.img-placeholder-sm {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #ccc;
  font-size: 10px;
}
.order-product-name {
  font-size: 13px;
}
.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}
.order-total {
  font-size: 13px;
  color: #666;
}
.order-total em {
  color: #e4393c;
  font-style: normal;
  font-weight: 600;
  font-size: 16px;
}
.order-actions {
  display: flex;
  gap: 8px;
}
.pagination-wrap {
  margin-top: 24px;
  text-align: center;
}
</style>

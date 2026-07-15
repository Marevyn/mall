<template>
  <div class="order-page">
    <el-card shadow="never">
      <template #header><span class="card-title">我的订单</span></template>
      <el-tabs v-model="activeStatus" @tab-change="handleTabChange">
        <el-tab-pane label="待付款" name="0" />
        <el-tab-pane label="待发货" name="1" />
        <el-tab-pane label="已发货" name="2" />
        <el-tab-pane label="已完成" name="3" />
        <el-tab-pane label="已取消" name="4" />
      </el-tabs>

      <div v-if="orderList.length > 0">
        <el-card v-for="order in orderList" :key="order.id" shadow="hover" class="order-card">
          <div class="order-header">
            <span class="order-no">订单号 #{{ order.orderSn }}</span>
            <el-tag :type="statusTag(order.status)" size="small">{{ statusLabel(order.status) }}</el-tag>
          </div>
          <div class="order-body">
            <el-table :data="order.orderItemList || []" style="width:100%">
              <el-table-column label="商品" min-width="300">
                <template #default="{ row: item }">
                  <div class="order-product">
                    <el-image :src="item.productPic" fit="contain" class="order-img">
                      <template #error><div class="img-placeholder-sm">无图</div></template>
                    </el-image>
                    <span class="order-product-name">{{ item.productName }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="单价" width="100">
                <template #default="{ row: item }">&yen;{{ item.productPrice }}</template>
              </el-table-column>
              <el-table-column label="数量" width="80" prop="productQuantity" />
            </el-table>
          </div>
          <div class="order-footer">
            <span class="order-total">合计: <em>&yen;{{ order.totalAmount }}</em></span>
            <div class="order-actions">
              <el-button v-if="order.status === 0" type="primary" size="small" @click="handlePay(order)">确认付款</el-button>
              <el-button v-if="order.status === 0" type="danger" size="small" @click="handleCancel(order)">取消订单</el-button>
              <el-button v-if="order.status === 2" type="success" size="small" @click="handleConfirm(order)">确认收货</el-button>
            </div>
          </div>
        </el-card>
        <div class="pagination-wrap" v-if="total > 0">
          <el-pagination v-model:current-page="pageNum" :page-size="pageSize" :total="total" layout="prev, pager, next" @current-change="fetchOrders" />
        </div>
      </div>
      <el-empty v-else description="暂无订单" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOrderList, cancelOrder, payOrder } from '@/api/order'
import request from '@/api/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const orderList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const activeStatus = ref('0')

const statusMap = {
  0: { label: '待付款', tag: 'warning' },
  1: { label: '待发货', tag: 'primary' },
  2: { label: '已发货', tag: 'info' },
  3: { label: '已完成', tag: 'success' },
  4: { label: '已取消', tag: 'danger' },
}
function statusLabel(s) { return statusMap[s]?.label || '未知' }
function statusTag(s) { return statusMap[s]?.tag || 'info' }

async function fetchOrders() {
  loading.value = true
  try {
    const params = { status: parseInt(activeStatus.value), pageNum: pageNum.value, pageSize: pageSize.value }
    const res = await getOrderList(params)
    orderList.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {} finally { loading.value = false }
}
function handleTabChange() { pageNum.value = 1; fetchOrders() }

async function handlePay(order) {
  try {
    await ElMessageBox.confirm('确认付款 ¥' + order.totalAmount + '？', '付款确认', { type: 'info' })
    await payOrder(order.id, 0)
    ElMessage.success('付款成功')
    fetchOrders()
  } catch (e) {}
}
async function handleCancel(order) {
  try {
    await ElMessageBox.confirm('确定取消该订单吗？', '确认', { type: 'warning' })
    await request.post('/order/cancelUserOrder', null, { params: { orderId: order.id } })
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (e) {}
}
async function handleConfirm(order) {
  try {
    await ElMessageBox.confirm('确认已收到货物？', '确认收货', { type: 'info' })
    await request.post('/order/confirmReceiveOrder', null, { params: { orderId: order.id } })
    ElMessage.success('已确认收货')
    fetchOrders()
  } catch (e) {}
}

onMounted(() => {
  if (!userStore.isLoggedIn) { router.push('/login'); return }
  fetchOrders()
})
</script>

<style scoped>
.order-page { min-height: 400px; }
.card-title { font-weight: 600; font-size: 16px; }
.order-card { margin-bottom: 16px; }
.order-header { display: flex; justify-content: space-between; align-items: center; padding-bottom: 12px; border-bottom: 1px solid #f0f0f0; margin-bottom: 12px; }
.order-no { font-size: 14px; color: #666; }
.order-body { margin-bottom: 12px; }
.order-product { display: flex; align-items: center; gap: 12px; }
.order-img { width: 50px; height: 50px; border-radius: 4px; flex-shrink: 0; }
.img-placeholder-sm { width: 50px; height: 50px; display: flex; align-items: center; justify-content: center; background: #f5f5f5; color: #ccc; font-size: 10px; }
.order-product-name { font-size: 13px; }
.order-footer { display: flex; justify-content: space-between; align-items: center; padding-top: 12px; border-top: 1px solid #f0f0f0; }
.order-total { font-size: 13px; color: #666; }
.order-total em { color: #e4393c; font-style: normal; font-weight: 600; font-size: 16px; }
.order-actions { display: flex; gap: 8px; }
.pagination-wrap { margin-top: 24px; text-align: center; }
</style>

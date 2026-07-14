<template>
  <div class="order-page">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="Order No">
          <el-input v-model="searchForm.orderSn" placeholder="Search order no" clearable />
        </el-form-item>
        <el-form-item label="Status">
          <el-select v-model="searchForm.status" placeholder="All" clearable style="width: 140px">
            <el-option label="Pending Payment" :value="0" />
            <el-option label="Pending Delivery" :value="1" />
            <el-option label="Delivered" :value="2" />
            <el-option label="Completed" :value="3" />
            <el-option label="Closed" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">Search</el-button>
          <el-button @click="resetSearch">Reset</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <div class="table-header">
        <span class="table-title">Order Management</span>
      </div>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderSn" label="Order No" min-width="180" show-overflow-tooltip />
        <el-table-column prop="memberUsername" label="Member" width="120" />
        <el-table-column prop="totalAmount" label="Total Amount" width="120">
          <template #default="{ row }">${{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="payAmount" label="Paid" width="100">
          <template #default="{ row }">${{ row.payAmount }}</template>
        </el-table-column>
        <el-table-column prop="status" label="Status" width="120">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="Created" width="160" />
        <el-table-column label="Actions" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openDetail(row)">Detail</el-button>
            <el-button size="small" type="success" link @click="handleDelivery(row)" :disabled="row.status !== 1">Delivery</el-button>
            <el-button size="small" type="danger" link @click="handleClose(row)" :disabled="row.status === 4 || row.status === 3">Close</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="searchForm.pageNum"
        v-model:page-size="searchForm.pageSize"
        :total="total"
        :page-sizes="[5, 10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getList"
        @current-change="getList"
        background
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- Order Detail Dialog -->
    <el-dialog v-model="detailVisible" title="Order Detail" width="700px">
      <template v-if="detailData">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="Order No" :span="2">{{ detailData.orderSn }}</el-descriptions-item>
          <el-descriptions-item label="Member">{{ detailData.memberUsername }}</el-descriptions-item>
          <el-descriptions-item label="Status">{{ statusLabel(detailData.status) }}</el-descriptions-item>
          <el-descriptions-item label="Total Amount">${{ detailData.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="Paid">${{ detailData.payAmount }}</el-descriptions-item>
          <el-descriptions-item label="Freight">${{ detailData.freightAmount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="Payment Method">{{ detailData.payType === 0 ? 'Online' : 'Offline' }}</el-descriptions-item>
          <el-descriptions-item label="Created">{{ detailData.createTime }}</el-descriptions-item>
        </el-descriptions>
        <el-divider />
        <h4>Order Items</h4>
        <el-table :data="detailData.orderItemList || []" border size="small">
          <el-table-column prop="productName" label="Product" min-width="150" show-overflow-tooltip />
          <el-table-column prop="productQuantity" label="Qty" width="80" />
          <el-table-column prop="productPrice" label="Price" width="100">
            <template #default="{ row }">${{ row.productPrice }}</template>
          </el-table-column>
          <el-table-column prop="productSubTotal" label="Subtotal" width="100">
            <template #default="{ row }">${{ row.productSubTotal }}</template>
          </el-table-column>
        </el-table>
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">Close</el-button>
      </template>
    </el-dialog>

    <!-- Delivery Dialog -->
    <el-dialog v-model="deliveryVisible" title="Delivery" width="500px">
      <el-form ref="deliveryFormRef" :model="deliveryForm" label-width="100px">
        <el-form-item label="Delivery Company" prop="deliveryCompany" :rules="[{ required: true, message: 'Please enter delivery company', trigger: 'blur' }]">
          <el-input v-model="deliveryForm.deliveryCompany" />
        </el-form-item>
        <el-form-item label="Tracking No" prop="deliverySn" :rules="[{ required: true, message: 'Please enter tracking no', trigger: 'blur' }]">
          <el-input v-model="deliveryForm.deliverySn" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deliveryVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleDeliveryConfirm">Confirm</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getOrderList, getOrderDetail, closeOrder, deliveryOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detailData = ref(null)
const deliveryVisible = ref(false)
const deliveryFormRef = ref(null)
const currentOrderId = ref(null)

const searchForm = reactive({
  pageNum: 1,
  pageSize: 10,
  orderSn: '',
  status: null
})

const deliveryForm = reactive({
  deliveryCompany: '',
  deliverySn: ''
})

function statusType(status) {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: '', 4: 'danger' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { 0: 'Pending Payment', 1: 'Pending Delivery', 2: 'Delivered', 3: 'Completed', 4: 'Closed' }
  return map[status] || 'Unknown'
}

async function getList() {
  loading.value = true
  try {
    const params = { ...searchForm }
    if (params.status === null || params.status === '') delete params.status
    const res = await getOrderList(params)
    list.value = res.data.list || res.data.records || []
    total.value = res.data.total || 0
  } catch {
    list.value = []
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  searchForm.pageNum = 1
  getList()
}

function resetSearch() {
  searchForm.orderSn = ''
  searchForm.status = null
  searchForm.pageNum = 1
  getList()
}

async function openDetail(row) {
  try {
    const res = await getOrderDetail(row.id)
    detailData.value = res.data
    detailVisible.value = true
  } catch {
    // handled
  }
}

function handleDelivery(row) {
  currentOrderId.value = row.id
  deliveryForm.deliveryCompany = ''
  deliveryForm.deliverySn = ''
  deliveryVisible.value = true
}

async function handleDeliveryConfirm() {
  const valid = await deliveryFormRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await deliveryOrder({
      orderId: currentOrderId.value,
      deliveryCompany: deliveryForm.deliveryCompany,
      deliverySn: deliveryForm.deliverySn
    })
    ElMessage.success('Delivery successful')
    deliveryVisible.value = false
    getList()
  } catch {
    // handled
  }
}

async function handleClose(row) {
  try {
    await ElMessageBox.confirm('Are you sure you want to close this order?', 'Confirm', {
      type: 'warning', confirmButtonText: 'Yes', cancelButtonText: 'Cancel'
    })
    await closeOrder([row.id])
    ElMessage.success('Order closed')
    getList()
  } catch {
    // cancelled
  }
}

onMounted(() => getList())
</script>

<style scoped>
.search-card { margin-bottom: 16px; }
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.table-title { font-size: 16px; font-weight: bold; color: #303133; }
</style>

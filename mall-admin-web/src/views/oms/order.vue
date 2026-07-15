<template>
  <div class="order-page">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderSn" placeholder="搜索订单号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 140px">
            <el-option label="待付款" :value="0" />
            <el-option label="待发货" :value="1" />
            <el-option label="已发货" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已关闭" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <div class="table-header">
        <span class="table-title">订单管理</span>
      </div>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderSn" label="订单号" min-width="180" show-overflow-tooltip />
        <el-table-column prop="memberUsername" label="用户" width="120" />
        <el-table-column prop="totalAmount" label="金额" width="120">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="payAmount" label="已付" width="100">
          <template #default="{ row }">¥{{ row.payAmount }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="160" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openDetail(row)">详情</el-button>
            <el-button size="small" type="success" link @click="handleDelivery(row)" :disabled="row.status !== 1">发货</el-button>
            <el-button size="small" type="danger" link @click="handleClose(row)" :disabled="row.status === 4 || row.status === 3">关闭</el-button>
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
    <el-dialog v-model="detailVisible" title="订单详情" width="700px">
      <template v-if="detailData">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号" :span="2">{{ detailData.orderSn }}</el-descriptions-item>
          <el-descriptions-item label="用户">{{ detailData.memberUsername }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ statusLabel(detailData.status) }}</el-descriptions-item>
          <el-descriptions-item label="金额">¥{{ detailData.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="已付">¥{{ detailData.payAmount }}</el-descriptions-item>
          <el-descriptions-item label="运费">¥{{ detailData.freightAmount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="支付方式">{{ detailData.payType === 0 ? '在线支付' : '线下支付' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
        </el-descriptions>
        <el-divider />
        <h4>订单商品</h4>
        <el-table :data="detailData.orderItemList || []" border size="small">
          <el-table-column prop="productName" label="商品" min-width="150" show-overflow-tooltip />
          <el-table-column prop="productQuantity" label="数量" width="80" />
          <el-table-column prop="productPrice" label="价格" width="100">
            <template #default="{ row }">¥{{ row.productPrice }}</template>
          </el-table-column>
          <el-table-column prop="productSubTotal" label="小计" width="100">
            <template #default="{ row }">¥{{ row.productSubTotal }}</template>
          </el-table-column>
        </el-table>
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- Delivery Dialog -->
    <el-dialog v-model="deliveryVisible" title="发货" width="500px">
      <el-form ref="deliveryFormRef" :model="deliveryForm" label-width="100px">
        <el-form-item label="配送公司" prop="deliveryCompany" :rules="[{ required: true, message: '请输入配送公司', trigger: 'blur' }]">
          <el-input v-model="deliveryForm.deliveryCompany" />
        </el-form-item>
        <el-form-item label="物流单号" prop="deliverySn" :rules="[{ required: true, message: '请输入物流单号', trigger: 'blur' }]">
          <el-input v-model="deliveryForm.deliverySn" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deliveryVisible = false">取消</el-button>
        <el-button type="primary" @click="handleDeliveryConfirm">确定</el-button>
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
  const map = { 0: '待付款', 1: '待发货', 2: '已发货', 3: '已完成', 4: '已关闭' }
  return map[status] || '未知'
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
    ElMessage.success('发货成功')
    deliveryVisible.value = false
    getList()
  } catch {
    // handled
  }
}

async function handleClose(row) {
  try {
    await ElMessageBox.confirm('确定要关闭该订单吗？', '提示', {
      type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消'
    })
    await closeOrder([row.id])
    ElMessage.success('订单已关闭')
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

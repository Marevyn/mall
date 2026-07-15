<template>
  <div class="cart-page">
    <div class="loading-container" v-if="loading">
      <el-skeleton :rows="5" animated />
    </div>
    <template v-else>
      <el-card shadow="never">
        <template #header>
          <span class="card-title">购物车</span>
        </template>
        <el-table :data="cartList" style="width:100%" v-if="cartList.length > 0">
          <el-table-column label="商品" min-width="300">
            <template #default="{ row }">
              <div class="cart-product" @click="$router.push('/product/' + row.productId)">
                <el-image :src="row.productPic" fit="contain" class="cart-img">
                  <template #error><div class="img-placeholder-sm">暂无图片</div></template>
                </el-image>
                <span class="cart-product-name">{{ row.productName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120">
            <template #default="{ row }">&yen;{{ row.price }}</template>
          </el-table-column>
          <el-table-column label="数量" width="180">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="1" :max="99" size="small" @change="(val) => handleQtyChange(row, val)" />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="120">
            <template #default="{ row }"><span class="subtotal">&yen;{{ (row.price * row.quantity).toFixed(2) }}</span></template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }"><el-button type="danger" link @click="handleDelete(row)">删除</el-button></template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="购物车为空">
          <el-button type="primary" @click="$router.push('/')">去购物</el-button>
        </el-empty>
      </el-card>

      <el-card shadow="never" class="summary-card" v-if="cartList.length > 0">
        <div class="summary-row">
          <span class="summary-label">商品总数</span><span>{{ totalCount }}</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">合计金额</span>
          <span class="total-amount">&yen;{{ totalAmount.toFixed(2) }}</span>
        </div>
        <el-button type="primary" size="large" @click="handleCheckout" :loading="checkoutLoading" class="checkout-btn">结算</el-button>
      </el-card>

      <!-- 付款确认弹窗 -->
      <el-dialog v-model="payVisible" title="订单确认" width="420px" :close-on-click-modal="false">
        <div v-if="orderResult" class="pay-content">
          <p class="pay-info">订单编号：<b>{{ orderResult.orderSn }}</b></p>
          <p class="pay-info">应付金额：<b class="pay-amount">&yen;{{ totalAmount.toFixed(2) }}</b></p>
          <p class="pay-info">请选择支付方式</p>
        </div>
        <template #footer>
          <el-button @click="handlePayCancel">取消订单</el-button>
          <el-button type="warning" @click="handlePayLater">稍后付款</el-button>
          <el-button type="primary" @click="handlePayNow">确认付款</el-button>
        </template>
      </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCartList, updateCartQuantity, deleteCartItem } from '@/api/cart'
import { createOrder } from '@/api/order'
import { payOrder } from '@/api/order'
import { cancelOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const cartList = ref([])
const checkoutLoading = ref(false)
const payVisible = ref(false)
const orderResult = ref(null)
const totalCount = computed(() => cartList.value.reduce((sum, item) => sum + item.quantity, 0))
const totalAmount = computed(() => cartList.value.reduce((sum, item) => sum + item.price * item.quantity, 0))

async function fetchCart() {
  loading.value = true
  try {
    const res = await getCartList()
    cartList.value = res.data || []
  } catch (e) { console.error('Failed to load cart', e)
  } finally { loading.value = false }
}
async function handleQtyChange(row, newQty) {
  try { await updateCartQuantity(row.id, newQty) } catch (e) {}
}
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该商品吗？', '确认', { type: 'warning' })
    await deleteCartItem(row.id)
    cartList.value = cartList.value.filter((item) => item.id !== row.id)
    ElMessage.success('已删除')
  } catch (e) {}
}
async function handleCheckout() {
  if (!userStore.isLoggedIn) { ElMessage.warning('请先登录'); router.push('/login'); return }
  checkoutLoading.value = true
  try {
    const res = await createOrder({ payType: 0 })
    if (res.code === 200) {
      orderResult.value = res.data
      payVisible.value = true
    }
  } catch (e) { ElMessage.error('下单失败，请重试')
  } finally { checkoutLoading.value = false }
}
async function handlePayNow() {
  try {
    await payOrder(orderResult.value.orderId, 0)
    ElMessage.success('付款成功，订单已创建')
    payVisible.value = false
    cartList.value = []
    router.push('/orders')
  } catch (e) { ElMessage.error('付款失败') }
}
async function handlePayLater() {
  ElMessage.success('订单已创建，请尽快付款')
  payVisible.value = false
  cartList.value = []
  router.push('/orders')
}
async function handlePayCancel() {
  try {
    await cancelOrder(orderResult.value.orderId)
    ElMessage.info('订单已取消')
    payVisible.value = false
    fetchCart()
  } catch (e) { ElMessage.error('取消失败') }
}
onMounted(() => {
  if (!userStore.isLoggedIn) { router.push('/login'); return }
  fetchCart()
})
</script>

<style scoped>
.cart-page { max-width: 1000px; margin: 0 auto; padding: 20px; }
.cart-product { display: flex; align-items: center; gap: 12px; cursor: pointer; }
.cart-img { width: 60px; height: 60px; border-radius: 4px; }
.cart-product-name { font-size: 14px; }
.subtotal { color: #e4393c; font-weight: bold; }
.summary-card { margin-top: 16px; text-align: right; }
.summary-row { display: flex; justify-content: flex-end; gap: 40px; margin-bottom: 12px; font-size: 15px; }
.summary-label { color: #666; }
.total-amount { color: #e4393c; font-size: 22px; font-weight: bold; }
.checkout-btn { margin-top: 12px; min-width: 160px; }
.pay-content { text-align: center; }
.pay-info { margin: 12px 0; font-size: 16px; }
.pay-amount { color: #e4393c; font-size: 24px; }
</style>

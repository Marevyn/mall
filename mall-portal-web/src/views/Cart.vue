<template>
  <div class="cart-page">
    <div class="loading-container" v-if="loading">
      <el-skeleton :rows="5" animated />
    </div>
    <template v-else>
      <el-card shadow="never">
        <template #header>
          <span class="card-title">Shopping Cart</span>
        </template>
        <el-table
          :data="cartList"
          style="width:100%"
          v-if="cartList.length > 0"
        >
          <el-table-column label="Product" min-width="300">
            <template #default="{ row }">
              <div class="cart-product" @click="$router.push('/product/' + row.productId)">
                <el-image :src="row.productPic" fit="contain" class="cart-img">
                  <template #error>
                    <div class="img-placeholder-sm">No Image</div>
                  </template>
                </el-image>
                <span class="cart-product-name">{{ row.productName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="Price" width="120">
            <template #default="{ row }">
              &yen;{{ row.price }}
            </template>
          </el-table-column>
          <el-table-column label="Quantity" width="180">
            <template #default="{ row }">
              <el-input-number
                v-model="row.quantity"
                :min="1"
                :max="99"
                size="small"
                @change="(val) => handleQtyChange(row, val)"
              />
            </template>
          </el-table-column>
          <el-table-column label="Subtotal" width="120">
            <template #default="{ row }">
              <span class="subtotal">&yen;{{ (row.price * row.quantity).toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="Actions" width="100">
            <template #default="{ row }">
              <el-button type="danger" link @click="handleDelete(row)">Delete</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="Your cart is empty" />
      </el-card>

      <!-- Summary -->
      <el-card shadow="never" class="summary-card" v-if="cartList.length > 0">
        <div class="summary-row">
          <span class="summary-label">Total Items</span>
          <span>{{ totalCount }}</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">Total Amount</span>
          <span class="total-amount">&yen;{{ totalAmount.toFixed(2) }}</span>
        </div>
        <el-button type="primary" size="large" @click="handleCheckout" :loading="checkoutLoading" class="checkout-btn">
          Checkout
        </el-button>
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCartList, updateCartQuantity, deleteCartItem } from '@/api/cart'
import { createOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const cartList = ref([])
const checkoutLoading = ref(false)

const totalCount = computed(() => cartList.value.reduce((sum, item) => sum + item.quantity, 0))
const totalAmount = computed(() => cartList.value.reduce((sum, item) => sum + item.price * item.quantity, 0))

async function fetchCart() {
  loading.value = true
  try {
    const res = await getCartList()
    cartList.value = res.data || []
  } catch (e) {
    console.error('Failed to load cart', e)
  } finally {
    loading.value = false
  }
}

async function handleQtyChange(row, newQty) {
  try {
    await updateCartQuantity(row.id, newQty)
  } catch (e) {
    console.error('Update quantity failed', e)
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('Delete this item?', 'Confirm', { type: 'warning' })
    await deleteCartItem(row.id)
    cartList.value = cartList.value.filter((item) => item.id !== row.id)
    ElMessage.success('Deleted')
  } catch (e) {
    // cancelled or error
  }
}

async function handleCheckout() {
  checkoutLoading.value = true
  try {
    const res = await createOrder({ cartIds: cartList.value.map((item) => item.id) })
    ElMessage.success('Order created successfully')
    router.push('/orders')
  } catch (e) {
    console.error('Checkout failed', e)
  } finally {
    checkoutLoading.value = false
  }
}

onMounted(() => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('Please login first')
    router.push('/login')
    return
  }
  fetchCart()
})
</script>

<style scoped>
.cart-page {
  min-height: 400px;
}
.loading-container {
  padding: 40px;
}
.card-title {
  font-weight: 600;
  font-size: 16px;
}
.cart-product {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}
.cart-img {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  flex-shrink: 0;
}
.img-placeholder-sm {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #ccc;
  font-size: 11px;
}
.cart-product-name {
  font-size: 14px;
}
.subtotal {
  color: #e4393c;
  font-weight: 600;
}
.summary-card {
  margin-top: 20px;
  text-align: right;
}
.summary-row {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
  padding: 8px 0;
  font-size: 14px;
}
.summary-label {
  color: #999;
}
.total-amount {
  color: #e4393c;
  font-size: 20px;
  font-weight: 700;
}
.checkout-btn {
  margin-top: 8px;
}
</style>

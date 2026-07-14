<template>
  <div class="product-detail-page">
    <div class="loading-container" v-if="loading">
      <el-skeleton :rows="8" animated />
    </div>
    <template v-else-if="product">
      <el-row :gutter="30">
        <!-- Product Image -->
        <el-col :span="10">
          <el-card shadow="never">
            <el-image
              :src="product.pic"
              fit="contain"
              class="detail-image"
            >
              <template #error>
                <div class="img-placeholder">No Image</div>
              </template>
            </el-image>
          </el-card>
        </el-col>
        <!-- Product Info -->
        <el-col :span="14">
          <h2 class="product-title">{{ product.name }}</h2>
          <p class="product-subtitle" v-if="product.subTitle">{{ product.subTitle }}</p>
          <div class="price-section">
            <span class="price-label">Price</span>
            <span class="price-value">&yen;{{ product.price }}</span>
            <span class="original-price" v-if="product.originalPrice">
              &yen;{{ product.originalPrice }}
            </span>
          </div>
          <div class="info-row">
            <span class="info-label">Brand</span>
            <span>{{ product.brandName || '-' }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">Sales</span>
            <span>{{ product.sale || 0 }}</span>
          </div>
          <div class="info-row" v-if="product.stock !== undefined">
            <span class="info-label">Stock</span>
            <span>{{ product.stock }}</span>
          </div>
          <!-- Quantity -->
          <div class="qty-section">
            <span class="info-label">Quantity</span>
            <el-input-number v-model="quantity" :min="1" :max="product.stock || 99" size="small" />
          </div>
          <!-- Buttons -->
          <div class="action-buttons">
            <el-button type="primary" size="large" @click="handleAddToCart" :loading="addLoading">
              Add to Cart
            </el-button>
            <el-button size="large" @click="$router.push('/cart')">
              View Cart
            </el-button>
          </div>
        </el-col>
      </el-row>

      <!-- Product Description -->
      <el-card shadow="never" class="desc-section">
        <template #header>
          <span class="section-title">Product Details</span>
        </template>
        <div v-if="product.description" v-html="product.description" class="desc-content"></div>
        <el-empty v-else description="No description" />
      </el-card>
    </template>
    <el-empty v-else description="Product not found" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getProductDetail } from '@/api/product'
import { addToCart } from '@/api/cart'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(true)
const product = ref(null)
const quantity = ref(1)
const addLoading = ref(false)

async function fetchDetail() {
  loading.value = true
  try {
    const res = await getProductDetail(route.params.id)
    product.value = res.data || null
  } catch (e) {
    console.error('Failed to load product', e)
  } finally {
    loading.value = false
  }
}

async function handleAddToCart() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('Please login first')
    return
  }
  addLoading.value = true
  try {
    await addToCart({
      productId: product.value.id,
      quantity: quantity.value,
    })
    ElMessage.success('Added to cart')
  } catch (e) {
    console.error('Add to cart failed', e)
  } finally {
    addLoading.value = false
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.product-detail-page {
  min-height: 400px;
}
.loading-container {
  padding: 40px;
}
.detail-image {
  width: 100%;
  height: 400px;
  object-fit: contain;
}
.img-placeholder {
  width: 100%;
  height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #ccc;
  font-size: 14px;
}
.product-title {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 8px;
}
.product-subtitle {
  color: #999;
  font-size: 14px;
  margin-bottom: 16px;
}
.price-section {
  background: #fef0f0;
  padding: 12px 16px;
  border-radius: 4px;
  margin-bottom: 20px;
}
.price-label {
  font-size: 13px;
  color: #666;
  margin-right: 8px;
}
.price-value {
  color: #e4393c;
  font-size: 28px;
  font-weight: 700;
}
.original-price {
  color: #999;
  font-size: 14px;
  text-decoration: line-through;
  margin-left: 12px;
}
.info-row {
  display: flex;
  padding: 8px 0;
  border-bottom: 1px dashed #f0f0f0;
  font-size: 14px;
}
.info-label {
  color: #999;
  width: 80px;
  flex-shrink: 0;
}
.qty-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 16px;
  padding: 8px 0;
}
.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}
.desc-section {
  margin-top: 24px;
}
.section-title {
  font-weight: 600;
  font-size: 16px;
}
.desc-content {
  line-height: 1.8;
  font-size: 14px;
  color: #333;
}
</style>

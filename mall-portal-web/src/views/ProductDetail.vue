<template>
  <div class="product-detail-page">
    <div class="loading-container" v-if="loading">
      <el-skeleton :rows="8" animated />
    </div>
    <template v-else-if="product">
      <el-row :gutter="40">
        <!-- Product Image -->
        <el-col :xs="24" :md="10">
          <el-card shadow="never" class="image-card">
            <el-image
              :src="product.pic"
              fit="contain"
              class="detail-image"
            >
              <template #error>
                <div class="img-placeholder">
                  <el-icon :size="48"><Picture /></el-icon>
                  <p>暂无图片</p>
                </div>
              </template>
            </el-image>
          </el-card>
        </el-col>
        <!-- Product Info -->
        <el-col :xs="24" :md="14">
          <h2 class="product-title">{{ product.name }}</h2>
          <p class="product-subtitle" v-if="product.subTitle">{{ product.subTitle }}</p>

          <!-- Price Section -->
          <div class="price-section">
            <div class="price-row">
              <span class="price-label">价格</span>
              <span class="price-value">&yen;{{ product.price }}</span>
              <span class="original-price" v-if="product.originalPrice">
                &yen;{{ product.originalPrice }}
              </span>
            </div>
          </div>

          <!-- Info Rows -->
          <el-descriptions :column="1" border size="small" class="info-descriptions">
            <el-descriptions-item label="品牌">{{ product.brandName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="销量">{{ product.sale || 0 }}</el-descriptions-item>
            <el-descriptions-item label="库存" v-if="product.stock !== undefined">{{ product.stock }}</el-descriptions-item>
          </el-descriptions>

          <!-- Quantity -->
          <div class="qty-section">
            <span class="qty-label">数量</span>
            <el-input-number
              v-model="quantity"
              :min="1"
              :max="product.stock || 99"
              size="default"
              controls-position="right"
            />
            <span class="stock-hint" v-if="product.stock">(库存 {{ product.stock }} 件)</span>
          </div>

          <!-- Buttons -->
          <div class="action-buttons">
            <el-button
              type="danger"
              size="large"
              @click="handleAddToCart"
              :loading="addLoading"
              round
              class="cart-btn"
            >
              加入购物车
            </el-button>
            <el-button
              size="large"
              @click="$router.push('/cart')"
              round
            >
              查看购物车
            </el-button>
          </div>
        </el-col>
      </el-row>

      <!-- Product Description -->
      <el-card shadow="never" class="desc-section">
        <template #header>
          <span class="section-title">商品详情</span>
        </template>
        <div v-if="product.description" v-html="product.description" class="desc-content"></div>
        <el-empty v-else description="暂无描述" />
      </el-card>
    </template>
    <el-empty v-else description="商品未找到" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Picture } from '@element-plus/icons-vue'
import { getProductDetail } from '@/api/product'
import { addToCart } from '@/api/cart'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(true)
const product = ref(null)
const skuStockList = ref([])
const quantity = ref(1)
const addLoading = ref(false)

async function fetchDetail() {
  loading.value = true
  try {
    const res = await getProductDetail(route.params.id)
    product.value = res.data?.product || null
    skuStockList.value = res.data?.skuStockList || []
  } catch (e) {
    console.error('Failed to load product', e)
  } finally {
    loading.value = false
  }
}

async function handleAddToCart() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  addLoading.value = true
  try {
    const sku = skuStockList.value.length > 0 ? skuStockList.value[0] : null
    await addToCart({
      productId: product.value.id,
      productSkuId: sku ? sku.id : product.value.id,
      quantity: quantity.value,
      price: product.value.price,
      productName: product.value.name,
      productPic: product.value.pic,
    })
    ElMessage.success('已加入购物车')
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

/* Image */
.image-card {
  border-radius: 8px;
  overflow: hidden;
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
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fafafa;
  color: #ccc;
  gap: 8px;
}
.img-placeholder p {
  font-size: 13px;
  color: #ccc;
}

/* Title */
.product-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 8px;
  line-height: 1.4;
}
.product-subtitle {
  color: #999;
  font-size: 14px;
  margin-bottom: 20px;
}

/* Price */
.price-section {
  background: linear-gradient(135deg, #fff5f5 0%, #fff0f0 100%);
  padding: 16px 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  border: 1px solid #ffe0e0;
}
.price-row {
  display: flex;
  align-items: baseline;
  gap: 12px;
}
.price-label {
  font-size: 14px;
  color: #666;
}
.price-value {
  color: #e4393c;
  font-size: 32px;
  font-weight: 700;
  letter-spacing: -1px;
}
.original-price {
  color: #bbb;
  font-size: 16px;
  text-decoration: line-through;
}

/* Info Descriptions */
.info-descriptions {
  margin-bottom: 20px;
}
.info-descriptions :deep(.el-descriptions__label) {
  color: #999;
  font-weight: 400;
  width: 80px;
}

/* Quantity */
.qty-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin: 20px 0;
  padding: 12px 0;
}
.qty-label {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}
.stock-hint {
  font-size: 13px;
  color: #999;
}

/* Action Buttons */
.action-buttons {
  display: flex;
  gap: 16px;
  margin-top: 8px;
}
.cart-btn {
  min-width: 160px;
  font-size: 16px;
}

/* Description */
.desc-section {
  margin-top: 32px;
  border-radius: 8px;
}
.section-title {
  font-weight: 600;
  font-size: 16px;
  padding-left: 8px;
  border-left: 3px solid #e4393c;
}
.desc-content {
  line-height: 1.8;
  font-size: 14px;
  color: #333;
}

@media (max-width: 768px) {
  .detail-image {
    height: 280px;
  }
  .product-title {
    font-size: 20px;
    margin-top: 16px;
  }
  .price-value {
    font-size: 26px;
  }
  .action-buttons {
    flex-direction: column;
  }
  .cart-btn {
    width: 100%;
  }
}
</style>

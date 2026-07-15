<template>
  <div class="home-page">
    <div class="loading-container" v-if="loading">
      <el-skeleton :rows="6" animated />
    </div>
    <template v-else>
      <!-- Hero Banner -->
      <div class="hero-banner">
        <div class="banner-content">
          <h1 class="banner-title">品质生活，从这里开始</h1>
          <p class="banner-subtitle">精选好物，尽在 MALL 商城</p>
          <el-button type="danger" size="large" round @click="$router.push('/search')">立即选购</el-button>
        </div>
      </div>

      <!-- Category Cards -->
      <section class="section">
        <h2 class="section-title">商品分类</h2>
        <el-row :gutter="16">
          <el-col
            :xs="12" :sm="8" :md="6"
            v-for="cat in categories"
            :key="cat.id"
          >
            <el-card
              shadow="hover"
              class="category-card"
              @click="handleCategorySelect(String(cat.id))"
            >
              <div class="category-card-inner">
                <el-icon :size="32" color="#e4393c"><ShoppingBag /></el-icon>
                <p class="category-name">{{ cat.name }}</p>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </section>

      <!-- Hot Products -->
      <section class="section">
        <h2 class="section-title">热门商品</h2>
        <div class="product-grid">
          <el-card
            v-for="item in productList"
            :key="item.id"
            shadow="hover"
            class="product-item"
            @click="$router.push('/product/' + item.id)"
          >
            <el-image
              :src="item.pic"
              fit="contain"
              class="product-img"
            >
              <template #error>
                <div class="img-placeholder">
                  <el-icon :size="32"><Picture /></el-icon>
                </div>
              </template>
            </el-image>
            <div class="product-info">
              <p class="product-name">{{ item.name }}</p>
              <div class="product-meta">
                <span class="product-price">&yen;{{ item.price }}</span>
                <span class="product-sales" v-if="item.sale">已售 {{ item.sale }}</span>
              </div>
            </div>
          </el-card>
        </div>
        <el-empty v-if="productList.length === 0" description="暂无商品" />
      </section>

      <!-- Recommended Brands -->
      <section class="section brand-section">
        <h2 class="section-title">推荐品牌</h2>
        <el-row :gutter="16">
          <el-col
            :xs="12" :sm="8" :md="6"
            v-for="brand in recommendBrands"
            :key="brand.id"
          >
            <el-card shadow="hover" class="brand-item" @click="goToBrand(brand.id)">
              <el-image :src="brand.logo" fit="contain" class="brand-logo">
                <template #error>
                  <div class="img-placeholder">
                    <el-icon :size="28"><Collection /></el-icon>
                  </div>
                </template>
              </el-image>
              <p class="brand-name">{{ brand.name }}</p>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-if="recommendBrands.length === 0" description="暂无品牌推荐" />
      </section>

    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Picture, Collection, ShoppingBag } from '@element-plus/icons-vue'
import { getCategoryTree } from '@/api/product'
import { getRecommendBrandList } from '@/api/brand'
import { searchProducts } from '@/api/product'

const router = useRouter()
const loading = ref(true)
const categories = ref([])
const activeCategory = ref('')
const productList = ref([])
const recommendBrands = ref([])

async function fetchCategories() {
  try {
    const res = await getCategoryTree()
    categories.value = res.data || []
    if (categories.value.length > 0) {
      activeCategory.value = '0'
      fetchProducts(null)
    }
  } catch (e) {
    console.error('Failed to load categories', e)
  }
}

async function fetchProducts(categoryId) {
  try {
    const params = { pageNum: 1, pageSize: 8 }
    if (categoryId) params.productCategoryId = categoryId
    const res = await searchProducts(params)
    productList.value = res.data?.list || []
  } catch (e) {
    console.error('Failed to load products', e)
  }
}

async function fetchRecommendBrands() {
  try {
    const res = await getRecommendBrandList()
    recommendBrands.value = res.data || []
  } catch (e) {
    console.error('Failed to load brands', e)
  }
}

function handleCategorySelect(index) {
  router.push('/search?categoryId=' + index)
}

function goToBrand(id) {
  router.push('/search?brandId=' + id)
}

onMounted(async () => {
  loading.value = true
  await Promise.all([fetchCategories(), fetchRecommendBrands()])
  loading.value = false
})
</script>

<style scoped>
.home-page {
  min-height: 400px;
}
.loading-container {
  padding: 40px;
}

/* Hero Banner */
.hero-banner {
  background: linear-gradient(135deg, #e4393c 0%, #ff6a6a 100%);
  border-radius: 12px;
  padding: 60px 40px;
  margin-bottom: 32px;
  text-align: center;
  color: #fff;
}
.banner-title {
  font-size: 36px;
  font-weight: 700;
  margin-bottom: 12px;
}
.banner-subtitle {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 24px;
}

/* Section */
.section {
  margin-bottom: 32px;
}
.section-title {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 20px;
  padding-left: 12px;
  border-left: 4px solid #e4393c;
  line-height: 1;
}

/* Category Card */
.category-card {
  cursor: pointer;
  margin-bottom: 16px;
  transition: transform 0.25s, box-shadow 0.25s;
}
.category-card:hover {
  transform: translateY(-4px);
}
.category-card-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
  gap: 12px;
}
.category-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

/* Product Grid */
.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.product-item {
  cursor: pointer;
  transition: transform 0.25s, box-shadow 0.25s;
  border-radius: 8px;
  overflow: hidden;
}
.product-item:hover {
  transform: translateY(-6px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}
.product-img {
  width: 100%;
  height: 180px;
  object-fit: contain;
  padding: 12px;
}
.img-placeholder {
  width: 100%;
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafafa;
  color: #ccc;
}
.product-info {
  padding: 12px;
}
.product-name {
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 8px;
}
.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.product-price {
  color: #e4393c;
  font-weight: 600;
  font-size: 18px;
}
.product-sales {
  font-size: 12px;
  color: #999;
}

/* Brand Section */
.brand-section {
  background: #fff;
  padding: 0 0 16px 0;
  border-radius: 8px;
}
.brand-item {
  cursor: pointer;
  text-align: center;
  margin-bottom: 16px;
  transition: transform 0.25s;
}
.brand-item:hover {
  transform: translateY(-4px);
}
.brand-logo {
  width: 100%;
  height: 80px;
  object-fit: contain;
  padding: 8px;
}
.brand-name {
  margin-top: 8px;
  font-size: 13px;
  font-weight: 500;
}

@media (max-width: 768px) {
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .hero-banner {
    padding: 40px 20px;
  }
  .banner-title {
    font-size: 26px;
  }
}
</style>

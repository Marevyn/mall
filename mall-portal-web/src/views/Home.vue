<template>
  <div class="home-page">
    <div class="loading-container" v-if="loading">
      <el-skeleton :rows="6" animated />
    </div>
    <template v-else>
      <!-- Category + Product Grid -->
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card shadow="hover" class="category-card">
            <template #header>
              <span class="card-title">Categories</span>
            </template>
            <el-menu
              :default-active="activeCategory"
              @select="handleCategorySelect"
            >
              <el-menu-item
                v-for="cat in categories"
                :key="cat.id"
                :index="String(cat.id)"
              >
                {{ cat.name }}
              </el-menu-item>
            </el-menu>
          </el-card>
        </el-col>
        <el-col :span="18">
          <el-card shadow="never" class="product-grid-card">
            <template #header>
              <div class="grid-header">
                <span class="card-title">{{ activeCategoryName || 'All Products' }}</span>
              </div>
            </template>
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
                    <div class="img-placeholder">No Image</div>
                  </template>
                </el-image>
                <div class="product-info">
                  <p class="product-name">{{ item.name }}</p>
                  <p class="product-price">&yen;{{ item.price }}</p>
                </div>
              </el-card>
            </div>
            <el-empty v-if="productList.length === 0" description="No products" />
          </el-card>
        </el-col>
      </el-row>

      <!-- Recommended Brands -->
      <el-card shadow="never" class="brand-section">
        <template #header>
          <span class="card-title">Recommended Brands</span>
        </template>
        <el-row :gutter="16">
          <el-col
            :span="6"
            v-for="brand in recommendBrands"
            :key="brand.id"
          >
            <el-card shadow="hover" class="brand-item" @click="goToBrand(brand.id)">
              <el-image :src="brand.logo" fit="contain" class="brand-logo">
                <template #error>
                  <div class="img-placeholder">No Image</div>
                </template>
              </el-image>
              <p class="brand-name">{{ brand.name }}</p>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-if="recommendBrands.length === 0" description="No brands" />
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCategoryTree } from '@/api/product'
import { getRecommendBrandList } from '@/api/brand'
import { searchProducts } from '@/api/product'

const router = useRouter()
const loading = ref(true)
const categories = ref([])
const activeCategory = ref('')
const activeCategoryName = ref('All Products')
const productList = ref([])
const recommendBrands = ref([])

async function fetchCategories() {
  try {
    const res = await getCategoryTree()
    categories.value = res.data || []
    if (categories.value.length > 0) {
      activeCategory.value = String(categories.value[0].id)
      activeCategoryName.value = categories.value[0].name
      fetchProducts(categories.value[0].id)
    }
  } catch (e) {
    console.error('Failed to load categories', e)
  }
}

async function fetchProducts(categoryId) {
  try {
    const res = await searchProducts({ categoryId, pageNum: 1, pageSize: 20 })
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
  activeCategory.value = index
  const cat = categories.value.find((c) => String(c.id) === index)
  activeCategoryName.value = cat ? cat.name : 'All Products'
  fetchProducts(Number(index))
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
.card-title {
  font-weight: 600;
  font-size: 16px;
}
.category-card .el-menu {
  border-right: none;
}
.product-grid-card {
  min-height: 400px;
}
.grid-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.product-item {
  cursor: pointer;
  transition: transform 0.2s;
}
.product-item:hover {
  transform: translateY(-4px);
}
.product-img {
  width: 100%;
  height: 160px;
  object-fit: contain;
}
.img-placeholder {
  width: 100%;
  height: 160px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #ccc;
  font-size: 13px;
}
.product-info {
  padding: 8px 0;
}
.product-name {
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.product-price {
  color: #e4393c;
  font-weight: 600;
  font-size: 16px;
  margin-top: 4px;
}
.brand-section {
  margin-top: 20px;
}
.brand-item {
  cursor: pointer;
  text-align: center;
  margin-bottom: 16px;
}
.brand-logo {
  width: 100%;
  height: 80px;
  object-fit: contain;
}
.brand-name {
  margin-top: 8px;
  font-size: 13px;
  font-weight: 500;
}
</style>

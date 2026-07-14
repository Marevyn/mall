<template>
  <div class="search-page">
    <!-- Search Bar -->
    <el-card shadow="never" class="search-bar-card">
      <el-row :gutter="12" align="middle">
        <el-col :span="8">
          <el-input
            v-model="keyword"
            placeholder="Search products..."
            clearable
            @keyup.enter="handleSearch"
          />
        </el-col>
        <el-col :span="4">
          <el-select v-model="brandId" placeholder="Brand" clearable style="width:100%">
            <el-option
              v-for="b in brandList"
              :key="b.id"
              :label="b.name"
              :value="b.id"
            />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-select v-model="sortField" placeholder="Sort by" style="width:100%">
            <el-option label="Default" value="" />
            <el-option label="Price: Low to High" value="price_asc" />
            <el-option label="Price: High to Low" value="price_desc" />
            <el-option label="Sales" value="sale" />
          </el-select>
        </el-col>
        <el-col :span="2">
          <el-button type="primary" @click="handleSearch">Search</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- Results -->
    <div class="loading-container" v-if="loading">
      <el-skeleton :rows="6" animated />
    </div>
    <template v-else>
      <div class="product-grid">
        <el-card
          v-for="item in productList"
          :key="item.id"
          shadow="hover"
          class="product-item"
          @click="$router.push('/product/' + item.id)"
        >
          <el-image :src="item.pic" fit="contain" class="product-img">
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
      <el-empty v-if="productList.length === 0" description="No products found" />
      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="fetchProducts"
        />
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { searchProducts } from '@/api/product'
import { getBrandList } from '@/api/brand'

const route = useRoute()

const keyword = ref('')
const brandId = ref(undefined)
const sortField = ref('')
const loading = ref(false)
const productList = ref([])
const brandList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(20)

async function fetchProducts() {
  loading.value = true
  try {
    const params = {
      keyword: keyword.value || undefined,
      brandId: brandId.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    }
    if (sortField.value === 'price_asc') {
      params.sort = 'price'
      params.order = 'asc'
    } else if (sortField.value === 'price_desc') {
      params.sort = 'price'
      params.order = 'desc'
    } else if (sortField.value === 'sale') {
      params.sort = 'sale'
      params.order = 'desc'
    }
    const res = await searchProducts(params)
    productList.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('Search failed', e)
  } finally {
    loading.value = false
  }
}

async function fetchBrands() {
  try {
    const res = await getBrandList({ pageNum: 1, pageSize: 100 })
    brandList.value = res.data?.list || []
  } catch (e) {
    console.error('Failed to load brands', e)
  }
}

function handleSearch() {
  pageNum.value = 1
  fetchProducts()
}

onMounted(() => {
  if (route.query.keyword) keyword.value = route.query.keyword
  if (route.query.brandId) brandId.value = Number(route.query.brandId)
  fetchBrands()
  fetchProducts()
})
</script>

<style scoped>
.search-page {
  min-height: 400px;
}
.search-bar-card {
  margin-bottom: 20px;
}
.loading-container {
  padding: 40px;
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
.pagination-wrap {
  margin-top: 24px;
  text-align: center;
}
</style>

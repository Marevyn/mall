<template>
  <div class="search-page">
    <!-- Search Bar -->
    <el-card shadow="never" class="search-bar-card">
      <el-row :gutter="12" align="middle">
        <el-col :span="6">
          <el-input
            v-model="keyword"
            placeholder="搜索商品..."
            clearable
            @keyup.enter="handleSearch"
          />
        </el-col>
        <el-col :span="4">
          <el-select v-model="categoryId" placeholder="商品分类" clearable style="width:100%" @change="handleSearch">
            <el-option
              v-for="c in categoryList"
              :key="c.id"
              :label="c.name"
              :value="c.id"
            />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-select v-model="brandId" placeholder="品牌" clearable style="width:100%" @change="handleSearch">
            <el-option
              v-for="b in brandList"
              :key="b.id"
              :label="b.name"
              :value="b.id"
            />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-select v-model="sortField" placeholder="排序方式" style="width:100%">
            <el-option label="默认" value="" />
            <el-option label="价格从低到高" value="price_asc" />
            <el-option label="价格从高到低" value="price_desc" />
            <el-option label="按销量" value="sale" />
          </el-select>
        </el-col>
        <el-col :span="2">
          <el-button type="primary" @click="handleSearch">搜索</el-button>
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
              <div class="img-placeholder">暂无图片</div>
            </template>
          </el-image>
          <div class="product-info">
            <p class="product-name">{{ item.name }}</p>
            <p class="product-price">&yen;{{ item.price }}</p>
          </div>
        </el-card>
      </div>
      <el-empty v-if="productList.length === 0" description="暂无商品" />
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
import { searchProducts, getCategoryTree } from '@/api/product'
import { getRecommendBrandList } from '@/api/brand'

const route = useRoute()

const keyword = ref('')
const categoryId = ref(undefined)
const brandId = ref(undefined)
const sortField = ref('')
const loading = ref(false)
const productList = ref([])
const categoryList = ref([])
const brandList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(20)

async function fetchProducts() {
  loading.value = true
  try {
    const params = {
      keyword: keyword.value || undefined,
      productCategoryId: categoryId.value || undefined,
      brandId: brandId.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    }
    // Backend sort: 0->按相关度 1->按新品 2->按销量 3->价格从低到高 4->价格从高到低
    if (sortField.value === 'price_asc') {
      params.sort = 3
    } else if (sortField.value === 'price_desc') {
      params.sort = 4
    } else if (sortField.value === 'sale') {
      params.sort = 2
    }
    const res = await searchProducts(params)
    productList.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('搜索失败', e)
  } finally {
    loading.value = false
  }
}

async function fetchBrands() {
  try {
    const res = await getRecommendBrandList()
    brandList.value = res.data || []
  } catch (e) {
    console.error('加载品牌失败', e)
  }
}

function flattenCategories(categories, level = 0) {
  const flat = []
  if (!categories) return flat
  for (const c of categories) {
    flat.push({ ...c, level })
    if (c.children && c.children.length > 0) {
      flat.push(...flattenCategories(c.children, level + 1))
    }
  }
  return flat
}

async function fetchCategories() {
  try {
    const res = await getCategoryTree()
    categoryList.value = flattenCategories(res.data || [])
  } catch (e) {
    console.error('加载分类失败', e)
  }
}

function handleSearch() {
  pageNum.value = 1
  fetchProducts()
}

onMounted(() => {
  if (route.query.keyword) keyword.value = route.query.keyword
  if (route.query.brandId) brandId.value = Number(route.query.brandId)
  if (route.query.categoryId) categoryId.value = Number(route.query.categoryId)
  fetchBrands()
  fetchCategories()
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

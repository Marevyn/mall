<template>
  <div class="product-page">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="Product Name">
          <el-input v-model="searchForm.keyword" placeholder="Search product name" clearable />
        </el-form-item>
        <el-form-item label="Publish Status">
          <el-select v-model="searchForm.publishStatus" placeholder="All" clearable style="width: 140px">
            <el-option label="Published" :value="1" />
            <el-option label="Unpublished" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="Verify Status">
          <el-select v-model="searchForm.verifyStatus" placeholder="All" clearable style="width: 140px">
            <el-option label="Approved" :value="1" />
            <el-option label="Pending" :value="0" />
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
        <span class="table-title">Product Management</span>
        <el-button type="primary" @click="router.push('/pms/product/create')">+ Add Product</el-button>
      </div>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="Product Name" min-width="180" show-overflow-tooltip />
        <el-table-column prop="brandName" label="Brand" width="120" />
        <el-table-column prop="price" label="Price" width="100">
          <template #default="{ row }">${{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="Stock" width="80" />
        <el-table-column prop="publishStatus" label="Status" width="100">
          <template #default="{ row }">
            <el-tag :type="row.publishStatus === 1 ? 'success' : 'danger'">
              {{ row.publishStatus === 1 ? 'Published' : 'Draft' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sale" label="Sales" width="80" />
        <el-table-column label="Actions" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="handleEdit(row.id)">Edit</el-button>
            <el-button size="small" type="success" link @click="handleEdit(row.id)">Detail</el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getProductList } from '@/api/product'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)

const searchForm = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  publishStatus: null,
  verifyStatus: null
})

async function getList() {
  loading.value = true
  try {
    const params = { ...searchForm }
    if (params.publishStatus === null || params.publishStatus === '') {
      delete params.publishStatus
    }
    if (params.verifyStatus === null || params.verifyStatus === '') {
      delete params.verifyStatus
    }
    const res = await getProductList(params)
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
  searchForm.keyword = ''
  searchForm.publishStatus = null
  searchForm.verifyStatus = null
  searchForm.pageNum = 1
  getList()
}

function handleEdit(id) {
  router.push(`/pms/product/update/${id}`)
}

onMounted(() => getList())
</script>

<style scoped>
.search-card { margin-bottom: 16px; }
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.table-title { font-size: 16px; font-weight: bold; color: #303133; }
</style>

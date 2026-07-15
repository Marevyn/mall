<template>
  <div class="product-page">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="商品名称">
          <el-input v-model="searchForm.keyword" placeholder="搜索商品名称" clearable />
        </el-form-item>
        <el-form-item label="上架状态">
          <el-select v-model="searchForm.publishStatus" placeholder="全部" clearable style="width: 120px">
            <el-option label="已上架" :value="1" />
            <el-option label="未上架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="商品名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="brandName" label="品牌" width="100" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="publishStatus" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.publishStatus === 1 ? 'success' : 'info'">
              {{ row.publishStatus === 1 ? '已上架' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sale" label="销量" width="70" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="showDetail(row.id)">详情</el-button>
            <el-button size="small" type="warning" link @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="searchForm.pageNum"
        v-model:page-size="searchForm.pageSize"
        :total="total"
        :page-sizes="[5, 10, 20]"
        layout="total, sizes, prev, pager, next"
        @size-change="getList"
        @current-change="getList"
        background
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- Product Detail Dialog -->
    <el-dialog v-model="detailVisible" title="商品详情" width="700px">
      <el-descriptions v-if="product" :column="2" border>
        <el-descriptions-item label="商品名称">{{ product.name }}</el-descriptions-item>
        <el-descriptions-item label="品牌">{{ product.brandName }}</el-descriptions-item>
        <el-descriptions-item label="价格">¥{{ product.price }}</el-descriptions-item>
        <el-descriptions-item label="库存">{{ product.stock }}</el-descriptions-item>
        <el-descriptions-item label="销量">{{ product.sale }}</el-descriptions-item>
        <el-descriptions-item label="货号">{{ product.productSn || '-' }}</el-descriptions-item>
        <el-descriptions-item label="上架状态">
          <el-tag :type="product.publishStatus === 1 ? 'success' : 'info'">
            {{ product.publishStatus === 1 ? '已上架' : '草稿' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="新品状态">
          <el-tag :type="product.newStatus === 1 ? 'warning' : 'info'">
            {{ product.newStatus === 1 ? '新品' : '普通' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="副标题" :span="2">{{ product.subTitle || '-' }}</el-descriptions-item>
        <el-descriptions-item label="商品描述" :span="2">{{ product.description || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- Edit Product Dialog -->
    <el-dialog v-model="editVisible" title="编辑商品" width="500px">
      <el-form ref="editFormRef" :model="editForm" label-width="120px">
        <el-form-item label="商品名称">{{ editForm.name }}</el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="editForm.price" :min="0" :precision="2" style="width: 200px" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="editForm.stock" :min="0" style="width: 200px" />
        </el-form-item>
        <el-form-item label="上架状态" prop="publishStatus">
          <el-switch v-model="editForm.publishStatus" :active-value="1" :inactive-value="0" active-text="已上架" inactive-text="草稿" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="handleEditSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getProductList, getProduct, updateProduct } from '@/api/product'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const detailVisible = ref(false)
const product = ref(null)
const editVisible = ref(false)
const editLoading = ref(false)
const editForm = reactive({
  id: null,
  name: '',
  price: 0,
  stock: 0,
  publishStatus: 0
})

const searchForm = reactive({
  pageNum: 1, pageSize: 10, keyword: '', publishStatus: null, verifyStatus: null
})

async function getList() {
  loading.value = true
  try {
    const params = { ...searchForm }
    for (const k of ['publishStatus','verifyStatus']) {
      if (params[k] == null || params[k] === '') delete params[k]
    }
    const res = await getProductList(params)
    list.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || 0
  } catch { list.value = [] } finally { loading.value = false }
}

async function showDetail(id) {
  try {
    const res = await getProduct(id)
    if (res.code === 200 && res.data) {
      product.value = res.data
      detailVisible.value = true
    }
  } catch { ElMessage.error('加载商品详情失败') }
}

function openEdit(row) {
  editForm.id = row.id
  editForm.name = row.name
  editForm.price = row.price
  editForm.stock = row.stock
  editForm.publishStatus = row.publishStatus
  editVisible.value = true
}

async function handleEditSubmit() {
  editLoading.value = true
  try {
    await updateProduct(editForm.id, {
      price: editForm.price,
      stock: editForm.stock,
      publishStatus: editForm.publishStatus
    })
    ElMessage.success('更新成功')
    editVisible.value = false
    getList()
  } catch {
    // handled
  } finally {
    editLoading.value = false
  }
}

function handleSearch() { searchForm.pageNum = 1; getList() }
function resetSearch() {
  searchForm.keyword = ''; searchForm.publishStatus = null; searchForm.verifyStatus = null
  searchForm.pageNum = 1; getList()
}
onMounted(() => getList())
</script>

<style scoped>
.search-card { margin-bottom: 16px; }
</style>

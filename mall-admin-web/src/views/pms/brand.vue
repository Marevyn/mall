<template>
  <div class="brand-page">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="品牌名称">
          <el-input v-model="searchForm.keyword" placeholder="搜索品牌名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <div class="table-header">
        <span class="table-title">品牌管理</span>
        <el-button type="primary" @click="openDialog(null)">+ 添加品牌</el-button>
      </div>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="品牌名称" />
        <el-table-column prop="firstLetter" label="首字母" width="80" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="factoryStatus" label="制造商" width="100">
          <template #default="{ row }">
            <el-tag :type="row.factoryStatus === 1 ? 'success' : 'info'">
              {{ row.factoryStatus === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="showStatus" label="显示" width="80">
          <template #default="{ row }">
            <el-tag :type="row.showStatus === 1 ? 'success' : 'danger'">
              {{ row.showStatus === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" link @click="handleDelete(row.id)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="品牌名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="首字母" prop="firstLetter">
          <el-input v-model="form.firstLetter" maxlength="1" style="width: 80px" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="制造商" prop="factoryStatus">
          <el-switch v-model="form.factoryStatus" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="显示" prop="showStatus">
          <el-switch v-model="form.showStatus" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { getBrandList, createBrand, updateBrand, deleteBrand } from '@/api/brand'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const list = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)

const searchForm = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const form = reactive({
  name: '',
  firstLetter: '',
  sort: 0,
  factoryStatus: 0,
  showStatus: 1
})

const rules = {
  name: [{ required: true, message: '请输入品牌名称', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑品牌' : '添加品牌')

async function getList() {
  loading.value = true
  try {
    const res = await getBrandList({ ...searchForm })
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
  searchForm.pageNum = 1
  getList()
}

function openDialog(row) {
  if (row) {
    isEdit.value = true
    editId.value = row.id
    Object.assign(form, {
      name: row.name || '',
      firstLetter: row.firstLetter || '',
      sort: row.sort ?? 0,
      factoryStatus: row.factoryStatus ?? 0,
      showStatus: row.showStatus ?? 1
    })
  } else {
    isEdit.value = false
    editId.value = null
    Object.assign(form, { name: '', firstLetter: '', sort: 0, factoryStatus: 0, showStatus: 1 })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateBrand(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createBrand(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    getList()
  } catch {
    // handled
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定要删除该品牌吗？', '提示', {
      type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消'
    })
    await deleteBrand(id)
    ElMessage.success('删除成功')
    getList()
  } catch {
    // cancelled
  }
}

onMounted(() => getList())
</script>

<style scoped>
.search-card { margin-bottom: 16px; }
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.table-title { font-size: 16px; font-weight: bold; color: #303133; }
</style>

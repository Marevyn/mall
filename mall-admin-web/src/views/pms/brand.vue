<template>
  <div class="brand-page">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="Brand Name">
          <el-input v-model="searchForm.keyword" placeholder="Search brand name" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">Search</el-button>
          <el-button @click="resetSearch">Reset</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <div class="table-header">
        <span class="table-title">Brand Management</span>
        <el-button type="primary" @click="openDialog(null)">+ Add Brand</el-button>
      </div>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="Brand Name" />
        <el-table-column prop="firstLetter" label="Letter" width="80" />
        <el-table-column prop="sort" label="Sort" width="80" />
        <el-table-column prop="factoryStatus" label="Factory" width="100">
          <template #default="{ row }">
            <el-tag :type="row.factoryStatus === 1 ? 'success' : 'info'">
              {{ row.factoryStatus === 1 ? 'Yes' : 'No' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="showStatus" label="Show" width="80">
          <template #default="{ row }">
            <el-tag :type="row.showStatus === 1 ? 'success' : 'danger'">
              {{ row.showStatus === 1 ? 'Show' : 'Hide' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openDialog(row)">Edit</el-button>
            <el-button size="small" type="danger" link @click="handleDelete(row.id)">Delete</el-button>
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
        <el-form-item label="Brand Name" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="First Letter" prop="firstLetter">
          <el-input v-model="form.firstLetter" maxlength="1" style="width: 80px" />
        </el-form-item>
        <el-form-item label="Sort" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="Factory" prop="factoryStatus">
          <el-switch v-model="form.factoryStatus" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="Show" prop="showStatus">
          <el-switch v-model="form.showStatus" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">Confirm</el-button>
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
  name: [{ required: true, message: 'Please enter brand name', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? 'Edit Brand' : 'Add Brand')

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
      ElMessage.success('Updated successfully')
    } else {
      await createBrand(form)
      ElMessage.success('Created successfully')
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
    await ElMessageBox.confirm('Are you sure you want to delete this brand?', 'Confirm', {
      type: 'warning', confirmButtonText: 'Yes', cancelButtonText: 'Cancel'
    })
    await deleteBrand(id)
    ElMessage.success('Deleted successfully')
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

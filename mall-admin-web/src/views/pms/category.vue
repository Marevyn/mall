<template>
  <div class="category-page">
    <el-card>
      <div class="table-header">
        <span class="table-title">Category Management</span>
        <el-button type="primary" @click="openDialog(null)">+ Add Category</el-button>
      </div>
      <el-table :data="categoryTree" border stripe row-key="id" default-expand-all v-loading="loading"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="Category Name" />
        <el-table-column prop="productCount" label="Product Count" width="120" />
        <el-table-column prop="productUnit" label="Unit" width="80" />
        <el-table-column prop="sort" label="Sort" width="80" />
        <el-table-column prop="showStatus" label="Show" width="80">
          <template #default="{ row }">
            <el-tag :type="row.showStatus === 1 ? 'success' : 'danger'">
              {{ row.showStatus === 1 ? 'Show' : 'Hide' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="navStatus" label="Nav" width="80">
          <template #default="{ row }">
            <el-tag :type="row.navStatus === 1 ? 'success' : 'info'">
              {{ row.navStatus === 1 ? 'Yes' : 'No' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="250" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openDialog(row)">Edit</el-button>
            <el-button size="small" type="success" link @click="openDialog(null, row.id)">Add Child</el-button>
            <el-button size="small" type="danger" link @click="handleDelete(row.id)">Delete</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="Parent Category" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="categoryOptions"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="Select parent category (optional)"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="Category Name" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="Product Unit" prop="productUnit">
          <el-input v-model="form.productUnit" placeholder="e.g. piece, box" />
        </el-form-item>
        <el-form-item label="Sort" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="Show Status" prop="showStatus">
          <el-switch v-model="form.showStatus" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="Nav Status" prop="navStatus">
          <el-switch v-model="form.navStatus" :active-value="1" :inactive-value="0" />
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
import { getCategoryList, createCategory, updateCategory, deleteCategory } from '@/api/category'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const categoryTree = ref([])
const categoryOptions = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)

const form = reactive({
  parentId: null,
  name: '',
  productUnit: '',
  sort: 0,
  showStatus: 1,
  navStatus: 0
})

const rules = {
  name: [{ required: true, message: 'Please enter category name', trigger: 'blur' }]
}

const dialogTitle = computed(() => {
  if (isEdit.value) return 'Edit Category'
  return form.parentId ? 'Add Child Category' : 'Add Category'
})

async function getTree() {
  loading.value = true
  try {
    const res = await getCategoryList(0, { pageSize: 100 })
    categoryTree.value = res.data.list || res.data.records || []
    buildOptions(categoryTree.value)
  } catch {
    categoryTree.value = []
  } finally {
    loading.value = false
  }
}

function buildOptions(nodes) {
  categoryOptions.value = [{ id: 0, name: 'Root', children: flattenTree(nodes) }]
}

function flattenTree(nodes) {
  return (nodes || []).map(n => ({
    id: n.id,
    name: n.name,
    children: n.children ? flattenTree(n.children) : undefined
  }))
}

function openDialog(row, parentId) {
  if (row) {
    isEdit.value = true
    editId.value = row.id
    Object.assign(form, {
      parentId: row.parentId ?? null,
      name: row.name || '',
      productUnit: row.productUnit || '',
      sort: row.sort ?? 0,
      showStatus: row.showStatus ?? 1,
      navStatus: row.navStatus ?? 0
    })
  } else {
    isEdit.value = false
    editId.value = null
    Object.assign(form, { parentId: parentId ?? null, name: '', productUnit: '', sort: 0, showStatus: 1, navStatus: 0 })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateCategory(editId.value, form)
      ElMessage.success('Updated successfully')
    } else {
      await createCategory(form)
      ElMessage.success('Created successfully')
    }
    dialogVisible.value = false
    getTree()
  } catch {
    // handled
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('Are you sure you want to delete this category?', 'Confirm', {
      type: 'warning', confirmButtonText: 'Yes', cancelButtonText: 'Cancel'
    })
    await deleteCategory(id)
    ElMessage.success('Deleted successfully')
    getTree()
  } catch {
    // cancelled
  }
}

onMounted(() => getTree())
</script>

<style scoped>
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.table-title { font-size: 16px; font-weight: bold; color: #303133; }
</style>

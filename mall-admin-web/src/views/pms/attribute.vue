<template>
  <div class="attribute-page">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="Attribute Name">
          <el-input v-model="searchForm.name" placeholder="Search attribute name" clearable />
        </el-form-item>
        <el-form-item label="Type">
          <el-select v-model="searchForm.type" placeholder="All" clearable style="width: 140px">
            <el-option label="Spec" :value="0" />
            <el-option label="Parameter" :value="1" />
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
        <span class="table-title">Product Attribute Management</span>
        <el-button type="primary" @click="openDialog(null)">+ Add Attribute</el-button>
      </div>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="Attribute Name" />
        <el-table-column prop="attributeCategoryName" label="Category" />
        <el-table-column prop="type" label="Type" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 0 ? 'primary' : 'success'">
              {{ row.type === 0 ? 'Spec' : 'Parameter' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="inputType" label="Input Type" width="100">
          <template #default="{ row }">
            {{ row.inputType === 0 ? 'Manual' : 'List' }}
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="Sort" width="80" />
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="Attribute Name" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="Type" prop="type">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="Spec" :value="0" />
            <el-option label="Parameter" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="Input Type" prop="inputType">
          <el-select v-model="form.inputType" style="width: 100%">
            <el-option label="Manual Input" :value="0" />
            <el-option label="List Selection" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="Input List" prop="inputList" v-if="form.inputType === 1">
          <el-input v-model="form.inputList" type="textarea" :rows="3" placeholder="Comma separated values" />
        </el-form-item>
        <el-form-item label="Sort" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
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
import { getAttributeList, createAttribute, updateAttribute, deleteAttribute } from '@/api/attribute'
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
  name: '',
  type: null
})

const form = reactive({
  name: '',
  type: 0,
  inputType: 0,
  inputList: '',
  sort: 0
})

const rules = {
  name: [{ required: true, message: 'Please enter attribute name', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? 'Edit Attribute' : 'Add Attribute')

async function getList() {
  loading.value = true
  try {
    const params = { ...searchForm }
    if (params.type === null || params.type === '') delete params.type
    const res = await getAttributeList(params)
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
  searchForm.name = ''
  searchForm.type = null
  searchForm.pageNum = 1
  getList()
}

function openDialog(row) {
  if (row) {
    isEdit.value = true
    editId.value = row.id
    Object.assign(form, {
      name: row.name || '',
      type: row.type ?? 0,
      inputType: row.inputType ?? 0,
      inputList: row.inputList || '',
      sort: row.sort ?? 0
    })
  } else {
    isEdit.value = false
    editId.value = null
    Object.assign(form, { name: '', type: 0, inputType: 0, inputList: '', sort: 0 })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateAttribute(editId.value, form)
      ElMessage.success('Updated successfully')
    } else {
      await createAttribute(form)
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
    await ElMessageBox.confirm('Are you sure?', 'Confirm', {
      type: 'warning', confirmButtonText: 'Yes', cancelButtonText: 'Cancel'
    })
    await deleteAttribute(id)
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

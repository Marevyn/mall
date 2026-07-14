<template>
  <div class="member-page">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="Keyword">
          <el-input v-model="searchForm.keyword" placeholder="Search name/phone" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">Search</el-button>
          <el-button @click="resetSearch">Reset</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <div class="table-header">
        <span class="table-title">Member Levels</span>
        <el-button type="primary" @click="openDialog(null)">+ Add Member Level</el-button>
      </div>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="Level Name" />
        <el-table-column prop="growthPoint" label="Growth Point" />
        <el-table-column prop="defaultStatus" label="Default" width="80">
          <template #default="{ row }">
            <el-tag :type="row.defaultStatus === 1 ? 'success' : 'info'">
              {{ row.defaultStatus === 1 ? 'Yes' : 'No' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="freeFreightPoint" label="Free Freight Point" />
        <el-table-column prop="commentGrowthPoint" label="Comment Growth" />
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="130px">
        <el-form-item label="Level Name" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="Growth Point" prop="growthPoint">
          <el-input-number v-model="form.growthPoint" :min="0" />
        </el-form-item>
        <el-form-item label="Default Status" prop="defaultStatus">
          <el-switch v-model="form.defaultStatus" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="Free Freight Point" prop="freeFreightPoint">
          <el-input-number v-model="form.freeFreightPoint" :min="0" />
        </el-form-item>
        <el-form-item label="Comment Growth Point" prop="commentGrowthPoint">
          <el-input-number v-model="form.commentGrowthPoint" :min="0" />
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
import { getMemberList, createMember, updateMember, deleteMember } from '@/api/member'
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
  growthPoint: 0,
  defaultStatus: 0,
  freeFreightPoint: 0,
  commentGrowthPoint: 0
})

const rules = {
  name: [{ required: true, message: 'Please enter level name', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? 'Edit Member Level' : 'Add Member Level')

async function getList() {
  loading.value = true
  try {
    const res = await getMemberList({ ...searchForm })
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
      growthPoint: row.growthPoint ?? 0,
      defaultStatus: row.defaultStatus ?? 0,
      freeFreightPoint: row.freeFreightPoint ?? 0,
      commentGrowthPoint: row.commentGrowthPoint ?? 0
    })
  } else {
    isEdit.value = false
    editId.value = null
    Object.assign(form, { name: '', growthPoint: 0, defaultStatus: 0, freeFreightPoint: 0, commentGrowthPoint: 0 })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateMember(editId.value, form)
      ElMessage.success('Updated successfully')
    } else {
      await createMember(form)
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
    await deleteMember(id)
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

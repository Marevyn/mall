<template>
  <div class="role-page">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="Role Name">
          <el-input v-model="searchForm.keyword" placeholder="Search role name" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">Search</el-button>
          <el-button @click="resetSearch">Reset</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <div class="table-header">
        <span class="table-title">Role Management</span>
        <el-button type="primary" @click="openDialog(null)">+ Add Role</el-button>
      </div>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="Role Name" />
        <el-table-column prop="description" label="Description" />
        <el-table-column prop="status" label="Status" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? 'Active' : 'Disabled' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="Sort" width="80" />
        <el-table-column label="Actions" width="250" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openDialog(row)">Edit</el-button>
            <el-button size="small" type="warning" link @click="openMenuDialog(row)">Menus</el-button>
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

    <!-- Create/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="Role Name" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="Description" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="Sort" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="Status" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">Confirm</el-button>
      </template>
    </el-dialog>

    <!-- Menu Assignment Dialog -->
    <el-dialog v-model="menuDialogVisible" title="Assign Menus" width="400px">
      <el-tree
        ref="menuTreeRef"
        :data="menuTreeData"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedMenuIds"
        :props="{ label: 'name', children: 'children' }"
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleAssignMenus">Confirm</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { getRoleList, createRole, updateRole, deleteRole, getRoleMenus, allocMenus } from '@/api/role'
import { getMenuTree } from '@/api/menu'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const list = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const menuDialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)
const menuTreeRef = ref(null)
const menuTreeData = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)

const searchForm = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const form = reactive({
  name: '',
  description: '',
  sort: 0,
  status: 1
})

const rules = {
  name: [{ required: true, message: 'Please enter role name', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? 'Edit Role' : 'Add Role')

async function getList() {
  loading.value = true
  try {
    const res = await getRoleList({ ...searchForm })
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
      description: row.description || '',
      sort: row.sort ?? 0,
      status: row.status ?? 1
    })
  } else {
    isEdit.value = false
    editId.value = null
    Object.assign(form, { name: '', description: '', sort: 0, status: 1 })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateRole(editId.value, form)
      ElMessage.success('Updated successfully')
    } else {
      await createRole(form)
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
    await deleteRole(id)
    ElMessage.success('Deleted successfully')
    getList()
  } catch {
    // cancelled
  }
}

async function openMenuDialog(row) {
  currentRoleId.value = row.id
  menuDialogVisible.value = true
  // Load menu tree
  try {
    const res = await getMenuTree()
    menuTreeData.value = res.data || []
  } catch {
    menuTreeData.value = []
  }
  // Load checked menus
  try {
    const res = await getRoleMenus(row.id)
    checkedMenuIds.value = (res.data || []).map(m => m.id)
  } catch {
    checkedMenuIds.value = []
  }
}

async function handleAssignMenus() {
  const checkedIds = menuTreeRef.value.getCheckedKeys()
  const halfCheckedIds = menuTreeRef.value.getHalfCheckedKeys()
  try {
    await allocMenus({ roleId: currentRoleId.value, menuIds: [...checkedIds, ...halfCheckedIds] })
    ElMessage.success('Menus assigned successfully')
    menuDialogVisible.value = false
  } catch {
    // handled
  }
}

onMounted(() => getList())
</script>

<style scoped>
.search-card { margin-bottom: 16px; }
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.table-title { font-size: 16px; font-weight: bold; color: #303133; }
</style>

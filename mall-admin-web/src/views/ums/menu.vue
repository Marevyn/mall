<template>
  <div class="menu-page">
    <el-card>
      <div class="table-header">
        <span class="table-title">Menu Management</span>
        <el-button type="primary" @click="openDialog(null)">+ Add Menu</el-button>
      </div>
      <el-table :data="menuTree" border stripe row-key="id" default-expand-all v-loading="loading"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="Menu Name" />
        <el-table-column prop="path" label="Route Path" />
        <el-table-column prop="icon" label="Icon" />
        <el-table-column prop="sort" label="Sort" width="80" />
        <el-table-column prop="hidden" label="Visible" width="100">
          <template #default="{ row }">
            <el-tag :type="row.hidden === 0 ? 'success' : 'info'">
              {{ row.hidden === 0 ? 'Show' : 'Hide' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openDialog(row)">Edit</el-button>
            <el-button size="small" type="success" link @click="openDialog(null, row.id)">Add Child</el-button>
            <el-button size="small" type="danger" link @click="handleDelete(row.id)">Delete</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Create/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="Parent Menu" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="menuTreeOptions"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="Select parent menu (optional)"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="Menu Name" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="Route Path" prop="path">
          <el-input v-model="form.path" placeholder="/example" />
        </el-form-item>
        <el-form-item label="Icon" prop="icon">
          <el-input v-model="form.icon" placeholder="Element icon name" />
        </el-form-item>
        <el-form-item label="Sort" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="Hidden" prop="hidden">
          <el-switch v-model="form.hidden" :active-value="1" :inactive-value="0" />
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
import { getMenuList, createMenu, updateMenu, deleteMenu } from '@/api/menu'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const menuTree = ref([])
const menuTreeOptions = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)

const form = reactive({
  parentId: null,
  name: '',
  path: '',
  icon: '',
  sort: 0,
  hidden: 0
})

const rules = {
  name: [{ required: true, message: 'Please enter menu name', trigger: 'blur' }],
  path: [{ required: true, message: 'Please enter route path', trigger: 'blur' }]
}

const dialogTitle = computed(() => {
  if (isEdit.value) return 'Edit Menu'
  return form.parentId ? 'Add Child Menu' : 'Add Menu'
})

async function getTree() {
  loading.value = true
  try {
    const res = await getMenuList(0, { pageSize: 100 })
    menuTree.value = res.data.list || res.data.records || []
    menuTreeOptions.value = [{ id: 0, name: 'Root', children: buildOptions(menuTree.value) }]
  } catch {
    menuTree.value = []
  } finally {
    loading.value = false
  }
}

function buildOptions(nodes) {
  return (nodes || []).map(n => ({
    id: n.id,
    name: n.name,
    children: n.children ? buildOptions(n.children) : undefined
  }))
}

function openDialog(row, parentId) {
  if (row) {
    isEdit.value = true
    editId.value = row.id
    Object.assign(form, {
      parentId: row.parentId ?? null,
      name: row.name || '',
      path: row.path || '',
      icon: row.icon || '',
      sort: row.sort ?? 0,
      hidden: row.hidden ?? 0
    })
  } else {
    isEdit.value = false
    editId.value = null
    Object.assign(form, { parentId: parentId ?? null, name: '', path: '', icon: '', sort: 0, hidden: 0 })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateMenu(editId.value, form)
      ElMessage.success('Updated successfully')
    } else {
      await createMenu(form)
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
    await ElMessageBox.confirm('Are you sure you want to delete this menu?', 'Confirm', {
      type: 'warning', confirmButtonText: 'Yes', cancelButtonText: 'Cancel'
    })
    await deleteMenu(id)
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

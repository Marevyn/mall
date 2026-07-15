<template>
  <div class="menu-page">
    <el-card>
      <div class="table-header">
        <span class="table-title">菜单管理</span>
        <el-button type="primary" @click="openDialog(null)">+ 添加菜单</el-button>
      </div>
      <el-table :data="menuTree" border stripe row-key="id" default-expand-all v-loading="loading"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="菜单名称" />
        <el-table-column prop="path" label="路由路径" />
        <el-table-column prop="icon" label="图标" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="hidden" label="可见" width="100">
          <template #default="{ row }">
            <el-tag :type="row.hidden === 0 ? 'success' : 'info'">
              {{ row.hidden === 0 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="success" link @click="openDialog(null, row.id)">添加子级</el-button>
            <el-button size="small" type="danger" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Create/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="父级菜单" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="menuTreeOptions"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择父级菜单（可选）"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="form.path" placeholder="/example" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="form.icon" placeholder="Element 图标名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="隐藏" prop="hidden">
          <el-switch v-model="form.hidden" :active-value="1" :inactive-value="0" />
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
import { getMenuTree, createMenu, updateMenu, deleteMenu } from '@/api/menu'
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
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  path: [{ required: true, message: '请输入路由路径', trigger: 'blur' }]
}

const dialogTitle = computed(() => {
  if (isEdit.value) return '编辑菜单'
  return form.parentId ? '添加子菜单' : '添加菜单'
})

async function getTree() {
  loading.value = true
  try {
    const res = await getMenuTree()
    menuTree.value = res.data || []
    menuTreeOptions.value = [{ id: 0, name: '根菜单', children: buildTreeOptions(menuTree.value) }]
  } catch {
    menuTree.value = []
  } finally {
    loading.value = false
  }
}

function buildTreeOptions(nodes) {
  return (nodes || []).map(n => ({
    id: n.id,
    name: n.name,
    children: n.children ? buildTreeOptions(n.children) : undefined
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
      ElMessage.success('更新成功')
    } else {
      await createMenu(form)
      ElMessage.success('创建成功')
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
    await ElMessageBox.confirm('确定要删除该菜单吗？', '提示', {
      type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消'
    })
    await deleteMenu(id)
    ElMessage.success('删除成功')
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

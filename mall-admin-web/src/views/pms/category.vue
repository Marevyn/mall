<template>
  <div class="category-page">
    <el-card>
      <div class="table-header">
        <span class="table-title">商品分类</span>
        <el-button type="primary" @click="openDialog(null)">+ 添加分类</el-button>
      </div>
      <el-table :data="categoryTree" border stripe row-key="id" default-expand-all v-loading="loading"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="分类名称" />
        <el-table-column prop="productCount" label="商品数量" width="120" />
        <el-table-column prop="productUnit" label="单位" width="80" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="showStatus" label="显示" width="80">
          <template #default="{ row }">
            <el-tag :type="row.showStatus === 1 ? 'success' : 'danger'">
              {{ row.showStatus === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="navStatus" label="导航" width="80">
          <template #default="{ row }">
            <el-tag :type="row.navStatus === 1 ? 'success' : 'info'">
              {{ row.navStatus === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="success" link @click="openDialog(null, row.id)">添加子级</el-button>
            <el-button size="small" type="danger" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="父级分类" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="categoryOptions"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择父级分类（可选）"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="商品单位" prop="productUnit">
          <el-input v-model="form.productUnit" placeholder="例如：件、箱" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="显示状态" prop="showStatus">
          <el-switch v-model="form.showStatus" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="导航状态" prop="navStatus">
          <el-switch v-model="form.navStatus" :active-value="1" :inactive-value="0" />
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
import { getCategoryWithChildren, createCategory, updateCategory, deleteCategory } from '@/api/category'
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
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const dialogTitle = computed(() => {
  if (isEdit.value) return '编辑分类'
  return form.parentId ? '添加子分类' : '添加分类'
})

async function getTree() {
  loading.value = true
  try {
    const res = await getCategoryWithChildren()
    categoryTree.value = res.data || []
    buildOptions(categoryTree.value)
  } catch {
    categoryTree.value = []
  } finally {
    loading.value = false
  }
}

function buildOptions(nodes) {
  categoryOptions.value = [{ id: 0, name: '根分类', children: flattenTree(nodes) }]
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
      ElMessage.success('更新成功')
    } else {
      await createCategory(form)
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
    await ElMessageBox.confirm('确定要删除该分类吗？', '提示', {
      type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消'
    })
    await deleteCategory(id)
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

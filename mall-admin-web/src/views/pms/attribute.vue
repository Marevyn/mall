<template>
  <div class="attribute-page">
    <el-card>
      <div class="table-header">
        <span class="table-title">商品属性管理</span>
      </div>
      <div v-loading="loading">
        <el-collapse accordion v-if="categoryList.length > 0">
          <el-collapse-item v-for="cat in categoryList" :key="cat.id" :title="cat.name + ' (' + (cat.productAttributeList || []).length + ' 个属性)'" :name="cat.id">
            <el-table :data="cat.productAttributeList || []" border stripe size="small">
              <el-table-column prop="id" label="ID" width="70" />
              <el-table-column prop="name" label="属性名称" />
              <el-table-column prop="type" label="类型" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.type === 0 ? 'primary' : 'success'" size="small">
                    {{ row.type === 0 ? '规格' : '参数' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="inputType" label="输入方式" width="120">
                <template #default="{ row }">
                  {{ row.inputType === 0 ? '手动录入' : '列表选择' }}
                </template>
              </el-table-column>
              <el-table-column prop="sort" label="排序" width="70" />
            </el-table>
          </el-collapse-item>
        </el-collapse>
        <el-empty v-else description="暂无属性分类" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAttrCategoryWithAttrs } from '@/api/attribute'

const loading = ref(false)
const categoryList = ref([])

async function getCategories() {
  loading.value = true
  try {
    const res = await getAttrCategoryWithAttrs()
    categoryList.value = res.data || []
  } catch {
    categoryList.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => getCategories())
</script>

<style scoped>
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.table-title { font-size: 16px; font-weight: bold; color: #303133; }
</style>

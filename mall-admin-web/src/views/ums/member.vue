<template>
  <div>
    <el-card>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="等级名称" />
        <el-table-column prop="growthPoint" label="成长值" />
        <el-table-column prop="defaultStatus" label="默认等级" width="100">
          <template #default="{ row }">
            <el-tag :type="row.defaultStatus === 1 ? 'success' : 'info'">
              {{ row.defaultStatus === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="freeFreightPoint" label="免运费成长值" />
        <el-table-column prop="commentGrowthPoint" label="评论成长值" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMemberList } from '@/api/member'
const loading = ref(false), list = ref([])
onMounted(async () => {
  loading.value = true
  try { const res = await getMemberList({ defaultStatus: 1 }); list.value = res.data || [] }
  catch { list.value = [] }
  finally { loading.value = false }
})
</script>

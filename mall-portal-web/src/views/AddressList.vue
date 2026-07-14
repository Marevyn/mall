<template>
  <div class="address-page">
    <div class="loading-container" v-if="loading">
      <el-skeleton :rows="4" animated />
    </div>
    <template v-else>
      <el-card shadow="never">
        <template #header>
          <div class="header-row">
            <span class="card-title">Address Management</span>
            <el-button type="primary" size="small" @click="openDialog(null)">Add Address</el-button>
          </div>
        </template>
        <el-table :data="addressList" style="width:100%" v-if="addressList.length > 0">
          <el-table-column label="Recipient" prop="name" width="120" />
          <el-table-column label="Phone" prop="phone" width="140" />
          <el-table-column label="Address" min-width="300">
            <template #default="{ row }">
              {{ row.province }} {{ row.city }} {{ row.region }} {{ row.detailAddress }}
            </template>
          </el-table-column>
          <el-table-column label="Default" width="80">
            <template #default="{ row }">
              <el-tag v-if="row.defaultStatus === 1" type="success" size="small">Default</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="Actions" width="160">
            <template #default="{ row }">
              <el-button link type="primary" @click="openDialog(row)">Edit</el-button>
              <el-button link type="danger" @click="handleDelete(row)">Delete</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="No addresses yet" />
      </el-card>
    </template>

    <!-- Add/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? 'Edit Address' : 'Add Address'"
      width="500px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="Recipient" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="Phone" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="Province" prop="province">
          <el-input v-model="form.province" />
        </el-form-item>
        <el-form-item label="City" prop="city">
          <el-input v-model="form.city" />
        </el-form-item>
        <el-form-item label="Region" prop="region">
          <el-input v-model="form.region" />
        </el-form-item>
        <el-form-item label="Detail" prop="detailAddress">
          <el-input v-model="form.detailAddress" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="Default">
          <el-switch v-model="form.defaultStatus" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAddressList, addAddress, updateAddress, deleteAddress } from '@/api/address'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const addressList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref(null)

const form = ref({
  name: '',
  phone: '',
  province: '',
  city: '',
  region: '',
  detailAddress: '',
  defaultStatus: 0,
})

const rules = {
  name: [{ required: true, message: 'Please enter recipient name', trigger: 'blur' }],
  phone: [{ required: true, message: 'Please enter phone number', trigger: 'blur' }],
  province: [{ required: true, message: 'Please enter province', trigger: 'blur' }],
  city: [{ required: true, message: 'Please enter city', trigger: 'blur' }],
  region: [{ required: true, message: 'Please enter region', trigger: 'blur' }],
  detailAddress: [{ required: true, message: 'Please enter detail address', trigger: 'blur' }],
}

async function fetchAddresses() {
  loading.value = true
  try {
    const res = await getAddressList()
    addressList.value = res.data || []
  } catch (e) {
    console.error('Failed to load addresses', e)
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  if (row) {
    isEdit.value = true
    form.value = { ...row }
  } else {
    isEdit.value = false
    form.value = {
      name: '',
      phone: '',
      province: '',
      city: '',
      region: '',
      detailAddress: '',
      defaultStatus: 0,
    }
  }
  dialogVisible.value = true
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateAddress(form.value)
      ElMessage.success('Address updated')
    } else {
      await addAddress(form.value)
      ElMessage.success('Address added')
    }
    dialogVisible.value = false
    fetchAddresses()
  } catch (e) {
    console.error('Save address failed', e)
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('Delete this address?', 'Confirm', { type: 'warning' })
    await deleteAddress(row.id)
    ElMessage.success('Deleted')
    fetchAddresses()
  } catch (e) {
    // cancelled
  }
}

onMounted(() => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('Please login first')
    router.push('/login')
    return
  }
  fetchAddresses()
})
</script>

<style scoped>
.address-page {
  min-height: 400px;
}
.loading-container {
  padding: 40px;
}
.card-title {
  font-weight: 600;
  font-size: 16px;
}
.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

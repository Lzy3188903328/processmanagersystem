<template>
  <div>
    <h2 class="page-title">员工管理</h2>
    <el-card>
      <div class="filter-bar">
        <el-input v-model="keyword" placeholder="搜索姓名/用户名" clearable style="width:200px" @keyup.enter="loadData" />
        <el-select v-model="filterDept" placeholder="部门筛选" clearable style="width:180px" @change="loadData">
          <el-option v-for="d in departments" :key="d.id" :label="d.departmentName" :value="d.id" />
        </el-select>
        <el-select v-model="filterRole" placeholder="角色筛选" clearable style="width:140px" @change="loadData">
          <el-option label="老板" value="BOSS" /><el-option label="部门经理" value="MANAGER" />
          <el-option label="普通员工" value="EMPLOYEE" />
        </el-select>
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button type="success" @click="openAddDialog">新增员工</el-button>
      </div>

      <el-table :data="users" v-loading="loading" stripe>
        <template #empty>
          <div class="empty-state">
            <el-empty description="暂无用户，请先创建" :image-size="120" />
            <el-button type="primary" size="small" @click="openAddDialog">新增员工</el-button>
          </div>
        </template>
        <el-table-column prop="username" label="用户名" width="90" />
        <el-table-column prop="realName" label="姓名" width="80" />
        <el-table-column prop="role" label="角色" width="90">
          <template #default="{ row }">
            <el-tag :type="row.role === 'BOSS' ? 'danger' : row.role === 'MANAGER' ? 'warning' : ''" size="small">
              {{ roleText(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="departmentId" label="部门" width="120">
          <template #default="{ row }">{{ getDeptName(row.departmentId) }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="110" />
        <el-table-column prop="email" label="邮箱" min-width="160" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="70">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-tooltip content="编辑" placement="top">
              <el-button size="small" :icon="Edit" circle @click="openEditDialog(row)" />
            </el-tooltip>
            <el-tooltip :content="row.status === 1 ? '禁用' : '启用'" placement="top">
              <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" :icon="row.status === 1 ? 'Lock' : 'Unlock'" circle @click="toggleStatus(row)" />
            </el-tooltip>
            <el-tooltip content="重置密码" placement="top">
              <el-button size="small" type="info" :icon="Key" circle @click="handleResetPwd(row)" />
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page" v-model:page-size="size"
        :total="total" layout="total, prev, pager, next"
        @current-change="loadData" style="margin-top:16px;justify-content:flex-end" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑员工' : '新增员工'" width="500px">
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="用户名" v-if="!isEdit">
          <el-input v-model="editForm.username" />
        </el-form-item>
        <el-form-item label="密码" v-if="!isEdit">
          <el-input v-model="editForm.password" placeholder="默认123456" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="editForm.realName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="editForm.role" style="width:100%">
            <el-option label="部门经理" value="MANAGER" /><el-option label="普通员工" value="EMPLOYEE" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属部门">
          <el-select v-model="editForm.departmentId" style="width:100%">
            <el-option v-for="d in departments" :key="d.id" :label="d.departmentName" :value="d.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getUsers, createUser, updateUser, disableUser, enableUser, resetPassword } from '@/api/user'
import { getDepartments } from '@/api/department'
import { ElMessage, ElMessageBox } from 'element-plus'
import { roleText } from '@/utils/format'
import { Edit, Lock, Unlock, Key } from '@element-plus/icons-vue'

const users = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const keyword = ref('')
const filterDept = ref(null)
const filterRole = ref('')
const departments = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editForm = ref({})

function getDeptName(id) {
  const d = departments.value.find(d => d.id === id)
  return d ? d.departmentName : '-'
}

onMounted(async () => {
  const res = await getDepartments()
  departments.value = res.data
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value, keyword: keyword.value || undefined }
    if (filterDept.value) params.departmentId = filterDept.value
    if (filterRole.value) params.role = filterRole.value
    const res = await getUsers(params)
    users.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function openAddDialog() {
  isEdit.value = false
  editForm.value = { username: '', password: '123456', realName: '', phone: '', email: '', role: 'EMPLOYEE', departmentId: null }
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  editForm.value = { ...row }
  dialogVisible.value = true
}

async function handleSave() {
  if (isEdit.value) {
    await updateUser(editForm.value.id, {
      realName: editForm.value.realName, phone: editForm.value.phone,
      email: editForm.value.email, role: editForm.value.role, departmentId: editForm.value.departmentId
    })
  } else {
    await createUser(editForm.value)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

async function toggleStatus(row) {
  const action = row.status === 1 ? '禁用' : '启用'
  await ElMessageBox.confirm(`确定${action}用户 ${row.realName}？`, '提示', { type: 'warning' })
  if (row.status === 1) {
    await disableUser(row.id)
    ElMessage.success('已禁用')
  } else {
    await enableUser(row.id)
    ElMessage.success('已启用')
  }
  loadData()
}

async function handleResetPwd(row) {
  await ElMessageBox.confirm('确定重置该用户密码为123456？', '提示', { type: 'warning' })
  await resetPassword(row.id)
  ElMessage.success('密码已重置')
}
</script>

<style scoped>
</style>

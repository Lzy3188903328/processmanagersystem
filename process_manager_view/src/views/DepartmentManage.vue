<template>
  <div>
    <h2 class="page-title">部门管理</h2>
    <el-card>
      <div class="filter-bar">
        <el-input v-model="keyword" placeholder="搜索部门名称/编码" clearable style="width:250px" @keyup.enter="loadData" />
        <el-button type="primary" style="margin-left:12px" @click="loadData">搜索</el-button>
        <el-button type="success" @click="openAddDialog">新增部门</el-button>
      </div>

      <el-table :data="departments" v-loading="loading" stripe>
        <template #empty>
          <div class="empty-state">
            <el-empty description="暂无部门，请先创建" :image-size="120" />
            <el-button type="primary" size="small" @click="openAddDialog">新增部门</el-button>
          </div>
        </template>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="departmentName" label="部门名称" min-width="180" />
        <el-table-column prop="departmentCode" label="部门编码" width="120" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑部门' : '新增部门'" width="500px">
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="部门名称">
          <el-input v-model="editForm.departmentName" />
        </el-form-item>
        <el-form-item label="部门编码">
          <el-input v-model="editForm.departmentCode" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editForm.description" type="textarea" :rows="3" />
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
import { getDepartments, addDepartment, updateDepartment, deleteDepartment } from '@/api/department'
import { ElMessage, ElMessageBox } from 'element-plus'

const departments = ref([])
const loading = ref(false)
const keyword = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const editForm = ref({})

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getDepartments()
    let data = res.data
    if (keyword.value) {
      data = data.filter(d => d.departmentName.includes(keyword.value) || d.departmentCode.includes(keyword.value))
    }
    departments.value = data
  } finally {
    loading.value = false
  }
}

function openAddDialog() {
  isEdit.value = false
  editForm.value = { departmentName: '', departmentCode: '', description: '' }
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  editForm.value = { ...row }
  dialogVisible.value = true
}

async function handleSave() {
  if (isEdit.value) {
    await updateDepartment(editForm.value.id, editForm.value)
  } else {
    await addDepartment(editForm.value)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该部门？如果部门下有员工则无法删除。', '提示', { type: 'warning' })
  await deleteDepartment(row.id)
  ElMessage.success('删除成功')
  loadData()
}
</script>

<style scoped>
</style>

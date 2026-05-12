<template>
    <div>
      <h2 class="page-title">发送文件</h2>
      <el-card>
        <el-form :model="form" label-width="100px" style="max-width:900px">
          <el-form-item label="选择目录">
            <el-select v-model="selectedDirectoryId" placeholder="先选择目录" clearable style="width:100%" @change="onDirectoryChange">
              <el-option label="全部文件（不限目录）" :value="null" />
              <el-option v-for="d in directories" :key="d.id" :label="d.directoryName" :value="d.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="选择文件">
            <el-select v-model="form.fileId" placeholder="再选择文件" filterable style="width:100%" :disabled="!directories.length">
              <el-option v-for="f in myFiles" :key="f.id" :label="f.originalName" :value="f.id">
                <span>{{ f.originalName }}</span>
                <span style="float:right;color:#999">{{ formatSize(f.fileSize) }}</span>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="接收部门">
            <el-select v-model="form.receiverDepartmentId" placeholder="选择部门" style="width:100%" @change="loadReceivers">
              <el-option v-for="d in departments" :key="d.id" :label="d.departmentName" :value="d.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="接收人">
            <el-select v-model="form.receiverId" placeholder="选择接收人" filterable style="width:100%">
              <el-option v-for="u in receivers" :key="u.id" :label="`${u.realName} (${u.departmentName || ''})`" :value="u.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="发送说明">
            <el-input v-model="form.sendRemark" type="textarea" :rows="6" placeholder="请输入发送说明" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" @click="handleSend">确认发送</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/userStore'
import { getFiles } from '@/api/file'
import { sendFile } from '@/api/transfer'
import { getReceivers } from '@/api/user'
import { getDepartments } from '@/api/department'
import { getDirectories } from '@/api/directory'
import { ElMessage } from 'element-plus'
import { formatSize } from '@/utils/format'

const userStore = useUserStore()
const loading = ref(false)
const myFiles = ref([])
const departments = ref([])
const receivers = ref([])
const directories = ref([])
const selectedDirectoryId = ref(null)
const form = ref({ fileId: null, receiverDepartmentId: null, receiverId: null, sendRemark: '' })

onMounted(async () => {
  const [deptRes] = await Promise.all([
    getDepartments()
  ])
  departments.value = deptRes.data
  loadDirectories()
  loadFiles()
})

async function loadDirectories() {
  const deptId = userStore.userInfo?.departmentId
  if (!deptId) return
  const res = await getDirectories({ departmentId: deptId })
  directories.value = res.data || []
}

function onDirectoryChange(dirId) {
  selectedDirectoryId.value = dirId
  form.value.fileId = null
  loadFiles()
}

async function loadFiles() {
  const params = { page: 1, size: 200, archived: 0 }
  if (selectedDirectoryId.value) {
    params.directoryId = selectedDirectoryId.value
  }
  const res = await getFiles(params)
  myFiles.value = res.data.records
}

async function loadReceivers(deptId) {
  if (!deptId) { receivers.value = []; return }
  const res = await getReceivers({ departmentId: deptId })
  receivers.value = res.data
  form.value.receiverId = null
}

async function handleSend() {
  if (!form.value.fileId) { ElMessage.warning('请选择文件'); return }
  if (!form.value.receiverId) { ElMessage.warning('请选择接收人'); return }
  loading.value = true
  try {
    await sendFile({
      fileId: form.value.fileId,
      receiverId: form.value.receiverId,
      sendRemark: form.value.sendRemark
    })
    ElMessage.success('发送成功')
    form.value = { fileId: null, receiverDepartmentId: null, receiverId: null, sendRemark: '' }
    receivers.value = []
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
:deep(.el-card) {
  padding: 32px;
}
</style>

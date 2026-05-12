<template>
  <div>
    <h2 class="page-title">我的接收</h2>
    <el-card>
      <div style="margin-bottom:16px">
        <el-select v-model="statusFilter" placeholder="状态筛选" clearable style="width:140px" @change="loadData">
          <el-option label="待接收" value="PENDING" />
          <el-option label="已接收" value="RECEIVED" />
          <el-option label="已拒收" value="REJECTED" />
        </el-select>
      </div>
      <el-table :data="records" v-loading="loading" stripe>
        <template #empty>
          <div class="empty-state">
            <el-empty description="暂无接收文件" :image-size="120" />
          </div>
        </template>
        <el-table-column prop="fileName" label="文件名" min-width="180" show-overflow-tooltip />
        <el-table-column label="类型" width="95">
          <template #default="{ row }">
            <FileTypeTag :filename="row.fileName" />
          </template>
        </el-table-column>
        <el-table-column prop="fileSize" label="大小" width="80">
          <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
        </el-table-column>
        <el-table-column prop="senderName" label="发送人" width="80" />
        <el-table-column prop="senderDepartmentName" label="发送部门" width="120" />
        <el-table-column prop="sendRemark" label="发送说明" min-width="130" show-overflow-tooltip />
        <el-table-column prop="createTime" label="发送时间" width="150" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small" :class="{ 'tag-pulse': row.status === 'PENDING' }">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-tooltip content="预览" placement="top">
              <el-button size="small" type="primary" :icon="View" circle @click="handlePreview(row)" />
            </el-tooltip>
            <el-tooltip content="下载" placement="top">
              <el-button size="small" :icon="Download" circle @click="handleDownload(row)" />
            </el-tooltip>
            <el-tooltip content="接收" placement="top">
              <el-button size="small" type="success" :icon="CircleCheck" circle @click="handleReceive(row)" :disabled="row.status !== 'PENDING'" />
            </el-tooltip>
            <el-tooltip content="拒收" placement="top">
              <el-button size="small" type="danger" :icon="CircleClose" circle @click="handleReject(row)" :disabled="row.status !== 'PENDING'" />
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="page" v-model:page-size="size"
        :total="total" layout="total, prev, pager, next"
        @current-change="loadData" style="margin-top:16px;justify-content:flex-end" />
    </el-card>

    <!-- 接收文件 - 选择目录对话框 -->
    <el-dialog v-model="receiveDialogVisible" title="接收文件" width="450px">
      <el-form label-width="90px">
        <el-form-item label="文件名">
          <el-input :model-value="receivingFile?.fileName" disabled />
        </el-form-item>
        <el-form-item label="存放目录">
          <el-select v-model="receiveDirectoryId" placeholder="根目录（默认）" clearable style="width:100%">
            <el-option label="根目录（默认）" :value="null" />
            <el-option-group v-for="root in rootDirectories" :key="root.id" :label="root.directoryName">
              <el-option :label="root.directoryName" :value="root.id" />
              <el-option
                v-for="child in getChildDirectories(root.id)"
                :key="child.id"
                :label="child.directoryName"
                :value="child.id"
              />
            </el-option-group>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="receiveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReceive">确认接收</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rejectDialogVisible" title="拒收文件" width="400px">
      <el-input v-model="rejectRemark" type="textarea" :rows="3" placeholder="请输入拒收原因" />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认拒收</el-button>
      </template>
    </el-dialog>

    <!-- 文件预览对话框 -->
    <FilePreviewDialog
      v-model="previewVisible"
      :file-id="previewFileData?.fileId"
      :file-name="previewFileData?.fileName"
      :file-type="previewFileData?.fileType"
      @download="handleDownload(previewFileData)"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getReceivedFiles, receiveFile, rejectFile } from '@/api/transfer'
import { getDirectories } from '@/api/directory'
import { useUserStore } from '@/stores/userStore'
import { ElMessage } from 'element-plus'
import { formatSize, statusType, statusText } from '@/utils/format'
import { getToken } from '@/utils/auth'
import { downloadFile } from '@/utils/download'
import { View, Download, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import FileTypeTag from '@/components/FileTypeTag.vue'
import FilePreviewDialog from '@/components/FilePreviewDialog.vue'

const userStore = useUserStore()

const records = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const statusFilter = ref('')
const rejectDialogVisible = ref(false)
const rejectRemark = ref('')
const currentRejectId = ref(null)

// 接收目录相关
const receiveDialogVisible = ref(false)
const receivingFile = ref(null)
const receiveDirectoryId = ref(null)
const directories = ref([])

// 预览相关
const previewVisible = ref(false)
const previewFileData = ref(null)

const rootDirectories = computed(() => directories.value.filter(d => d.parentId === null || d.parentId === 0))
function getChildDirectories(parentId) {
  return directories.value.filter(d => d.parentId === parentId)
}

onMounted(async () => {
  loadData()
  loadDirectories()
})

async function loadDirectories() {
  const deptId = userStore.userInfo?.departmentId
  if (!deptId) return
  try {
    const res = await getDirectories({ departmentId: deptId })
    directories.value = res.data || []
  } catch (e) { /* ignore */ }
}

async function loadData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (statusFilter.value) params.status = statusFilter.value
    const res = await getReceivedFiles(params)
    records.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function handleDownload(row) {
  downloadFile(row.fileId, row.fileName)
}

function handlePreview(row) {
  previewFileData.value = row
  previewVisible.value = true
}

function handleReceive(row) {
  receivingFile.value = row
  receiveDirectoryId.value = null
  receiveDialogVisible.value = true
}

async function confirmReceive() {
  await receiveFile(receivingFile.value.id, receiveDirectoryId.value)
  ElMessage.success('接收成功')
  receiveDialogVisible.value = false
  loadData()
}

function handleReject(row) {
  currentRejectId.value = row.id
  rejectRemark.value = ''
  rejectDialogVisible.value = true
}

async function confirmReject() {
  await rejectFile(currentRejectId.value, { rejectRemark: rejectRemark.value })
  ElMessage.success('已拒收')
  rejectDialogVisible.value = false
  loadData()
}
</script>

<style scoped>
:deep(.el-card) {
  padding: 8px;
}
:deep(.el-table) {
  font-size: 13px;
}
:deep(.el-table .cell) {
  padding: 6px 10px;
}
:deep(.el-table th .cell) {
  font-size: 13px;
}
:deep(.el-table .cell .el-tag) {
  font-weight: 600;
}
:deep(.el-table .cell .el-button--small) {
  padding: 3px 8px !important;
  font-size: 12px !important;
  height: 26px !important;
  margin-left: 0 !important;
  margin-right: 4px !important;
}
:deep(.el-table .cell .el-button--small:last-child) {
  margin-right: 0;
}
</style>

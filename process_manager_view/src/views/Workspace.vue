<template>
  <div>
    <div class="page-header">
      <h2>{{ isBoss ? '部门工作区' : '本部门工作区' }}</h2>
    </div>

    <div class="workspace-layout">
      <!-- 左侧目录树 -->
      <div class="directory-panel">
        <div class="directory-header">
          <span>目录</span>
          <el-button type="primary" size="small" @click="showAddDirectory">新建</el-button>
        </div>
        <div class="directory-tree">
          <div
            class="directory-item"
            :class="{ active: currentDirectoryId === null }"
            @click="selectDirectory(null)"
          >
            <el-icon><Folder /></el-icon>
            <span>全部文件</span>
          </div>
          <div
            v-for="dir in rootDirectories"
            :key="dir.id"
            class="directory-group"
          >
            <div
              class="directory-item"
              :class="{ active: currentDirectoryId === dir.id, 'drag-over': dragOverDirId === dir.id }"
              @click="selectDirectory(dir.id)"
              @contextmenu.prevent="showDirContextMenu($event, dir)"
              @dragenter.prevent="onDirDragEnter($event, dir.id)"
              @dragover.prevent
              @dragleave="onDirDragLeave($event, dir.id)"
              @drop.prevent="onDirDrop($event, dir.id)"
            >
              <el-icon><Folder /></el-icon>
              <span>{{ dir.directoryName }}</span>
            </div>
            <div
              v-for="child in getChildDirectories(dir.id)"
              :key="child.id"
              class="directory-item child"
              :class="{ active: currentDirectoryId === child.id, 'drag-over': dragOverDirId === child.id }"
              @click="selectDirectory(child.id)"
              @contextmenu.prevent="showDirContextMenu($event, child)"
              @dragenter.prevent="onDirDragEnter($event, child.id)"
              @dragover.prevent
              @dragleave="onDirDragLeave($event, child.id)"
              @drop.prevent="onDirDrop($event, child.id)"
            >
              <el-icon><Folder /></el-icon>
              <span>{{ child.directoryName }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧文件区域 -->
      <div
        class="file-panel"
        @dragenter.prevent="onPanelDragEnter"
        @dragover.prevent="onPanelDragOver"
        @dragleave="onPanelDragLeave"
        @drop.prevent="onPanelDrop"
      >
        <div class="file-toolbar">
          <div class="toolbar-left">
            <el-breadcrumb separator=">">
              <el-breadcrumb-item :to="null" @click="selectDirectory(null)" class="breadcrumb-clickable">全部文件</el-breadcrumb-item>
              <el-breadcrumb-item v-if="currentDirectoryName">{{ currentDirectoryName }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="toolbar-right">
            <el-select v-if="isBoss" v-model="queryDepartmentId" placeholder="选择部门" clearable style="width:180px;margin-right:12px" @change="onDepartmentChange">
              <el-option v-for="d in departments" :key="d.id" :label="d.departmentName" :value="d.id" />
            </el-select>
            <el-upload :show-file-list="false" :before-upload="beforeUpload" :http-request="handleUpload" accept=".doc,.docx,.xls,.xlsx,.pdf,.png,.jpg,.jpeg,.gif,.zip,.rar,.ppt,.pptx,.txt,.csv">
              <el-button type="primary" :icon="Upload">上传文件</el-button>
            </el-upload>
          </div>
        </div>

        <el-card>
          <!-- 上传进度 -->
          <div v-if="uploadingFiles.length" class="upload-progress-list">
            <div v-for="u in uploadingFiles" :key="u.uid" class="upload-progress-item">
              <span class="upload-file-name">{{ u.fileName }}</span>
              <el-progress
                :percentage="u.progress"
                :status="u.status === 'success' ? 'success' : u.status === 'error' ? 'exception' : undefined"
                :stroke-width="6"
                style="flex:1"
              />
            </div>
          </div>

          <div class="filter-bar">
            <el-input v-model="keyword" placeholder="搜索文件名" clearable style="width:200px" @clear="loadFiles" @keyup.enter="loadFiles" />
            <el-select v-model="fileType" placeholder="文件类型" clearable style="width:140px" @change="loadFiles">
              <el-option label="Word" value="docx" /><el-option label="Excel" value="xlsx" />
              <el-option label="PDF" value="pdf" /><el-option label="图片" value="jpg" />
            </el-select>
            <el-select v-model="archivedFilter" placeholder="归档状态" clearable style="width:120px" @change="loadFiles">
              <el-option label="未归档" :value="0" /><el-option label="已归档" :value="1" />
            </el-select>
            <el-button type="primary" @click="loadFiles">搜索</el-button>
          </div>

          <div v-if="selectedFiles.length" style="margin-bottom:12px;display:flex;gap:8px;align-items:center">
            <span style="font-size:13px;color:#606266">已选 {{ selectedFiles.length }} 项</span>
            <el-button size="small" type="danger" @click="handleBatchDelete">批量删除</el-button>
            <el-button size="small" type="info" @click="handleBatchArchive">批量归档</el-button>
          </div>
          <el-table :data="files" v-loading="loading" stripe @row-contextmenu="handleFileContextMenu" @selection-change="handleSelectionChange">
            <template #empty>
              <div class="empty-state">
                <el-empty description="暂无文件，拖拽文件到此处或点击上传" :image-size="120" />
              </div>
            </template>
            <el-table-column type="selection" width="45" />
            <el-table-column prop="originalName" label="文件名" sortable min-width="180" show-overflow-tooltip />
            <el-table-column label="类型" width="95">
              <template #default="{ row }">
                <FileTypeTag :filename="row.originalName" />
              </template>
            </el-table-column>
            <el-table-column prop="fileSize" label="大小" sortable width="80">
              <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
            </el-table-column>
            <el-table-column prop="uploaderName" label="上传人" width="80" />
            <el-table-column prop="createTime" label="上传时间" sortable width="150" />
            <el-table-column prop="archived" label="状态" width="70">
              <template #default="{ row }">
                <el-tag :type="row.archived ? 'info' : 'success'" size="small">{{ row.archived ? '已归档' : '正常' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-tooltip content="预览" placement="top">
                  <el-button size="small" type="primary" :icon="View" circle @click="handlePreview(row)" />
                </el-tooltip>
                <el-tooltip content="下载" placement="top">
                  <el-button size="small" :icon="Download" circle @click="handleDownload(row)" />
                </el-tooltip>
                <el-tooltip content="发送" placement="top">
                  <el-button size="small" type="success" :icon="Promotion" circle @click="handleSend(row)" :disabled="!!row.archived" />
                </el-tooltip>
                <el-tooltip :content="row.archived ? '取消归档' : '归档'" placement="top">
                  <el-button size="small" :type="row.archived ? 'warning' : 'info'" :icon="row.archived ? 'RefreshLeft' : 'Collection'" circle @click="handleArchive(row)" />
                </el-tooltip>
                <el-tooltip content="删除" placement="top">
                  <el-button size="small" type="danger" :icon="Delete" circle @click="handleDelete(row)" />
                </el-tooltip>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="page" v-model:page-size="size"
            :total="total" layout="total, prev, pager, next"
            @current-change="loadFiles" style="margin-top:16px;justify-content:flex-end" />
        </el-card>

        <!-- 拖拽上传覆盖层 -->
        <div v-if="isDragOver" class="drag-overlay">
          <div class="drag-overlay-content">
            <el-icon :size="48" color="#4f46e5"><Upload /></el-icon>
            <p>释放文件以上传</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 文件右键菜单 -->
    <ContextMenu
      v-model="fileContextMenu.visible"
      :x="fileContextMenu.x"
      :y="fileContextMenu.y"
      :items="fileContextMenu.items"
      @select="onFileMenuSelect"
    />

    <!-- 目录右键菜单 -->
    <ContextMenu
      v-model="dirContextMenu.visible"
      :x="dirContextMenu.x"
      :y="dirContextMenu.y"
      :items="dirContextMenu.items"
      @select="onDirMenuSelect"
    />

    <!-- 发送文件对话框 -->
    <el-dialog v-model="sendDialogVisible" title="发送文件" width="500px">
      <el-form label-width="90px">
        <el-form-item label="文件名">
          <el-input :model-value="sendFile?.originalName" disabled />
        </el-form-item>
        <el-form-item label="接收部门">
          <el-select v-model="sendForm.receiverDepartmentId" placeholder="选择部门" style="width:100%" @change="loadReceivers">
            <el-option v-for="d in departments" :key="d.id" :label="d.departmentName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="接收人">
          <el-select v-model="sendForm.receiverId" placeholder="选择接收人" style="width:100%">
            <el-option v-for="u in receivers" :key="u.id" :label="`${u.realName} (${u.username})`" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="发送说明">
          <el-input v-model="sendForm.sendRemark" type="textarea" :rows="3" placeholder="请输入发送说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sendDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="sendLoading" @click="confirmSend">确认发送</el-button>
      </template>
    </el-dialog>

    <!-- 新建目录对话框 -->
    <el-dialog v-model="addDirDialogVisible" :title="editingDir ? '编辑目录' : '新建目录'" width="400px" @close="editingDir = null">
      <el-form label-width="80px">
        <el-form-item label="目录名称">
          <el-input v-model="newDirName" placeholder="请输入目录名称" />
        </el-form-item>
        <el-form-item v-if="!editingDir" label="父级目录">
          <el-select v-model="newDirParentId" placeholder="无（根目录）" clearable style="width:100%">
            <el-option label="无（根目录）" :value="null" />
            <el-option v-for="d in rootDirectories" :key="d.id" :label="d.directoryName" :value="d.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDirDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAddDir">确定</el-button>
      </template>
    </el-dialog>

    <!-- 移动文件对话框 -->
    <el-dialog v-model="moveDialogVisible" title="移动文件" width="400px">
      <el-form label-width="80px">
        <el-form-item label="文件名">
          <el-input :model-value="moveFileData?.originalName" disabled />
        </el-form-item>
        <el-form-item label="目标目录">
          <el-select v-model="moveTargetDirId" placeholder="根目录" clearable style="width:100%">
            <el-option label="根目录" :value="null" />
            <el-option v-for="d in directories" :key="d.id" :label="d.directoryName" :value="d.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="moveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmMoveFile">确定</el-button>
      </template>
    </el-dialog>

    <!-- 文件预览对话框 -->
    <FilePreviewDialog
      v-model="previewVisible"
      :file-id="previewFile?.id"
      :file-name="previewFile?.originalName"
      :file-type="previewFile?.fileType"
      @download="handleDownload(previewFile)"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '@/stores/userStore'
import { getFiles, uploadFile, archiveFile, unarchiveFile, deleteFile, renameFile, moveFile, batchDeleteFiles, batchArchiveFiles } from '@/api/file'
import { createShare } from '@/api/share'
import { sendFile as sendFileApi } from '@/api/transfer'
import { getReceivers } from '@/api/user'
import { getDepartments } from '@/api/department'
import { getDirectories, createDirectory, updateDirectory, deleteDirectory } from '@/api/directory'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload, Folder, View, Download, Promotion, Delete, Collection, RefreshLeft } from '@element-plus/icons-vue'
import { formatSize } from '@/utils/format'
import { getToken } from '@/utils/auth'
import { downloadFile } from '@/utils/download'
import FileTypeTag from '@/components/FileTypeTag.vue'
import ContextMenu from '@/components/ContextMenu.vue'
import FilePreviewDialog from '@/components/FilePreviewDialog.vue'

const userStore = useUserStore()
const isBoss = computed(() => userStore.isBoss)

// 文件列表相关
const files = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const keyword = ref('')
const fileType = ref('')
const archivedFilter = ref(0)
const departments = ref([])
const queryDepartmentId = ref(null)

// 目录相关
const directories = ref([])
const currentDirectoryId = ref(null)
const addDirDialogVisible = ref(false)
const newDirName = ref('')
const newDirParentId = ref(null)
const editingDir = ref(null)

// 发送相关
const sendDialogVisible = ref(false)
const sendLoading = ref(false)
const sendFile_data = ref(null)
const receivers = ref([])
const sendForm = ref({ receiverDepartmentId: null, receiverId: null, sendRemark: '' })
const sendFile = computed(() => sendFile_data.value)

// 预览相关
const previewVisible = ref(false)
const previewFile = ref(null)

// 移动文件相关
const moveDialogVisible = ref(false)
const moveFileData = ref(null)
const moveTargetDirId = ref(null)

// 右键菜单 - 文件
const fileContextMenu = ref({
  visible: false,
  x: 0,
  y: 0,
  items: [],
})
const contextMenuFile = ref(null)

// 右键菜单 - 目录
const dirContextMenu = ref({
  visible: false,
  x: 0,
  y: 0,
  items: [],
})
const contextMenuDir = ref(null)

// 拖拽上传相关
const isDragOver = ref(false)
const dragOverDirId = ref(null)
let dragCounter = 0
const uploadingFiles = ref([])
const selectedFiles = ref([])

function handleSelectionChange(selection) {
  selectedFiles.value = selection
}

async function handleBatchDelete() {
  if (!selectedFiles.value.length) return
  await ElMessageBox.confirm(`确定删除选中的 ${selectedFiles.value.length} 个文件？`, '批量删除', { type: 'warning' })
  await batchDeleteFiles(selectedFiles.value.map(f => f.id))
  ElMessage.success('批量删除成功')
  selectedFiles.value = []
  loadFiles()
}

async function handleBatchArchive() {
  if (!selectedFiles.value.length) return
  await batchArchiveFiles(selectedFiles.value.map(f => f.id))
  ElMessage.success('批量归档成功')
  selectedFiles.value = []
  loadFiles()
}

const rootDirectories = computed(() => directories.value.filter(d => d.parentId === null || d.parentId === 0))
const currentDirectoryName = computed(() => {
  if (!currentDirectoryId.value) return null
  const dir = directories.value.find(d => d.id === currentDirectoryId.value)
  return dir ? dir.directoryName : null
})

const isDeptMember = computed(() => {
  if (isBoss.value) return true
  const userDeptId = userStore.userInfo?.departmentId
  const selectedDeptId = queryDepartmentId.value || userDeptId
  return userDeptId === selectedDeptId
})

function getChildDirectories(parentId) {
  return directories.value.filter(d => d.parentId === parentId)
}

onMounted(async () => {
  const res = await getDepartments()
  departments.value = res.data
  loadDirectories()
  loadFiles()
})

function onDepartmentChange() {
  loadDirectories()
  currentDirectoryId.value = null
  loadFiles()
}

async function loadDirectories() {
  const deptId = isBoss.value ? (queryDepartmentId.value || userStore.userInfo.departmentId) : userStore.userInfo.departmentId
  if (!deptId) return
  const res = await getDirectories({ departmentId: deptId })
  directories.value = res.data || []
}

function selectDirectory(dirId) {
  currentDirectoryId.value = dirId
  page.value = 1
  loadFiles()
}

function showAddDirectory() {
  newDirName.value = ''
  newDirParentId.value = null
  editingDir.value = null
  addDirDialogVisible.value = true
}

async function confirmAddDir() {
  if (!newDirName.value.trim()) {
    ElMessage.warning('请输入目录名称')
    return
  }
  const deptId = isBoss.value ? (queryDepartmentId.value || userStore.userInfo.departmentId) : userStore.userInfo.departmentId
  if (editingDir.value) {
    await updateDirectory(editingDir.value.id, newDirName.value.trim())
    ElMessage.success('修改成功')
  } else {
    await createDirectory({
      directoryName: newDirName.value.trim(),
      parentId: newDirParentId.value,
      departmentId: deptId
    })
    ElMessage.success('创建成功')
  }
  addDirDialogVisible.value = false
  loadDirectories()
}

// ========== 文件右键菜单 ==========

function getFileMenuItems(row) {
  const items = [
    { label: '下载', icon: 'Download', command: 'download' },
    { label: '预览', icon: 'View', command: 'preview' },
    { label: '发送', icon: 'Promotion', command: 'send', disabled: !!row.archived },
    { label: '分享', icon: 'Share', command: 'share' },
  ]
  if (isDeptMember.value) {
    items.push({ divided: true })
    items.push({ label: '重命名', icon: 'Edit', command: 'rename' })
    items.push({ label: row.archived ? '取消归档' : '归档', icon: row.archived ? 'FolderOpened' : 'Box', command: 'archive' })
    items.push({
      label: '移动至',
      icon: 'Folder',
      command: 'move',
      children: [
        { label: '根目录', icon: 'Folder', command: 'move-root' },
        ...directories.value.map(d => ({
          label: d.directoryName,
          icon: 'Folder',
          command: 'move-dir',
          commandArg: d.id,
        })),
      ],
    })
    items.push({ divided: true })
    items.push({ label: '删除', icon: 'Delete', command: 'delete', danger: true })
  }
  return items
}

function handleFileContextMenu(row, column, event) {
  contextMenuFile.value = row
  fileContextMenu.value = {
    visible: true,
    x: event.clientX,
    y: event.clientY,
    items: getFileMenuItems(row),
  }
}

function onFileMenuSelect(item) {
  const row = contextMenuFile.value
  if (!row) return
  switch (item.command) {
    case 'download': handleDownload(row); break
    case 'preview': handlePreview(row); break
    case 'send': handleSend(row); break
    case 'share': handleShare(row); break
    case 'rename': handleRenameFile(row); break
    case 'archive': handleArchive(row); break
    case 'move': break
    case 'move-root': doMoveFile(row, null); break
    case 'move-dir': doMoveFile(row, item.commandArg); break
    case 'delete': handleDelete(row); break
  }
}

async function handleRenameFile(row) {
  try {
    const { value } = await ElMessageBox.prompt('请输入新文件名', '重命名', {
      inputValue: row.originalName,
      confirmButtonText: '确定',
      cancelButtonText: '取消',
    })
    if (value && value.trim()) {
      await renameFile(row.id, value.trim())
      ElMessage.success('重命名成功')
      loadFiles()
    }
  } catch { /* cancelled */ }
}

async function doMoveFile(row, targetDirId) {
  try {
    await moveFile(row.id, targetDirId)
    ElMessage.success('移动成功')
    loadFiles()
  } catch {
    ElMessage.error('移动失败')
  }
}

async function handleShare(row) {
  try {
    const res = await createShare({ fileId: row.id })
    const shareUrl = `${window.location.origin}/share/${res.data.shareToken}`
    await navigator.clipboard.writeText(shareUrl)
    ElMessage.success('分享链接已复制到剪贴板')
  } catch {
    ElMessage.error('创建分享链接失败')
  }
}

// ========== 目录右键菜单 ==========

function getDirMenuItems() {
  return [
    { label: '新建子目录', icon: 'FolderAdd', command: 'dir-add-child' },
    { label: '重命名', icon: 'Edit', command: 'dir-rename' },
    { label: '移动', icon: 'Rank', command: 'dir-move' },
    { divided: true },
    { label: '删除', icon: 'Delete', command: 'dir-delete', danger: true },
  ]
}

function showDirContextMenu(event, dir) {
  contextMenuDir.value = dir
  dirContextMenu.value = {
    visible: true,
    x: event.clientX,
    y: event.clientY,
    items: getDirMenuItems(),
  }
}

function onDirMenuSelect(item) {
  const dir = contextMenuDir.value
  if (!dir) return
  switch (item.command) {
    case 'dir-add-child':
      newDirName.value = ''
      newDirParentId.value = dir.id
      editingDir.value = null
      addDirDialogVisible.value = true
      break
    case 'dir-rename':
      editingDir.value = dir
      newDirName.value = dir.directoryName
      addDirDialogVisible.value = true
      break
    case 'dir-move':
      ElMessage.info('目录移动功能开发中')
      break
    case 'dir-delete':
      ElMessageBox.confirm('确定删除该目录？目录下必须无文件才能删除。', '提示', { type: 'warning' })
        .then(async () => {
          await deleteDirectory(dir.id)
          ElMessage.success('删除成功')
          if (currentDirectoryId.value === dir.id) {
            currentDirectoryId.value = null
          }
          loadDirectories()
          loadFiles()
        }).catch(() => {})
      break
  }
}

// ========== 拖拽上传 ==========

function onPanelDragEnter() {
  dragCounter++
  isDragOver.value = true
}

function onPanelDragOver() {
  isDragOver.value = true
}

function onPanelDragLeave(e) {
  dragCounter--
  if (dragCounter <= 0) {
    dragCounter = 0
    isDragOver.value = false
  }
}

function onPanelDrop(e) {
  dragCounter = 0
  isDragOver.value = false
  const files = e.dataTransfer?.files
  if (!files?.length) return
  uploadDroppedFiles(files, currentDirectoryId.value)
}

function onDirDragEnter(e, dirId) {
  e.stopPropagation()
  dragOverDirId.value = dirId
}

function onDirDragLeave(e, dirId) {
  const rect = e.currentTarget.getBoundingClientRect()
  const { clientX, clientY } = e
  if (clientX < rect.left || clientX > rect.right || clientY < rect.top || clientY > rect.bottom) {
    dragOverDirId.value = null
  }
}

function onDirDrop(e, dirId) {
  e.stopPropagation()
  dragOverDirId.value = null
  isDragOver.value = false
  dragCounter = 0
  const files = e.dataTransfer?.files
  if (!files?.length) return
  uploadDroppedFiles(files, dirId)
}

function uploadDroppedFiles(fileList, targetDirId) {
  for (const file of fileList) {
    if (!validateDroppedFile(file)) continue
    doUploadFile(file, targetDirId)
  }
}

function validateDroppedFile(file) {
  const allowed = ['doc','docx','xls','xlsx','pdf','png','jpg','jpeg','gif','zip','rar','ppt','pptx','txt','csv']
  const ext = file.name.split('.').pop().toLowerCase()
  if (!allowed.includes(ext)) {
    ElMessage.error(`不支持的文件类型：${ext}`)
    return false
  }
  if (file.size > 100 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过100MB')
    return false
  }
  return true
}

async function doUploadFile(file, targetDirId) {
  const deptId = isBoss.value ? (queryDepartmentId.value || userStore.userInfo.departmentId) : userStore.userInfo.departmentId
  if (!deptId) {
    ElMessage.error('请先选择部门')
    return
  }
  const uid = Date.now() + '_' + Math.random().toString(36).slice(2, 8)
  const progressItem = { uid, fileName: file.name, progress: 0, status: 'uploading' }
  uploadingFiles.value.push(progressItem)

  const formData = new FormData()
  formData.append('file', file)
  formData.append('departmentId', deptId)
  if (targetDirId) {
    formData.append('directoryId', targetDirId)
  }

  try {
    await uploadFile(formData, {
      onUploadProgress: (e) => {
        if (e.total > 0) {
          progressItem.progress = Math.round((e.loaded / e.total) * 100)
        }
      },
    })
    progressItem.progress = 100
    progressItem.status = 'success'
    ElMessage.success(`${file.name} 上传成功`)
    loadFiles()
  } catch {
    progressItem.status = 'error'
    ElMessage.error(`${file.name} 上传失败，请重试`)
  }

  setTimeout(() => {
    const idx = uploadingFiles.value.findIndex(u => u.uid === uid)
    if (idx !== -1) uploadingFiles.value.splice(idx, 1)
  }, 2000)
}

// ========== 文件操作 ==========

async function loadFiles() {
  loading.value = true
  try {
    const params = {
      page: page.value, size: size.value,
      keyword: keyword.value || undefined,
      fileType: fileType.value || undefined,
      archived: archivedFilter.value !== null && archivedFilter.value !== '' ? archivedFilter.value : undefined,
      directoryId: currentDirectoryId.value || undefined
    }
    if (isBoss.value && queryDepartmentId.value) {
      params.departmentId = queryDepartmentId.value
    }
    const res = await getFiles(params)
    files.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function beforeUpload(file) {
  const allowed = ['doc','docx','xls','xlsx','pdf','png','jpg','jpeg','gif','zip','rar','ppt','pptx','txt','csv']
  const ext = file.name.split('.').pop().toLowerCase()
  if (!allowed.includes(ext)) {
    ElMessage.error('不支持的文件类型')
    return false
  }
  if (file.size > 100 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过100MB')
    return false
  }
  return true
}

async function handleUpload({ file }) {
  const deptId = isBoss.value ? (queryDepartmentId.value || userStore.userInfo.departmentId) : userStore.userInfo.departmentId
  if (!deptId) {
    ElMessage.error('请先选择部门')
    return
  }
  const formData = new FormData()
  formData.append('file', file)
  formData.append('departmentId', deptId)
  if (currentDirectoryId.value) {
    formData.append('directoryId', currentDirectoryId.value)
  }
  await uploadFile(formData)
  ElMessage.success('上传成功')
  loadFiles()
}

function handleDownload(row) {
  downloadFile(row.id, row.originalName)
}

function handlePreview(row) {
  previewFile.value = row
  previewVisible.value = true
}

function handleSend(row) {
  sendFile_data.value = row
  sendForm.value = { receiverDepartmentId: null, receiverId: null, sendRemark: '' }
  receivers.value = []
  sendDialogVisible.value = true
}

async function loadReceivers(deptId) {
  if (!deptId) { receivers.value = []; return }
  const res = await getReceivers({ departmentId: deptId })
  receivers.value = res.data
  sendForm.value.receiverId = null
}

async function confirmSend() {
  if (!sendForm.value.receiverId) {
    ElMessage.warning('请选择接收人')
    return
  }
  sendLoading.value = true
  try {
    await sendFileApi({
      fileId: sendFile_data.value.id,
      receiverId: sendForm.value.receiverId,
      sendRemark: sendForm.value.sendRemark
    })
    ElMessage.success('发送成功')
    sendDialogVisible.value = false
  } finally {
    sendLoading.value = false
  }
}

async function handleArchive(row) {
  if (row.archived) {
    await unarchiveFile(row.id)
    ElMessage.success('取消归档成功')
  } else {
    await archiveFile(row.id, { archiveRemark: '' })
    ElMessage.success('归档成功')
  }
  loadFiles()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该文件？', '提示', { type: 'warning' })
  await deleteFile(row.id)
  ElMessage.success('删除成功')
  loadFiles()
}

async function confirmMoveFile() {
  if (!moveFileData.value) return
  try {
    await moveFile(moveFileData.value.id, moveTargetDirId.value)
    ElMessage.success('移动成功')
    moveDialogVisible.value = false
    loadFiles()
  } catch {
    ElMessage.error('移动失败')
  }
}
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.workspace-layout {
  display: flex;
  gap: 20px;
  min-height: calc(100vh - 200px);
}
.directory-panel {
  width: 260px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 16px;
  border: none;
  box-shadow: var(--shadow-md);
  padding: 0;
  overflow: hidden;
  transition: var(--transition);
}
.directory-panel:hover {
  box-shadow: var(--shadow-lg);
}
.directory-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f3f4f6;
  font-weight: 700;
  font-size: 15px;
  color: #1f2937;
  background: linear-gradient(135deg, #fafafa, #fff);
}
.directory-tree {
  padding: 10px 0;
  max-height: calc(100vh - 280px);
  overflow-y: auto;
}
.directory-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 20px;
  cursor: pointer;
  font-size: 14px;
  color: #4b5563;
  transition: all 0.2s;
  margin: 0 8px;
  border-radius: 8px;
}
.directory-item:hover {
  background: #f3f4f6;
  color: #1f2937;
}
.directory-item.active {
  background: linear-gradient(135deg, #e0e7ff, #eef2ff);
  color: #4f46e5;
  font-weight: 600;
}
.directory-item.drag-over {
  background: #dbeafe;
  outline: 2px dashed #4f46e5;
  outline-offset: -2px;
}
.directory-item.child {
  padding-left: 40px;
  font-size: 13px;
}
.directory-item .el-icon {
  font-size: 16px;
  color: #f59e0b;
}
.directory-item.active .el-icon {
  color: #4f46e5;
}
.directory-group {
  margin: 0;
}
.file-panel {
  flex: 1;
  min-width: 0;
  position: relative;
}
.file-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  background: #fff;
  padding: 14px 20px;
  border-radius: 12px;
  box-shadow: var(--shadow-sm);
}
.toolbar-right {
  display: flex;
  align-items: center;
}
.current-path {
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
  background: #f3f4f6;
  padding: 6px 14px;
  border-radius: 8px;
}
.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
  background: #f9fafb;
  padding: 14px;
  border-radius: 10px;
  align-items: center;
}
.upload-progress-list {
  margin-bottom: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.upload-progress-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  background: #f9fafb;
  border-radius: 8px;
  font-size: 13px;
}
.upload-file-name {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 200px;
  color: #374151;
}
.drag-overlay {
  position: absolute;
  inset: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.85);
  border: 3px dashed #4f46e5;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.drag-overlay-content {
  text-align: center;
  color: #4f46e5;
  pointer-events: none;
}
.drag-overlay-content p {
  margin-top: 12px;
  font-size: 16px;
  font-weight: 600;
}
.breadcrumb-clickable {
  cursor: pointer;
  color: var(--primary);
}
.breadcrumb-clickable:hover {
  color: var(--primary-dark);
}

@media (max-width: 768px) {
  .workspace-layout {
    flex-direction: column;
  }
  .directory-panel {
    width: 100%;
    border-right: none;
    border-bottom: 1px solid var(--border-color);
    margin-bottom: 16px;
    max-height: 200px;
    overflow-y: auto;
  }
  .file-toolbar {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }
  .toolbar-right {
    flex-wrap: wrap;
  }
}
</style>

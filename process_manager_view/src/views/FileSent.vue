<template>
  <div>
    <h2 class="page-title">我的发送</h2>
    <el-card>
      <el-table :data="records" v-loading="loading" stripe>
        <template #empty>
          <div class="empty-state">
            <el-empty description="暂无发送记录" :image-size="120" />
            <el-button type="primary" size="small" @click="$router.push('/workspace')">去工作区发送文件</el-button>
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
        <el-table-column prop="receiverName" label="接收人" width="80" />
        <el-table-column prop="receiverDepartmentName" label="接收部门" width="120" />
        <el-table-column prop="sendRemark" label="发送说明" min-width="130" show-overflow-tooltip />
        <el-table-column prop="createTime" label="发送时间" width="150" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small" :class="{ 'tag-pulse': row.status === 'PENDING' }">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="receiveTime" label="接收/拒收时间" width="150" />
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" size="small" type="warning" @click="handleRecall(row)">撤回</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="page" v-model:page-size="size"
        :total="total" layout="total, prev, pager, next"
        @current-change="loadData" style="margin-top:16px;justify-content:flex-end" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getSentFiles, recallFile } from '@/api/transfer'
import { formatSize, statusType, statusText } from '@/utils/format'
import { ElMessage, ElMessageBox } from 'element-plus'
import FileTypeTag from '@/components/FileTypeTag.vue'

const records = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getSentFiles({ page: page.value, size: size.value })
    records.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function handleRecall(row) {
  await ElMessageBox.confirm(`确定撤回文件「${row.fileName}」？`, '提示', { type: 'warning' })
  await recallFile(row.id)
  ElMessage.success('已撤回')
  loadData()
}
</script>

<style scoped>
</style>

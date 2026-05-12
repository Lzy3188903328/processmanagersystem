<template>
  <div>
    <h2 class="page-title">文件流转监控</h2>
    <el-card>
      <div class="filter-bar">
        <el-select v-model="filter.senderDepartmentId" placeholder="发送部门" clearable style="width:160px" @change="loadData">
          <el-option v-for="d in departments" :key="d.id" :label="d.departmentName" :value="d.id" />
        </el-select>
        <el-select v-model="filter.receiverDepartmentId" placeholder="接收部门" clearable style="width:160px" @change="loadData">
          <el-option v-for="d in departments" :key="d.id" :label="d.departmentName" :value="d.id" />
        </el-select>
        <el-select v-model="filter.status" placeholder="状态筛选" clearable style="width:120px" @change="loadData">
          <el-option label="待接收" value="PENDING" /><el-option label="已接收" value="RECEIVED" />
          <el-option label="已拒收" value="REJECTED" /><el-option label="已归档" value="ARCHIVED" />
        </el-select>
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width:280px" @change="handleDateChange" />
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>

      <el-table :data="records" v-loading="loading" stripe>
        <template #empty>
          <div class="empty-state">
            <el-empty description="暂无流转记录" :image-size="120" />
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
        <el-table-column prop="receiveTime" label="接收时间" width="150" />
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
import { getAllTransfers } from '@/api/transfer'
import { getDepartments } from '@/api/department'
import { formatSize, statusType, statusText } from '@/utils/format'
import FileTypeTag from '@/components/FileTypeTag.vue'

const records = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const departments = ref([])
const dateRange = ref(null)
const filter = ref({ senderDepartmentId: null, receiverDepartmentId: null, status: '' })

onMounted(async () => {
  const res = await getDepartments()
  departments.value = res.data
  loadData()
})

function handleDateChange() {
  loadData()
}

async function loadData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (filter.value.senderDepartmentId) params.senderDepartmentId = filter.value.senderDepartmentId
    if (filter.value.receiverDepartmentId) params.receiverDepartmentId = filter.value.receiverDepartmentId
    if (filter.value.status) params.status = filter.value.status
    if (dateRange.value && dateRange.value.length === 2) {
      params.startTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    }
    const res = await getAllTransfers(params)
    records.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
</style>

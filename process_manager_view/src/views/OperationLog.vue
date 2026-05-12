<template>
  <div>
    <h2 class="page-title">操作日志</h2>
    <el-card>
      <div style="margin-bottom:16px;display:flex;gap:12px;flex-wrap:wrap">
        <el-input v-model="username" placeholder="用户名搜索" clearable style="width:160px" @keyup.enter="loadData" />
        <el-select v-model="operationType" placeholder="操作类型" clearable style="width:160px" @change="loadData">
          <el-option label="文件上传" value="文件上传" />
          <el-option label="文件删除" value="文件删除" />
          <el-option label="文件发送" value="文件发送" />
          <el-option label="文件接收" value="文件接收" />
          <el-option label="文件撤回" value="文件撤回" />
          <el-option label="创建用户" value="创建用户" />
          <el-option label="禁用用户" value="禁用用户" />
          <el-option label="启用用户" value="启用用户" />
          <el-option label="重置密码" value="重置密码" />
          <el-option label="修改密码" value="修改密码" />
          <el-option label="上传头像" value="上传头像" />
          <el-option label="删除部门" value="删除部门" />
        </el-select>
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width:280px" @change="handleDateChange" />
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>

      <el-table :data="records" v-loading="loading" stripe>
        <template #empty>
          <div class="empty-state">
            <el-empty description="暂无操作日志" :image-size="120" />
          </div>
        </template>
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="operationType" label="操作类型" width="150" show-overflow-tooltip />
        <el-table-column prop="operationContent" label="操作内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="ipAddress" label="IP地址" width="130" />
        <el-table-column prop="ipLocation" label="IP归属地" width="180" show-overflow-tooltip />
        <el-table-column prop="createTime" label="操作时间" width="170" />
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
import { getOperationLogs } from '@/api/operationLog'

const records = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const username = ref('')
const operationType = ref('')
const dateRange = ref(null)

onMounted(() => loadData())

function handleDateChange() {
  loadData()
}

async function loadData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (username.value) params.username = username.value
    if (operationType.value) params.operationType = operationType.value
    if (dateRange.value && dateRange.value.length === 2) {
      params.startTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    }
    const res = await getOperationLogs(params)
    records.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
</style>

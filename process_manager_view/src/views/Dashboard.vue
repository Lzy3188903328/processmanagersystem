<template>
  <div class="dashboard">
    <h2 class="page-title">系统首页</h2>
    <el-row :gutter="20">
      <el-col :xs="12" :sm="12" :md="12" :lg="6" v-for="(item, idx) in statCards" :key="item.label">
        <el-card shadow="hover" class="stat-card" :style="{ '--card-color': item.color }">
          <div class="stat-value">{{ displayValues[idx] ?? 0 }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useUserStore } from '@/stores/userStore'
import { getStatistics } from '@/api/auth'

const userStore = useUserStore()
const stats = ref({})
const displayValues = ref([])

// 只返回数据，不触发副作用
const statCards = computed(() => {
  if (userStore.isBoss) {
    return [
      { label: '部门总数', value: stats.value.departmentCount || 0, color: '#2563eb' },
      { label: '员工总数', value: stats.value.userCount || 0, color: '#3b82f6' },
      { label: '文件总数', value: stats.value.fileCount || 0, color: '#60a5fa' },
      { label: '今日上传', value: stats.value.todayUploadCount || 0, color: '#1d4ed8' },
      { label: '今日发送', value: stats.value.todaySendCount || 0, color: '#93c5fd' },
      { label: '待接收文件', value: stats.value.pendingReceiveCount || 0, color: '#2563eb' },
      { label: '已归档文件', value: stats.value.archivedCount || 0, color: '#3b82f6' }
    ]
  } else if (userStore.isManager) {
    return [
      { label: '本部门文件', value: stats.value.fileCount || 0, color: '#2563eb' },
      { label: '本部门员工', value: stats.value.userCount || 0, color: '#3b82f6' },
      { label: '今日上传', value: stats.value.todayUploadCount || 0, color: '#60a5fa' },
      { label: '待接收文件', value: stats.value.pendingReceiveCount || 0, color: '#1d4ed8' }
    ]
  } else {
    return [
      { label: '我上传的文件', value: stats.value.myUploadCount || 0, color: '#2563eb' },
      { label: '我发送的文件', value: stats.value.mySendCount || 0, color: '#3b82f6' },
      { label: '我接收的文件', value: stats.value.myReceivedCount || 0, color: '#60a5fa' },
      { label: '待接收文件', value: stats.value.pendingReceiveCount || 0, color: '#1d4ed8' }
    ]
  }
})

// 当卡片数据变化时，统一触发一次数字动画
watch(
  () => statCards.value.map(c => c.value),
  (newTargets) => {
    const duration = 800
    const startTime = performance.now()
    // 记录动画开始时的值
    const startValues = displayValues.value.slice()

    function step(now) {
      const elapsed = now - startTime
      const progress = Math.min(elapsed / duration, 1)
      const ease = 1 - Math.pow(1 - progress, 3)

      displayValues.value = newTargets.map((target, i) => {
        const from = startValues[i] || 0
        return Math.round(from + (target - from) * ease)
      })

      if (progress < 1) {
        requestAnimationFrame(step)
      }
    }

    requestAnimationFrame(step)
  },
  { flush: 'post' }
)

onMounted(async () => {
  const res = await getStatistics()
  stats.value = res.data
})
</script>

<style scoped>
.stat-card {
  text-align: center;
  margin-bottom: 20px;
  padding: 28px 20px;
  border-radius: 16px;
  position: relative;
  overflow: hidden;
  background: #fff;
  transition: all 0.3s ease;
  border: none !important;
}
.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 25px -5px rgba(0,0,0,0.1), 0 8px 10px -6px rgba(0,0,0,0.1) !important;
}
.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--card-color, #4f46e5);
}
.stat-card::after {
  content: '';
  position: absolute;
  top: -40px;
  right: -40px;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: var(--card-color, #4f46e5);
  opacity: 0.06;
  pointer-events: none;
}
.stat-value {
  font-size: 36px;
  font-weight: 800;
  margin-bottom: 8px;
  color: var(--card-color, #4f46e5);
  letter-spacing: -1px;
  line-height: 1;
}
.stat-label {
  font-size: 13px;
  color: #9ca3af;
  font-weight: 500;
  letter-spacing: 0.5px;
  text-transform: uppercase;
}
</style>

<template>
  <div class="sidebar">
    <div class="sidebar-logo">
      <img src="/图标.png" alt="logo" class="logo-img" />
      <span v-if="!isCollapse">文件流转系统</span>
      <span v-else>文</span>
    </div>
    <el-menu
      :default-active="activeMenu"
      :collapse="isCollapse"
      background-color="#304156"
      text-color="#bfcbd9"
      active-text-color="#409EFF"
      router
    >
      <el-menu-item index="/dashboard">
        <el-icon><DataAnalysis /></el-icon>
        <template #title>系统首页</template>
      </el-menu-item>
      <el-menu-item index="/workspace">
        <el-icon><Folder /></el-icon>
        <template #title>{{ isBoss ? '部门工作区' : '本部门工作区' }}</template>
      </el-menu-item>
      <el-menu-item index="/file/send">
        <el-icon><Promotion /></el-icon>
        <template #title>发送文件</template>
      </el-menu-item>
      <el-menu-item index="/file/sent">
        <el-icon><Finished /></el-icon>
        <template #title>我的发送</template>
      </el-menu-item>
      <el-menu-item index="/file/received">
        <el-icon><Download /></el-icon>
        <template #title>
          我的接收
          <el-badge v-if="unreadCount > 0" :value="unreadCount" :max="99" class="unread-badge" />
        </template>
      </el-menu-item>
      <template v-if="isBoss">
        <el-menu-item index="/admin/transfer-monitor">
          <el-icon><Monitor /></el-icon>
          <template #title>流转监控</template>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <template #title>员工管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/departments">
          <el-icon><OfficeBuilding /></el-icon>
          <template #title>部门管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/operation-logs">
          <el-icon><List /></el-icon>
          <template #title>操作日志</template>
        </el-menu-item>
      </template>
      <el-menu-item index="/profile">
        <el-icon><Setting /></el-icon>
        <template #title>个人中心</template>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/userStore'
import {
  DataAnalysis, Folder, Promotion, Finished, Download,
  Monitor, User, OfficeBuilding, Setting, List
} from '@element-plus/icons-vue'

defineProps({ isCollapse: Boolean, unreadCount: { type: Number, default: 0 } })

const route = useRoute()
const userStore = useUserStore()
const activeMenu = computed(() => route.path)
const isBoss = computed(() => userStore.isBoss)
</script>

<style scoped>
.sidebar {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.sidebar-logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  background: rgba(0,0,0,0.2);
  white-space: nowrap;
  overflow: hidden;
  letter-spacing: 1px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
  border-bottom: 1px solid rgba(255,255,255,0.06);
  gap: 10px;
}
.logo-img {
  height: 28px;
  width: auto;
  border-radius: 4px;
  object-fit: contain;
  flex-shrink: 0;
  display: block;
}
.el-menu {
  border-right: none;
  flex: 1;
  overflow-y: auto;
  background: transparent !important;
}
:deep(.el-menu-item) {
  color: #94a3b8 !important;
  margin: 4px 10px;
  border-radius: 8px;
  height: 44px;
  line-height: 44px;
  transition: all 0.25s ease;
}
:deep(.el-menu-item:hover) {
  background: rgba(59, 130, 246, 0.12) !important;
  color: #bfdbfe !important;
}
:deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, rgba(59,130,246,0.25), rgba(37,99,235,0.15)) !important;
  color: #fff !important;
  box-shadow: 0 4px 12px rgba(37,99,235,0.25);
  font-weight: 600;
}
:deep(.el-menu-item .el-icon) {
  color: inherit !important;
  font-size: 18px;
}
:deep(.el-menu--collapse .el-menu-item) {
  margin: 4px auto;
}
.unread-badge {
  margin-left: 6px;
  display: inline-flex;
  vertical-align: middle;
  align-items: center;
}
.unread-badge :deep(.el-badge__content) {
  position: relative;
  top: auto;
  right: auto;
  transform: none;
  font-size: 10px;
  height: 16px;
  line-height: 16px;
  padding: 0 5px;
}
</style>

<template>
  <div class="header">
    <div class="header-left">
      <el-icon class="toggle-btn" @click="$emit('toggle')">
        <Fold v-if="!isCollapse" />
        <Expand v-else />
      </el-icon>
      <img src="/图标.png" alt="logo" class="header-logo" />
      <el-breadcrumb separator="/">
        <el-breadcrumb-item>{{ $route.meta.title || '首页' }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    <div class="header-right">
      <el-input
        v-model="searchKeyword"
        placeholder="全局搜索 (Ctrl+K)"
        class="global-search"
        clearable
        @focus="searchFocused = true"
        @blur="searchFocused = false"
        @keydown="handleSearchKeydown"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-dropdown @command="handleCommand">
        <span class="user-info">
          <img v-if="userStore.userInfo.avatar" :src="avatarFullUrl" class="user-avatar-img" />
          <div v-else class="user-avatar">{{ avatarText }}</div>
          <span class="user-name hidden-xs-only">{{ userStore.userInfo.realName }}</span>
          <el-tag size="small" type="warning" v-if="userStore.isBoss">老板</el-tag>
          <el-tag size="small" type="success" v-else-if="userStore.isManager">经理</el-tag>
          <el-tag size="small" v-else>员工</el-tag>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/userStore'
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { Fold, Expand, Search } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'

const props = defineProps({ isCollapse: Boolean, isMobile: Boolean })
const emit = defineEmits(['toggle'])

const router = useRouter()
const userStore = useUserStore()

const searchKeyword = ref('')
const searchFocused = ref(false)

const avatarText = computed(() => {
  const name = userStore.userInfo?.realName || userStore.userInfo?.username || '?'
  return name.charAt(0).toUpperCase()
})

const avatarFullUrl = computed(() => {
  if (!userStore.userInfo?.avatar) return ''
  return userStore.userInfo.avatar
})

function handleSearchKeydown(e) {
  if (e.key === 'Enter' && searchKeyword.value.trim()) {
    router.push(`/workspace?keyword=${encodeURIComponent(searchKeyword.value.trim())}`)
    searchKeyword.value = ''
  }
}

function onKeyDown(e) {
  if ((e.ctrlKey || e.metaKey) && e.key === 'k') {
    e.preventDefault()
    const input = document.querySelector('.global-search input')
    if (input) input.focus()
  }
}

onMounted(() => {
  window.addEventListener('keydown', onKeyDown)
})

onUnmounted(() => {
  window.removeEventListener('keydown', onKeyDown)
})

function handleCommand(command) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定退出登录？', '提示', { type: 'warning' }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped>
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.toggle-btn {
  font-size: 20px;
  cursor: pointer;
  color: #4b5563;
  padding: 6px;
  border-radius: 8px;
  transition: all 0.2s;
}
.toggle-btn:hover {
  background: #f3f4f6;
  color: var(--primary);
}
.header-logo {
  height: 32px;
  width: auto;
  border-radius: 4px;
  object-fit: contain;
  display: block;
}
.header-right {
  display: flex;
  align-items: center;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
  color: #374151;
  font-weight: 500;
  padding: 6px 12px;
  border-radius: 10px;
  transition: all 0.2s;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
}
.user-info:hover {
  background: #f3f4f6;
  border-color: #d1d5db;
}
.user-info .el-icon {
  color: var(--primary);
  font-size: 16px;
}
.user-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--primary), var(--primary-light));
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
  flex-shrink: 0;
}
.user-avatar-img {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}
.user-name {
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.global-search {
  width: 220px;
  margin-right: 16px;
  transition: width 0.3s ease;
}
.global-search:has(input:focus) {
  width: 300px;
}
:deep(.el-tag) {
  font-weight: 600;
  font-size: 11px;
  padding: 0 8px !important;
  height: 20px;
}

@media (max-width: 768px) {
  .global-search {
    display: none;
  }
  .header-logo {
    display: none;
  }
}
</style>

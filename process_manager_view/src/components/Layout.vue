<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside" :class="{ 'is-mobile': isMobile, 'is-drawer-open': mobileDrawerOpen }">
      <div class="mobile-drawer-mask" v-if="isMobile && mobileDrawerOpen" @click="mobileDrawerOpen = false"></div>
      <div class="sidebar-wrap" :class="{ 'mobile-drawer': isMobile, 'drawer-open': mobileDrawerOpen }">
        <Sidebar :is-collapse="isCollapse && !isMobile" :unread-count="unreadCount" />
      </div>
    </el-aside>
    <el-container>
      <el-header class="layout-header">
        <Header :is-collapse="isCollapse" :is-mobile="isMobile" @toggle="toggleSidebar" />
      </el-header>
      <el-main class="layout-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'
import { getUnreadCount } from '@/api/transfer'

const isCollapse = ref(false)
const unreadCount = ref(0)
const isMobile = ref(false)
const mobileDrawerOpen = ref(false)

let pollTimer = null

function checkMobile() {
  isMobile.value = window.innerWidth < 768
  if (!isMobile.value) {
    mobileDrawerOpen.value = false
  }
}

function toggleSidebar() {
  if (isMobile.value) {
    mobileDrawerOpen.value = !mobileDrawerOpen.value
  } else {
    isCollapse.value = !isCollapse.value
  }
}

async function fetchUnreadCount() {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data || 0
  } catch {
    // ignore polling errors
  }
}

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
  fetchUnreadCount()
  pollTimer = setInterval(fetchUnreadCount, 30000)
})

onUnmounted(() => {
  window.removeEventListener('resize', checkMobile)
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
  background: #f3f4f6;
}
.layout-aside {
  background: linear-gradient(180deg, #1e293b 0%, #0f172a 100%);
  transition: width 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
  box-shadow: 4px 0 24px rgba(0,0,0,0.15);
}
.layout-header {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(229,231,235,0.6);
  padding: 0 24px;
  display: flex;
  align-items: center;
  height: 60px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}
.layout-main {
  background: #f3f4f6;
  padding: 24px;
  overflow-y: auto;
}

/* Mobile drawer styles */
.mobile-drawer-mask {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.4);
  z-index: 99;
}
.sidebar-wrap {
  height: 100%;
}
.sidebar-wrap.mobile-drawer {
  position: fixed;
  top: 0;
  left: 0;
  height: 100vh;
  width: 220px;
  z-index: 100;
  transform: translateX(-100%);
  transition: transform 0.3s ease;
  background: linear-gradient(180deg, #1e293b 0%, #0f172a 100%);
}
.sidebar-wrap.mobile-drawer.drawer-open {
  transform: translateX(0);
}

.layout-aside.is-mobile {
  width: 0 !important;
  overflow: visible;
}

@media (max-width: 768px) {
  .layout-main {
    padding: 16px;
  }
}
</style>

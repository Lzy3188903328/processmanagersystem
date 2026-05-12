<template>
  <Teleport to="body">
    <div
      v-if="modelValue"
      class="context-menu-overlay"
      @click="close"
      @contextmenu.prevent="close"
    />
    <div
      v-if="modelValue"
      ref="menuRef"
      class="context-menu"
      :style="menuStyle"
    >
      <template v-for="(item, idx) in items" :key="idx">
        <div v-if="item.divided" class="context-menu-divider" />
        <div
          v-else
          class="context-menu-item"
          :class="{
            'is-disabled': item.disabled,
            'is-danger': item.danger,
            'has-children': item.children?.length
          }"
          @click="handleClick(item)"
          @mouseenter="activeSubIndex = idx"
          @mouseleave="activeSubIndex = -1"
        >
          <el-icon v-if="item.icon" :size="15"><component :is="item.icon" /></el-icon>
          <span class="menu-label">{{ item.label }}</span>
          <el-icon v-if="item.children?.length" :size="12" class="arrow"><ArrowRight /></el-icon>

          <div
            v-if="item.children?.length && activeSubIndex === idx"
            class="context-submenu"
            :style="subMenuStyle"
          >
            <template v-for="(child, cidx) in item.children" :key="cidx">
              <div v-if="child.divided" class="context-menu-divider" />
              <div
                v-else
                class="context-menu-item"
                :class="{ 'is-disabled': child.disabled, 'is-danger': child.danger }"
                @click.stop="handleClick(child)"
              >
                <el-icon v-if="child.icon" :size="15"><component :is="child.icon" /></el-icon>
                <span class="menu-label">{{ child.label }}</span>
              </div>
            </template>
          </div>
        </div>
      </template>
    </div>
  </Teleport>
</template>

<script setup>
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { ArrowRight } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: Boolean,
  x: { type: Number, default: 0 },
  y: { type: Number, default: 0 },
  items: { type: Array, default: () => [] },
})

const emit = defineEmits(['update:modelValue', 'select'])

const menuRef = ref(null)
const activeSubIndex = ref(-1)

const menuStyle = computed(() => {
  const vw = window.innerWidth
  const vh = window.innerHeight
  const menuWidth = 180
  const menuHeight = props.items.length * 36
  const left = props.x + menuWidth > vw ? Math.max(0, props.x - menuWidth) : props.x
  const top = props.y + menuHeight > vh ? Math.max(0, props.y - menuHeight) : props.y
  return { left: left + 'px', top: top + 'px' }
})

const subMenuStyle = computed(() => {
  const vw = window.innerWidth
  return props.x + 180 + 180 > vw ? { right: '100%', left: 'auto' } : { left: '100%' }
})

function close() {
  activeSubIndex.value = -1
  emit('update:modelValue', false)
}

function handleClick(item) {
  if (item.disabled) return
  if (item.children?.length) return
  close()
  emit('select', item)
}

function onKeydown(e) {
  if (e.key === 'Escape') close()
}

watch(() => props.modelValue, (val) => {
  if (val) {
    activeSubIndex.value = -1
    document.addEventListener('keydown', onKeydown)
  } else {
    document.removeEventListener('keydown', onKeydown)
  }
})

onBeforeUnmount(() => {
  document.removeEventListener('keydown', onKeydown)
})
</script>

<style scoped>
.context-menu-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  z-index: 2999;
}
.context-menu {
  position: fixed;
  z-index: 3000;
  min-width: 160px;
  max-width: 240px;
  padding: 4px 0;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 6px 16px rgba(0,0,0,0.12), 0 0 1px rgba(0,0,0,0.1);
}
.context-menu-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 7px 16px;
  font-size: 13px;
  color: #374151;
  cursor: pointer;
  transition: background 0.15s;
  position: relative;
}
.context-menu-item:hover:not(.is-disabled) {
  background: #f3f4f6;
}
.context-menu-item.is-disabled {
  color: #c0c4cc;
  cursor: not-allowed;
}
.context-menu-item.is-danger {
  color: #ef4444;
}
.context-menu-item.is-danger:hover:not(.is-disabled) {
  background: #fef2f2;
}
.menu-label {
  flex: 1;
}
.arrow {
  color: #9ca3af;
}
.context-menu-divider {
  height: 1px;
  margin: 4px 8px;
  background: #e5e7eb;
}
.context-submenu {
  position: absolute;
  top: -4px;
  min-width: 160px;
  padding: 4px 0;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 6px 16px rgba(0,0,0,0.12), 0 0 1px rgba(0,0,0,0.1);
}
</style>

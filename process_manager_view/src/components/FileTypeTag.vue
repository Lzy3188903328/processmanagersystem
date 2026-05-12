<template>
  <el-tag
    :color="bgColor"
    :style="{ color: config.color, borderColor: config.color + '40' }"
    size="small"
    effect="light"
    class="file-type-tag"
  >
    <el-icon :size="13" class="tag-icon"><component :is="config.icon" /></el-icon>
    <span class="tag-label">{{ config.label }}</span>
  </el-tag>
</template>

<script setup>
import { computed } from 'vue'
import { getFileTypeConfig } from '@/utils/fileType'

const props = defineProps({
  filename: { type: String, required: true },
})

const config = computed(() => getFileTypeConfig(props.filename))
const bgColor = computed(() => config.value.color + '15')
</script>

<style scoped>
.file-type-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  border-radius: 4px;
  font-weight: 600;
  font-size: 12px;
  padding: 0 6px;
  height: 24px;
  line-height: 1;
}
.tag-icon {
  display: inline-flex;
  align-items: center;
}
.tag-label {
  font-size: 11px;
}
</style>

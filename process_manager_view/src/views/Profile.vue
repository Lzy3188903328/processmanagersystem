<template>
  <div>
    <h2 class="page-title">个人中心</h2>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card header="个人信息">
          <div class="avatar-section">
            <el-upload
              class="avatar-uploader"
              action=""
              :auto-upload="false"
              :show-file-list="false"
              accept="image/png,image/jpeg,image/gif"
              :on-change="handleAvatarChange"
            >
              <img v-if="userForm.avatar" :src="avatarFullUrl" class="avatar-preview" />
              <div v-else class="avatar-placeholder">
                <el-icon :size="32"><Plus /></el-icon>
              </div>
            </el-upload>
            <div class="avatar-hint">点击更换头像，支持 png/jpg/gif，最大 5MB</div>
          </div>
          <el-form :model="userForm" label-width="90px">
            <el-form-item label="用户名">
              <el-input :model-value="userForm.username" disabled />
            </el-form-item>
            <el-form-item label="真实姓名">
              <el-input v-model="userForm.realName" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="userForm.phone" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="userForm.email" />
            </el-form-item>
            <el-form-item label="角色">
              <el-tag>{{ roleText(userForm.role) }}</el-tag>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateInfo">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card header="修改密码">
          <el-form :model="pwdForm" label-width="90px">
            <el-form-item label="原密码">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleChangePwd">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/userStore'
import { getCurrentUser, updateUser, changePassword, uploadAvatar } from '@/api/user'
import { ElMessage } from 'element-plus'
import { roleText } from '@/utils/format'
import { Plus } from '@element-plus/icons-vue'

const userStore = useUserStore()
const userForm = ref({ username: '', realName: '', phone: '', email: '', role: '', avatar: '' })
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const avatarFullUrl = computed(() => {
  if (!userForm.value.avatar) return ''
  return userForm.value.avatar
})

onMounted(async () => {
  const res = await getCurrentUser()
  Object.assign(userForm.value, res.data)
})

async function handleAvatarChange(uploadFile) {
  const file = uploadFile.raw
  if (!file) return
  const validTypes = ['image/png', 'image/jpeg', 'image/gif']
  if (!validTypes.includes(file.type)) {
    ElMessage.error('头像仅支持 png、jpg、gif 格式')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('头像文件大小不能超过5MB')
    return
  }
  try {
    const res = await uploadAvatar(file)
    userForm.value.avatar = res.data
    userStore.updateUserInfo({ avatar: res.data })
    ElMessage.success('头像上传成功')
  } catch {
    ElMessage.error('头像上传失败')
  }
}

async function handleUpdateInfo() {
  await updateUser(userForm.value.id, {
    realName: userForm.value.realName,
    phone: userForm.value.phone,
    email: userForm.value.email
  })
  ElMessage.success('修改成功')
}

async function handleChangePwd() {
  if (pwdForm.value.newPassword !== pwdForm.value.confirmPassword) {
    ElMessage.error('两次密码不一致')
    return
  }
  if (pwdForm.value.newPassword.length < 6) {
    ElMessage.error('密码至少6位')
    return
  }
  await changePassword({
    userId: userForm.value.id,
    oldPassword: pwdForm.value.oldPassword,
    newPassword: pwdForm.value.newPassword
  })
  ElMessage.success('密码修改成功')
  pwdForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
}
</script>

<style scoped>
.avatar-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}
.avatar-uploader {
  cursor: pointer;
}
.avatar-uploader :deep(.el-upload) {
  border: 2px dashed #d1d5db;
  border-radius: 50%;
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  transition: border-color 0.2s;
}
.avatar-uploader :deep(.el-upload:hover) {
  border-color: var(--el-color-primary);
}
.avatar-preview {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 50%;
}
.avatar-placeholder {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
}
.avatar-hint {
  font-size: 12px;
  color: #9ca3af;
  max-width: 140px;
  line-height: 1.5;
}
</style>

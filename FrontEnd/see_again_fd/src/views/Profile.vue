<template>
  <div class="profile-container">
    <div class="profile-layout">
      <!-- 左侧用户信息卡片 -->
      <div class="profile-sidebar">
        <el-card class="user-card">
          <div class="avatar-section">
            <el-avatar :size="100" :src="userInfo.avatar" />
            <h3>{{ userInfo.name || userInfo.username }}</h3>
            <p class="user-email">{{ userInfo.email || '未设置邮箱' }}</p>
            <el-button size="small" type="primary" plain @click="showAvatarDialog = true">更换头像</el-button>
          </div>
          
          <div class="user-stats">
            <div class="stat-item">
              <span class="num">{{ stats.questions }}</span>
              <span class="label">提问</span>
            </div>
            <div class="stat-item">
              <span class="num">{{ stats.answers }}</span>
              <span class="label">回答</span>
            </div>
            <div class="stat-item">
              <span class="num">{{ stats.likes }}</span>
              <span class="label">获赞</span>
            </div>
          </div>
        </el-card>
        
        <!-- 快捷操作 -->
        <el-card class="quick-actions">
          <div class="action-item" @click="$router.push('/ask')">
            <el-icon><EditPen /></el-icon>
            <span>发布问题</span>
          </div>
          <div class="action-item" @click="$router.push('/community')">
            <el-icon><ChatDotSquare /></el-icon>
            <span>我的问答</span>
          </div>
          <div class="action-item" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            <span>退出登录</span>
          </div>
        </el-card>
      </div>

      <!-- 右侧内容区 -->
      <div class="profile-main">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>个人信息</span>
            </div>
          </template>
          
          <el-form :model="editForm" label-width="100px">
            <el-form-item label="用户名">
              <el-input v-model="editForm.username" disabled />
              <span class="form-tip">用户名不可修改</span>
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="editForm.name" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="editForm.email" disabled />
            </el-form-item>
            <el-form-item label="个人简介">
              <el-input 
                v-model="editForm.profile" 
                type="textarea" 
                :rows="4" 
                placeholder="介绍一下自己..." 
                maxlength="200"
                show-word-limit
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" @click="handleSave">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
    </div>
    
    <!-- 头像上传对话框 -->
    <el-dialog v-model="showAvatarDialog" title="更换头像" width="400px">
      <div class="avatar-upload">
        <el-input v-model="newAvatarUrl" placeholder="请输入头像URL地址" />
        <p class="tip">暂时只支持URL方式更换头像</p>
      </div>
      <template #footer>
        <el-button @click="showAvatarDialog = false">取消</el-button>
        <el-button type="primary" @click="handleUpdateAvatar">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user'
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { EditPen, ChatDotSquare, SwitchButton } from '@element-plus/icons-vue'
import { getUserInfo, updateUserInfo } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()
const { userInfo, isLoggedIn, logout } = userStore

const loading = ref(false)
const showAvatarDialog = ref(false)
const newAvatarUrl = ref('')

const editForm = ref({
  username: '',
  name: '',
  email: '',
  profile: ''
})

const stats = ref({
  questions: 0,
  answers: 0,
  likes: 0
})

onMounted(async () => {
  if (!isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  await fetchUserInfo()
})

const fetchUserInfo = async () => {
  try {
    const userId = userInfo.userId
    if (!userId) return
    
    const response = await getUserInfo(userId)
    editForm.value = {
      username: response.username || '',
      name: response.name || '',
      email: response.email || '',
      profile: response.profile || ''
    }
    
    // 更新统计数据（如果后端返回）
    if (response.stats) {
      stats.value = response.stats
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const handleSave = async () => {
  loading.value = true
  try {
    await updateUserInfo({
      userId: userInfo.userId,
      name: editForm.value.name,
      profile: editForm.value.profile
    })
    
    // 更新store中的用户信息
    userInfo.name = editForm.value.name
    
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error(error.message || '保存失败')
  } finally {
    loading.value = false
  }
}

const handleUpdateAvatar = async () => {
  if (!newAvatarUrl.value) {
    ElMessage.error('请输入头像URL')
    return
  }
  
  try {
    await updateUserInfo({
      userId: userInfo.userId,
      avatar: newAvatarUrl.value
    })
    
    userInfo.avatar = newAvatarUrl.value
    showAvatarDialog.value = false
    newAvatarUrl.value = ''
    ElMessage.success('头像更新成功')
  } catch (error) {
    ElMessage.error(error.message || '更新失败')
  }
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    logout()
    localStorage.removeItem('token')
    ElMessage.success('已退出登录')
    router.push('/')
  }).catch(() => {})
}
</script>

<style scoped lang="scss">
.profile-container {
  padding: 30px 100px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.profile-layout {
  display: flex;
  gap: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.profile-sidebar {
  width: 300px;
}

.user-card {
  text-align: center;
  
  .avatar-section {
    padding: 20px 0;
    
    h3 { margin: 15px 0 5px; color: #333; }
    .user-email { color: #999; font-size: 14px; margin-bottom: 15px; }
  }
  
  .user-stats {
    display: flex;
    justify-content: space-around;
    padding: 20px 0;
    border-top: 1px solid #eee;
    
    .stat-item {
      text-align: center;
      
      .num { display: block; font-size: 24px; font-weight: bold; color: #009688; }
      .label { font-size: 12px; color: #999; }
    }
  }
}

.quick-actions {
  margin-top: 20px;
  
  .action-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 15px;
    cursor: pointer;
    transition: all 0.2s;
    border-radius: 4px;
    
    &:hover { background: #e0f2f1; color: #009688; }
    
    .el-icon { font-size: 18px; }
  }
}

.profile-main {
  flex: 1;
  
  .card-header {
    font-size: 16px;
    font-weight: bold;
  }
  
  .form-tip {
    font-size: 12px;
    color: #999;
    margin-left: 10px;
  }
}

.avatar-upload {
  text-align: center;
  
  .tip {
    font-size: 12px;
    color: #999;
    margin-top: 10px;
  }
}
</style>
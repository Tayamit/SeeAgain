<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getUserInfo, isLoggedIn } from '../utils/auth'
import { getUserInfo as fetchUserInfo, updateUserInfo } from '../api/user'

const router = useRouter()
const userInfo = ref(null)
const isEditing = ref(false)
const editForm = ref({
  name: '',
  profile: ''
})

onMounted(async () => {
  if (!isLoggedIn()) {
    router.push('/login')
    return
  }
  
  const localUserInfo = getUserInfo()
  userInfo.value = localUserInfo
  
  // 尝试从后端获取最新信息
  try {
    const data = await fetchUserInfo(localUserInfo.userId)
    if (data) {
      userInfo.value = { ...userInfo.value, ...data }
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
  
  editForm.value = {
    name: userInfo.value.name || '',
    profile: userInfo.value.profile || ''
  }
})

function startEdit() {
  isEditing.value = true
}

async function saveProfile() {
  try {
    await updateUserInfo({
      userId: userInfo.value.userId,
      name: editForm.value.name,
      profile: editForm.value.profile
    })
    
    userInfo.value.name = editForm.value.name
    userInfo.value.profile = editForm.value.profile
    
    // 更新本地存储
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    
    isEditing.value = false
    alert('保存成功！')
  } catch (error) {
    alert('保存失败: ' + error.message)
  }
}

function cancelEdit() {
  editForm.value = {
    name: userInfo.value.name || '',
    profile: userInfo.value.profile || ''
  }
  isEditing.value = false
}
</script>

<template>
  <div class="container">
    <h1 class="page-title">个人中心</h1>
    
    <div v-if="userInfo" class="profile-container">
      <div class="card profile-card">
        <div class="avatar-section">
          <div class="avatar">
            <span class="avatar-icon">👤</span>
          </div>
        </div>
        
        <div class="info-section">
          <div class="info-item">
            <label>用户名</label>
            <div class="info-value">{{ userInfo.username }}</div>
          </div>
          
          <div class="info-item">
            <label>昵称</label>
            <div v-if="!isEditing" class="info-value">{{ userInfo.name || '未设置' }}</div>
            <input v-else v-model="editForm.name" type="text" placeholder="请输入昵称" class="edit-input">
          </div>
          
          <div class="info-item">
            <label>邮箱</label>
            <div class="info-value">{{ userInfo.email || '未绑定' }}</div>
          </div>
          
          <div class="info-item full-width">
            <label>个人简介</label>
            <div v-if="!isEditing" class="info-value">{{ userInfo.profile || '这个人很懒，什么都没写' }}</div>
            <textarea 
              v-else 
              v-model="editForm.profile" 
              placeholder="介绍一下自己吧..." 
              class="edit-textarea"
              rows="4"
            ></textarea>
          </div>
        </div>
        
        <div class="actions">
          <button v-if="!isEditing" @click="startEdit" class="btn">编辑资料</button>
          <template v-else>
            <button @click="saveProfile" class="btn">保存</button>
            <button @click="cancelEdit" class="btn secondary">取消</button>
          </template>
        </div>
      </div>
      
      <div class="card stats-card">
        <h2 class="card-title">我的统计</h2>
        <div class="stats-grid">
          <div class="stat-item">
            <div class="stat-value">0</div>
            <div class="stat-label">发帖数</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">0</div>
            <div class="stat-label">评论数</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">0</div>
            <div class="stat-label">获赞数</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-title {
  font-size: var(--font-size-xl);
  color: var(--color-primary);
  border-bottom: 2px solid var(--color-primary);
  padding-bottom: 10px;
  margin-bottom: 30px;
}

.profile-container {
  display: grid;
  gap: 30px;
}

.profile-card {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.avatar-section {
  display: flex;
  justify-content: center;
}

.avatar {
  width: 150px;
  height: 150px;
  border: 4px solid var(--color-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #333;
}

.avatar-icon {
  font-size: 80px;
}

.info-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.info-item label {
  color: var(--color-accent);
  font-weight: bold;
  font-size: var(--font-size-lg);
}

.info-value {
  color: var(--color-secondary);
  font-size: var(--font-size-lg);
  padding: 10px;
  background-color: #0a0a0a;
  border-left: 3px solid var(--color-primary);
}

.edit-input, .edit-textarea {
  background-color: #333;
  color: #fff;
  border: 3px solid var(--color-primary);
  padding: 10px;
  font-size: var(--font-size-lg);
  font-family: inherit;
}

.edit-textarea {
  resize: vertical;
}

.actions {
  display: flex;
  gap: 15px;
  justify-content: center;
}

.stats-card {
  background-color: #0a0a0a;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.stat-item {
  text-align: center;
  padding: 20px;
  border: 2px solid var(--color-primary);
}

.stat-value {
  font-size: var(--font-size-xxl);
  color: var(--color-primary);
  font-weight: bold;
  margin-bottom: 10px;
}

.stat-label {
  color: var(--color-secondary);
  font-size: var(--font-size-lg);
}
</style>

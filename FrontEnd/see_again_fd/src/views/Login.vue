<template>
  <div class="login-page">
    <div class="login-box">
      <h2 class="page-title">{{ isRegister ? '注册' : '登录' }}</h2>

      <!-- 登录模式 -->
      <div v-if="!isRegister">
        <el-form label-position="top">
          <el-form-item label="用户名">
            <el-input v-model="form.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
          </el-form-item>
          <div class="options">
            <el-checkbox v-model="rememberMe">记住密码</el-checkbox>
          </div>
          <el-button type="primary" class="full-btn" :loading="loading" @click="handleLogin">登录</el-button>

          <div class="links">
            <span @click="isRegister = true">没有账号？去注册</span>
          </div>
        </el-form>
      </div>

      <!-- 注册模式 -->
      <div v-else>
        <el-form label-position="top">
          <el-form-item label="用户名">
            <el-input v-model="registerForm.username" placeholder="请输入用户名（用于登录）" />
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="registerForm.name" placeholder="请输入昵称（可选）" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" show-password />
          </el-form-item>
          <el-form-item label="确认密码">
            <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请再次输入密码" show-password />
          </el-form-item>
          <el-form-item label="邮箱（可选）">
            <el-input v-model="registerForm.mail" placeholder="请输入邮箱" />
          </el-form-item>
          <el-button type="primary" class="full-btn" :loading="loading" @click="handleRegister">注册</el-button>
          <div class="links">
            <span @click="isRegister = false">已有账号？去登录</span>
          </div>
        </el-form>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '@/api/user'

const isRegister = ref(false)
const form = ref({ username: '', password: '' })
const registerForm = ref({ 
  username: '', 
  name: '',
  password: '', 
  confirmPassword: '', 
  mail: ''
})
const rememberMe = ref(false)
const loading = ref(false)
const userStore = useUserStore()
const router = useRouter()

// 页面加载时检查是否有保存的登录信息
onMounted(() => {
  const savedUsername = localStorage.getItem('savedUsername')
  const savedPassword = localStorage.getItem('savedPassword')
  if (savedUsername && savedPassword) {
    form.value.username = savedUsername
    form.value.password = savedPassword
    rememberMe.value = true
  }
})

const handleLogin = async () => {
  if (!form.value.username || !form.value.password) {
    ElMessage.error('请输入用户名和密码')
    return
  }
  
  loading.value = true
  try {
    const response = await login(form.value)
    
    // 保存token
    if (response.token) {
      localStorage.setItem('token', response.token)
    }
    
    // 记住密码
    if (rememberMe.value) {
      localStorage.setItem('savedUsername', form.value.username)
      localStorage.setItem('savedPassword', form.value.password)
    } else {
      localStorage.removeItem('savedUsername')
      localStorage.removeItem('savedPassword')
    }
    
    // 更新用户store
    userStore.login({
      userId: response.userId,
      username: response.username,
      name: response.name,
      email: response.email,
      avatar: response.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
    })
    
    ElMessage.success('登录成功')
    router.push('/')
  } catch (error) {
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  // 表单验证
  if (!registerForm.value.username || !registerForm.value.password || !registerForm.value.confirmPassword) {
    ElMessage.error('请填写用户名和密码')
    return
  }
  
  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  
  if (registerForm.value.password.length < 6) {
    ElMessage.error('密码长度至少6位')
    return
  }
  
  loading.value = true
  try {
    await register({
      username: registerForm.value.username,
      name: registerForm.value.name || registerForm.value.username,
      password: registerForm.value.password,
      mail: registerForm.value.mail
    })
    ElMessage.success('注册成功，请登录')
    isRegister.value = false
    // 自动填充用户名
    form.value.username = registerForm.value.username
    // 清空注册表单
    registerForm.value = { username: '', name: '', password: '', confirmPassword: '', mail: '' }
  } catch (error) {
    ElMessage.error(error.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: calc(100vh - 60px);
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
}
.login-box {
  background: #fff;
  padding: 40px;
  width: 400px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}
.page-title { text-align: center; color: #333; margin-bottom: 30px; }
.full-btn { width: 100%; margin-top: 20px; }
.options { margin-bottom: 10px; }
.links { text-align: center; margin-top: 20px; color: #009688; cursor: pointer; font-size: 14px; }
.links span:hover { text-decoration: underline; }
</style>
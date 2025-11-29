<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login, register } from '../api/user'
import { setToken, setUserInfo } from '../utils/auth'

const router = useRouter()
const isLogin = ref(true)
const form = ref({
  username: '',
  password: '',
  name: '' // Nickname for register
})

const toggleMode = () => {
  isLogin.value = !isLogin.value
  form.value = { username: '', password: '', name: '' }
}

const handleSubmit = async () => {
  try {
    if (isLogin.value) {
      const res = await login({
        username: form.value.username,
        password: form.value.password
      })
      
      if (res) {
        // Store token and user info using auth utils
        setToken(res.token)
        setUserInfo(res)
        localStorage.setItem('userId', res.userId)
        
        alert('登录成功！欢迎回来 ' + (res.name || res.username))
        router.push('/')
      }
    } else {
      await register({
        username: form.value.username,
        password: form.value.password,
        name: form.value.name
      })
      alert('注册成功！请登录')
      isLogin.value = true
    }
  } catch (error) {
    alert('操作失败: ' + (error.message || '未知错误'))
    console.error(error)
  }
}
</script>

<template>
  <div class="container login-container">
    <div class="card login-card">
      <h1 class="card-title">{{ isLogin ? '用户登录' : '新用户注册' }}</h1>
      
      <form @submit.prevent="handleSubmit">
        <div class="form-group">
          <label for="username">用户名</label>
          <input 
            id="username" 
            v-model="form.username" 
            type="text" 
            required 
            placeholder="请输入用户名"
            aria-label="用户名"
          >
        </div>

        <div v-if="!isLogin" class="form-group">
          <label for="name">昵称</label>
          <input 
            id="name" 
            v-model="form.name" 
            type="text" 
            placeholder="请输入昵称"
            aria-label="昵称"
          >
        </div>

        <div class="form-group">
          <label for="password">密码</label>
          <input 
            id="password" 
            v-model="form.password" 
            type="password" 
            required 
            placeholder="请输入密码"
            aria-label="密码"
          >
        </div>

        <button type="submit" class="btn full-width">{{ isLogin ? '登 录' : '注 册' }}</button>
      </form>

      <button @click="toggleMode" class="btn secondary full-width toggle-btn">
        {{ isLogin ? '没有账号？去注册' : '已有账号？去登录' }}
      </button>
    </div>
  </div>
</template>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
}

.login-card {
  width: 100%;
  max-width: 500px;
}

.form-group {
  margin-bottom: 20px;
}

label {
  display: block;
  margin-bottom: 5px;
  font-weight: bold;
  font-size: var(--font-size-lg);
}

.full-width {
  width: 100%;
  margin: 10px 0;
}

.toggle-btn {
  background-color: transparent;
  border: 2px solid var(--color-secondary);
  color: var(--color-secondary);
}
</style>

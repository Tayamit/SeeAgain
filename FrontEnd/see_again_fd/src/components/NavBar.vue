<script setup>
import { ref, onMounted } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { getUserInfo, logout, isLoggedIn } from '../utils/auth'

const router = useRouter()
const userInfo = ref(null)
const isLogin = ref(false)

onMounted(() => {
  checkLoginStatus()
})

function checkLoginStatus() {
  isLogin.value = isLoggedIn()
  if (isLogin.value) {
    userInfo.value = getUserInfo()
  }
}

function handleLogout() {
  if (confirm('确定要退出登录吗？')) {
    logout()
    isLogin.value = false
    userInfo.value = null
    router.push('/login')
  }
}
</script>

<template>
  <nav class="navbar" role="navigation" aria-label="Main Navigation">
    <div class="logo-container">
      <RouterLink to="/" class="logo-link">
        <svg width="50" height="50" viewBox="0 0 100 100" aria-hidden="true">
          <circle cx="50" cy="50" r="45" stroke="#FFFF00" stroke-width="5" fill="none" />
          <circle cx="50" cy="50" r="20" fill="#FFFF00" />
          <path d="M 10 50 Q 50 10 90 50 Q 50 90 10 50" stroke="#FFFF00" stroke-width="5" fill="none"/>
        </svg>
        <span class="logo-text">看见 SeeAgain</span>
      </RouterLink>
    </div>
    <div class="nav-links">
      <RouterLink to="/" class="nav-item">首页</RouterLink>
      <RouterLink to="/community" class="nav-item">社区</RouterLink>
      <RouterLink to="/locations" class="nav-item">无障碍地点</RouterLink>
      
      <div v-if="isLogin" class="user-menu">
        <RouterLink to="/profile" class="nav-item user-info">
          <span class="user-icon">👤</span>
          <span>{{ userInfo?.name || userInfo?.username }}</span>
        </RouterLink>
        <button @click="handleLogout" class="nav-item logout-btn">退出</button>
      </div>
      <RouterLink v-else to="/login" class="nav-item login-link">登录/注册</RouterLink>
    </div>
  </nav>
</template>

<style scoped>
.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 4px solid var(--color-primary);
  background-color: #000;
}

.logo-container {
  display: flex;
  align-items: center;
}

.logo-link {
  display: flex;
  align-items: center;
  text-decoration: none;
  color: var(--color-primary);
}

.logo-text {
  font-size: var(--font-size-xl);
  font-weight: bold;
  margin-left: 15px;
  text-transform: uppercase;
  letter-spacing: 2px;
}

.nav-links {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.nav-item {
  font-size: var(--font-size-lg);
  color: var(--color-secondary);
  text-decoration: none;
  padding: 10px 15px;
  border: 2px solid transparent;
}

.nav-item:hover, .nav-item:focus {
  border: 2px solid var(--color-primary);
  background-color: #333;
  color: var(--color-primary);
  outline: none;
}

.router-link-active {
  background-color: var(--color-primary);
  color: #000 !important;
  font-weight: bold;
}

.user-menu {
  display: flex;
  gap: 10px;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-icon {
  font-size: 24px;
}

.logout-btn {
  background-color: transparent;
  color: #ff4444;
  border: 2px solid #ff4444;
  padding: 8px 15px;
  font-size: var(--font-size-base);
  margin: 0;
}

.logout-btn:hover, .logout-btn:focus {
  background-color: #ff4444;
  color: #000;
}

@media (max-width: 768px) {
  .navbar {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .nav-links {
    margin-top: 20px;
    width: 100%;
    justify-content: space-between;
    flex-wrap: wrap;
  }
  
  .user-menu {
    width: 100%;
    margin-top: 10px;
  }
}
</style>

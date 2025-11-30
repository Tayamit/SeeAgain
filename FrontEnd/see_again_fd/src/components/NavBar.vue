<template>
  <div class="navbar">
    <div class="nav-content">
      <div class="left">
        <h2 class="logo" @click="$router.push('/')">看见</h2>
        <router-link to="/learn" class="nav-item">学习</router-link>
        <router-link to="/community" class="nav-item">社区</router-link>
        <router-link to="/map" class="nav-item">无障碍推荐</router-link>
      </div>

      <div class="center">
        <el-input
            v-model="search"
            placeholder="搜索关键字"
            class="search-input"
            :prefix-icon="Search"
        />
      </div>

      <div class="right">
        <template v-if="!userStore.isLoggedIn">
          <el-button text @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" @click="$router.push('/login?type=register')">注册</el-button>
        </template>
        <template v-else>
          <el-icon class="icon-btn"><Bell /></el-icon>
          <el-icon class="icon-btn"><Message /></el-icon>
          <el-dropdown>
            <span class="el-dropdown-link">
              <el-avatar :size="32" :src="userStore.userInfo.avatar" />
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">个人中心</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { Search, Bell, Message, ArrowDown } from '@element-plus/icons-vue'

const search = ref('')
const userStore = useUserStore()
const router = useRouter()

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped lang="scss">
.navbar {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid #eee;
  display: flex;
  justify-content: center;

  .nav-content {
    width: 1200px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .left {
    display: flex;
    align-items: center;
    gap: 30px;
    .logo { color: #009688; cursor: pointer; margin: 0; }
    .nav-item { 
      text-decoration: none; 
      color: #666; 
      font-weight: 500;
      padding: 8px 16px;
      border-radius: 4px;
      transition: all 0.2s;
      
      &:hover { 
        color: #009688; 
        background: #e0f2f1;
      }
      
      // 当前激活的导航项高亮
      &.router-link-active {
        color: #009688;
        font-weight: 600;
        background: #e0f2f1;
      }
    }
  }

  .center { flex: 1; max-width: 400px; margin: 0 20px; }

  .right {
    display: flex;
    align-items: center;
    gap: 20px;
    .icon-btn { font-size: 20px; cursor: pointer; color: #666; }
    .el-dropdown-link { display: flex; align-items: center; cursor: pointer; }
  }
}
</style>
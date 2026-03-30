<template>
  <div class="navbar">
    <div class="nav-content">
      <div class="left">
        <h2 class="logo" @click="$router.push('/')">看见</h2>
        <router-link to="/learn" class="nav-item">学习</router-link>
        <router-link to="/community" class="nav-item">社区</router-link>
        <router-link to="/image" class="nav-item nav-special">
          <svg width="14" height="14" viewBox="0 0 16 16" fill="currentColor" style="margin-right:4px">
            <circle cx="4" cy="5" r="1.5"/>
            <circle cx="12" cy="5" r="1.5"/>
            <circle cx="4" cy="9" r="1.5"/>
            <circle cx="12" cy="9" r="1.5"/>
            <circle cx="4" cy="13" r="1.5"/>
            <circle cx="12" cy="13" r="1.5"/>
          </svg>
          盲文识别
        </router-link>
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
import { Search, ArrowDown } from '@element-plus/icons-vue'

const search = ref('')
const userStore = useUserStore()
const router = useRouter()

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped lang="scss">
$bg-nav: #ffffff;
$bg-hover: #faf3e8;
$accent-green: #5a8a5e;
$accent-amber: #c07a2e;
$text-primary: #3d2b1f;
$text-secondary: #8b6f52;
$text-muted: #b89e7a;
$border: #e8dccf;
$font-display: 'Georgia', 'Noto Serif SC', 'SimSun', serif;
$font-body: 'Georgia', 'Noto Sans SC', serif;

.navbar {
  height: 60px;
  background: $bg-nav;
  border-bottom: 1px solid $border;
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

    .logo {
      color: $accent-green;
      cursor: pointer;
      margin: 0;
      font-family: $font-display;
      font-size: 22px;
      font-weight: 600;
      letter-spacing: 0.05em;
    }

    .nav-item {
      text-decoration: none;
      color: $text-secondary;
      font-weight: 500;
      padding: 8px 16px;
      border-radius: 8px;
      transition: all 0.2s;
      display: flex;
      align-items: center;
      font-family: $font-body;
      font-size: 14px;

      &:hover {
        color: $accent-green;
        background: $bg-hover;
      }

      &.router-link-active {
        color: $accent-green;
        font-weight: 600;
        background: $bg-hover;
      }
    }

    .nav-special {
      background: rgba($accent-amber, 0.08);
      color: $accent-amber;
      font-weight: 600;

      &:hover {
        background: rgba($accent-amber, 0.14);
        color: darken($accent-amber, 5%);
      }

      &.router-link-active {
        background: rgba($accent-amber, 0.14);
        color: darken($accent-amber, 5%);
      }
    }
  }

  .center { flex: 1; max-width: 400px; margin: 0 20px; }

  .right {
    display: flex;
    align-items: center;
    gap: 16px;

    .icon-btn { font-size: 20px; cursor: pointer; color: $text-secondary; }
    .el-dropdown-link { display: flex; align-items: center; cursor: pointer; }
  }
}
</style>
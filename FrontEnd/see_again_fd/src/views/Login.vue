<template>
  <div class="login-page">
    <div class="login-box">
      <h2 class="page-title">{{ isRegister ? '注册' : '登录' }}</h2>

      <!-- 登录模式 -->
      <div v-if="!isRegister">
        <el-form label-position="top">
          <template v-if="loginType === 'password'">
            <el-form-item label="用户名">
              <el-input v-model="form.username" placeholder="请输入用户名" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
            </el-form-item>
            <div class="options">
              <el-checkbox>记住密码</el-checkbox>
            </div>
            <el-button type="primary" class="full-btn" @click="handleLogin">登录</el-button>
          </template>

          <!-- 扫码模式 -->
          <div v-else class="qrcode-mode">
            <div class="qr-placeholder">
              <img src="https://api.qrserver.com/v1/create-qr-code/?size=150x150&data=Login" alt="QR Code" />
            </div>
            <p><el-icon><ChatDotRound /></el-icon> 微信扫码登录</p>
          </div>

          <div class="links">
            <span @click="loginType = loginType === 'password' ? 'qrcode' : 'password'">
              {{ loginType === 'password' ? '微信登录' : '密码登录' }}
            </span>
            <span> | </span>
            <span @click="isRegister = true">注册账号</span>
          </div>
        </el-form>
      </div>

      <!-- 注册模式 -->
      <div v-else>
        <el-form label-position="top">
          <el-form-item label="用户名"><el-input placeholder="请输入用户名" /></el-form-item>
          <el-form-item label="密码"><el-input type="password" placeholder="请输入密码" /></el-form-item>
          <el-form-item label="再次输入密码"><el-input type="password" placeholder="请确认密码" /></el-form-item>
          <el-form-item label="邮箱">
            <el-input placeholder="请输入邮箱">
              <template #append><el-button type="primary">发送验证码</el-button></template>
            </el-input>
          </el-form-item>
          <el-button type="primary" class="full-btn">注册</el-button>
          <div class="links">
            <span @click="isRegister = false">已有账号？去登录</span>
          </div>
        </el-form>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'

const isRegister = ref(false)
const loginType = ref('password') // 'password' or 'qrcode'
const form = ref({ username: '', password: '' })
const userStore = useUserStore()
const router = useRouter()

const handleLogin = () => {
  userStore.login()
  router.push('/')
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
.links { text-align: center; margin-top: 20px; color: #009688; cursor: pointer; font-size: 14px; }
.qrcode-mode { text-align: center; }
.qr-placeholder { margin: 20px auto; }
</style>
<!-- <template>
  <div class="home">
    <h2>登录</h2>
    <el-input
      v-model="username"
      style="width: 240px; margin-bottom: 10px"
      placeholder="请输入用户名"
    />
    <el-input
      v-model="password"
      type="password"
      style="width: 240px; margin-bottom: 10px"
      placeholder="请输入密码"
    />
    <br />
    <button @click="sendRequest">发送请求</button>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'HomeView',
  data() {
    return {
      username: '',
      password: ''
    };
  },
  methods: {
    sendRequest() {
      const requestData = {
        username: this.username,
        password: this.password
      };

      // 使用 POST 请求，发送 JSON 数据
      axios.post('http://127.0.0.1:8080/login', requestData)
        .then(response => {
          console.log('请求成功:', response.data);
          // 你可以在这里处理 token，比如保存到 localStorage
          const { code, msg, data } = response.data;
          if (code === 1) {
            alert('登录成功！');
            alert('msg: ' + msg);
            console.log('Token:', data.token);
          }
        })
        .catch(error => {
          console.error('请求失败:', error);
          alert('登录失败，请检查用户名或密码');
        });
    }
  }
};
</script>

<style scoped>
.home {
  padding: 20px;
}
</style> -->

<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="login-header">
          <h2>系统登录</h2>
        </div>
      </template>

      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        @submit.prevent="handleLogin"
        label-position="top"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            clearable
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            clearable
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-button
          type="primary"
          class="login-button"
          :loading="loading"
          @click="handleLogin"
          round
          size="large"
        >
          {{ loading ? '登录中...' : '登录' }}
        </el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

// 表单数据
const loginForm = reactive({
  username: '',
  password: ''
});

// 表单验证规则
const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ]
};

// 加载状态
const loading = ref(false);
const loginFormRef = ref(null);
const router = useRouter();

// 登录方法
const handleLogin = async () => {
  if (!loginFormRef.value) return;

  const valid = await loginFormRef.value.validate().catch(() => false);
  if (!valid) return;

  loading.value = true;

  try {
    const response = await axios.post('http://127.0.0.1:8080/login', {
      username: loginForm.username,
      password: loginForm.password
    });

    // ✅ 仅解构需要的字段：code 和 msg
    const { code, msg } = response.data;

    alert(msg);

    if (code === 1) {
      // 如果你后续需要 token，可以取消注释下面两行
      // const { token } = response.data.data;
      // localStorage.setItem('token', token);
      
      router.push('/about');
    }
  } catch (error) {
    console.error('登录请求失败:', error);
    alert('网络错误或服务器异常，请稍后重试');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.login-card {
  width: 400px;
  max-width: 90%;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.login-header {
  text-align: center;
  margin-bottom: 16px;
}

.login-header h2 {
  margin: 0;
  font-weight: 500;
  color: #333;
}

.login-button {
  width: 100%;
  margin-top: 24px;
}

/* 修复 show-password 图标大小 */
:deep(.el-input__suffix-inner .el-input__password) {
  font-size: 16px !important;
  width: 20px;
  height: 20px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
</style>
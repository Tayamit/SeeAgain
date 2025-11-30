<template>
  <div class="profile-container">
    <div class="profile-card">
      <div class="avatar-section">
        <el-avatar :size="100" :src="userInfo.avatar" />
        <h3>用户名</h3>
        <el-button size="small">上传文件</el-button>
      </div>

      <div class="form-section">
        <h3>个人信息</h3>
        <el-form label-width="80px">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="用户名">
                <el-input v-model="userInfo.username" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="邮箱">
                <el-input v-model="userInfo.email" disabled />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="个人简介">
            <el-input v-model="intro" type="textarea" :rows="4" placeholder="Hello World!" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary">保存</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user'
import { ref } from 'vue'
const { userInfo } = useUserStore()
const intro = ref('Hello World!')
</script>

<style scoped>
.profile-container { padding: 40px; background: #f5f7fa; min-height: 80vh; }
.profile-card {
  background: #fff;
  padding: 40px;
  border-radius: 4px;
  display: flex;
  gap: 60px;
}
.avatar-section { text-align: center; width: 200px; }
.form-section { flex: 1; }
h3 { margin-bottom: 20px; border-bottom: 1px solid #eee; padding-bottom: 10px; }
</style>
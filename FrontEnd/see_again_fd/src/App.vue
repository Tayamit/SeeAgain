<template>
  <NavBar />
  <div class="main-content">
    <router-view />
  </div>
</template>

<script setup>
import NavBar from '@/components/NavBar.vue'
</script>

<style>
body { margin: 0; font-family: 'Georgia', 'Noto Sans SC', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', serif; background-color: #fdf6ec; }
.main-content { min-height: calc(100vh - 60px); }
</style>
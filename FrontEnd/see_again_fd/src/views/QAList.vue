<template>
  <div class="qa-container">
    <div class="header-bar">
      <h2>问答</h2>
      <div class="tabs">
        <span class="active">最新</span>
        <span>待回答</span>
      </div>
      <el-button type="success" @click="$router.push('/ask')">提问题</el-button>
    </div>

    <div class="question-list">
      <div class="q-item" v-for="item in list" :key="item.id" @click="$router.push('/qa/detail')">
        <div class="stats">
          <div class="box">{{ item.answers }}<br><span>回答</span></div>
          <div class="text">{{ item.views }} 阅读</div>
        </div>
        <div class="content">
          <h3 class="title">{{ item.title }}</h3>
          <div class="tags">
            <el-tag v-for="tag in item.tags" :key="tag" size="small" effect="plain" class="tag">{{ tag }}</el-tag>
          </div>
        </div>
        <div class="meta">
          <span class="author">{{ item.author }}</span> • {{ item.time }}
        </div>
      </div>
    </div>

    <el-pagination background layout="prev, pager, next" :total="100" class="pagination"/>
  </div>
</template>

<script setup>
import { ref } from 'vue'
// 模拟数据
const list = ref([
  { id: 1, title: '为什么build 和 analyzer 插件打包后的包大小不一样？', answers: 1, views: 78, tags: ['vue.js', 'lodash'], author: 'liuxiu', time: '35分钟前回答' },
  { id: 2, title: '{}内必须包含[]的js正则怎么写？', answers: 2, views: 60, tags: ['php', 'linux', 'regex'], author: '汝何不上九霄', time: '35分钟前回答' },
  { id: 3, title: 'vue2组件可以在vue3中使用么？', answers: 1, views: 60, tags: ['前端', 'vue.js'], author: '然后去远足', time: '35分钟前回答' },
])
</script>

<style scoped lang="scss">
.qa-container {
  width: 1000px;
  margin: 20px auto;
  background: #fff;
  padding: 20px;
  min-height: 600px;
}
.header-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #eee;
  padding-bottom: 15px;
  margin-bottom: 20px;

  .tabs span {
    margin: 0 15px;
    cursor: pointer;
    &.active { color: #009688; font-weight: bold; position: relative; }
    &.active::after { content:''; position:absolute; bottom:-17px; left:0; width:100%; height:2px; background:#009688; }
  }
}
.q-item {
  display: flex;
  padding: 20px 0;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;

  .stats {
    width: 80px;
    text-align: center;
    margin-right: 20px;
    .box { border: 1px solid #009688; color: #009688; border-radius: 4px; padding: 5px; margin-bottom: 5px; }
    .text { font-size: 12px; color: #999; }
  }
  .content { flex: 1; }
  .title { margin: 0 0 10px 0; font-size: 16px; font-weight: 500; }
  .tags .tag { margin-right: 8px; background-color: #e0f2f1; border-color: #b2dfdb; color: #00695c; }
  .meta { width: 150px; text-align: right; font-size: 12px; color: #999; }
  .author { color: #009688; }
}
.pagination { margin-top: 20px; justify-content: center; }
</style>
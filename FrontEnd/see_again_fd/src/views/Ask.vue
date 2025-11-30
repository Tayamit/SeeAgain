<template>
  <div class="ask-container">
    <div class="header">
      <h2>提问题</h2>
      <el-button type="success">发布问题</el-button>
    </div>

    <el-input v-model="title" placeholder="请输入标题，用问号结尾" class="mb-20" />
    <el-button size="small" class="mb-20">+ 添加标签</el-button>

    <!-- 模拟编辑器工具栏 -->
    <div class="editor-mock">
      <div class="toolbar">
        <span>H</span> <span>B</span> <span>I</span> | <span>🔗</span> <span>📷</span>
      </div>
      <textarea class="editor-area" placeholder="内容描述"></textarea>
    </div>
  </div>
</template>

<style scoped>
.ask-container { width: 1000px; margin: 20px auto; background: #fff; padding: 30px; }
.header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; }
.mb-20 { margin-bottom: 20px; }
.editor-mock { border: 1px solid #dcdfe6; border-radius: 4px; }
.toolbar { padding: 10px; background: #f5f7fa; border-bottom: 1px solid #dcdfe6; }
.toolbar span { margin-right: 10px; cursor: pointer; font-weight: bold; color: #606266; }
.editor-area { width: 100%; height: 400px; border: none; padding: 15px; resize: none; outline: none; }
</style>
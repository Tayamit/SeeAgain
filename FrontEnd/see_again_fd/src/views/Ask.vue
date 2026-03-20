<template>
  <div class="ask-container">
    <div class="header">
      <h2>提问题</h2>
      <el-button type="success" :loading="loading" @click="handlePublish">发布问题</el-button>
    </div>

    <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入标题，用问号结尾" />
      </el-form-item>

      <el-form-item label="板块" prop="categoryId">
        <el-select v-model="form.categoryId" placeholder="请选择板块" style="width: 100%">
          <el-option
            v-for="item in categories"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      
      <el-form-item label="标签">
        <div class="tag-section">
          <el-tag
            v-for="tag in selectedTags"
            :key="tag"
            closable
            @close="removeTag(tag)"
            class="tag-item"
          >
            {{ tag }}
          </el-tag>
          <el-input
            v-if="inputVisible"
            ref="inputRef"
            v-model="inputValue"
            size="small"
            @keyup.enter="handleInputConfirm"
            @blur="handleInputConfirm"
            class="tag-input"
          />
          <el-button v-else size="small" @click="showInput">+ 添加标签</el-button>
        </div>
      </el-form-item>

      <el-form-item label="内容" prop="content">
        <div class="editor-mock">
          <div class="toolbar">
            <span @click="formatText('bold')" :class="{ active: formatOptions.bold }"><b>B</b></span>
            <span @click="formatText('italic')" :class="{ active: formatOptions.italic }"><i>I</i></span>
            <span>|</span>
            <span @click="insertLink">🔗</span>
            <span @click="insertImage">📷</span>
          </div>
          <textarea 
            v-model="form.content" 
            class="editor-area" 
            placeholder="请详细描述你的问题..."
            @input="updatePreview"
          ></textarea>
        </div>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createQuestion, getCategoryList } from '@/api/qa'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const { userInfo, isLoggedIn } = useUserStore()
const loading = ref(false)
const formRef = ref()
const inputRef = ref()

// 板块列表
const categories = ref([])

// 获取板块列表
const fetchCategories = async () => {
  try {
    const data = await getCategoryList()
    categories.value = data.map(c => ({
      id: c.categoryId,
      name: c.name
    }))
  } catch (error) {
    console.error('获取板块失败:', error)
  }
}

const form = reactive({
  title: '',
  content: '',
  categoryId: null,
  tags: []
})

const rules = {
  title: [
    { required: true, message: '请输入问题标题', trigger: 'blur' },
    { min: 5, message: '标题至少5个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择板块', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入问题内容', trigger: 'blur' },
    { min: 10, message: '内容至少10个字符', trigger: 'blur' }
  ]
}

const selectedTags = ref([])
const inputVisible = ref(false)
const inputValue = ref('')
const formatOptions = reactive({
  bold: false,
  italic: false
})

const showInput = () => {
  inputVisible.value = true
  nextTick(() => {
    inputRef.value?.focus()
  })
}

const handleInputConfirm = () => {
  if (inputValue.value && !selectedTags.value.includes(inputValue.value)) {
    selectedTags.value.push(inputValue.value)
    form.tags = selectedTags.value
  }
  inputVisible.value = false
  inputValue.value = ''
}

const removeTag = (tag) => {
  const index = selectedTags.value.indexOf(tag)
  if (index > -1) {
    selectedTags.value.splice(index, 1)
    form.tags = selectedTags.value
  }
}

const formatText = (type) => {
  formatOptions[type] = !formatOptions[type]
  // 这里可以实现富文本编辑功能
}

const insertLink = () => {
  // 插入链接功能
  ElMessage.info('链接功能开发中')
}

const insertImage = () => {
  // 插入图片功能
  ElMessage.info('图片功能开发中')
}

const updatePreview = () => {
  // 实时预览功能
}

const handlePublish = async () => {
  if (!isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    await formRef.value.validate()
    
    if (!form.title.endsWith('?') && !form.title.endsWith('？')) {
      ElMessage.warning('问题标题应以问号结尾')
      return
    }

    loading.value = true
    await createQuestion({
      title: form.title,
      content: form.content,
      categoryId: form.categoryId,
      tags: form.tags,
      authorId: userInfo.userId || 1
    })
    
    ElMessage.success('问题发布成功')
    router.push('/community')
  } catch (error) {
    if (error.message) {
      ElMessage.error(error.message || '发布失败')
    }
  } finally {
    loading.value = false
  }
}

// 页面加载时获取板块列表
onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
.ask-container { 
  width: 1000px; 
  margin: 20px auto; 
  background: #fff; 
  padding: 30px; 
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.header { 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
  margin-bottom: 30px; 
}

.header h2 {
  margin: 0;
  color: #333;
}

.tag-section {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.tag-item {
  margin: 0;
}

.tag-input {
  width: 100px;
}

.editor-mock { 
  border: 1px solid #dcdfe6; 
  border-radius: 4px; 
}

.toolbar { 
  padding: 10px; 
  background: #f5f7fa; 
  border-bottom: 1px solid #dcdfe6; 
}

.toolbar span { 
  margin-right: 10px; 
  cursor: pointer; 
  font-weight: bold; 
  color: #606266;
  padding: 2px 6px;
  border-radius: 3px;
}

.toolbar span:hover {
  background: #e6f7ff;
}

.toolbar span.active {
  background: #1890ff;
  color: #fff;
}

.editor-area { 
  width: 100%; 
  height: 400px; 
  border: none; 
  padding: 15px; 
  resize: none; 
  outline: none; 
  font-size: 14px;
  line-height: 1.6;
}
</style>
<script setup>
import { ref, computed } from 'vue'
import { getUserInfo, isLoggedIn } from '../utils/auth'

const posts = ref([
  {
    id: 1,
    author: '光明行者',
    content: '今天去了市中心的盲人图书馆,那里的服务真的很好,工作人员会主动帮忙找书,推荐大家去看看!',
    likes: 12,
    comments: [],
    time: '2小时前',
    liked: false
  },
  {
    id: 2,
    author: '听风者',
    content: '请问大家有没有推荐的语音导航软件?最近用的这个经常定位不准。',
    likes: 5,
    comments: [],
    time: '5小时前',
    liked: false
  },
  {
    id: 3,
    author: '爱笑的眼睛',
    content: '分享一个生活小技巧:用橡皮筋在洗发水瓶子上做标记,就不容易和沐浴露搞混啦!',
    likes: 45,
    comments: [],
    time: '1天前',
    liked: false
  }
])

const showNewPostDialog = ref(false)
const newPostContent = ref('')
const searchQuery = ref('')
const selectedPost = ref(null)
const newComment = ref('')
const sortBy = ref('time') // time, likes

const filteredPosts = computed(() => {
  let result = posts.value
  
  // 搜索过滤
  if (searchQuery.value) {
    result = result.filter(post => 
      post.content.includes(searchQuery.value) || 
      post.author.includes(searchQuery.value)
    )
  }
  
  // 排序
  if (sortBy.value === 'likes') {
    result = [...result].sort((a, b) => b.likes - a.likes)
  } else {
    result = [...result] // 按时间(默认顺序)
  }
  
  return result
})

const handleLike = (post) => {
  if (!isLoggedIn()) {
    alert('请先登录')
    return
  }
  if (post.liked) {
    post.likes--
    post.liked = false
  } else {
    post.likes++
    post.liked = true
  }
}

const handleNewPost = () => {
  if (!isLoggedIn()) {
    alert('请先登录')
    return
  }
  showNewPostDialog.value = true
}

const submitPost = () => {
  if (!newPostContent.value.trim()) {
    alert('请输入内容')
    return
  }
  
  const userInfo = getUserInfo()
  const newPost = {
    id: Date.now(),
    author: userInfo?.name || userInfo?.username || '匿名用户',
    content: newPostContent.value,
    likes: 0,
    comments: [],
    time: '刚刚',
    liked: false
  }
  
  posts.value.unshift(newPost)
  newPostContent.value = ''
  showNewPostDialog.value = false
}

const showComments = (post) => {
  selectedPost.value = selectedPost.value?.id === post.id ? null : post
}

const submitComment = (post) => {
  if (!isLoggedIn()) {
    alert('请先登录')
    return
  }
  if (!newComment.value.trim()) {
    alert('请输入评论内容')
    return
  }
  
  const userInfo = getUserInfo()
  const comment = {
    id: Date.now(),
    author: userInfo?.name || userInfo?.username || '匿名用户',
    content: newComment.value,
    time: '刚刚'
  }
  
  post.comments.push(comment)
  newComment.value = ''
}
</script>

<template>
  <div class="container">
    <h1 class="page-title">社区论坛</h1>
    
    <div class="toolbar">
      <div class="search-box">
        <input 
          v-model="searchQuery" 
          type="text" 
          placeholder="搜索帖子..." 
          class="search-input"
          aria-label="搜索帖子"
        >
      </div>
      
      <div class="sort-options">
        <label for="sort">排序:</label>
        <select v-model="sortBy" id="sort" class="sort-select">
          <option value="time">最新发布</option>
          <option value="likes">最多点赞</option>
        </select>
      </div>
      
      <button @click="handleNewPost" class="btn">✍️ 发布新帖</button>
    </div>

    <!-- 发帖对话框 -->
    <div v-if="showNewPostDialog" class="dialog-overlay" @click="showNewPostDialog = false">
      <div class="dialog" @click.stop>
        <h2 class="dialog-title">发布新帖</h2>
        <textarea 
          v-model="newPostContent" 
          placeholder="分享你的经验、提出问题或寻求帮助..." 
          class="post-textarea"
          rows="6"
          aria-label="帖子内容"
        ></textarea>
        <div class="dialog-actions">
          <button @click="showNewPostDialog = false" class="btn secondary">取消</button>
          <button @click="submitPost" class="btn">发布</button>
        </div>
      </div>
    </div>

    <div class="post-list">
      <div v-if="filteredPosts.length === 0" class="no-results">
        <p>暂无帖子</p>
      </div>
      
      <div v-for="post in filteredPosts" :key="post.id" class="card post-card">
        <div class="post-header">
          <span class="author">{{ post.author }}</span>
          <span class="time">{{ post.time }}</span>
        </div>
        <div class="post-content">
          {{ post.content }}
        </div>
        <div class="post-footer">
          <button 
            @click="handleLike(post)" 
            class="like-btn" 
            :class="{ liked: post.liked }"
            aria-label="点赞"
          >
            {{ post.liked ? '👍' : '👍' }} {{ post.likes }}
          </button>
          <button @click="showComments(post)" class="comment-btn">
            💬 {{ post.comments.length }} 评论
          </button>
        </div>
        
        <!-- 评论区 -->
        <div v-if="selectedPost?.id === post.id" class="comments-section">
          <div class="comment-input-box">
            <textarea 
              v-model="newComment" 
              placeholder="写下你的评论..." 
              class="comment-input"
              rows="2"
            ></textarea>
            <button @click="submitComment(post)" class="btn small">发表评论</button>
          </div>
          
          <div v-if="post.comments.length > 0" class="comments-list">
            <div v-for="comment in post.comments" :key="comment.id" class="comment-item">
              <div class="comment-header">
                <span class="comment-author">{{ comment.author }}</span>
                <span class="comment-time">{{ comment.time }}</span>
              </div>
              <div class="comment-content">{{ comment.content }}</div>
            </div>
          </div>
          <div v-else class="no-comments">暂无评论，快来抢沙发吧！</div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-title {
  font-size: var(--font-size-xl);
  color: var(--color-primary);
  border-bottom: 2px solid var(--color-primary);
  padding-bottom: 10px;
  margin-bottom: 20px;
}

.actions {
  margin-bottom: 20px;
}

.post-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  color: var(--color-accent);
  font-weight: bold;
}

.post-content {
  font-size: var(--font-size-lg);
  margin-bottom: 20px;
}

.post-footer {
  display: flex;
  gap: 20px;
  align-items: center;
}

.like-btn {
  padding: 5px 15px;
  font-size: var(--font-size-base);
}

.like-btn.liked {
  background-color: var(--color-primary);
  color: #000;
}

.comment-btn {
  padding: 5px 15px;
  font-size: var(--font-size-base);
  background-color: transparent;
  border: 2px solid var(--color-accent);
  color: var(--color-accent);
}

.toolbar {
  display: flex;
  gap: 15px;
  margin-bottom: 30px;
  flex-wrap: wrap;
  align-items: center;
}

.search-box {
  flex: 1;
  min-width: 200px;
}

.search-input {
  width: 100%;
  padding: 10px 15px;
  font-size: var(--font-size-base);
  margin-bottom: 0;
}

.sort-options {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--color-secondary);
}

.sort-select {
  background-color: #333;
  color: #fff;
  border: 2px solid var(--color-primary);
  padding: 10px;
  font-size: var(--font-size-base);
}

/* 对话框样式 */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.8);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.dialog {
  background-color: #1a1a1a;
  border: 4px solid var(--color-primary);
  padding: 30px;
  max-width: 600px;
  width: 90%;
}

.dialog-title {
  font-size: var(--font-size-xl);
  color: var(--color-primary);
  margin-bottom: 20px;
}

.post-textarea, .comment-input {
  width: 100%;
  background-color: #333;
  color: #fff;
  border: 3px solid var(--color-primary);
  padding: 15px;
  font-size: var(--font-size-lg);
  font-family: inherit;
  resize: vertical;
  margin-bottom: 15px;
}

.dialog-actions {
  display: flex;
  gap: 15px;
  justify-content: flex-end;
}

.btn.secondary {
  background-color: transparent;
  border: 2px solid var(--color-secondary);
  color: var(--color-secondary);
}

.btn.small {
  padding: 8px 15px;
  font-size: var(--font-size-base);
  margin: 0;
}

/* 评论区样式 */
.comments-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 2px solid var(--color-primary);
}

.comment-input-box {
  margin-bottom: 20px;
}

.comments-list {
  margin-top: 15px;
}

.comment-item {
  background-color: #0a0a0a;
  padding: 15px;
  margin-bottom: 10px;
  border-left: 3px solid var(--color-accent);
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.comment-author {
  color: var(--color-accent);
  font-weight: bold;
}

.comment-time {
  color: #888;
  font-size: 14px;
}

.comment-content {
  color: var(--color-secondary);
  line-height: 1.5;
}

.no-comments {
  text-align: center;
  color: #888;
  padding: 20px;
  font-style: italic;
}

.no-results {
  text-align: center;
  padding: 40px;
  color: #888;
  font-size: var(--font-size-lg);
}
</style>

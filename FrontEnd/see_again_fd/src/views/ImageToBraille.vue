<template>
  <div class="braille-ocr-page">

    <!-- 顶部紧凑工具栏 -->
    <div class="ocr-toolbar">
      <div class="toolbar-left">
        <div class="ocr-badge">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
            <circle cx="4" cy="4" r="1.6"/><circle cx="12" cy="4" r="1.6"/>
            <circle cx="4" cy="9" r="1.6"/><circle cx="12" cy="9" r="1.6"/>
            <circle cx="4" cy="14" r="1.6"/><circle cx="12" cy="14" r="1.6"/>
          </svg>
          盲文识别
        </div>
        <p class="toolbar-desc">上传图片，自动识别图中文字与盲文对照</p>
      </div>

      <div class="toolbar-right">
        <div
          class="upload-strip"
          :class="{ dragging: isDragging, 'has-file': !!previewUrl }"
          @dragover.prevent="isDragging = true"
          @dragleave.prevent="isDragging = false"
          @drop.prevent="handleDrop"
          @click="triggerFileInput"
        >
          <input
            ref="fileInputRef"
            type="file"
            accept=".jpg,.jpe,.jpeg,.png"
            class="file-input-hidden"
            @change="handleFileChange"
          />

          <template v-if="!previewUrl">
            <div class="upload-strip-icon">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                <path d="M12 15V3M7 10l5-5 5 5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M3 17v2a2 2 0 002 2h14a2 2 0 002-2v-2" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
            </div>
            <span>点击上传图片 · 支持拖拽</span>
            <span class="strip-formats">.jpg .png</span>
          </template>

          <template v-else>
            <div class="strip-preview">
              <img :src="previewUrl" alt="预览" class="strip-thumb" />
              <span class="strip-name">{{ selectedFile?.name }}</span>
              <button class="strip-clear" @click.stop="clearPreview">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                  <path d="M18 6L6 18M6 6l12 12" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                </svg>
              </button>
            </div>
          </template>
        </div>

        <el-button
          type="primary"
          class="recognize-btn"
          :loading="isProcessing"
          :disabled="!previewUrl || isProcessing"
          @click="handleConvert"
        >
          {{ isProcessing ? '识别中…' : '开始识别' }}
        </el-button>
      </div>
    </div>

    <!-- 进度指示 -->
    <transition name="progress-slide">
      <div v-if="isProcessing" class="ocr-progress">
        <div class="progress-bar">
          <div class="progress-fill"></div>
        </div>
        <span class="progress-text">正在识别图片内容，请稍候…</span>
      </div>
    </transition>

    <!-- 识别结果 -->
    <transition name="result-enter">
      <div v-if="result && result.status === 1" class="ocr-result">

        <!-- 双图对照区 -->
        <div class="compare-stage">
          <div class="compare-header">
            <div class="compare-badge">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                <path d="M9 12l2 2 4-4" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
                <circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="2"/>
              </svg>
              识别完成
            </div>
            <div class="compare-actions-top">
              <el-button size="small" text type="info" @click="resetResult">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                  <path d="M3 12a9 9 0 109-9 9.75 9.75 0 00-6.74 2.74L3 8" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <path d="M3 3v5h5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
                清除
              </el-button>
            </div>
          </div>

          <div class="compare-grid">
            <div class="compare-panel">
              <div class="panel-label">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                  <rect x="3" y="3" width="18" height="18" rx="2" stroke="currentColor" stroke-width="2"/>
                  <circle cx="8.5" cy="8.5" r="1.5" fill="currentColor"/>
                  <path d="M21 15l-5-5L5 21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
                原始图片
              </div>
              <div class="panel-img-wrap">
                <img
                  :src="result.imageUrl"
                  alt="原始图片"
                  class="panel-img"
                  @error="handleImgError"
                />
              </div>
            </div>

            <div class="compare-divider" aria-hidden="true">
              <div class="divider-line"></div>
              <div class="divider-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                  <path d="M5 12h14M14 6l6 6-6 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </div>
              <div class="divider-line"></div>
            </div>

            <div class="compare-panel">
              <div class="panel-label result-label">
                <svg width="14" height="14" viewBox="0 0 16 16" fill="currentColor">
                  <circle cx="4" cy="4" r="1.6"/><circle cx="12" cy="4" r="1.6"/>
                  <circle cx="4" cy="9" r="1.6"/><circle cx="12" cy="9" r="1.6"/>
                  <circle cx="4" cy="14" r="1.6"/><circle cx="12" cy="14" r="1.6"/>
                </svg>
                盲文图
              </div>
              <div class="panel-img-wrap">
                <img
                  :src="result.resultImageUrl"
                  alt="盲文图片"
                  class="panel-img"
                  @error="handleImgError"
                />
              </div>
            </div>
          </div>
        </div>

        <!-- 文本与盲文对照 -->
        <div class="text-result-row">
          <div class="text-panel">
            <div class="text-panel-header">
              <span class="text-panel-title">识别文本</span>
              <div class="text-panel-actions">
                <button class="icon-btn" title="复制文本" @click="copyText(result.resultText)">
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none">
                    <rect x="9" y="9" width="13" height="13" rx="2" stroke="currentColor" stroke-width="2"/>
                    <path d="M5 15H4a2 2 0 01-2-2V4a2 2 0 012-2h9a2 2 0 012 2v1" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                </button>
                <button class="icon-btn" title="朗读文本" @click="speakText(result.resultText)">
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none">
                    <path d="M12 1a3 3 0 00-3 3v8a3 3 0 006 0V4a3 3 0 00-3-3z" stroke="currentColor" stroke-width="2"/>
                    <path d="M19 10v2a7 7 0 01-14 0v-2M12 19v3M8 22h8" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                </button>
              </div>
            </div>
            <div class="text-panel-body">
              <p v-if="result.resultText" class="ocr-text">{{ result.resultText }}</p>
              <p v-else class="ocr-empty">未识别到文本内容</p>
            </div>
          </div>

          <div class="text-panel braille-panel">
            <div class="text-panel-header">
              <span class="text-panel-title">盲文对照</span>
              <div class="text-panel-actions">
                <button class="icon-btn" title="复制盲文" @click="copyText(result.resultBraille)">
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none">
                    <rect x="9" y="9" width="13" height="13" rx="2" stroke="currentColor" stroke-width="2"/>
                    <path d="M5 15H4a2 2 0 01-2-2V4a2 2 0 012-2h9a2 2 0 012 2v1" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                </button>
              </div>
            </div>
            <div class="text-panel-body braille-body">
              <p v-if="result.resultBraille" class="ocr-braille">{{ result.resultBraille }}</p>
              <p v-else class="ocr-empty">未识别到盲文内容</p>
            </div>
          </div>
        </div>

      </div>
    </transition>

    <!-- 处理失败提示 -->
    <transition name="result-enter">
      <div v-if="result && result.status === 2" class="ocr-error">
        <svg width="32" height="32" viewBox="0 0 24 24" fill="none">
          <circle cx="12" cy="12" r="10" stroke="#b45309" stroke-width="2"/>
          <path d="M12 8v4M12 16h.01" stroke="#b45309" stroke-width="2" stroke-linecap="round"/>
        </svg>
        <div>
          <p class="error-title">识别失败</p>
          <p class="error-msg">{{ result.errorMessage || '图片处理异常，请重试' }}</p>
        </div>
        <el-button size="small" @click="resetResult">清除</el-button>
      </div>
    </transition>

    <!-- 历史记录 -->
    <div class="ocr-history">
      <div class="history-topbar">
        <h2 class="history-title">识别记录</h2>
        <el-button text size="small" @click="loadHistory" :loading="historyLoading">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" :class="{ spinning: historyLoading }">
            <path d="M3 12a9 9 0 109-9 9.75 9.75 0 00-6.74 2.74L3 8" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M3 3v5h5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          刷新
        </el-button>
      </div>

      <div v-if="historyLoading" class="history-skeleton">
        <div v-for="i in 2" :key="i" class="skeleton-row"></div>
      </div>

      <div v-else-if="historyList.length === 0" class="history-empty">
        <svg width="40" height="40" viewBox="0 0 40 40" fill="none">
          <rect x="4" y="4" width="32" height="32" rx="6" stroke="#c4a882" stroke-width="1.5" stroke-dasharray="4 3"/>
          <path d="M12 20h16M20 12v16" stroke="#c4a882" stroke-width="1.5" stroke-linecap="round"/>
        </svg>
        <p>暂无识别记录</p>
      </div>

      <div v-else class="history-grid">
        <div
          v-for="item in historyList"
          :key="item.uploadId"
          class="history-card"
          :class="{ 'card-error': item.status === 2 }"
        >
          <div class="card-img-wrap">
            <img
              v-if="item.imageUrl"
              :src="item.imageUrl"
              :alt="item.originalFilename"
              class="card-img"
              @error="handleImgError"
            />
            <div v-else class="card-img-placeholder">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                <rect x="3" y="3" width="18" height="18" rx="2" stroke="#a08060" stroke-width="1.5"/>
                <path d="M3 15l5-5 4 4 3-3 6 6" stroke="#a08060" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </div>
          </div>
          <div class="card-info">
            <div class="card-name">{{ item.originalFilename }}</div>
            <div class="card-meta">
              <span class="card-status" :class="getStatusClass(item.status)">{{ getStatusText(item.status) }}</span>
              <span class="card-time">{{ formatTime(item.createTime) }}</span>
            </div>
            <div v-if="item.status === 1 && item.resultText" class="card-text">
              {{ item.resultText.substring(0, 40) }}{{ item.resultText.length > 40 ? '…' : '' }}
            </div>
            <div v-if="item.status === 2" class="card-err">{{ item.errorMessage }}</div>
          </div>
          <div class="card-ops">
            <button v-if="item.status === 1" class="op-btn op-primary" @click="loadResult(item)">查看</button>
            <button v-if="item.status === 1" class="op-btn op-ghost" @click="deleteRecord(item.uploadId)">删除</button>
            <button v-if="item.status === 2" class="op-btn op-danger" @click="deleteRecord(item.uploadId)">删除</button>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadImage, getImageList, deleteImage } from '@/api/image'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// --- 状态 ---
const fileInputRef = ref(null)
const isDragging = ref(false)
const isProcessing = ref(false)
const previewUrl = ref('')
const selectedFile = ref(null)
const result = ref(null)
const historyList = ref([])
const historyLoading = ref(false)

const formats = ['.jpg', '.jpe', '.jpeg', '.png']

// --- 上传 ---
function triggerFileInput() {
  fileInputRef.value?.click()
}

function handleFileChange(e) {
  const file = e.target.files?.[0]
  if (file) handleFile(file)
}

function handleDrop(e) {
  isDragging.value = false
  const file = e.dataTransfer.files?.[0]
  if (file) handleFile(file)
}

function handleFile(file) {
  const ext = '.' + file.name.split('.').pop().toLowerCase()
  if (!formats.includes(ext)) {
    ElMessage.error('不支持的文件类型，请上传 .jpg .png 格式')
    return
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过 10MB')
    return
  }
  selectedFile.value = file
  previewUrl.value = URL.createObjectURL(file)
}

function clearPreview() {
  selectedFile.value = null
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
    previewUrl.value = ''
  }
  result.value = null
  if (fileInputRef.value) fileInputRef.value.value = ''
}

// --- 识别 ---
async function handleConvert() {
  if (!selectedFile.value) return
  isProcessing.value = true
  result.value = null

  try {
    const userId = userStore.userInfo?.userId || null
    const res = await uploadImage(selectedFile.value, userId)
    result.value = res

    if (res.status === 0) {
      ElMessage.info('图片正在处理中，稍后将显示结果')
    } else if (res.status === 1) {
      ElMessage.success('识别成功')
      loadHistory()
    } else {
      ElMessage.error(res.errorMessage || '识别失败')
    }
  } catch (err) {
    console.error('识别失败:', err)
    ElMessage.error(err.message || '识别失败，请重试')
  } finally {
    isProcessing.value = false
  }
}

function resetResult() {
  result.value = null
}

function copyText(text) {
  if (!text) return
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

function speakText(text) {
  if (!text) return
  const utter = new SpeechSynthesisUtterance(text)
  utter.lang = 'zh-CN'
  speechSynthesis.speak(utter)
}

function handleImgError(e) {
  e.target.style.display = 'none'
}

// --- 历史记录 ---
async function loadHistory() {
  const userId = userStore.userInfo?.userId
  if (!userId) return
  historyLoading.value = true
  try {
    const data = await getImageList(userId)
    historyList.value = data || []
  } catch (err) {
    console.error('加载历史失败:', err)
  } finally {
    historyLoading.value = false
  }
}

async function deleteRecord(uploadId) {
  const userId = userStore.userInfo?.userId
  if (!userId) return
  try {
    await deleteImage(uploadId, userId)
    ElMessage.success('删除成功')
    historyList.value = historyList.value.filter(h => h.uploadId !== uploadId)
    if (result.value?.uploadId === uploadId) result.value = null
  } catch (err) {
    ElMessage.error(err.message || '删除失败')
  }
}

function loadResult(item) {
  result.value = item
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

// --- 辅助 ---
function getStatusClass(status) {
  return { 's-pending': status === 0, 's-success': status === 1, 's-error': status === 2 }
}

function getStatusText(status) {
  return { 0: '处理中', 1: '已完成', 2: '失败' }[status] || '未知'
}

function formatTime(timeStr) {
  if (!timeStr) return ''
  let d
  if (Array.isArray(timeStr)) {
    const [year, month, day, hour, minute, second] = timeStr
    d = new Date(year, month - 1, day, hour, minute, second || 0)
  } else {
    d = new Date(timeStr)
  }
  const now = new Date()
  const diff = (now - d) / 1000
  if (diff < 60) return '刚刚'
  if (diff < 3600) return `${Math.floor(diff / 60)} 分钟前`
  if (diff < 86400) return `${Math.floor(diff / 3600)} 小时前`
  if (diff < 604800) return `${Math.floor(diff / 86400)} 天前`
  return d.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

onMounted(() => {
  loadHistory()
})
</script>

<style scoped lang="scss">
// === 温暖纸质感主题 ===
$bg-page: #fdf6ec;
$bg-surface: #ffffff;
$bg-elevated: #fefcf8;
$bg-hover: #faf3e8;
$border: #e8dccf;
$border-light: #f2e9de;
$accent: #c07a2e;
$accent-dim: rgba(192, 122, 46, 0.1);
$accent-warm: rgba(192, 122, 46, 0.18);
$text-primary: #3d2b1f;
$text-secondary: #8b6f52;
$text-muted: #b89e7a;
$font-mono: 'Courier New', 'Lucida Console', monospace;
$font-display: 'Georgia', 'Noto Serif SC', 'Songti SC', 'SimSun', serif;
$font-body: 'Georgia', 'Noto Sans SC', serif;

// === 全局 ===
.braille-ocr-page {
  min-height: calc(100vh - 60px);
  background: $bg-page;
  background-image:
    radial-gradient(ellipse at 20% 0%, rgba(240, 180, 100, 0.08) 0%, transparent 60%),
    radial-gradient(ellipse at 80% 100%, rgba(192, 122, 46, 0.06) 0%, transparent 60%);
  color: $text-primary;
  font-family: $font-body;
}

// === 过渡动画 ===
.result-enter-enter-active { animation: riseIn 0.5s cubic-bezier(0.22, 1, 0.36, 1); }
@keyframes riseIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
.progress-slide-enter-active, .progress-slide-leave-active { transition: all 0.3s; }
.progress-slide-enter-from, .progress-slide-leave-to { opacity: 0; transform: translateY(-8px); }
.spinning { animation: spin 1s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }

// === 顶部工具栏 ===
.ocr-toolbar {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 20px 32px;
  background: $bg-surface;
  border-bottom: 1px solid $border;
  position: sticky;
  top: 60px;
  z-index: 10;
  box-shadow: 0 2px 12px rgba(192, 122, 46, 0.05);
}

.toolbar-left { flex-shrink: 0; }

.ocr-badge {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 16px;
  font-weight: 700;
  color: $accent;
  letter-spacing: 0.02em;
  margin-bottom: 4px;
  font-family: $font-display;

  svg { color: $accent; }
}

.toolbar-desc {
  font-size: 12px;
  color: $text-muted;
  margin: 0;
  font-family: $font-body;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

// 上传条
.upload-strip {
  flex: 1;
  min-width: 0;
  height: 44px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
  background: $bg-elevated;
  border: 1.5px dashed $border;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 13px;
  color: $text-secondary;
  font-family: $font-body;

  &:hover {
    border-color: $accent;
    background: $bg-hover;
    color: $accent;
  }

  &.dragging {
    border-color: $accent;
    background: $accent-dim;
    box-shadow: 0 0 0 3px $accent-warm;
  }

  &.has-file {
    border-style: solid;
    border-color: $border;
  }
}

.file-input-hidden { display: none; }

.upload-strip-icon {
  color: $text-muted;
  flex-shrink: 0;
  display: flex;
}

.strip-formats {
  font-size: 11px;
  color: $text-muted;
  margin-left: auto;
  font-family: $font-mono;
}

.strip-preview {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  min-width: 0;
}

.strip-thumb {
  width: 32px;
  height: 32px;
  object-fit: cover;
  border-radius: 5px;
  flex-shrink: 0;
  border: 1px solid $border;
}

.strip-name {
  font-size: 13px;
  color: $text-secondary;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  min-width: 0;
}

.strip-clear {
  margin-left: auto;
  flex-shrink: 0;
  background: none;
  border: none;
  cursor: pointer;
  color: $text-muted;
  display: flex;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.15s;

  &:hover {
    color: $accent;
    background: $accent-dim;
  }
}

.recognize-btn {
  flex-shrink: 0;
  height: 44px;
  padding: 0 24px;
  background: $accent !important;
  border: none !important;
  color: #fff !important;
  font-weight: 700;
  font-size: 14px;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(192, 122, 46, 0.3);
  transition: all 0.2s;
  font-family: $font-body;

  &:hover:not(:disabled) {
    background: #a86820 !important;
    box-shadow: 0 4px 20px rgba(192, 122, 46, 0.4);
    transform: translateY(-1px);
  }

  &:disabled {
    opacity: 0.4;
    cursor: not-allowed;
  }
}

// === 进度条 ===
.ocr-progress {
  padding: 16px 32px;
  background: $bg-surface;
  border-bottom: 1px solid $border;
}

.progress-bar {
  height: 3px;
  background: $border-light;
  border-radius: 2px;
  overflow: hidden;
  margin-bottom: 8px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, $accent, #e8a84a);
  border-radius: 2px;
  animation: progressSlide 1.5s ease-in-out infinite;
}

@keyframes progressSlide {
  0% { width: 0%; margin-left: 0; }
  50% { width: 60%; margin-left: 20%; }
  100% { width: 0%; margin-left: 100%; }
}

.progress-text {
  font-size: 12px;
  color: $text-muted;
  font-family: $font-mono;
}

// === 识别结果 ===
.ocr-result { padding: 28px 32px; }

// 双图对照区
.compare-stage {
  background: $bg-surface;
  border: 1px solid $border;
  border-radius: 16px;
  padding: 20px 24px;
  margin-bottom: 16px;
  box-shadow: 0 2px 12px rgba(192, 122, 46, 0.06);
}

.compare-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.compare-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: $accent;
  background: $accent-dim;
  padding: 5px 14px;
  border-radius: 20px;
  font-family: $font-mono;
  border: 1px solid rgba($accent, 0.2);
}

.compare-actions-top { display: flex; gap: 8px; }

.compare-grid {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  gap: 0;
  align-items: stretch;
}

.compare-panel {
  border-radius: 12px;
  overflow: hidden;
  background: $bg-elevated;
  border: 1px solid $border-light;
}

.panel-label {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 14px;
  font-size: 11px;
  font-weight: 600;
  color: $text-muted;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  font-family: $font-mono;
  border-bottom: 1px solid $border-light;
  background: rgba(192, 122, 46, 0.03);
}

.result-label { color: $accent; }

.panel-img-wrap {
  padding: 12px;
  min-height: 260px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.panel-img {
  max-width: 100%;
  max-height: 400px;
  object-fit: contain;
  border-radius: 6px;
  display: block;
}

.compare-divider {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0;
  padding: 0 12px;
}

.divider-line {
  flex: 1;
  width: 1px;
  background: $border;
  min-height: 20px;
}

.divider-icon {
  color: $accent;
  padding: 10px 0;
}

// 文本对照行
.text-result-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.text-panel {
  background: $bg-surface;
  border: 1px solid $border;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(192, 122, 46, 0.05);
}

.text-panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid $border-light;
  background: rgba(192, 122, 46, 0.02);
}

.text-panel-title {
  font-size: 12px;
  font-weight: 600;
  color: $text-secondary;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  font-family: $font-mono;
}

.text-panel-actions { display: flex; gap: 4px; }

.icon-btn {
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: 1px solid $border;
  border-radius: 6px;
  cursor: pointer;
  color: $text-muted;
  transition: all 0.15s;

  &:hover {
    color: $accent;
    border-color: $accent;
    background: $accent-dim;
  }
}

.text-panel-body {
  padding: 16px;
  min-height: 80px;
  max-height: 120px;
  overflow-y: auto;

  &::-webkit-scrollbar { width: 3px; }
  &::-webkit-scrollbar-thumb { background: $border; border-radius: 2px; }
}

.braille-body { background: rgba(192, 122, 46, 0.03); }

.ocr-text {
  font-size: 15px;
  line-height: 1.8;
  color: $text-primary;
  margin: 0;
  white-space: pre-wrap;
  word-break: break-all;
  font-family: $font-body;
}

.ocr-braille {
  font-size: 22px;
  line-height: 2.4;
  color: $accent;
  margin: 0;
  font-family: $font-mono;
  letter-spacing: 0.12em;
  white-space: pre-wrap;
  word-break: break-all;
}

.ocr-empty {
  font-size: 13px;
  color: $text-muted;
  margin: 0;
  font-style: italic;
}

// 错误提示
.ocr-error {
  display: flex;
  align-items: center;
  gap: 16px;
  margin: 0 32px 16px;
  padding: 20px 24px;
  background: rgba(192, 122, 46, 0.06);
  border: 1px solid rgba(192, 122, 46, 0.2);
  border-radius: 12px;
}

.error-title {
  font-size: 14px;
  font-weight: 600;
  color: $accent;
  margin: 0 0 4px;
}

.error-msg {
  font-size: 12px;
  color: $text-secondary;
  margin: 0;
}

// === 历史记录 ===
.ocr-history { padding: 24px 32px 48px; }

.history-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.history-title {
  font-size: 16px;
  font-weight: 700;
  color: $text-secondary;
  margin: 0;
  font-family: $font-display;
  letter-spacing: 0.04em;
}

.history-skeleton {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.skeleton-row {
  height: 72px;
  background: linear-gradient(90deg, $bg-surface 25%, $bg-elevated 50%, $bg-surface 75%);
  background-size: 200% 100%;
  animation: shimmer 1.4s infinite;
  border-radius: 10px;
  border: 1px solid $border;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

.history-empty {
  text-align: center;
  padding: 48px;
  color: $text-muted;
  border: 1px dashed $border;
  border-radius: 12px;
  background: $bg-surface;

  svg { margin-bottom: 12px; }
  p { margin: 0; font-size: 13px; }
}

.history-grid {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.history-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 14px;
  background: $bg-surface;
  border: 1px solid $border;
  border-radius: 10px;
  transition: all 0.2s;
  box-shadow: 0 1px 4px rgba(192, 122, 46, 0.04);

  &:hover {
    border-color: rgba($accent, 0.35);
    background: $bg-hover;
    transform: translateX(3px);
  }

  &.card-error {
    border-color: rgba(192, 122, 46, 0.25);
    background: rgba(192, 122, 46, 0.03);
  }
}

.card-img-wrap { flex-shrink: 0; }

.card-img {
  width: 52px;
  height: 52px;
  object-fit: cover;
  border-radius: 7px;
  border: 1px solid $border;
  display: block;
}

.card-img-placeholder {
  width: 52px;
  height: 52px;
  border-radius: 7px;
  border: 1px solid $border;
  background: $bg-elevated;
  display: flex;
  align-items: center;
  justify-content: center;
}

.card-info { flex: 1; min-width: 0; }

.card-name {
  font-size: 13px;
  font-weight: 600;
  color: $text-primary;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 4px;
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 3px;
}

.card-status {
  font-size: 10px;
  font-family: $font-mono;
  padding: 1px 7px;
  border-radius: 10px;
  font-weight: 600;

  &.s-pending { background: rgba(240, 180, 80, 0.15); color: #b07020; }
  &.s-success { background: rgba(80, 160, 80, 0.12); color: #5a9a3e; }
  &.s-error { background: rgba(192, 122, 46, 0.1); color: $accent; }
}

.card-time {
  font-size: 11px;
  color: $text-muted;
  font-family: $font-mono;
}

.card-text {
  font-size: 12px;
  color: $text-muted;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-err { font-size: 11px; color: $accent; }

.card-ops {
  display: flex;
  gap: 6px;
  flex-shrink: 0;
}

.op-btn {
  height: 30px;
  padding: 0 14px;
  border-radius: 6px;
  border: 1px solid $border;
  background: none;
  cursor: pointer;
  font-size: 12px;
  font-family: $font-body;
  font-weight: 500;
  transition: all 0.15s;

  &.op-primary {
    color: $accent;
    border-color: rgba($accent, 0.3);
    &:hover { background: $accent-dim; }
  }

  &.op-ghost {
    color: $text-muted;
    &:hover { color: $text-secondary; background: $bg-hover; }
  }

  &.op-danger {
    color: $accent;
    &:hover { background: $accent-dim; border-color: rgba($accent, 0.3); }
  }
}

// === 响应式 ===
@media (max-width: 768px) {
  .ocr-toolbar {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
    padding: 16px;
  }
  .toolbar-right { flex-direction: column; }
  .recognize-btn { width: 100%; }
  .ocr-result { padding: 16px; }
  .compare-grid {
    grid-template-columns: 1fr;
    grid-template-rows: auto auto auto;
  }
  .compare-divider {
    flex-direction: row;
    padding: 8px 0;
    .divider-line { width: 100%; height: 1px; min-height: unset; }
  }
  .text-result-row { grid-template-columns: 1fr; }
  .ocr-history { padding: 16px; }
}
</style>

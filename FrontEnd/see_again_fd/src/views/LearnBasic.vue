<template>
  <div class="learn-basic-container" @keydown="handleKeyDown" tabindex="0" ref="containerRef">
    <!-- 页面头部 -->
    <div class="page-header">
      <el-button class="back-btn" @click="goBack">返回</el-button>
      <h1>6点位盲文键盘基础入门</h1>
    </div>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 学习内容卡片 -->
      <div class="learn-cards">
        <el-card class="learn-card">
          <h2>欢迎进入基础入门学习</h2>

          <!-- 学习说明 -->
          <div class="content-section">
            <h3>学习说明</h3>
            <p>为了更好的学习体验，请您注意：</p>
            <ul>
              <li>学习时请保持端正坐姿</li>
              <li>将手指自然轻放于键盘按键表面</li>
              <li>轻触感知点位即可，请勿用力按压按键</li>
              <li>请专注聆听语音指引，按照步骤循序渐进练习</li>
              <li>初次学习无需追求速度，精准感知盲文点位才是核心</li>
            </ul>
          </div>

          <!-- 盲文简介 -->
          <div class="content-section">
            <h3>盲文简介</h3>
            <p>盲文是一种专为视障人士设计的触觉阅读和书写系统。它由6个点组成，可以组合形成64种不同的符号，包括字母、数字、标点符号等。</p>
          </div>

          <!-- 盲文点位 -->
          <div class="content-section">
            <h3>键盘点位</h3>
            <p>键盘一共有八个按键，分两列四行排列：</p>
            <div class="dots-demo">
              <div class="demo-row">
                <span class="demo-dot">1</span>
                <span class="demo-dot">4</span>
              </div>
              <div class="demo-row">
                <span class="demo-dot">2</span>
                <span class="demo-dot">5</span>
              </div>
              <div class="demo-row">
                <span class="demo-dot">3</span>
                <span class="demo-dot">6</span>
              </div>
              <div class="demo-row">
                <span class="demo-dot">7</span>
                <span class="demo-dot">8</span>
              </div>
            </div>
          </div>

          <!-- 语音提示 -->
          <div v-if="showHint" class="hint-box">
            <p>{{ hintText }}</p>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const containerRef = ref(null)

// 状态
const showHint = ref(false)
const hintText = ref('')
const currentSection = ref(0) // 0:学习说明, 1:盲文简介, 2:键盘点位
const isLearning = ref(false)
const isSpeaking = ref(false)

let inactivityTimerId = null
let isActive = true  // 组件活跃标记，退出时阻断语音链

// 语音相关
let zhVoice = null
let speechReady = false

onMounted(async () => {
  await nextTick()
  containerRef.value?.focus()
  initSpeech()
  // 页面加载后自动开始播放
  startLearn()
})

onUnmounted(() => {
  isActive = false
  clearInactivityTimer()
  stopSpeaking()
})

function initSpeech() {
  if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
    const voices = window.speechSynthesis.getVoices()
    zhVoice = voices.find(v => v.lang.includes('zh')) || voices[0]
    speechReady = true
  }
}

async function speak(text) {
  if (!isActive) return
  if (!speechReady) return

  return new Promise((resolve) => {
    window.speechSynthesis.cancel()

    const utterance = new SpeechSynthesisUtterance(text)
    utterance.lang = 'zh-CN'
    utterance.rate = 0.9
    utterance.pitch = 1

    if (zhVoice) {
      utterance.voice = zhVoice
    }

    utterance.onstart = () => {
      if (isActive) isSpeaking.value = true
    }

    utterance.onend = () => {
      if (isActive) {
        isSpeaking.value = false
        resolve()
      }
    }

    utterance.onerror = () => {
      if (isActive) {
        isSpeaking.value = false
        resolve()
      }
    }

    window.speechSynthesis.speak(utterance)
  })
}

function stopSpeaking() {
  if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
    window.speechSynthesis.cancel()
  }
  isSpeaking.value = false
}

function startInactivityTimer() {
  clearInactivityTimer()

  const section = currentSection.value
  const shortTimeout = 5000   // 5秒重新询问
  const longTimeout = 15000   // 15秒退出（仅键盘点位）

  if (section === 2) {
    // 键盘点位：5秒重新询问，15秒退出
    inactivityTimerId = setTimeout(async () => {
      // 5秒后重新询问
      await speak('键盘点位播报完成，按7再听一遍，按8开始键盘练习')
    }, shortTimeout)

    // 15秒后退出
    setTimeout(async () => {
      if (inactivityTimerId) {
        await speak('您已退出入门教学')
        goBack()
      }
    }, longTimeout)
  } else {
    // 学习说明/盲文简介：5秒重新询问
    inactivityTimerId = setTimeout(async () => {
      if (section === 0) {
        await speak('学习说明播报完成，按7继续，按8再听一遍')
      } else if (section === 1) {
        await speak('盲文简介播报完成，按7继续，按8再听一遍')
      }
    }, shortTimeout)
  }
}

function clearInactivityTimer() {
  if (inactivityTimerId) {
    clearTimeout(inactivityTimerId)
    inactivityTimerId = null
  }
}

function showHintBox(text) {
  showHint.value = true
  hintText.value = text
  startInactivityTimer()
}

function hideHintBox() {
  showHint.value = false
  hintText.value = ''
  clearInactivityTimer()
}

// 学习说明
async function playSection0() {
  isLearning.value = true
  currentSection.value = 0
  hideHintBox()

  const text = '欢迎进入盲文基础入门学习。为了更好的学习体验，请您注意：学习时请保持端正坐姿；将手指自然轻放于键盘按键表面；轻触感知点位即可，请勿用力按压按键；请专注聆听语音指引，按照步骤循序渐进练习；初次学习无需追求速度，精准感知盲文点位才是核心。'

  await speak(text)

  showHintBox('学习说明播报完成')
}

// 盲文简介
async function playSection1() {
  currentSection.value = 1
  hideHintBox()

  const text = '现在为您介绍盲文简介。盲文是一种专为视障人士设计的触觉阅读和书写系统。它由6个点组成，可以组合形成64种不同的符号，包括字母、数字、标点符号等。盲文点位通过触觉感知，可以快速识别不同的符号。'

  await speak(text)

  await speak('盲文简介播报完成，按7继续，按8再听一遍')
  showHintBox('盲文简介播报完成')
}

// 键盘点位
async function playSection2() {
  currentSection.value = 2
  hideHintBox()

  const text = '现在为您介绍键盘点位。键盘一共有八个按键，分两列四行排列。第一行是数字1和2，第二行是数字3和4，第三行是数字5和6，第四行是数字7和8。其中1到6为数字键，7为清空键，8为确认键。'

  await speak(text)

  await speak('键盘点位播报完成，按7再听一遍，按8开始键盘练习')
  showHintBox('键盘点位播报完成')
}

async function handleKeyDown(e) {
  const key = e.key

  if (isSpeaking.value) {
    e.preventDefault()
    return
  }

  if (!isLearning.value) return

  if (showHint.value) {
    if (key === '7') {
      e.preventDefault()
      hideHintBox()

      if (currentSection.value === 0) {
        await playSection1()
      } else if (currentSection.value === 1) {
        await playSection2()
      } else if (currentSection.value === 2) {
        // 重新播放键盘点位
        await playSection2()
      }
      return
    }

    if (key === '8' || key === 'Enter') {
      e.preventDefault()
      hideHintBox()

      // 重新播放当前部分
      if (currentSection.value === 0) {
        await playSection0()
      } else if (currentSection.value === 1) {
        await playSection1()
      } else if (currentSection.value === 2) {
        // 结束入门教学，跳转到键盘练习
        await speak('即将进入键盘练习页面')
        goToKeyboard()
      }
      return
    }
  }
}

function startLearn() {
  playSection0()
}

function goBack() {
  clearInactivityTimer()
  stopSpeaking()
  router.push('/learn')
}

function goToKeyboard() {
  clearInactivityTimer()
  stopSpeaking()
  router.push('/learn/keyboard')
}
</script>

<style scoped>
.learn-basic-container {
  min-height: 100vh;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  outline: none;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
}

.page-header h1 {
  margin: 0;
  font-size: 28px;
}

.back-btn {
  background: rgba(255,255,255,0.2);
  border: 1px solid rgba(255,255,255,0.3);
  color: white;
}

.main-content {
  max-width: 800px;
  margin: 0 auto;
}

.learn-cards {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.learn-card {
  background: rgba(255,255,255,0.95);
  border-radius: 15px;
  padding: 30px;
}

.learn-card h2 {
  color: #333;
  margin-bottom: 20px;
  text-align: center;
}

.content-section {
  margin-bottom: 25px;
}

.content-section h3 {
  color: #009688;
  margin-bottom: 10px;
}

.content-section p {
  color: #666;
  line-height: 1.8;
  margin-bottom: 10px;
}

.content-section ul {
  color: #666;
  padding-left: 20px;
  line-height: 1.8;
}

.dots-demo {
  background: #f5f5f5;
  padding: 20px;
  border-radius: 8px;
  margin-top: 10px;
}

.demo-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  margin-bottom: 12px;
}

.demo-dot {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: #009688;
  color: white;
  border-radius: 8px;
  font-weight: bold;
  font-size: 18px;
}

.dots-hint {
  color: #999;
  font-size: 14px;
  margin-top: 10px;
}

.hint-box {
  background: #f0f9ff;
  border: 2px solid #009688;
  border-radius: 10px;
  padding: 20px;
  margin-top: 20px;
  text-align: center;
}

.hint-box p {
  color: #333;
  margin: 5px 0;
}
</style>

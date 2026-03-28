/**
 * 统一语音播报工具 (useSpeech.js)
 * 
 * 为盲人用户提供全程语音播报支持
 * - 播报考题
 * - 播报提示音
 * - 播报正确/错误反馈
 * - 播报速度控制
 * 
 * 键盘操作：
 * - 1~6：盲文点位
 * - 7：确认输入
 * - 8：重听题目
 */

import { ref, computed, onBeforeUnmount } from 'vue'

/**
 * 数字转中文
 */
function numberToChinese(n) {
  const map = {
    1: '一',
    2: '二',
    3: '三',
    4: '四',
    5: '五',
    6: '六'
  }
  return map[n] || String(n)
}

/**
 * 创建语音播报 Hook
 */
export function useSpeech() {
  // 语音相关状态
  const speechRate = ref(0.9)  // 播报速度 0.1 - 1.0
  const speechPitch = ref(1.0)  // 音调 0.1 - 2.0
  const speechVolume = ref(1.0) // 音量 0.1 - 1.0
  
  let zhVoice = null
  let speechReady = false
  let isActive = true // 组件活跃标记
  let currentUtterance = null
  
  /**
   * 初始化语音合成
   */
  function initSpeech() {
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
      console.warn('浏览器不支持语音合成')
      return
    }
    
    const loadVoices = () => {
      const voices = window.speechSynthesis.getVoices()
      // 优先选择中文语音
      zhVoice = voices.find(v => v.lang && v.lang.startsWith('zh'))
      // 如果没有中文语音，使用默认
      if (!zhVoice) {
        zhVoice = voices.find(v => v.lang && v.lang.startsWith('en'))
      }
      speechReady = !!zhVoice || voices.length > 0
    }
    
    loadVoices()
    
    // 如果没有语音，监听语音变化
    if (window.speechSynthesis.getVoices().length === 0) {
      window.speechSynthesis.onvoiceschanged = () => {
        loadVoices()
      }
    }
  }
  
  /**
   * 等待语音准备就绪
   */
  function waitForSpeechReady() {
    return new Promise((resolve) => {
      if (speechReady || zhVoice) {
        resolve()
        return
      }
      
      let attempts = 0
      const maxAttempts = 100
      
      const check = () => {
        attempts++
        if (speechReady || zhVoice) {
          resolve()
          return
        }
        const voices = window.speechSynthesis.getVoices()
        zhVoice = voices.find(v => v.lang && v.lang.startsWith('zh'))
        if (zhVoice) {
          speechReady = true
          resolve()
          return
        }
        if (attempts >= maxAttempts) {
          resolve() // 超时也继续
          return
        }
        setTimeout(check, 100)
      }
      check()
    })
  }
  
  /**
   * 播报文本
   * @param {string} text - 要播报的文本
   * @param {Object} options - 播报选项
   * @param {number} options.rate - 速度
   * @param {number} options.pitch - 音调
   * @param {number} options.volume - 音量
   * @returns {Promise} 播报完成 Promise
   */
  function speak(text, options = {}) {
    if (!isActive) return Promise.resolve()
    
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
      return new Promise(resolve => setTimeout(resolve, 400))
    }
    
    return new Promise((resolve) => {
      // 停止之前的播报
      window.speechSynthesis.cancel()
      
      const utterance = new SpeechSynthesisUtterance(text)
      
      // 设置语音
      if (zhVoice) {
        utterance.voice = zhVoice
      }
      
      // 设置语言
      utterance.lang = 'zh-CN'
      
      // 设置参数
      utterance.rate = options.rate || speechRate.value
      utterance.pitch = options.pitch || speechPitch.value
      utterance.volume = options.volume || speechVolume.value
      
      // 完成回调
      utterance.onend = () => {
        if (isActive) resolve()
      }
      utterance.onerror = () => {
        if (isActive) resolve()
      }
      
      currentUtterance = utterance
      
      try {
        window.speechSynthesis.speak(utterance)
      } catch (e) {
        console.error('Speech synthesis error:', e)
        resolve()
      }
    })
  }
  
  /**
   * 停止播报
   */
  function stopSpeaking() {
    if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
      window.speechSynthesis.cancel()
    }
    currentUtterance = null
  }
  
  /**
   * 播报考题（格式化输出）
   * @param {string} moduleName - 模块名称
   * @param {string} question - 题目标识
   */
  async function speakQuestion(moduleName, question) {
    const text = `请输入${moduleName} ${question} 对应的盲文点位`
    await speak(text)
  }
  
  /**
   * 播报点位
   * @param {number[]} dots - 点位数组
   */
  async function speakDots(dots) {
    if (!dots || dots.length === 0) {
      await speak('无点位')
      return
    }
    
    for (const dot of dots) {
      await speak(numberToChinese(dot))
      await new Promise(r => setTimeout(r, 250))
    }
  }
  
  /**
   * 播报正确反馈
   */
  async function speakCorrect() {
    await speak('正确')
  }
  
  /**
   * 播报错误反馈
   * @param {number[]} correctDots - 正确答案点位
   */
  async function speakWrong(correctDots) {
    const dotsText = correctDots.length > 0 
      ? `正确点位是 ${correctDots.map(d => numberToChinese(d)).join('、')}`
      : '正确'
    await speak(`错误。${dotsText}`)
  }
  
  /**
   * 播报提示
   * @param {string} hint - 提示文本
   */
  async function speakHint(hint) {
    await speak(hint)
  }
  
  /**
   * 播报开始提示
   */
  async function speakStartHint() {
    const text = '按 1 到 6 输入点位，按 7 清空，按 8 确认'
    await speak(text)
  }
  
  /**
   * 播报复习说明
   * @param {number} totalCount - 复习题目总数
   */
  async function speakReviewIntro(totalCount) {
    const text = `欢迎来到智能复习系统。` +
      `本次共有 ${totalCount} 道题目需要复习。` +
      `请根据语音提示，输入盲文点位。` +
      `按 1 到 6 选择点位，按 7 清空，按 8 提交答案。` +
      `答对两次将升级到下一复习阶段。` +
      `准备好了吗，开始吧`
    await speak(text)
  }
  
  /**
   * 播报无复习任务提示
   */
  async function speakNoReview() {
    await speak('当前没有需要复习的内容，太棒了！你已经掌握了所有知识点。')
  }
  
  /**
   * 播报复习进度
   * @param {number} current - 当前进度
   * @param {number} total - 总数
   */
  async function speakProgress(current, total) {
    const text = `第 ${current} 题，共 ${total} 题`
    await speak(text)
  }
  
  /**
   * 播报复习完成
   * @param {Object} stats - 统计信息
   */
  async function speakReviewComplete(stats) {
    const text = `复习完成！` +
      `本次共复习 ${stats.total} 道题。` +
      `正确 ${stats.correct} 道，错误 ${stats.wrong} 道。` +
      stats.allCorrect 
        ? '太棒了，全部正确！' 
        : '继续加油，多练习会越来越好。'
    await speak(text)
  }
  
  /**
   * 播报阶段升级
   * @param {number} newLevel - 新阶段
   */
  async function speakLevelUp(newLevel) {
    const levelTexts = {
      1: '已进入 5 分钟复习阶段',
      2: '已进入 30 分钟复习阶段',
      3: '已进入 12 小时复习阶段',
      4: '太棒了，已进入 1 天复习阶段',
      5: '非常好，已进入 3 天复习阶段',
      6: '恭喜你，已完全掌握这个知识点！'
    }
    const text = levelTexts[newLevel] || `已升级到第 ${newLevel} 阶段`
    await speak(text)
  }
  
  /**
   * 设置播报速度
   * @param {number} rate - 速度 0.1 - 1.0
   */
  function setSpeechRate(rate) {
    speechRate.value = Math.max(0.1, Math.min(1.0, rate))
  }
  
  /**
   * 增加播报速度
   */
  function increaseRate() {
    setSpeechRate(speechRate.value + 0.1)
  }
  
  /**
   * 减少播报速度
   */
  function decreaseRate() {
    setSpeechRate(speechRate.value - 0.1)
  }
  
  /**
   * 获取当前播报速度描述
   */
  const rateDescription = computed(() => {
    if (speechRate.value <= 0.4) return '很慢'
    if (speechRate.value <= 0.6) return '较慢'
    if (speechRate.value <= 0.8) return '适中'
    return '较快'
  })
  
  /**
   * 禁用语音功能（用于测试或特殊需求）
   */
  function disableSpeech() {
    isActive = false
    stopSpeaking()
  }
  
  /**
   * 启用语音功能
   */
  function enableSpeech() {
    isActive = true
  }
  
  // 初始化
  initSpeech()
  
  // 组件卸载时清理
  onBeforeUnmount(() => {
    isActive = false
    stopSpeaking()
  })
  
  return {
    // 状态
    speechRate,
    speechPitch,
    speechVolume,
    rateDescription,
    isActive,
    
    // 方法
    initSpeech,
    waitForSpeechReady,
    speak,
    stopSpeaking,
    speakQuestion,
    speakDots,
    speakCorrect,
    speakWrong,
    speakHint,
    speakStartHint,
    speakReviewIntro,
    speakNoReview,
    speakProgress,
    speakReviewComplete,
    speakLevelUp,
    setSpeechRate,
    increaseRate,
    decreaseRate,
    disableSpeech,
    enableSpeech,
    
    // 工具函数
    numberToChinese
  }
}

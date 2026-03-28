/**
 * DeepSeek AI 学习分析服务
 * 
 * 使用 DeepSeek API 进行智能学习分析
 * 基于艾宾浩斯遗忘曲线理论
 */

import axios from 'axios'

// DeepSeek API 配置
const DEEPSEEK_API_URL = 'https://api.deepseek.com/v1/chat/completions'
const API_KEY = 'sk-3f8282b551a34729bba64d8996bceca6'
const MODEL = 'deepseek-chat'

/**
 * 调用 DeepSeek API
 * @param {string} systemPrompt - 系统提示词
 * @param {string} userMessage - 用户消息
 * @returns {Promise<string>} AI 回复内容
 */
async function callDeepSeekAPI(systemPrompt, userMessage) {
  try {
    const response = await axios.post(
      DEEPSEEK_API_URL,
      {
        model: MODEL,
        messages: [
          { role: 'system', content: systemPrompt },
          { role: 'user', content: userMessage }
        ],
        temperature: 0.7,
        max_tokens: 1000
      },
      {
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${API_KEY}`
        },
        timeout: 30000
      }
    )

    if (response.data.choices && response.data.choices.length > 0) {
      return response.data.choices[0].message.content
    }

    return null
  } catch (error) {
    console.error('DeepSeek API 调用失败:', error)
    throw error
  }
}

/**
 * 构建艾宾浩斯学习分析的系统提示词
 */
function buildAnalysisSystemPrompt() {
  return `你是盲文学习助手"小盲"，专门帮助视障用户学习盲文。你基于艾宾浩斯遗忘曲线理论，结合用户的错题数据，提供智能学习分析和复习建议。

你的分析需要：
1. 根据艾宾浩斯遗忘曲线，科学安排复习时间
2. 分析用户的学习薄弱环节
3. 提供个性化的学习建议
4. 鼓励用户坚持学习

请用温暖、鼓励的语气回复，内容简洁明了，适合语音播报（控制在200字以内）。`
}

/**
 * 构建学习数据分析的用户消息
 * @param {Object} stats - 学习统计数据
 * @param {Array} questions - 错题列表（按模块分组）
 * @returns {string} 用户消息
 */
function buildAnalysisUserMessage(stats, questions) {
  const moduleNames = {
    alphabet: '英文字母',
    number: '数字盲文',
    chinese: '汉语盲文',
    tone: '声调盲文'
  }

  const levelNames = {
    0: '初次学习',
    1: '学习中',
    2: '较熟练',
    3: '熟练',
    4: '很熟练',
    5: '基本掌握',
    6: '完全掌握'
  }

  // 按模块统计
  const moduleStats = {}
  Object.entries(questions).forEach(([module, items]) => {
    if (items.length > 0) {
      const learning = items.filter(q => q.level < 4).length
      const mastered = items.filter(q => q.level >= 4).length
      moduleStats[moduleNames[module]] = {
        total: items.length,
        learning,
        mastered,
        items: items.map(q => ({
          name: q.hint,
          level: levelNames[q.level] || '学习中',
          nextReview: formatNextReviewTime(q.nextReviewTime),
          errorCount: q.errorCount
        }))
      }
    }
  })

  const message = `
## 用户学习数据

### 总体统计
- 错题总数：${stats.total}
- 待复习：${stats.needReview}
- 学习中：${stats.learning}
- 已掌握：${stats.mastered}
- 掌握率：${stats.total > 0 ? Math.round((stats.mastered / stats.total) * 100) : 100}%

### 艾宾浩斯遗忘曲线分析
- Level 0（遗忘点）：${questions.alphabet?.filter(q => q.level === 0).length + questions.number?.filter(q => q.level === 0).length + questions.chinese?.filter(q => q.level === 0).length + questions.tone?.filter(q => q.level === 0).length || 0} 道
- Level 1-3（学习阶段）：${stats.learning} 道
- Level 4-6（已掌握）：${stats.mastered} 道

### 按模块分析
${Object.entries(moduleStats).map(([name, data]) => `
**${name}**
- 总题数：${data.total}
- 学习中的题目：${data.learning} 道
- 已掌握的题目：${data.mastered} 道
${data.items.slice(0, 3).map(item => `- ${item.name}: ${item.level}，下次复习：${item.nextReview}，错误次数：${item.errorCount}`).join('\n')}
${data.items.length > 3 ? `- ... 还有 ${data.items.length - 3} 道` : ''}
`).join('\n')}

请根据以上数据，提供：
1. 学习情况总结（1-2句）
2. 基于艾宾浩斯曲线的复习建议
3. 针对薄弱模块的特别提醒
4. 鼓励性的话语

回复要简洁，控制在200字以内，适合语音播报。`

  return message
}

/**
 * 格式化下次复习时间
 */
function formatNextReviewTime(timestamp) {
  const now = Date.now()
  const diff = timestamp - now

  if (diff <= 0) return '现在可以复习'

  const minutes = Math.floor(diff / (60 * 1000))
  const hours = Math.floor(diff / (60 * 60 * 1000))
  const days = Math.floor(diff / (24 * 60 * 60 * 1000))

  if (days > 0) return `${days}天${hours % 24}小时后`
  if (hours > 0) return `${hours}小时${minutes % 60}分钟后`
  return `${minutes}分钟后`
}

/**
 * 获取 AI 学习分析结果
 * @param {Object} stats - 学习统计数据
 * @param {Object} questionsByModule - 按模块分组的错题
 * @returns {Promise<Object>} 分析结果
 */
export async function getAIAnalysis(stats, questionsByModule) {
  const systemPrompt = buildAnalysisSystemPrompt()
  const userMessage = buildAnalysisUserMessage(stats, questionsByModule)

  try {
    const analysis = await callDeepSeekAPI(systemPrompt, userMessage)

    if (analysis) {
      return {
        success: true,
        analysis,
        source: 'deepseek'
      }
    }

    throw new Error('API 返回为空')
  } catch (error) {
    console.warn('DeepSeek API 失败，使用本地分析:', error)
    return {
      success: false,
      analysis: null,
      source: 'local',
      error: error.message
    }
  }
}

/**
 * 构建学习建议的系统提示词
 */
function buildSuggestionSystemPrompt() {
  return `你是盲文学习助手"小盲"，基于艾宾浩斯遗忘曲线，为用户提供每日学习建议。

请根据用户的具体情况，生成：
1. 今日复习任务（最多3项）
2. 学习优先级建议
3. 温馨提醒

回复要简洁，每项建议一句话，总共不超过100字。`
}

/**
 * 生成今日学习建议
 */
export async function getTodaySuggestions(stats, questionsByModule) {
  const { total, needReview, mastered, learning } = stats

  // 构建简洁的上下文
  let context = `今日学习情况：错题总数${total}道，待复习${needReview}道学习中${learning}道，已掌握${mastered}道。`

  // 添加各模块的简要信息
  Object.entries(questionsByModule).forEach(([module, questions]) => {
    if (questions.length > 0) {
      const moduleNames = {
        alphabet: '英文字母',
        number: '数字盲文',
        chinese: '汉语盲文',
        tone: '声调盲文'
      }
      context += `${moduleNames[module]}模块有${questions.length}道错题。`
    }
  })

  try {
    const systemPrompt = buildSuggestionSystemPrompt()
    const response = await callDeepSeekAPI(systemPrompt, context)

    if (response) {
      return {
        success: true,
        suggestions: response,
        source: 'deepseek'
      }
    }
  } catch (error) {
    console.warn('获取建议失败:', error)
  }

  // 返回本地生成的建议
  return generateLocalSuggestions(stats)
}

/**
 * 生成本地建议（降级方案）
 */
function generateLocalSuggestions(stats) {
  const { total, needReview, learning, mastered } = stats
  const suggestions = []

  if (needReview > 0) {
    suggestions.push(`今日复习任务：优先复习${needReview}道待复习的错题。`)
  }

  if (learning > 0) {
    suggestions.push(`继续巩固${learning}道正在学习的题目，连续答对2次即可升级。`)
  }

  if (total === 0) {
    suggestions.push('太棒了！今日可以进行综合测试，检验学习成果。')
  }

  if (mastered > learning) {
    suggestions.push('您的学习效果很好！继续保持，错题会越来越少。')
  }

  return {
    success: true,
    suggestions: suggestions.join(' '),
    source: 'local'
  }
}

export default {
  getAIAnalysis,
  getTodaySuggestions
}

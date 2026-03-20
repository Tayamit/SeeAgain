<template>
  <div class="audio-container">
    <div class="page-header">
      <el-button circle @click="goBack" class="back-btn">
        <el-icon size="20"><ArrowLeft /></el-icon>
      </el-button>
      <h1>音频课程</h1>
    </div>

    <div class="content-wrapper">
      <!-- 左侧播放器 -->
      <div class="player-section">
        <div class="audio-player">
          <div class="cover-art">
            <img :src="currentAudio?.cover" :alt="currentAudio?.title" />
            <div class="cover-overlay" v-if="isPlaying">
              <el-icon class="pulse-icon" size="48" color="#fff"><Microphone /></el-icon>
            </div>
          </div>

          <div class="player-info">
            <h2>{{ currentAudio?.title }}</h2>
            <p class="instructor">{{ currentAudio?.instructor }}</p>

            <!-- 进度条 -->
            <div class="progress-section">
              <span class="time">{{ formatTime(currentTime) }}</span>
              <div class="progress-bar" @click="seekAudio">
                <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
              </div>
              <span class="time">{{ formatTime(duration) }}</span>
            </div>

            <!-- 播放控制 -->
            <div class="player-controls">
              <el-button circle size="small" @click="skip(-10)"><el-icon><RefreshLeft /></el-icon></el-button>
              <el-button circle type="primary" size="large" class="play-btn" @click="togglePlay">
                <el-icon size="24">
                  <VideoPause v-if="isPlaying" />
                  <VideoPlay v-else />
                </el-icon>
              </el-button>
              <el-button circle size="small" @click="skip(10)"><el-icon><RefreshRight /></el-icon></el-button>
            </div>

            <!-- 音量控制 -->
            <div class="volume-control">
              <el-icon><Microphone /></el-icon>
              <el-slider v-model="volume" :show-tooltip="false" />
              <span>{{ volume }}%</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧播放列表 -->
      <div class="playlist-section">
        <h3>音频列表</h3>
        <div class="audio-list">
          <div
            v-for="audio in audios"
            :key="audio.id"
            class="audio-item"
            :class="{ active: currentAudio?.id === audio.id }"
            @click="selectAudio(audio)"
          >
            <div class="audio-thumb">
              <img :src="audio.cover" :alt="audio.title" />
              <el-icon v-if="currentAudio?.id === audio.id && isPlaying" class="playing-icon" color="#fff" size="18"><Microphone /></el-icon>
            </div>
            <div class="audio-detail">
              <h4>{{ audio.title }}</h4>
              <p>{{ audio.instructor }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, VideoPlay, VideoPause, RefreshLeft, RefreshRight, Microphone } from '@element-plus/icons-vue'

const router = useRouter()
const audioRef = ref(null)
const isPlaying = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const volume = ref(80)

// 音频文件路径前缀
const AUDIO_BASE_PATH = '/audios/'

// 音频数据 - 使用文件夹中的mp3文件
const audios = ref([
  { id: 1, title: '国家通用盲文音频01', url: `${AUDIO_BASE_PATH}国家通用盲文音频01.mp3`, cover: 'https://picsum.photos/seed/a1/200/200', instructor: '张老师' },
  { id: 2, title: '国家通用盲文音频02', url: `${AUDIO_BASE_PATH}国家通用盲文音频02.mp3`, cover: 'https://picsum.photos/seed/a2/200/200', instructor: '张老师' },
  { id: 3, title: '国家通用盲文音频03', url: `${AUDIO_BASE_PATH}国家通用盲文音频03.mp3`, cover: 'https://picsum.photos/seed/a3/200/200', instructor: '张老师' },
  { id: 4, title: '国家通用盲文音频04', url: `${AUDIO_BASE_PATH}国家通用盲文音频04.mp3`, cover: 'https://picsum.photos/seed/a4/200/200', instructor: '张老师' },
  { id: 5, title: '国家通用盲文音频05', url: `${AUDIO_BASE_PATH}国家通用盲文音频05.mp3`, cover: 'https://picsum.photos/seed/a5/200/200', instructor: '张老师' },
  { id: 6, title: '国家通用盲文音频06', url: `${AUDIO_BASE_PATH}国家通用盲文音频06.mp3`, cover: 'https://picsum.photos/seed/a6/200/200', instructor: '张老师' },
  { id: 7, title: '国家通用盲文音频07', url: `${AUDIO_BASE_PATH}国家通用盲文音频07.mp3`, cover: 'https://picsum.photos/seed/a7/200/200', instructor: '张老师' },
  { id: 8, title: '国家通用盲文音频08', url: `${AUDIO_BASE_PATH}国家通用盲文音频08.mp3`, cover: 'https://picsum.photos/seed/a8/200/200', instructor: '张老师' },
  { id: 9, title: '国家通用盲文音频09', url: `${AUDIO_BASE_PATH}国家通用盲文音频09.mp3`, cover: 'https://picsum.photos/seed/a9/200/200', instructor: '张老师' },
  { id: 10, title: '国家通用盲文音频10', url: `${AUDIO_BASE_PATH}国家通用盲文音频10.mp3`, cover: 'https://picsum.photos/seed/a10/200/200', instructor: '张老师' },
  { id: 11, title: '国家通用盲文音频11', url: `${AUDIO_BASE_PATH}国家通用盲文音频11.mp3`, cover: 'https://picsum.photos/seed/a11/200/200', instructor: '张老师' },
  { id: 12, title: '国家通用盲文音频12', url: `${AUDIO_BASE_PATH}国家通用盲文音频12.mp3`, cover: 'https://picsum.photos/seed/a12/200/200', instructor: '张老师' },
  { id: 13, title: '国家通用盲文音频13', url: `${AUDIO_BASE_PATH}国家通用盲文音频13.mp3`, cover: 'https://picsum.photos/seed/a13/200/200', instructor: '张老师' },
  { id: 14, title: '国家通用盲文音频14', url: `${AUDIO_BASE_PATH}国家通用盲文音频14.mp3`, cover: 'https://picsum.photos/seed/a14/200/200', instructor: '张老师' },
  { id: 15, title: '国家通用盲文音频15', url: `${AUDIO_BASE_PATH}国家通用盲文音频15.mp3`, cover: 'https://picsum.photos/seed/a15/200/200', instructor: '张老师' },
  { id: 16, title: '国家通用盲文音频16', url: `${AUDIO_BASE_PATH}国家通用盲文音频16.mp3`, cover: 'https://picsum.photos/seed/a16/200/200', instructor: '张老师' },
  { id: 17, title: '国家通用盲文音频17', url: `${AUDIO_BASE_PATH}国家通用盲文音频17.mp3`, cover: 'https://picsum.photos/seed/a17/200/200', instructor: '张老师' },
  { id: 18, title: '国家通用盲文音频18', url: `${AUDIO_BASE_PATH}国家通用盲文音频18.mp3`, cover: 'https://picsum.photos/seed/a18/200/200', instructor: '张老师' },
  { id: 19, title: '国家通用盲文音频19', url: `${AUDIO_BASE_PATH}国家通用盲文音频19.mp3`, cover: 'https://picsum.photos/seed/a19/200/200', instructor: '张老师' },
  { id: 20, title: '国家通用盲文音频20', url: `${AUDIO_BASE_PATH}国家通用盲文音频20.mp3`, cover: 'https://picsum.photos/seed/a20/200/200', instructor: '张老师' },
  { id: 21, title: '国家通用盲文音频21', url: `${AUDIO_BASE_PATH}国家通用盲文音频21.mp3`, cover: 'https://picsum.photos/seed/a21/200/200', instructor: '张老师' },
  { id: 22, title: '国家通用盲文音频22', url: `${AUDIO_BASE_PATH}国家通用盲文音频22.mp3`, cover: 'https://picsum.photos/seed/a22/200/200', instructor: '张老师' },
  { id: 23, title: '国家通用盲文音频23', url: `${AUDIO_BASE_PATH}国家通用盲文音频23.mp3`, cover: 'https://picsum.photos/seed/a23/200/200', instructor: '张老师' },
  { id: 24, title: '国家通用盲文音频24', url: `${AUDIO_BASE_PATH}国家通用盲文音频24.mp3`, cover: 'https://picsum.photos/seed/a24/200/200', instructor: '张老师' },
  { id: 25, title: '国家通用盲文音频25', url: `${AUDIO_BASE_PATH}国家通用盲文音频25.mp3`, cover: 'https://picsum.photos/seed/a25/200/200', instructor: '张老师' },
  { id: 26, title: '国家通用盲文音频26', url: `${AUDIO_BASE_PATH}国家通用盲文音频26.mp3`, cover: 'https://picsum.photos/seed/a26/200/200', instructor: '张老师' },
  { id: 27, title: '国家通用盲文音频27', url: `${AUDIO_BASE_PATH}国家通用盲文音频27.mp3`, cover: 'https://picsum.photos/seed/a27/200/200', instructor: '张老师' },
  { id: 28, title: '国家通用盲文音频28', url: `${AUDIO_BASE_PATH}国家通用盲文音频28.mp3`, cover: 'https://picsum.photos/seed/a28/200/200', instructor: '张老师' },
  { id: 29, title: '国家通用盲文音频29', url: `${AUDIO_BASE_PATH}国家通用盲文音频29.mp3`, cover: 'https://picsum.photos/seed/a29/200/200', instructor: '张老师' },
  { id: 30, title: '国家通用盲文音频30', url: `${AUDIO_BASE_PATH}国家通用盲文音频30.mp3`, cover: 'https://picsum.photos/seed/a30/200/200', instructor: '张老师' },
  { id: 31, title: '国家通用盲文音频31', url: `${AUDIO_BASE_PATH}国家通用盲文音频31.mp3`, cover: 'https://picsum.photos/seed/a31/200/200', instructor: '张老师' },
  { id: 32, title: '国家通用盲文音频32', url: `${AUDIO_BASE_PATH}国家通用盲文音频32.mp3`, cover: 'https://picsum.photos/seed/a32/200/200', instructor: '张老师' },
  { id: 33, title: '国家通用盲文音频33', url: `${AUDIO_BASE_PATH}国家通用盲文音频33.mp3`, cover: 'https://picsum.photos/seed/a33/200/200', instructor: '张老师' },
  { id: 34, title: '国家通用盲文音频34', url: `${AUDIO_BASE_PATH}国家通用盲文音频34.mp3`, cover: 'https://picsum.photos/seed/a34/200/200', instructor: '张老师' },
  { id: 35, title: '国家通用盲文音频35', url: `${AUDIO_BASE_PATH}国家通用盲文音频35.mp3`, cover: 'https://picsum.photos/seed/a35/200/200', instructor: '张老师' },
  { id: 36, title: '国家通用盲文音频36', url: `${AUDIO_BASE_PATH}国家通用盲文音频36.mp3`, cover: 'https://picsum.photos/seed/a36/200/200', instructor: '张老师' },
  { id: 37, title: '国家通用盲文音频37', url: `${AUDIO_BASE_PATH}国家通用盲文音频37.mp3`, cover: 'https://picsum.photos/seed/a37/200/200', instructor: '张老师' },
  { id: 38, title: '国家通用盲文音频38', url: `${AUDIO_BASE_PATH}国家通用盲文音频38.mp3`, cover: 'https://picsum.photos/seed/a38/200/200', instructor: '张老师' },
  { id: 39, title: '国家通用盲文音频39', url: `${AUDIO_BASE_PATH}国家通用盲文音频39.mp3`, cover: 'https://picsum.photos/seed/a39/200/200', instructor: '张老师' },
  { id: 40, title: '国家通用盲文音频40', url: `${AUDIO_BASE_PATH}国家通用盲文音频40.mp3`, cover: 'https://picsum.photos/seed/a40/200/200', instructor: '张老师' },
  { id: 41, title: '国家通用盲文音频41', url: `${AUDIO_BASE_PATH}国家通用盲文音频41.mp3`, cover: 'https://picsum.photos/seed/a41/200/200', instructor: '张老师' },
  { id: 42, title: '国家通用盲文音频42', url: `${AUDIO_BASE_PATH}国家通用盲文音频42.mp3`, cover: 'https://picsum.photos/seed/a42/200/200', instructor: '张老师' },
  { id: 43, title: '国家通用盲文音频43', url: `${AUDIO_BASE_PATH}国家通用盲文音频43.mp3`, cover: 'https://picsum.photos/seed/a43/200/200', instructor: '张老师' },
  { id: 44, title: '国家通用盲文音频44', url: `${AUDIO_BASE_PATH}国家通用盲文音频44.mp3`, cover: 'https://picsum.photos/seed/a44/200/200', instructor: '张老师' },
  { id: 45, title: '国家通用盲文音频45', url: `${AUDIO_BASE_PATH}国家通用盲文音频45.mp3`, cover: 'https://picsum.photos/seed/a45/200/200', instructor: '张老师' },
  { id: 46, title: '国家通用盲文音频46', url: `${AUDIO_BASE_PATH}国家通用盲文音频46.mp3`, cover: 'https://picsum.photos/seed/a46/200/200', instructor: '张老师' },
  { id: 47, title: '国家通用盲文音频47', url: `${AUDIO_BASE_PATH}国家通用盲文音频47.mp3`, cover: 'https://picsum.photos/seed/a47/200/200', instructor: '张老师' },
  { id: 48, title: '国家通用盲文音频48', url: `${AUDIO_BASE_PATH}国家通用盲文音频48.mp3`, cover: 'https://picsum.photos/seed/a48/200/200', instructor: '张老师' },
  { id: 49, title: '国家通用盲文音频49', url: `${AUDIO_BASE_PATH}国家通用盲文音频49.mp3`, cover: 'https://picsum.photos/seed/a49/200/200', instructor: '张老师' },
  { id: 50, title: '国家通用盲文音频50', url: `${AUDIO_BASE_PATH}国家通用盲文音频50.mp3`, cover: 'https://picsum.photos/seed/a50/200/200', instructor: '张老师' },
])

const currentAudio = ref(audios.value[0])

const progressPercent = computed(() => {
  if (!duration.value) return 0
  return Math.round((currentTime.value / duration.value) * 100)
})

let audio = null

onMounted(() => {
  initAudio()
})

const initAudio = () => {
  audio = new Audio()
  audio.src = currentAudio.value.url
  audio.volume = volume.value / 100

  audio.addEventListener('timeupdate', () => {
    currentTime.value = audio.currentTime
  })

  audio.addEventListener('loadedmetadata', () => {
    duration.value = audio.duration
  })

  audio.addEventListener('ended', () => {
    isPlaying.value = false
    playNext()
  })
}

const goBack = () => {
  if (audio) audio.pause()
  router.push('/learn')
}

const selectAudio = (item) => {
  if (audio) {
    audio.pause()
    isPlaying.value = false
  }
  currentAudio.value = item
  audio.src = item.url
  audio.load()
  setTimeout(() => {
    audio.play()
    isPlaying.value = true
  }, 300)
}

const togglePlay = () => {
  if (!audio) return
  if (isPlaying.value) {
    audio.pause()
  } else {
    audio.play()
  }
  isPlaying.value = !isPlaying.value
}

const skip = (seconds) => {
  if (!audio) return
  audio.currentTime = Math.max(0, Math.min(audio.currentTime + seconds, duration.value))
}

const seekAudio = (e) => {
  if (!audio || !duration.value) return
  const rect = e.currentTarget.getBoundingClientRect()
  const percent = (e.clientX - rect.left) / rect.width
  audio.currentTime = percent * duration.value
}

const playNext = () => {
  const currentIndex = audios.value.findIndex(a => a.id === currentAudio.value.id)
  if (currentIndex < audios.value.length - 1) {
    setTimeout(() => {
      selectAudio(audios.value[currentIndex + 1])
      audio.play()
      isPlaying.value = true
    }, 1000)
  }
}

const formatTime = (seconds) => {
  if (isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

watch(volume, (val) => {
  if (audio) audio.volume = val / 100
})
</script>

<style scoped lang="scss">
.audio-container {
  min-height: calc(100vh - 60px);
  background: #f5f7fa;
}

.page-header {
  background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
  color: #fff;
  padding: 15px 30px;
  display: flex;
  align-items: center;
  gap: 15px;

  h1 {
    margin: 0;
    font-size: 22px;
  }

  .back-btn {
    background: rgba(255,255,255,0.2);
    border: none;
    color: #fff;

    &:hover {
      background: rgba(255,255,255,0.3);
    }
  }
}

.content-wrapper {
  display: flex;
  max-width: 1400px;
  margin: 0 auto;
  padding: 30px;
  gap: 30px;
}

.player-section {
  flex: 1;
  min-width: 0;
}

.audio-player {
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  display: flex;
  gap: 40px;
  align-items: center;
}

.cover-art {
  width: 200px;
  height: 200px;
  border-radius: 16px;
  overflow: hidden;
  flex-shrink: 0;
  position: relative;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .cover-overlay {
    position: absolute;
    inset: 0;
    background: rgba(0,0,0,0.4);
    display: flex;
    align-items: center;
    justify-content: center;

    .pulse-icon {
      animation: pulse 1.5s ease-in-out infinite;
    }
  }
}

@keyframes pulse {
  0%, 100% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.1); opacity: 0.8; }
}

.player-info {
  flex: 1;
  min-width: 0;

  h2 {
    margin: 0 0 8px 0;
    font-size: 22px;
    color: #333;
  }

  .instructor {
    margin: 0 0 25px 0;
    color: #888;
    font-size: 14px;
  }
}

.progress-section {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 25px;

  .time {
    font-size: 13px;
    color: #888;
    min-width: 45px;
    font-family: monospace;
  }
}

.progress-bar {
  flex: 1;
  height: 6px;
  background: #e0e0e0;
  border-radius: 3px;
  cursor: pointer;

  .progress-fill {
    height: 100%;
    background: #3498db;
    border-radius: 3px;
  }
}

.player-controls {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 15px;
  margin-bottom: 20px;

  .play-btn {
    width: 56px;
    height: 56px;
  }
}

.volume-control {
  display: flex;
  align-items: center;
  gap: 12px;

  .el-slider {
    flex: 1;
    max-width: 150px;
  }

  span {
    font-size: 13px;
    color: #888;
    min-width: 40px;
  }
}

.playlist-section {
  width: 380px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  max-height: calc(100vh - 150px);
  overflow-y: auto;

  h3 {
    margin: 0 0 15px 0;
    font-size: 16px;
    color: #333;
  }
}

.audio-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.audio-item {
  display: flex;
  gap: 12px;
  padding: 10px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    background: #f5f7fa;
  }

  &.active {
    background: rgba(52, 152, 219, 0.1);
    border-left: 3px solid #3498db;
  }

  .audio-thumb {
    width: 50px;
    height: 50px;
    border-radius: 8px;
    overflow: hidden;
    position: relative;
    flex-shrink: 0;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .playing-icon {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
    }
  }

  .audio-detail {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    justify-content: center;

    h4 {
      margin: 0 0 4px 0;
      font-size: 14px;
      color: #333;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    p {
      margin: 0;
      font-size: 12px;
      color: #999;
    }
  }
}
</style>

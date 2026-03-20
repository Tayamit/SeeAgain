<template>
  <div class="video-container">
    <div class="page-header">
      <el-button circle @click="goBack" class="back-btn">
        <el-icon size="20"><ArrowLeft /></el-icon>
      </el-button>
      <h1>视频教程</h1>
    </div>

    <div class="content-wrapper">
      <!-- 左侧播放器 -->
      <div class="player-section">
        <div class="video-player">
          <video ref="videoRef" :src="currentVideo?.url" @timeupdate="onTimeUpdate" @loadedmetadata="onLoadedMetadata" @ended="onEnded">
          </video>
          <div class="video-overlay" v-if="!isPlaying" @click="togglePlay">
            <el-icon size="60" color="#fff"><VideoPlay /></el-icon>
          </div>
        </div>

        <div class="video-info">
          <h2>{{ currentVideo?.title }}</h2>
          <p>{{ currentVideo?.description }}</p>
        </div>

        <div class="video-controls">
          <div class="progress-bar" @click="seekVideo">
            <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
          </div>
          <div class="control-row">
            <span class="time">{{ formatTime(currentTime) }} / {{ formatTime(duration) }}</span>
            <div class="control-btns">
              <el-button circle size="small" @click="skip(-10)"><el-icon><RefreshLeft /></el-icon></el-button>
              <el-button circle type="primary" @click="togglePlay">
                <el-icon><VideoPause v-if="isPlaying" /><VideoPlay v-else /></el-icon>
              </el-button>
              <el-button circle size="small" @click="skip(10)"><el-icon><RefreshRight /></el-icon></el-button>
            </div>
            <el-select v-model="playbackRate" size="small" style="width: 80px;">
              <el-option :value="0.5" label="0.5x" />
              <el-option :value="1" label="1x" />
              <el-option :value="1.5" label="1.5x" />
              <el-option :value="2" label="2x" />
            </el-select>
          </div>
        </div>
      </div>

      <!-- 右侧播放列表 -->
      <div class="playlist-section">
        <h3>播放列表</h3>
        <div class="video-list">
          <div
            v-for="video in videos"
            :key="video.id"
            class="video-item"
            :class="{ active: currentVideo?.id === video.id }"
            @click="selectVideo(video)"
          >
            <div class="video-thumb">
              <img :src="video.thumb" :alt="video.title" />
              <span class="duration">{{ video.duration }}</span>
              <el-icon v-if="currentVideo?.id === video.id && isPlaying" class="playing-icon" color="#fff" size="20"><VideoPlay /></el-icon>
            </div>
            <div class="video-detail">
              <h4>{{ video.title }}</h4>
              <p>{{ video.instructor }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, VideoPlay, VideoPause, RefreshLeft, RefreshRight } from '@element-plus/icons-vue'

const router = useRouter()
const videoRef = ref(null)
const isPlaying = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const playbackRate = ref(1)

// 视频文件路径前缀
const VIDEO_BASE_PATH = '/videos/'

// 视频数据
const videos = ref([
  {
    id: 1,
    title: '国家通用盲文方案解读01',
    description: '详细介绍国家通用盲文方案的基本原理，每个点位的名称和位置，以及如何组合点位表示不同的字母。适合初学者入门学习。',
    url: `${VIDEO_BASE_PATH}【特殊教育】国家通用盲文方案解读&手语介绍-合集 - 1.国家通用盲文方案解读01(Av359450910,P1).mp4`,
    thumb: 'https://picsum.photos/seed/v1/320/180',
    duration: '45:30',
    instructor: '张老师'
  },
  {
    id: 2,
    title: '国家通用盲文方案解读02',
    description: '继续学习国家通用盲文方案，深入讲解字母组合规则和常见单词的盲文表示。',
    url: `${VIDEO_BASE_PATH}【特殊教育】国家通用盲文方案解读&手语介绍-合集 - 2.国家通用盲文方案解读02(Av359450910,P2).mp4`,
    thumb: 'https://picsum.photos/seed/v2/320/180',
    duration: '52:15',
    instructor: '张老师'
  }
])

const currentVideo = ref(videos.value[0])

const progressPercent = computed(() => {
  if (!duration.value) return 0
  return (currentTime.value / duration.value) * 100
})

const goBack = () => {
  if (videoRef.value) {
    videoRef.value.pause()
  }
  router.push('/learn')
}

const selectVideo = (video) => {
  if (videoRef.value) {
    videoRef.value.pause()
    isPlaying.value = false
  }
  currentVideo.value = video
  currentTime.value = 0
}

const togglePlay = () => {
  if (!videoRef.value) return
  if (isPlaying.value) {
    videoRef.value.pause()
  } else {
    videoRef.value.play()
  }
  isPlaying.value = !isPlaying.value
}

const skip = (seconds) => {
  if (!videoRef.value) return
  videoRef.value.currentTime = Math.max(0, Math.min(videoRef.value.currentTime + seconds, duration.value))
}

const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const seekVideo = (e) => {
  if (!videoRef.value || !duration.value) return
  const rect = e.currentTarget.getBoundingClientRect()
  const percent = (e.clientX - rect.left) / rect.width
  videoRef.value.currentTime = percent * duration.value
}

const onTimeUpdate = () => {
  if (videoRef.value) currentTime.value = videoRef.value.currentTime
}

const onLoadedMetadata = () => {
  if (videoRef.value) duration.value = videoRef.value.duration
}

const onEnded = () => {
  isPlaying.value = false
  const currentIndex = videos.value.findIndex(v => v.id === currentVideo.value.id)
  if (currentIndex < videos.value.length - 1) {
    selectVideo(videos.value[currentIndex + 1])
    setTimeout(() => videoRef.value?.play(), 500)
  }
}

watch(playbackRate, (val) => {
  if (videoRef.value) videoRef.value.playbackRate = val
})
</script>

<style scoped lang="scss">
.video-container {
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

.video-player {
  position: relative;
  background: #000;
  border-radius: 12px;
  overflow: hidden;
  aspect-ratio: 16/9;

  video {
    width: 100%;
    height: 100%;
    object-fit: contain;
  }

  .video-overlay {
    position: absolute;
    inset: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(0,0,0,0.4);
    cursor: pointer;

    &:hover {
      background: rgba(0,0,0,0.5);
    }
  }
}

.video-info {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-top: 20px;

  h2 {
    margin: 0 0 10px 0;
    font-size: 18px;
    color: #333;
  }

  p {
    margin: 0;
    color: #666;
    font-size: 14px;
    line-height: 1.6;
  }
}

.video-controls {
  background: #fff;
  border-radius: 12px;
  padding: 15px 20px;
  margin-top: 15px;

  .progress-bar {
    height: 6px;
    background: #e0e0e0;
    border-radius: 3px;
    cursor: pointer;
    margin-bottom: 15px;

    .progress-fill {
      height: 100%;
      background: #3498db;
      border-radius: 3px;
    }
  }

  .control-row {
    display: flex;
    align-items: center;
    justify-content: space-between;

    .time {
      font-size: 13px;
      color: #888;
      font-family: monospace;
    }

    .control-btns {
      display: flex;
      gap: 10px;
    }
  }
}

.playlist-section {
  width: 380px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 12px;
  padding: 20px;

  h3 {
    margin: 0 0 15px 0;
    font-size: 16px;
    color: #333;
  }
}

.video-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.video-item {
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

  .video-thumb {
    width: 120px;
    height: 68px;
    border-radius: 8px;
    overflow: hidden;
    position: relative;
    flex-shrink: 0;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .duration {
      position: absolute;
      bottom: 4px;
      right: 4px;
      background: rgba(0,0,0,0.7);
      color: #fff;
      font-size: 11px;
      padding: 2px 5px;
      border-radius: 3px;
    }

    .playing-icon {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      background: rgba(0,0,0,0.5);
      border-radius: 50%;
      padding: 5px;
    }
  }

  .video-detail {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    justify-content: center;

    h4 {
      margin: 0 0 5px 0;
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

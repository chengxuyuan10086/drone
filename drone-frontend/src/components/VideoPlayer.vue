<template>
  <div class="video-player-overlay" v-if="visible" @click="closePlayer">
    <div class="video-player-container" @click.stop>
      <div class="video-player-header">
        <h3>{{ currentVideo?.title }}</h3>
        <button class="close-btn" @click="closePlayer">&times;</button>
      </div>
      <div class="video-container">
        <video
          ref="videoRef"
          :src="videoUrl"
          controls
          preload="metadata"
          autoplay
          loop
          class="video-element"
          @loadeddata="onVideoLoaded"
          @error="onVideoError"
          @ended="onVideoEnded"
        >
          您的浏览器不支持视频播放。
        </video>
      </div>
      <div class="video-info">
        <p class="video-description">{{ currentVideo?.description }}</p>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'

export default {
  name: 'VideoPlayer',
  props: {
    video: {
      type: Object,
      default: null
    },
    visible: {
      type: Boolean,
      default: false
    }
  },
  emits: ['close'],
  setup(props, { emit }) {
    const videoRef = ref(null)

    // 计算完整的视频URL - 直接使用视频URL，网关会通过路由配置处理
    const videoUrl = computed(() => {
      if (!props.video?.videoUrl) return ''
      // 如果视频URL已经是完整URL，则直接返回
      if (props.video.videoUrl.startsWith('http')) {
        return props.video.videoUrl
      }
      // 否则，直接拼接基础URL，网关会通过路由配置处理
      // 根据网关配置，/videos/** 路由到媒体库服务
      return `${props.video.videoUrl}`
    })

    // 关闭播放器
    const closePlayer = () => {
      // 暂停视频
      if (videoRef.value) {
        videoRef.value.pause()
      }
      emit('close')
    }

    // 视频加载完成
    const onVideoLoaded = () => {
      console.log('视频加载完成')
      // 如果视频可见且未播放，则开始播放
      if (props.visible && videoRef.value) {
        nextTick(() => {
          videoRef.value.play().then(() => {
            // 播放成功后请求全屏
            requestFullScreen()
          }).catch(error => {
            console.log('自动播放失败，可能需要用户交互:', error)
          })
        })
      }
    }
    
    // 请求全屏
    const requestFullScreen = () => {
      if (!videoRef.value) return
      
      const video = videoRef.value
      if (video.requestFullscreen) {
        video.requestFullscreen().catch(error => {
          console.log('全屏请求失败:', error)
        })
      } else if (video.mozRequestFullScreen) {
        video.mozRequestFullScreen().catch(error => {
          console.log('Firefox全屏请求失败:', error)
        })
      } else if (video.webkitRequestFullscreen) {
        video.webkitRequestFullscreen().catch(error => {
          console.log('Chrome/Edge全屏请求失败:', error)
        })
      } else if (video.msRequestFullscreen) {
        video.msRequestFullscreen().catch(error => {
          console.log('IE全屏请求失败:', error)
        })
      }
    }

    // 视频播放结束 - 循环播放逻辑已经在HTML5 video的loop属性中处理
    const onVideoEnded = () => {
      console.log('视频播放结束，自动循环播放')
    }

    // 视频加载错误
    const onVideoError = (event) => {
      console.error('视频加载失败:', event.target.error)
    }

    // 监听ESC键关闭播放器
    const handleEscKey = (event) => {
      if (event.key === 'Escape' && props.visible) {
        closePlayer()
      }
    }

    onMounted(() => {
      document.addEventListener('keydown', handleEscKey)
    })

    onUnmounted(() => {
      document.removeEventListener('keydown', handleEscKey)
    })

    return {
      videoRef,
      videoUrl,
      closePlayer,
      onVideoLoaded,
      onVideoEnded,
      onVideoError,
      currentVideo: props.video
    }
  }
}
</script>

<style scoped>
.video-player-overlay {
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

.video-player-container {
  width: 80%;
  max-width: 800px;
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.5);
}

.video-player-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background-color: #f5f5f5;
  border-bottom: 1px solid #e0e0e0;
}

.video-player-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #666;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  color: #333;
  background-color: #e0e0e0;
  border-radius: 50%;
}

.video-container {
  padding: 20px;
  text-align: center;
}

.video-element {
  width: 100%;
  max-height: 70vh;
  background-color: #000;
  border-radius: 4px;
}

.video-info {
  padding: 15px 20px;
  border-top: 1px solid #e0e0e0;
}

.video-description {
  margin: 0;
  color: #666;
  line-height: 1.5;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .video-player-container {
    width: 95%;
    margin: 10px;
  }
  
  .video-player-header {
    padding: 10px 15px;
  }
  
  .video-player-header h3 {
    font-size: 16px;
  }
  
  .video-container {
    padding: 10px;
  }
}
</style>
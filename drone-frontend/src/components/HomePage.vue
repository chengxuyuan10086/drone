<template>
  <div class="home-page">
    <!-- 覆盖App.vue的背景色 -->
    <div class="background-overlay"></div>

    <!-- 英雄区域 -->
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">探索无人机的无限可能</h1>
        <p class="hero-subtitle">高性能无人机，为您带来极致的飞行体验</p>
        <div class="hero-buttons">
          <el-button type="primary" size="large" @click="$router.push('/products')">
            查看商品
          </el-button>
        </div>
      </div>
    </section>

    <!-- 轮播图区域 -->
    <section class="carousel-section">
      <el-carousel 
        height="500px" 
        class="carousel" 
        indicator-position="outside"
        :autoplay="true"
        :interval="5000"
        :loop="true"
        :autoplay-hover-stop="true"
      >
        <el-carousel-item v-for="(banner, index) in banners" :key="index">
          <div class="carousel-item">
            <img :src="banner.imageUrl" :alt="banner.title" class="carousel-image" @error="handleImageError" />
            <div class="carousel-text">
              <h3>{{ banner.title }}</h3>
              <p>{{ banner.description }}</p>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </section>

    <!-- 热门商品区域 -->
    <section class="section">
      <h2 class="section-title">🛍️ 热门商品</h2>
      <div class="product-grid">
        <div 
          v-for="product in hotProducts" 
          :key="product.id" 
          class="product-card"
          @click="goToProductDetail(product.id)"
        >
          <div class="product-image-container">
            <img 
              :src="getFirstImage(product.pictures)" 
              :alt="product.name" 
              class="product-image" 
              @error="handleImageError"
            />
          </div>
          <div class="product-info">
            <h3 class="product-name">{{ product.name }}</h3>
            <p class="product-price">¥{{ product.listPrice || product.price }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 特色展示区域 -->
    <section class="features-section">
      <h2 class="section-title">🌟 核心特性</h2>
      <div class="features-grid">
        <div class="feature-card" v-for="(feature, index) in features" :key="index">
          <div class="feature-icon">{{ feature.icon }}</div>
          <h3 class="feature-title">{{ feature.title }}</h3>
          <p class="feature-description">{{ feature.description }}</p>
        </div>
      </div>
    </section>

    <!-- 推荐视频区域 -->
    <section class="section">
      <h2 class="section-title">🎬 推荐视频</h2>
      <div class="video-grid">
        <div 
          v-for="video in recommendedVideos" 
          :key="video.id" 
          class="video-card"
          @click="playVideo(video)"
        >
          <div class="video-cover-container">
            <img 
              :src="video.coverUrl" 
              :alt="video.title" 
              class="video-cover" 
              @error="handleImageError"
            />
            <div class="play-button">
              <i class="el-icon-video-play"></i>
            </div>
          </div>
          <h3 class="video-title">{{ video.title }}</h3>
          <p class="video-description">{{ video.description }}</p>
        </div>
      </div>
    </section>
    
    <!-- 视频播放器 -->
    <VideoPlayer 
      :video="selectedVideo" 
      :visible="showVideoPlayer" 
      @close="showVideoPlayer = false" 
    />
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { marketingApi, productApi } from '@/api'
import { getFirstImageUrl, getFullImageUrl } from '@/utils/mediaUtils'
import VideoPlayer from '@/components/VideoPlayer.vue'

export default {
  name: 'HomePage',
  components: {
    VideoPlayer
  },
  setup() {
    const router = useRouter()
    
    const banners = ref([])
    const hotProducts = ref([])
    const recommendedVideos = ref([])
    
    // 特色展示数据
    const features = ref([
      {
        icon: '🚀',
        title: '强劲动力',
        description: '高性能电机，提供卓越的飞行体验'
      },
      {
        icon: '🎯',
        title: '精准定位',
        description: 'GPS+GLONASS双系统定位，飞行更稳定'
      },
      {
        icon: '📸',
        title: '超清拍摄',
        description: '4K高清摄像头，捕捉每一个精彩瞬间'
      },
      {
        icon: '💪',
        title: '持久续航',
        description: '大容量电池，飞行时间更长'
      },
      {
        icon: '🛡️',
        title: '智能避障',
        description: '多重传感器，自动避开障碍物'
      },
      {
        icon: '🌍',
        title: '全球联保',
        description: '2年质保，让您购买无忧'
      }
    ])
    
    const user = ref(null)
    
    // 视频播放相关状态
    const selectedVideo = ref(null)
    const showVideoPlayer = ref(false)
    
    // 获取用户信息
    const getUserInfo = () => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        try {
          user.value = JSON.parse(userStr)
        } catch (e) {
          console.error('解析用户信息失败:', e)
        }
      }
    }
    
    // 获取轮播图
    const getBanners = async () => {
      try {
        console.log('开始获取轮播图数据...')
        const response = await marketingApi.getActiveBanners()
        console.log('轮播图API响应:', response)
        console.log('轮播图数据:', response.data)
        
        // 更宽松的验证条件
        if (response && response.data && Array.isArray(response.data)) {
          if (response.data.length > 0) {
            // 处理API返回的数据，确保图片路径正确
            banners.value = response.data.map(banner => ({
              ...banner,
              imageUrl: getFullImageUrl(banner.imageUrl || banner.image_url),
              description: banner.description || `${banner.title} - 为您提供卓越的产品体验`
            }))
            console.log('成功加载轮播图:', banners.value.length, '张')
          } else {
            console.log('API返回空数组，使用默认轮播图')
            throw new Error('API返回空数组')
          }
        } else {
          console.log('API响应格式不正确，使用默认轮播图')
          throw new Error('API响应格式错误')
        }
      } catch (error) {
        console.error('获取轮播图失败:', error)
        console.log('使用高质量的默认轮播图数据')
        // 使用高质量的默认轮播图数据
        banners.value = [
          {
            id: 1,
            title: '高性能无人机',
            description: '探索天空的无限可能，搭载最新飞控系统',
            imageUrl: 'https://images.unsplash.com/photo-1507668077129-56e32842fceb?w=1200&h=500&fit=crop'
          },
          {
            id: 2,
            title: '4K超清拍摄',
            description: '专业级三轴云台，稳定拍摄每一帧画面',
            imageUrl: 'https://images.unsplash.com/photo-1507389938040-5174d5410d7d?w=1200&h=500&fit=crop'
          },
          {
            id: 3,
            title: '智能避障系统',
            description: '全方位感知环境，自动规划安全飞行路径',
            imageUrl: 'https://images.unsplash.com/photo-1516216628859-759d02ac0c7d?w=1200&h=500&fit=crop'
          }
        ]
      }
    }
    
    // 获取热门商品
    const getHotProducts = async () => {
      try {
        const response = await productApi.getHotProducts(4) // 获取4个热门商品
        hotProducts.value = response.data
      } catch (error) {
        console.error('获取热门商品失败:', error)
        // 显示错误消息
        if (error.code) {
          console.error(`业务错误 [${error.code}]:`, error.message);
        }
      }
    }
    
    // 获取推荐视频
    const getRecommendedVideos = async () => {
      try {
        const response = await marketingApi.getRecommendedVideos(1, 4) // 获取4个推荐视频
        recommendedVideos.value = response.data
      } catch (error) {
        console.error('获取推荐视频失败:', error)
        // 显示错误消息
        if (error.code) {
          console.error(`业务错误 [${error.code}]:`, error.message);
        }
      }
    }
    
    // 跳转到商品详情页
    const goToProductDetail = (productId) => {
      router.push(`/product/${productId}`)
    }
    
    // 播放视频
    const playVideo = (video) => {
      console.log('播放视频:', video)
      selectedVideo.value = video
      showVideoPlayer.value = true
      
      // 更新视频观看次数
      updateVideoViewCount(video.id)
    }
    
    // 更新视频观看次数
    const updateVideoViewCount = async (videoId) => {
      try {
        await marketingApi.updateVideoViewCount(videoId)
      } catch (error) {
        console.error('更新视频观看次数失败:', error)
      }
    }
    
    // 获取第一张图片
    const getFirstImage = (pictures) => {
      const firstImage = getFirstImageUrl(pictures)
      // 确保图片路径正确
      return getFullImageUrl(firstImage)
    }
    
    // 图片加载错误处理
    const handleImageError = (event) => {
      event.target.src = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="200" height="200" viewBox="0 0 200 200"><rect width="200" height="200" fill="#f0f0f0"/><text x="100" y="100" font-family="Arial" font-size="14" fill="#999" text-anchor="middle" dominant-baseline="middle">图片加载失败</text></svg>';
    }
    
    onMounted(async () => {
      getUserInfo()
      await Promise.all([
        getBanners(),
        getHotProducts(),
        getRecommendedVideos()
      ])
    })
    
    return {
      banners,
      hotProducts,
      recommendedVideos,
      features,
      user,
      getFirstImage,
      goToProductDetail,
      playVideo,
      handleImageError,
      selectedVideo,
      showVideoPlayer
    }
  }
}
</script>

<style scoped>
/* 全局样式 */
.home-page {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  color: #1e293b;
  min-height: 100vh;
  position: relative;
}

/* 覆盖App.vue的背景色 */
.background-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #0a0a0a;
  z-index: -1;
}

:deep(#app),
:deep(.app-container),
:deep(.app-main),
:deep(.el-container),
:deep(.el-header) {
  background-color: #0a0a0a !important;
  background-image: none !important;
  background: #0a0a0a !important;
}

:deep(.app-main) {
  background-color: #0a0a0a !important;
  max-width: 100%;
  padding: 0;
  margin: 0;
  width: 100%;
}

:deep(.el-header) {
  background-color: #121212 !important;
  border-bottom: 1px solid #222 !important;
}

:deep(.nav-menu) {
  background-color: #121212 !important;
  background: #121212 !important;
}

:deep(.el-menu--horizontal) {
  background-color: #121212 !important;
  border-bottom: none !important;
}

:deep(.el-menu-item) {
  color: #ffffff !important;
}

:deep(.el-menu-item.is-active) {
  color: #409eff !important;
  background-color: rgba(64, 158, 255, 0.1) !important;
}

:deep(.el-menu-item:hover) {
  color: #409eff !important;
  background-color: rgba(64, 158, 255, 0.1) !important;
}

/* 英雄区域 */
.hero-section {
  background: linear-gradient(135deg, #0f0f0f 0%, #1a1a1a 100%);
  padding: 80px 0;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.hero-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 50% 50%, rgba(64, 158, 255, 0.1) 0%, transparent 70%);
  pointer-events: none;
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 800px;
  margin: 0 auto;
}

.hero-title {
  font-size: 48px;
  font-weight: 700;
  color: #ffffff;
  margin: 0 0 16px 0;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.5);
}

.hero-subtitle {
  font-size: 18px;
  color: #b0b0b0;
  margin: 0 0 32px 0;
  line-height: 1.6;
}

.hero-buttons {
  display: flex;
  justify-content: center;
  gap: 16px;
}

/* 轮播图区域 */
.carousel-section {
  background-color: #121212;
  padding: 60px 0;
  border-bottom: 1px solid #222;
}

.carousel {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.carousel-item {
  position: relative;
  width: 100%;
  height: 100%;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}

.carousel-text {
  position: absolute;
  bottom: 40px;
  left: 40px;
  color: white;
  background: rgba(0, 0, 0, 0.7);
  padding: 20px 30px;
  border-radius: 12px;
  max-width: 600px;
  backdrop-filter: blur(10px);
}

.carousel-text h3 {
  font-size: 32px;
  margin: 0 0 12px 0;
  color: #ffffff;
}

.carousel-text p {
  font-size: 16px;
  margin: 0;
  color: #e0e0e0;
}

/* 通用区域样式 */
.section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 60px 24px;
  background-color: #121212;
}

.section-title {
  margin-bottom: 32px;
  font-size: 32px;
  color: #ffffff;
  text-align: center;
  position: relative;
}

.section-title::after {
  content: '';
  display: block;
  width: 80px;
  height: 4px;
  background: linear-gradient(90deg, #409eff 0%, #66b1ff 100%);
  border-radius: 2px;
  margin: 16px auto 0;
}

/* 产品网格 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 32px;
}

.product-card {
  background-color: #1a1a1a;
  border: 1px solid #222;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 32px rgba(64, 158, 255, 0.2);
  border-color: #409eff;
}

.product-image-container {
  padding: 24px;
  background-color: #0a0a0a;
  text-align: center;
}

.product-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 12px;
  border: 1px solid #333;
  transition: transform 0.3s ease;
}

.product-card:hover .product-image {
  transform: scale(1.05);
}

.product-info {
  padding: 24px;
  flex-grow: 1;
}

.product-name {
  margin: 0 0 16px 0;
  font-size: 18px;
  color: #ffffff;
  font-weight: 600;
  line-height: 1.4;
}

.product-price {
  margin: 0;
  font-size: 24px;
  color: #f56c6c;
  font-weight: 700;
  text-shadow: 0 2px 8px rgba(245, 108, 108, 0.3);
}

/* 特色展示区域 */
.features-section {
  background-color: #1a1a1a;
  padding: 60px 24px;
}

.features-grid {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 32px;
}

.feature-card {
  background-color: #121212;
  padding: 32px;
  border-radius: 16px;
  border: 1px solid #222;
  transition: all 0.3s ease;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.feature-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #409eff 0%, #66b1ff 100%);
  transform: scaleX(0);
  transition: transform 0.3s ease;
}

.feature-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.4);
  border-color: #409eff;
}

.feature-card:hover::before {
  transform: scaleX(1);
}

.feature-icon {
  font-size: 48px;
  margin-bottom: 20px;
  display: block;
}

.feature-title {
  font-size: 20px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 12px 0;
}

.feature-description {
  font-size: 14px;
  color: #999;
  line-height: 1.6;
  margin: 0;
}

/* 视频网格 */
.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 32px;
}

.video-card {
  background-color: #1a1a1a;
  border: 1px solid #222;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
  display: flex;
  flex-direction: column;
}

.video-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 32px rgba(64, 158, 255, 0.2);
  border-color: #409eff;
}

.video-cover-container {
  position: relative;
  padding: 24px;
  background-color: #0a0a0a;
  text-align: center;
}

.video-cover {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 12px;
  border: 1px solid #333;
  transition: transform 0.3s ease;
}

.video-card:hover .video-cover {
  transform: scale(1.05);
}

.play-button {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  background: rgba(64, 158, 255, 0.8);
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.4);
  opacity: 0;
}

.video-card:hover .play-button {
  opacity: 1;
  transform: translate(-50%, -50%) scale(1.1);
}

.play-button:hover {
  background: rgba(64, 158, 255, 1);
  transform: translate(-50%, -50%) scale(1.2);
}

.play-button i {
  font-size: 32px;
  color: #ffffff;
  margin-left: 8px;
}

.video-card h3 {
  margin: 24px 24px 12px;
  font-size: 18px;
  color: #ffffff;
  font-weight: 600;
  line-height: 1.4;
  height: 48px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.video-card p {
  margin: 0 24px 24px;
  font-size: 14px;
  color: #999;
  line-height: 1.6;
  height: 42px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .hero-title {
    font-size: 36px;
  }
  
  .carousel-text h3 {
    font-size: 24px;
  }
  
  .carousel-text {
    bottom: 20px;
    left: 20px;
    padding: 16px 24px;
  }
}

@media (max-width: 768px) {
  .hero-section {
    padding: 40px 0;
  }
  
  .hero-title {
    font-size: 28px;
  }
  
  .hero-subtitle {
    font-size: 14px;
  }
  
  .carousel-section {
    padding: 40px 0;
  }
  
  .carousel {
    height: 300px !important;
  }
  
  .carousel-text {
    bottom: 16px;
    left: 16px;
    right: 16px;
    padding: 16px;
    max-width: none;
  }
  
  .carousel-text h3 {
    font-size: 20px;
  }
  
  .section {
    padding: 40px 16px;
  }
  
  .section-title {
    font-size: 24px;
  }
  
  .product-grid,
  .video-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .features-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
}
</style>
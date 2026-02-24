<template>
  <div class="product-detail-page">
    <!-- 顶部英雄区域 -->
    <section class="hero-section">
      <div class="hero-container">
        <div class="hero-content">
          <h1 class="hero-title">{{ product.name || '商品名称' }}</h1>
          <p class="hero-subtitle" v-if="product.description">
            {{ product.description }}
          </p>
        </div>
      </div>
    </section>

    <!-- 商品主信息区域 -->
    <section class="product-main-section">
      <div class="container">
        <el-row :gutter="32">
          <!-- 图片展示区 -->
          <el-col :xs="24" :lg="12">
            <div class="image-display-area" @mouseenter="handleMouseEnter" @mouseleave="handleMouseLeave">
              <!-- 图片容器，用于实现平滑过渡 -->
              <div class="main-image-container">
                <!-- 图片栈，用于实现平滑切换 -->
                <div 
                  v-for="(image, index) in imageList" 
                  :key="index"
                  class="image-stack-item"
                  :class="{ 'active': currentImageIndex === index }"
                >
                  <el-image
                    :src="image"
                    :alt="product.name"
                    fit="contain"
                    class="main-product-image"
                    @error="handleImageError"
                    @load="onImageLoaded(index)"
                  >
                    <template #error>
                      <div class="image-error">
                        <i class="el-icon-picture-outline"></i>
                        <div>图片加载失败</div>
                      </div>
                    </template>
                  </el-image>
                </div>
              </div>
              
              <!-- 图片缩略图 -->
              <div class="thumbnail-list" v-if="imageList.length > 1">
                <div
                  v-for="(image, index) in imageList"
                  :key="index"
                  class="thumbnail-item"
                  :class="{ active: currentImageIndex === index }"
                  @click="switchImage(index)"
                >
                  <el-image
                    :src="image"
                    :alt="`${product.name} - 图片${index + 1}`"
                    fit="cover"
                    @error="handleThumbnailError($event, index)"
                  >
                    <template #error>
                      <div class="thumbnail-error">
                        <i class="el-icon-picture-outline"></i>
                      </div>
                    </template>
                  </el-image>
                </div>
              </div>
            </div>
          </el-col>
          
          <!-- 商品信息区 -->
          <el-col :xs="24" :lg="12">
            <div class="product-info-area">
              <!-- 品牌和名称 -->
              <div class="product-brand" v-if="product.brandName">
                <span class="brand-label">品牌</span>
                <span class="brand-name">{{ product.brandName }}</span>
              </div>
              
              <!-- 价格信息 -->
              <div class="price-section">
                <div class="current-price">
                  <span class="price-value">¥{{ product.listPrice || product.price || '0.00' }}</span>
                </div>
                
                <!-- 促销信息 -->
                <div class="promotions" v-if="product.tags">
                  <el-tag
                    v-for="tag in product.tags.split(',')"
                    :key="tag"
                    class="promotion-tag"
                    size="small"
                    effect="dark"
                  >
                    {{ tag }}
                  </el-tag>
                </div>
              </div>
              
              <!-- 核心参数 -->
              <div class="core-params">
                <div class="param-item">
                  <span class="param-label">销量</span>
                  <span class="param-value">{{ product.sales || 0 }} 件</span>
                </div>
                <div class="param-item">
                  <span class="param-label">库存</span>
                  <span class="param-value">{{ product.stock || 0 }} 件</span>
                </div>
                <div class="param-item">
                  <span class="param-label">评价</span>
                  <span class="param-value">{{ product.commentCount || 0 }} 条</span>
                </div>
              </div>
              
              <!-- SKU选择 -->
              <div class="sku-selection" v-if="product.skuList && product.skuList.length > 0">
                <h3 class="section-title">选择规格</h3>
                <div class="sku-options">
                  <div
                    v-for="(sku, index) in product.skuList"
                    :key="sku.id"
                    class="sku-option"
                    :class="{ active: selectedSkuId === sku.id }"
                    @click="selectSku(sku.id)"
                  >
                    <div class="sku-title">{{ sku.title }}</div>
                    <div class="sku-price">¥{{ sku.price }}</div>
                  </div>
                </div>
              </div>
              
              <!-- 数量选择 -->
              <div class="quantity-section">
                <span class="quantity-label">数量</span>
                <el-input-number
                  v-model="quantity"
                  :min="1"
                  :max="selectedSku?.stock || product.stock || 99"
                  :step="1"
                  class="quantity-input"
                  size="large"
                ></el-input-number>
              </div>
              
              <!-- 操作按钮 -->
              <div class="action-buttons">
                <el-button
                  type="default"
                  size="large"
                  class="action-btn add-to-cart-btn"
                  @click="addToCart"
                >
                  <i class="el-icon-shopping-cart"></i>
                  加入购物车
                </el-button>
                <el-button
                  type="primary"
                  size="large"
                  class="action-btn buy-now-btn"
                  @click="buyNow"
                >
                  <i class="el-icon-coin"></i>
                  立即购买
                </el-button>
                <el-button
                  :type="isFavorite ? 'danger' : 'default'"
                  size="large"
                  class="action-btn favorite-btn"
                  :loading="favoriteLoading"
                  @click="toggleFavorite"
                >
                  <i :class="isFavorite ? 'el-icon-star-on' : 'el-icon-star-off'"></i>
                  {{ isFavorite ? '已收藏' : '收藏' }}
                </el-button>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- 核心卖点区域 -->
    <section class="selling-points-section">
      <div class="container">
        <h2 class="section-main-title">核心卖点</h2>
        <div class="selling-points-grid">
          <!-- 六大优势 -->
          <div class="selling-point-item" v-for="(point, index) in sellingPoints" :key="index">
            <div class="point-icon">{{ point.icon }}</div>
            <h3 class="point-title">{{ point.title }}</h3>
            <p class="point-desc">{{ point.description }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 商品详情标签页 -->
    <section class="product-detail-tabs">
      <div class="container">
        <el-tabs v-model="activeTab" type="card" class="custom-tabs">
          <!-- 商品详情 -->
          <el-tab-pane label="商品详情" name="detail">
            <div class="detail-content">
              <!-- 商品详情 -->
              <div class="detail-section">
                <h3 class="section-title">产品概述</h3>
                <div class="detail-text">
                  <p>{{ product.description || '暂无商品详情' }}</p>
                </div>
              </div>
              
              <!-- 规格参数 -->
              <div class="specs-section">
                <h3 class="section-title">规格参数</h3>
                <div class="specs-table" v-if="selectedSku?.specifications">
                  <el-descriptions :column="2" border>
                    <el-descriptions-item
                      v-for="(value, key) in parseSpecifications(selectedSku.specifications)"
                      :key="key"
                      :label="key"
                    >
                      {{ value }}
                    </el-descriptions-item>
                  </el-descriptions>
                </div>
                <div class="no-specs" v-else>
                  <p>暂无规格参数信息</p>
                </div>
              </div>
              
              <!-- 商品属性 -->
              <div class="attributes-section">
                <h3 class="section-title">商品属性</h3>
                <div class="attributes-grid">
                  <div class="attribute-item">
                    <span class="attribute-label">品牌</span>
                    <span class="attribute-value">{{ product.brandName || '未知' }}</span>
                  </div>
                  <div class="attribute-item">
                    <span class="attribute-label">分类</span>
                    <span class="attribute-value">{{ product.categoryName || '未分类' }}</span>
                  </div>
                  <div class="attribute-item">
                    <span class="attribute-label">上架状态</span>
                    <el-tag :type="product.isPublished === 1 ? 'success' : 'danger'" size="small">
                      {{ product.isPublished === 1 ? '已上架' : '已下架' }}
                    </el-tag>
                  </div>
                  <div class="attribute-item">
                    <span class="attribute-label">是否新品</span>
                    <el-tag :type="product.isNewArrival === 1 ? 'primary' : 'info'" size="small">
                      {{ product.isNewArrival === 1 ? '新品' : '非新品' }}
                    </el-tag>
                  </div>
                </div>
              </div>
              
              <!-- 商品视频 -->
              <div class="video-section" v-if="product.videoUrl">
                <h3 class="section-title">商品视频</h3>
                <div class="video-player-container">
                  <video
                    :src="product.videoUrl"
                    controls
                    class="product-video"
                    poster=""
                  >
                    您的浏览器不支持HTML5视频播放
                  </video>
                </div>
              </div>
            </div>
          </el-tab-pane>
          
          <!-- 商品评价 -->
          <el-tab-pane label="商品评价" name="reviews">
            <div class="reviews-content">
              <!-- 评价统计 -->
              <div class="reviews-summary">
                <div class="overall-rating">
                  <div class="rating-value">{{ avgRating }}</div>
                  <div class="rating-stars">
                    <el-rate :value="parseFloat(avgRating)" disabled :max="5" show-score score-template="{value}"></el-rate>
                  </div>
                  <div class="rating-count">{{ totalComments }} 条评价</div>
                </div>
                
                <!-- 评价分布 -->
                <div class="rating-distribution">
                  <div class="rating-item" v-for="i in 5" :key="i">
                    <span class="rating-level">{{ i }}星</span>
                    <el-progress :percentage="getRatingPercentage(i)" :stroke-width="14" :show-text="false"></el-progress>
                    <span class="rating-percentage">{{ getRatingPercentage(i) }}%</span>
                  </div>
                </div>
              </div>
              
              <!-- 评价列表 -->
              <div class="reviews-list">
                <div v-if="comments.length > 0">
                  <div
                    v-for="comment in comments"
                    :key="comment.id"
                    class="review-item"
                  >
                    <div class="review-header">
                      <div class="reviewer-info">
                        <el-avatar :size="48" :src="getAvatarUrl(comment.userId)"></el-avatar>
                        <div class="reviewer-details">
                          <div class="reviewer-name">{{ comment.username || '匿名用户' }}</div>
                          <div class="review-time">{{ formatDate(comment.createTime) }}</div>
                        </div>
                      </div>
                      <el-rate :value="comment.rating" disabled :max="5" size="small"></el-rate>
                    </div>
                    
                    <div class="review-content">{{ comment.content }}</div>
                    
                    <!-- 评价图片 -->
                    <div class="review-pictures" v-if="comment.pictures">
                      <el-image
                        v-for="(pic, index) in comment.pictures.split(',')"
                        :key="index"
                        :src="pic"
                        :alt="`评价图片${index + 1}`"
                        fit="cover"
                        class="review-pic"
                        @error="handleImageError"
                      ></el-image>
                    </div>
                    
                    <!-- 商家回复 -->
                    <div class="review-reply" v-if="comment.replyContent">
                      <div class="reply-header">
                        <span class="reply-author">商家回复</span>
                        <span class="reply-time">{{ formatDate(comment.replyTime) }}</span>
                      </div>
                      <div class="reply-content">{{ comment.replyContent }}</div>
                    </div>
                  </div>
                  
                  <!-- 分页 -->
                  <div class="pagination-container">
                    <el-pagination
                      @current-change="handlePageChange"
                      :current-page="currentPage"
                      :page-size="pageSize"
                      layout="prev, pager, next, total"
                      :total="totalComments"
                      class="custom-pagination"
                    ></el-pagination>
                  </div>
                </div>
                
                <!-- 无评价 -->
                <div class="no-reviews" v-else>
                  <i class="el-icon-chat-dot-round"></i>
                  <p>暂无评价</p>
                  <span class="no-reviews-tip">成为第一个评价此商品的用户吧</span>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </section>
  </div>
</template>

<script>
import { ref, onMounted, onBeforeUnmount, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElImage, ElProgress } from 'element-plus'
import { productApi, cartApi, reviewApi, favoriteApi, userApi } from '@/api'
import { getFirstImageUrl, processImageUrlArray, getFullImageUrl } from '@/utils/mediaUtils'

export default {
  name: 'ProductDetail',
  components: {
    ElImage,
    ElProgress
  },
  setup() {
    const route = useRoute()
    const router = useRouter()
    
    // 商品数据
    const product = ref({})
    const currentImageIndex = ref(0)
    const currentImage = ref('')
    const imageList = ref([])
    const quantity = ref(1)
    
    // 图片轮播相关
    const autoplayInterval = ref(3000) // 轮播间隔3秒
    const autoplayTimer = ref(null)
    const isHovered = ref(false) // 鼠标是否悬停在图片上
    
    // 图片加载状态
    const loadedImages = ref([]) // 记录已加载的图片索引
    
    // SKU相关
    const selectedSkuId = ref(null)
    const selectedSku = computed(() => {
      if (!product.value.skuList) return null
      return product.value.skuList.find(sku => sku.id === selectedSkuId.value) || product.value.skuList[0]
    })
    
    // 评论相关
    const comments = ref([])
    const currentPage = ref(1)
    const pageSize = ref(5)
    const totalComments = ref(0)
    
    // 标签页
    const activeTab = ref('detail')
    
    // 收藏相关
    const isFavorite = ref(false)
    const favoriteLoading = ref(false)
    const user = ref(null)
    
    // 核心卖点数据
    const sellingPoints = ref([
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
    
    // 计算平均评分
    const avgRating = computed(() => {
      if (comments.value.length === 0) return '0.0'
      const total = comments.value.reduce((sum, comment) => sum + comment.rating, 0)
      return (total / comments.value.length).toFixed(1)
    })
    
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
    
    // 获取商品详情
    const getProductDetail = async () => {
      try {
        const productId = route.params.id
        const response = await productApi.getProductDetail(productId)
        product.value = response.data
        
        // 初始化图片列表
      if (product.value.pictures) {
        let rawImageList = processImageUrlArray(
          typeof product.value.pictures === 'string' 
            ? JSON.parse(product.value.pictures) 
            : product.value.pictures
        )
        
        // 处理图片URL，确保路径正确
        imageList.value = rawImageList.map(url => getFullImageUrl(url))
        
        if (imageList.value.length > 0) {
          currentImage.value = imageList.value[0]
        }
      }
        
        // 初始化SKU
        if (product.value.skuList && product.value.skuList.length > 0) {
          selectedSkuId.value = product.value.skuList[0].id
        }
        
        // 检查收藏状态
        checkFavoriteStatus()
      } catch (error) {
        console.error('获取商品详情失败:', error)
        ElMessage.error('获取商品详情失败')
      }
    }
    
    // 检查收藏状态
    const checkFavoriteStatus = async () => {
      if (!user.value || !user.value.id || !product.value.id) {
        return
      }
      
      try {
        const response = await favoriteApi.isFavorite(user.value.id, product.value.id)
        isFavorite.value = response.data
      } catch (error) {
        console.error('检查收藏状态失败:', error)
      }
    }
    
    // 切换收藏状态
    const toggleFavorite = async () => {
      if (!user.value || !user.value.id) {
        ElMessage.warning('请先登录')
        router.push('/login')
        return
      }
      
      favoriteLoading.value = true
      
      try {
        if (isFavorite.value) {
          // 取消收藏
          await favoriteApi.removeFavorite(user.value.id, product.value.id)
          isFavorite.value = false
          ElMessage.success('已取消收藏')
        } else {
          // 添加收藏
          await favoriteApi.addFavorite(user.value.id, product.value.id)
          isFavorite.value = true
          ElMessage.success('收藏成功')
        }
      } catch (error) {
        console.error('操作收藏失败:', error)
        ElMessage.error('操作失败，请稍后重试')
      } finally {
        favoriteLoading.value = false
      }
    }
    
    // 切换图片
    const switchImage = (index) => {
      currentImageIndex.value = index
      currentImage.value = imageList.value[index]
    }
    
    // 切换到下一张图片
    const nextImage = () => {
      if (imageList.value.length <= 1) return
      
      currentImageIndex.value = (currentImageIndex.value + 1) % imageList.value.length
      currentImage.value = imageList.value[currentImageIndex.value]
    }
    
    // 启动轮播
    const startAutoplay = () => {
      if (imageList.value.length <= 1) return
      
      stopAutoplay() // 先停止已有定时器
      
      autoplayTimer.value = setInterval(() => {
        if (!isHovered.value) {
          nextImage()
        }
      }, autoplayInterval.value)
    }
    
    // 停止轮播
    const stopAutoplay = () => {
      if (autoplayTimer.value) {
        clearInterval(autoplayTimer.value)
        autoplayTimer.value = null
      }
    }
    
    // 鼠标悬停处理
    const handleMouseEnter = () => {
      isHovered.value = true
    }
    
    // 鼠标离开处理
    const handleMouseLeave = () => {
      isHovered.value = false
    }
    
    // 图片加载完成事件
    const onImageLoaded = (index) => {
      // 记录图片已加载
      if (!loadedImages.value.includes(index)) {
        loadedImages.value.push(index)
      }
    }
    
    // 处理图片错误
    const handleImageError = (event) => {
      if (event && event.target) {
        event.target.src = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="200" height="200" viewBox="0 0 200 200"><rect width="200" height="200" fill="%23f5f5f5"/><text x="100" y="110" font-family="Arial" font-size="16" fill="%23999" text-anchor="middle">图片加载失败</text></svg>'
      }
    }
    
    // 处理缩略图错误
    const handleThumbnailError = (event, index) => {
      handleImageError(event)
    }
    
    // 选择SKU
    const selectSku = (skuId) => {
      selectedSkuId.value = skuId
    }
    
    // 加入购物车
    const addToCart = async () => {
      if (!user.value || !user.value.id) {
        ElMessage.warning('请先登录')
        router.push('/login')
        return
      }
      
      try {
        const cartItem = {
          userId: user.value.id,
          productId: product.value.id,
          quantity: quantity.value
        }
        
        await cartApi.addToCart(cartItem)
        ElMessage.success('已加入购物车')
      } catch (error) {
        console.error('加入购物车失败:', error)
        ElMessage.error('加入购物车失败')
      }
    }
    
    // 立即购买
    const buyNow = () => {
      ElMessage.warning('功能开发中，暂不支持立即购买')
    }
    
    // 获取商品评论
    const getProductComments = async () => {
      try {
        const productId = route.params.id
        const response = await reviewApi.getCommentsByProductId(productId, currentPage.value, pageSize.value)
        
        if (Array.isArray(response.data)) {
          comments.value = response.data
          totalComments.value = response.data.length
        } else {
          comments.value = response.data.records || []
          totalComments.value = response.data.total || 0
        }
        
        // 为每个评论获取用户名
        for (const comment of comments.value) {
          if (!comment.isAnonymous || comment.isAnonymous === 0) {
            comment.username = await getUsernameById(comment.userId)
          } else {
            comment.username = '匿名用户'
          }
        }
      } catch (error) {
        console.error('获取商品评论失败:', error)
        ElMessage.warning('获取评论失败')
        comments.value = []
        totalComments.value = 0
      }
    }
    
    // 分页改变
    const handlePageChange = (page) => {
      currentPage.value = page
      getProductComments()
    }
    
    // 获取头像URL
    const getAvatarUrl = (userId) => {
      return 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 48 48"><circle cx="24" cy="24" r="24" fill="%23e0e0e0"/><text x="24" y="30" font-family="Arial" font-size="18" fill="%23999" text-anchor="middle">U</text></svg>'
    }
    
    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleString('zh-CN')
    }
    
    // 解析规格属性
    const parseSpecifications = (specifications) => {
      if (!specifications) return {}
      try {
        if (typeof specifications === 'string') {
          return JSON.parse(specifications)
        }
        return specifications
      } catch (e) {
        console.error('解析规格属性失败:', e)
        return typeof specifications === 'string' ? { '解析错误': specifications } : specifications || {}
      }
    }
    
    // 获取用户名
    const getUsernameById = async (userId) => {
      if (!userId) return '匿名用户'
      
      try {
        const response = await userApi.getUserInfo(userId)
        const user = response.data
        return user && user.name ? user.name : '用户' + userId
      } catch (error) {
        console.error('获取用户信息失败:', error)
        return '用户' + userId
      }
    }
    
    // 获取评分百分比
    const getRatingPercentage = (rating) => {
      if (comments.value.length === 0) return 0
      const count = comments.value.filter(comment => comment.rating === rating).length
      return Math.round((count / comments.value.length) * 100)
    }
    
    onMounted(() => {
      getUserInfo()
      getProductDetail()
      getProductComments()
    })
    
    onBeforeUnmount(() => {
      // 组件卸载时停止轮播
      stopAutoplay()
    })
    
    // 在获取商品详情后启动轮播
    watch(
      () => imageList.value,
      (newImages) => {
        if (newImages && newImages.length > 0) {
          startAutoplay()
        }
      },
      { deep: true }
    )
    
    return {
      product,
      currentImageIndex,
      currentImage,
      imageList,
      quantity,
      selectedSkuId,
      selectedSku,
      comments,
      currentPage,
      pageSize,
      totalComments,
      activeTab,
      isFavorite,
      favoriteLoading,
      avgRating,
      sellingPoints,
      loadedImages,
      
      switchImage,
      handleImageError,
      handleThumbnailError,
      selectSku,
      addToCart,
      buyNow,
      toggleFavorite,
      getProductComments,
      handlePageChange,
      getAvatarUrl,
      formatDate,
      parseSpecifications,
      getRatingPercentage,
      handleMouseEnter,
      handleMouseLeave,
      onImageLoaded
    }
  }
}
</script>

<style scoped>
/* 全局样式 */
.product-detail-page {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  color: #1e293b;
  min-height: 100vh;
  position: relative;
}

/* 覆盖App.vue的背景色 */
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

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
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

.hero-container {
  position: relative;
  z-index: 1;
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
  max-width: 800px;
  margin: 0 auto;
  line-height: 1.6;
}

/* 商品主信息区域 */
.product-main-section {
  background-color: #121212;
  padding: 60px 0;
  border-bottom: 1px solid #222;
}

/* 图片展示区 */
.image-display-area {
  background-color: #1a1a1a;
  border-radius: 16px;
  padding: 32px;
  display: flex;
  flex-direction: column;
  gap: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  border: 1px solid #222;
}

.main-image-container {
  position: relative;
  width: 100%;
  height: 500px;
  border-radius: 12px;
  background-color: #0a0a0a;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.5);
  border: 1px solid #333;
  perspective: 1000px;
}

.image-stack-item {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  visibility: hidden;
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  transform: translateZ(0);
  z-index: 1;
}

.image-stack-item.active {
  opacity: 1;
  visibility: visible;
  z-index: 2;
  transform: translateZ(50px);
}

.main-product-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  background-color: #0a0a0a;
  transition: all 0.3s ease;
}

/* 确保图片加载时的平滑过渡 */
.image-stack-item:not(.active) {
  transition-delay: 0.1s;
}

/* 悬停效果 */
.main-image-container:hover {
  transform: scale(1.02);
  box-shadow: 0 8px 40px rgba(64, 158, 255, 0.2);
  transition: all 0.3s ease;
}

.image-error {
  width: 100%;
  height: 500px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: #1a1a1a;
  color: #666;
  border-radius: 12px;
  border: 1px dashed #333;
}

.image-error i {
  font-size: 64px;
  margin-bottom: 16px;
  color: #409eff;
}

/* 缩略图列表 */
.thumbnail-list {
  display: flex;
  gap: 16px;
  overflow-x: auto;
  padding: 12px 0;
  scrollbar-width: thin;
  scrollbar-color: #444 transparent;
}

.thumbnail-list::-webkit-scrollbar {
  height: 8px;
}

.thumbnail-list::-webkit-scrollbar-track {
  background: transparent;
}

.thumbnail-list::-webkit-scrollbar-thumb {
  background-color: #444;
  border-radius: 4px;
}

.thumbnail-item {
  width: 100px;
  height: 100px;
  border: 3px solid transparent;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  overflow: hidden;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
  background-color: #0a0a0a;
}

.thumbnail-item:hover {
  border-color: #409eff;
  transform: scale(1.1);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.3);
}

.thumbnail-item.active {
  border-color: #409eff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.2);
  background-color: rgba(64, 158, 255, 0.1);
}

.thumbnail-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumbnail-error {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #1a1a1a;
  color: #666;
}

.thumbnail-error i {
  font-size: 32px;
  color: #409eff;
}

/* 商品信息区 */
.product-info-area {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.product-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.brand-label {
  font-size: 14px;
  color: #888;
}

.brand-name {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
}

/* 价格区域 */
.price-section {
  background-color: rgba(245, 108, 108, 0.1);
  padding: 24px;
  border-radius: 12px;
  border: 1px solid rgba(245, 108, 108, 0.2);
}

.current-price {
  margin-bottom: 16px;
}

.price-value {
  font-size: 48px;
  font-weight: 700;
  color: #f56c6c;
  text-shadow: 0 2px 8px rgba(245, 108, 108, 0.3);
}

.promotions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.promotion-tag {
  background-color: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
  border-color: rgba(245, 108, 108, 0.3);
}

/* 核心参数 */
.core-params {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 16px;
  padding: 20px 0;
  border-top: 1px solid #222;
  border-bottom: 1px solid #222;
}

.param-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  text-align: center;
}

.param-label {
  font-size: 14px;
  color: #888;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.param-value {
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
}

/* SKU选择 */
.sku-selection {
  padding: 20px 0;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 20px 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-title::before {
  content: '';
  display: inline-block;
  width: 4px;
  height: 24px;
  background: linear-gradient(180deg, #409eff 0%, #66b1ff 100%);
  border-radius: 2px;
}

.sku-options {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.sku-option {
  padding: 16px 24px;
  border: 2px solid #333;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: #1a1a1a;
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 180px;
}

.sku-option:hover {
  border-color: #409eff;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.2);
  transform: translateY(-2px);
}

.sku-option.active {
  border-color: #409eff;
  background-color: rgba(64, 158, 255, 0.1);
  box-shadow: 0 4px 20px rgba(64, 158, 255, 0.3);
}

.sku-title {
  font-size: 16px;
  color: #ffffff;
  font-weight: 600;
}

.sku-price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: 700;
}

/* 数量选择 */
.quantity-section {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 20px 0;
  border-top: 1px solid #222;
  border-bottom: 1px solid #222;
}

.quantity-label {
  font-size: 18px;
  color: #ffffff;
  font-weight: 600;
  min-width: 80px;
}

.quantity-input {
  --el-input-number-bg-color: #1a1a1a;
  --el-input-number-border-color: #333;
  --el-input-number-hover-border-color: #409eff;
  --el-input-number-text-color: #ffffff;
  --el-input-number-button-bg-color: #222;
  --el-input-number-button-hover-bg-color: #333;
  border-radius: 8px;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 16px;
  margin: 24px 0;
  flex-wrap: wrap;
}

.action-btn {
  flex: 1;
  min-width: 180px;
  height: 56px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
}

.action-btn i {
  margin-right: 12px;
}

.add-to-cart-btn {
  background-color: rgba(64, 158, 255, 0.1);
  color: #409eff;
  border-color: rgba(64, 158, 255, 0.3);
}

.add-to-cart-btn:hover {
  background-color: rgba(64, 158, 255, 0.2);
  border-color: #409eff;
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.3);
}

.buy-now-btn {
  background-color: #409eff;
  border-color: #409eff;
}

.buy-now-btn:hover {
  background-color: #66b1ff;
  border-color: #66b1ff;
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(64, 158, 255, 0.4);
}

.favorite-btn {
  background-color: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
  border-color: rgba(245, 108, 108, 0.3);
}

.favorite-btn:hover {
  background-color: rgba(245, 108, 108, 0.2);
  border-color: #f56c6c;
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(245, 108, 108, 0.3);
}

/* 核心卖点区域 */
.selling-points-section {
  background-color: #1a1a1a;
  padding: 80px 0;
  border-bottom: 1px solid #222;
}

.section-main-title {
  font-size: 36px;
  font-weight: 700;
  color: #ffffff;
  text-align: center;
  margin: 0 0 60px 0;
  position: relative;
}

.section-main-title::after {
  content: '';
  display: block;
  width: 80px;
  height: 4px;
  background: linear-gradient(90deg, #409eff 0%, #66b1ff 100%);
  border-radius: 2px;
  margin: 20px auto 0;
}

.selling-points-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 32px;
}

.selling-point-item {
  background-color: #121212;
  padding: 32px;
  border-radius: 16px;
  border: 1px solid #222;
  transition: all 0.3s ease;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.selling-point-item::before {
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

.selling-point-item:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.4);
  border-color: #409eff;
}

.selling-point-item:hover::before {
  transform: scaleX(1);
}

.point-icon {
  font-size: 48px;
  margin-bottom: 20px;
  display: block;
}

.point-title {
  font-size: 20px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 12px 0;
}

.point-desc {
  font-size: 14px;
  color: #999;
  line-height: 1.6;
  margin: 0;
}

/* 商品详情标签页 */
.product-detail-tabs {
  background-color: #121212;
  padding: 60px 0;
}

.custom-tabs {
  --el-tabs-card-border-radius: 16px;
  --el-tabs-bg-color: #121212;
}

.custom-tabs :deep(.el-tabs__header) {
  background-color: #121212;
  border-bottom: 1px solid #222;
  margin-bottom: 32px;
}

.custom-tabs :deep(.el-tabs__nav-wrap) {
  background-color: #121212;
}

.custom-tabs :deep(.el-tabs__item) {
  margin: 0 16px 16px 0;
  border-radius: 8px;
  font-size: 18px;
  font-weight: 600;
  padding: 16px 32px;
  transition: all 0.3s ease;
  color: #888;
  background-color: #1a1a1a;
  border: 1px solid #222;
}

.custom-tabs :deep(.el-tabs__item:hover) {
  color: #409eff;
  border-color: #409eff;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.2);
}

.custom-tabs :deep(.el-tabs__item.is-active) {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  color: #fff;
  box-shadow: 0 4px 20px rgba(64, 158, 255, 0.4);
  border-color: #409eff;
}

.custom-tabs :deep(.el-tabs__content) {
  padding: 0;
}

/* 详情内容 */
.detail-content {
  display: flex;
  flex-direction: column;
  gap: 40px;
}

.detail-section, .specs-section, .attributes-section, .video-section {
  background-color: #1a1a1a;
  padding: 32px;
  border-radius: 16px;
  border: 1px solid #222;
  transition: all 0.3s ease;
}

.detail-section:hover, .specs-section:hover, .attributes-section:hover, .video-section:hover {
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  border-color: #333;
}

.detail-text {
  font-size: 16px;
  color: #b0b0b0;
  line-height: 1.8;
}

.detail-text p {
  margin: 0 0 16px 0;
}

.detail-text p:last-child {
  margin-bottom: 0;
}

/* 规格参数表 */
.specs-table {
  margin-top: 24px;
}

.specs-table :deep(.el-descriptions) {
  background-color: #121212;
  border-color: #222;
}

.specs-table :deep(.el-descriptions__label) {
  background-color: #1a1a1a;
  color: #ffffff;
  font-weight: 600;
  border-color: #222;
}

.specs-table :deep(.el-descriptions__content) {
  background-color: #1a1a1a;
  color: #b0b0b0;
  border-color: #222;
}

.no-specs {
  text-align: center;
  padding: 60px 24px;
  color: #666;
  font-size: 16px;
  background-color: #121212;
  border-radius: 12px;
  border: 1px dashed #333;
}

/* 属性网格 */
.attributes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-top: 24px;
}

.attribute-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 20px;
  background-color: #121212;
  border-radius: 12px;
  border: 1px solid #222;
  transition: all 0.3s ease;
}

.attribute-item:hover {
  background-color: rgba(64, 158, 255, 0.1);
  border-color: rgba(64, 158, 255, 0.3);
  transform: translateY(-2px);
}

.attribute-label {
  font-size: 14px;
  color: #888;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.attribute-value {
  font-size: 18px;
  color: #ffffff;
  font-weight: 600;
}

/* 视频区域 */
.video-player-container {
  width: 100%;
  padding-top: 56.25%; /* 16:9 宽高比 */
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  background-color: #000;
  margin-top: 24px;
  border: 1px solid #333;
}

.product-video {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border: none;
}

/* 评价内容 */
.reviews-content {
  display: flex;
  flex-direction: column;
  gap: 32px;
}

/* 评价统计 */
.reviews-summary {
  display: flex;
  gap: 40px;
  padding: 32px;
  background-color: #1a1a1a;
  border-radius: 16px;
  border: 1px solid #222;
  flex-wrap: wrap;
}

.overall-rating {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 24px;
  background-color: #121212;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
  min-width: 200px;
}

.rating-value {
  font-size: 56px;
  font-weight: 700;
  color: #f56c6c;
  line-height: 1;
}

.rating-stars {
  display: flex;
  align-items: center;
  gap: 8px;
}

.rating-count {
  font-size: 16px;
  color: #888;
}

/* 评价分布 */
.rating-distribution {
  flex: 1;
  min-width: 350px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 16px;
}

.rating-item {
  display: flex;
  align-items: center;
  gap: 16px;
}

.rating-level {
  font-size: 14px;
  color: #888;
  width: 50px;
  text-align: right;
}

.rating-percentage {
  font-size: 14px;
  color: #888;
  width: 50px;
  text-align: left;
}

.rating-item :deep(.el-progress-bar__outer) {
  background-color: #222;
  border-radius: 7px;
}

.rating-item :deep(.el-progress-bar__inner) {
  background: linear-gradient(90deg, #f56c6c 0%, #ff8787 100%);
}

/* 评价列表 */
.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.review-item {
  background-color: #1a1a1a;
  padding: 32px;
  border-radius: 16px;
  border: 1px solid #222;
  transition: all 0.3s ease;
}

.review-item:hover {
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  border-color: #333;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.reviewer-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.reviewer-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.reviewer-name {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
}

.review-time {
  font-size: 12px;
  color: #777;
}

.review-content {
  font-size: 16px;
  color: #b0b0b0;
  line-height: 1.7;
  margin-bottom: 20px;
  word-break: break-word;
}

/* 评价图片 */
.review-pictures {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.review-pic {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #333;
}

.review-pic:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.5);
  border-color: #409eff;
}

/* 商家回复 */
.review-reply {
  background-color: rgba(64, 158, 255, 0.1);
  padding: 20px;
  border-radius: 12px;
  border-left: 4px solid #409eff;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.reply-author {
  font-weight: 600;
  color: #409eff;
  font-size: 14px;
}

.reply-time {
  font-size: 12px;
  color: #777;
}

.reply-content {
  font-size: 14px;
  color: #b0b0b0;
  line-height: 1.6;
}

/* 无评价 */
.no-reviews {
  text-align: center;
  padding: 80px 24px;
  background-color: #1a1a1a;
  border-radius: 16px;
  border: 1px dashed #333;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  color: #666;
}

.no-reviews i {
  font-size: 80px;
  color: #409eff;
}

.no-reviews p {
  font-size: 20px;
  font-weight: 500;
  color: #888;
  margin: 0;
}

.no-reviews-tip {
  font-size: 14px;
  color: #666;
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

.custom-pagination :deep(.el-pagination) {
  --el-pagination-button-bg-color: #1a1a1a;
  --el-pagination-button-border-color: #333;
  --el-pagination-button-hover-border-color: #409eff;
  --el-pagination-button-hover-color: #409eff;
  --el-pagination-button-active-bg-color: #409eff;
  --el-pagination-button-active-color: #fff;
  --el-pagination-button-active-border-color: #409eff;
  --el-pagination-text-color: #888;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .hero-title {
    font-size: 36px;
  }
  
  .hero-subtitle {
    font-size: 16px;
  }
  
  .main-product-image {
    height: 400px;
  }
  
  .image-error {
    height: 400px;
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
  
  .product-main-section {
    padding: 40px 0;
  }
  
  .container {
    padding: 0 16px;
  }
  
  .image-display-area {
    padding: 16px;
  }
  
  .main-product-image {
    height: 300px;
  }
  
  .image-error {
    height: 300px;
  }
  
  .thumbnail-item {
    width: 80px;
    height: 80px;
  }
  
  .price-value {
    font-size: 36px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .action-btn {
    width: 100%;
  }
  
  .selling-points-section {
    padding: 40px 0;
  }
  
  .section-main-title {
    font-size: 28px;
  }
  
  .selling-points-grid {
    grid-template-columns: 1fr;
  }
  
  .reviews-summary {
    flex-direction: column;
    gap: 24px;
  }
  
  .rating-distribution {
    width: 100%;
    min-width: auto;
  }
  
  .review-item {
    padding: 20px;
  }
}
</style>
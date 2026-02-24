<template>
  <div class="favorites-container">
    <el-card class="favorites-card">
      <template #header>
        <div class="favorites-header">
          <span class="favorites-title">⭐ 我的收藏</span>
        </div>
      </template>
      
      <div v-if="favorites.length > 0" class="favorites-grid">
      <div 
        v-for="favorite in favorites" 
        :key="favorite.id" 
        class="favorite-item"
      >
        <div class="product-card">
          <img 
            :src="getFirstImage(favorite.product?.pictures)" 
            :alt="favorite.product?.name || '收藏商品'" 
            class="product-image"
            @error="handleImageError"
          />
          <div class="product-info">
            <h3 class="product-name">{{ favorite.product?.name || '商品信息暂不可用' }}</h3>
            <p class="product-price">¥{{ favorite.product?.listPrice || favorite.product?.price || '价格暂未获取' }}</p>
            <p class="product-description">{{ favorite.product?.description || '暂无商品描述' }}</p>
            <div class="product-actions">
              <el-button 
                type="danger" 
                size="small"
                @click="removeFavorite(favorite.spuId)"
                class="action-btn cancel-btn"
              >
                取消收藏
              </el-button>
              <el-button 
                type="primary" 
                size="small"
                @click="goToProductDetail(favorite.product?.id || favorite.spuId)"
                class="action-btn view-btn"
              >
                查看商品
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div v-else class="no-favorites">
      <div class="empty-icon">️</div>
      <p>暂无收藏商品，快去发现心仪好物吧~</p>
    </div>
    
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="currentPage"
      :page-sizes="[8, 16, 24, 32]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      class="pagination"
      v-if="total > 0"
    >
    </el-pagination>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { favoriteApi } from '@/api'
import { getFirstImageUrl } from '@/utils/mediaUtils'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'FavoritesList',
  setup() {
    const router = useRouter()
    
    const favorites = ref([])
    const currentPage = ref(1)
    const pageSize = ref(8)
    const total = ref(0)
    const user = ref(null)
    
    // 获取用户信息
    const getUserInfo = () => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        try {
          user.value = JSON.parse(userStr)
        } catch (e) {
          console.error('解析用户信息失败:', e)
        }
      } else {
        // 不强制跳转，而是显示提示
        console.log('请先登录以查看收藏列表')
      }
    }
    
    // 获取收藏列表
    const getFavorites = async () => {
      if (!user.value || !user.value.id) {
        return
      }
      
      try {
        const response = await favoriteApi.getFavoritesByUser(
          user.value.id, 
          currentPage.value, 
          pageSize.value
        )
        favorites.value = response.data.records || []
        total.value = response.data.total || 0
      } catch (error) {
        console.error('获取收藏列表失败:', error)
        ElMessage.error('获取收藏列表失败')
      }
    }
    
    // 删除收藏
    const removeFavorite = async (spuId) => {
      try {
        await ElMessageBox.confirm(
          '确定要取消收藏该商品吗？',
          '取消收藏',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        await favoriteApi.removeFavorite(user.value.id, spuId)
        ElMessage.success('已取消收藏')
        // 重新获取收藏列表
        await getFavorites()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('取消收藏失败:', error)
          ElMessage.error('取消收藏失败')
        }
      }
    }
    
    // 跳转到商品详情
    const goToProductDetail = (productId) => {
      router.push(`/product/${productId}`)
    }
    
    // 获取第一张图片
    const getFirstImage = (pictures) => {
      return getFirstImageUrl(pictures)
    }
    
    // 图片加载错误处理
    const handleImageError = (event) => {
      event.target.src = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="200" height="200" viewBox="0 0 200 200"><rect width="200" height="200" fill="#f0f0f0"/><text x="100" y="100" font-family="Arial" font-size="14" fill="#999" text-anchor="middle" dominant-baseline="middle">图片加载失败</text></svg>';
    }
    
    // 分页大小改变
    const handleSizeChange = (size) => {
      pageSize.value = size
      getFavorites()
    }
    
    // 当前页改变
    const handleCurrentChange = (page) => {
      currentPage.value = page
      getFavorites()
    }
    
    onMounted(() => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        getUserInfo()
        getFavorites()
      }
    })
    
    return {
      favorites,
      currentPage,
      pageSize,
      total,
      removeFavorite,
      goToProductDetail,
      getFirstImage,
      handleImageError,
      handleSizeChange,
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
/* 收藏页面 - 现代化渐变风格 */
.favorites-container {
  padding: 24px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: calc(100vh - 120px);
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.favorites-card {
  border-radius: 16px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.1);
  margin-bottom: 0;
  border: 1px solid #e2e8f0;
  background: white;
  overflow: hidden;
}

.favorites-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.favorites-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.favorites-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 28px;
  margin-bottom: 32px;
}

.favorite-item {
  border-radius: 12px;
  overflow: hidden;
  perspective: 1000px;
}

.product-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  height: 100%;
  position: relative;
  overflow: hidden;
}

.product-card:before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(135deg, #3b82f6, #60a5fa);
  transform: scaleX(0);
  transition: transform 0.3s ease;
}

.product-card:hover:before {
  transform: scaleX(1);
}

.product-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
  border-color: #3b82f6;
}

.product-image {
  width: 100%;
  height: 220px;
  object-fit: cover;
  border-radius: 8px 8px 0 0;
  margin-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
  transition: all 0.3s ease;
}

.product-card:hover .product-image {
  transform: scale(1.05);
  filter: brightness(1.05);
}

.product-info {
  flex: 1;
  padding: 0 20px 20px;
  color: #334155;
  position: relative;
  z-index: 1;
}

.product-name {
  color: #1e293b;
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.product-price {
  font-size: 22px;
  color: #3b82f6;
  font-weight: 700;
  margin: 12px 0;
}

.product-description {
  font-size: 14px;
  color: #64748b;
  margin: 12px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}

.product-actions {
  margin-top: 20px;
  display: flex;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #f1f5f9;
}

.action-btn {
  flex: 1;
  border-radius: 8px;
  transition: all 0.3s ease;
  height: 44px;
  font-weight: 600;
  font-size: 14px;
}

.cancel-btn {
  background: #fef2f2;
  border-color: #fecaca;
  color: #dc2626;
  border-width: 2px;
}

.cancel-btn:hover {
  background: #fee2e2;
  box-shadow: 0 0 12px rgba(220, 38, 38, 0.2);
  transform: translateY(-2px);
}

.view-btn {
  background: linear-gradient(135deg, #3b82f6, #60a5fa);
  border: none;
  color: white;
  font-weight: 700;
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.3);
}

.view-btn:hover {
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.4);
}

.no-favorites {
  text-align: center;
  padding: 80px 20px;
  color: #64748b;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  margin-bottom: 32px;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
  color: #3b82f6;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
}

.no-favorites p {
  font-size: 18px;
  margin-bottom: 24px;
  color: #64748b;
  font-weight: 500;
}

.pagination {
  margin-top: 32px;
  text-align: center;
  padding: 24px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

/* 分页组件样式覆盖 */
:deep(.el-pagination) {
  color: #64748b;
}

:deep(.el-pagination .el-pagination__total) {
  color: #64748b;
}

:deep(.el-pagination .el-pagination__item) {
  background: white;
  border-color: #cbd5e1;
  color: #64748b;
  border-radius: 6px;
  margin: 0 4px;
  transition: all 0.3s ease;
}

:deep(.el-pagination .el-pagination__item:hover) {
  border-color: #3b82f6;
  color: #3b82f6;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.2);
}

:deep(.el-pagination .el-pagination__item.active) {
  background: linear-gradient(135deg, #3b82f6, #60a5fa);
  border-color: #3b82f6;
  color: white;
  font-weight: 700;
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.3);
}

:deep(.el-pagination .el-pagination__prev),
:deep(.el-pagination .el-pagination__next) {
  background: white;
  border-color: #cbd5e1;
  color: #64748b;
  border-radius: 6px;
  transition: all 0.3s ease;
}

:deep(.el-pagination .el-pagination__prev:hover),
:deep(.el-pagination .el-pagination__next:hover) {
  border-color: #3b82f6;
  color: #3b82f6;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.2);
}

:deep(.el-select .el-input__wrapper) {
  background: white;
  border-color: #cbd5e1;
}

:deep(.el-select .el-input__inner) {
  color: #64748b;
}
</style>
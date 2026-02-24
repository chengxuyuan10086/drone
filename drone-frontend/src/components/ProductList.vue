<template>
  <div class="product-list">
    <!-- 搜索和筛选区域 -->
    <div class="search-filter-container">
      <el-row :gutter="20">
        <!-- 左侧分类树 -->
        <el-col :span="5">
          <el-card class="filter-card">
            <h3 class="filter-title">商品分类</h3>
            <el-tree
              :data="categories"
              :props="categoryProps"
              @node-click="handleCategoryClick"
              :default-expanded-keys="expandedCategoryIds"
              :expanded-keys="expandedCategoryIds"
              class="category-tree"
            ></el-tree>
          </el-card>
        </el-col>
        
        <!-- 右侧搜索和商品列表 -->
        <el-col :span="19">
          <!-- 搜索栏 -->
          <div class="search-container">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索商品名称、关键词..."
              class="search-input"
              @keyup.enter="handleSearch"
              clearable
              :prefix-icon="Search"
            >
            </el-input>
            <el-button type="primary" class="search-btn" @click="handleSearch">
              <span>搜索</span>
            </el-button>
          </div>
          
          <!-- 商品列表 -->
          <div class="products-grid" :class="{ 'empty-grid': products.length === 0 }">
            <template v-if="products.length > 0">
              <div v-for="product in products" :key="product.id" class="product-wrapper">
                <el-card class="product-card" @click="goToProductDetail(product.id)">
                <div class="image-container">
                  <img
                    :src="getFirstImage(product.pictures)"
                    :alt="product.name"
                    class="product-image"
                    @error="handleImageError"
                  />
                  <div class="favorite-btn" @click.stop="toggleFavorite(product.id)">
                    <el-button
                      :type="isFavorite(product.id) ? 'danger' : 'default'"
                      size="small"
                      :icon="Star"
                      circle
                    >
                    </el-button>
                  </div>
                </div>
                <div class="product-info">
                  <h3 class="product-name">{{ product.name }}</h3>
                  <p class="product-price">¥{{ product.listPrice || product.price }}</p>
                  <p class="product-description">{{ product.description }}</p>
                </div>
              </el-card>
              </div>
            </template>
            <div v-else class="empty-state">
              <el-empty description="该分类下暂无商品" />
            </div>
          </div>
          
          <!-- 分页 -->
          <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="currentPage"
      :page-sizes="[6, 12, 18, 24]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      class="pagination"
    >
          </el-pagination>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { productApi, favoriteApi, categoryApi } from '@/api'
import { getFirstImageUrl } from '@/utils/mediaUtils'
import { Star, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

export default {
  name: 'ProductList',
  setup() {
    const router = useRouter()
    const route = useRoute()

    const products = ref([])
    const currentPage = ref(1)
    const pageSize = ref(6)
    const total = ref(0)
    
    // 搜索和分类相关
    const searchKeyword = ref('')
    const selectedCategoryId = ref(null)
    const selectedCategoryPath = ref([]) // 存储当前分类的完整路径
    const expandedCategoryIds = ref([0]) // 分类树展开的节点，默认展开根节点
    const categories = ref([])
    const categoryProps = ref({
      label: 'name',
      children: 'children',
      id: 'id',
      value: 'id'
    })

    // 收藏相关
    const user = ref(null)
    const favoriteMap = ref({}) // 存储商品ID和收藏状态的映射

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

    // 获取商品列表
    const getProductList = async () => {
      try {
        // 根据路由参数获取不同类型的列表
        let response
        if (route.name === 'HotProducts') {
          // 获取热门商品
          response = await productApi.getHotProducts(pageSize.value)
          total.value = response.data.length
          products.value = response.data
        } else if (route.name === 'RecommendedProducts') {
          // 获取推荐商品
          response = await productApi.getRecommendedProducts(pageSize.value)
          total.value = response.data.length
          products.value = response.data
        } else {
          // 其他情况，根据搜索关键词和分类ID获取商品
          // 优先使用本地selectedCategoryId，如果没有则使用路由参数
          const categoryId = selectedCategoryId.value || route.params.categoryId
          
          // 构建搜索关键词，优先使用本地searchKeyword
          const keyword = searchKeyword.value || ''
          
          if (categoryId && keyword) {
            // 如果同时有分类ID和关键词，优先使用分类ID，但可以在后端支持关键词过滤
            // 这里暂时只按分类搜索，如果后端支持可以扩展
            response = await productApi.getProductsByCategory(categoryId, currentPage.value, pageSize.value)
            // 如果后端支持关键词过滤，可以在这里添加
          } else if (categoryId) {
            // 根据分类搜索商品
            response = await productApi.getProductsByCategory(categoryId, currentPage.value, pageSize.value)
          } else if (keyword) {
            // 根据关键词搜索所有商品
            response = await productApi.searchProducts(keyword, currentPage.value, pageSize.value)
          } else {
            // 如果都没有，获取所有商品
            response = await productApi.searchProducts('', currentPage.value, pageSize.value)
          }
          total.value = response.data.total
          products.value = response.data.records
        }

        // 检查每个商品的收藏状态
        if (user.value && user.value.id) {
          await checkFavoritesStatus()
        }
      } catch (error) {
        console.error('获取商品列表失败:', error)
        // 显示错误消息
        if (error.code) {
          console.error(`业务错误 [${error.code}]:`, error.message);
        }
      }
    }
    
    // 获取商品分类树
    const getCategories = async () => {
      try {
        const response = await categoryApi.getCategoryTree()
        console.log('获取到的分类数据:', response.data)
        // 格式化分类数据，添加根节点
        categories.value = [{
          id: 0,
          name: '全部分类',
          children: response.data
        }]
        console.log('格式化后的分类数据:', categories.value)
      } catch (error) {
        console.error('获取分类树失败:', error)
      }
    }
    
    // 处理分类点击
    const handleCategoryClick = (data) => {
      console.log('点击分类:', data)
      selectedCategoryId.value = data.id === 0 ? null : data.id
      console.log('selectedCategoryId:', selectedCategoryId.value)
      
      // 更新分类树的展开路径
      const path = findCategoryPath(data)
      selectedCategoryPath.value = path
      console.log('分类路径:', path)
      
      // 更新展开的节点ID，包括路径上的所有节点
      const newExpandedIds = path.map(cat => cat.id)
      expandedCategoryIds.value = newExpandedIds.length > 0 ? newExpandedIds : [0]
      console.log('展开的节点:', expandedCategoryIds.value)
      
      currentPage.value = 1 // 切换分类时重置到第一页
      getProductList()
    }
    
    // 查找分类的完整路径
    const findCategoryPath = (targetCategory, currentPath = [], visitedIds = new Set()) => {
      // 如果当前路径中已包含目标ID，或者已访问的ID中包含目标ID，说明已找到
      if (currentPath.some(cat => cat.id === targetCategory.id)) {
        return currentPath
      }
      
      // 如果已访问的ID中包含当前节点ID，说明存在循环引用，跳过
      if (visitedIds.has(targetCategory.id)) {
        return []
      }
      
      // 标记当前目标ID为已访问
      visitedIds.add(targetCategory.id)
      
      for (const category of categories.value) {
        const path = [...currentPath, category]
        if (category.id === targetCategory.id) {
          return path
        }
        if (category.children && category.children.length > 0) {
          const result = findCategoryPath(targetCategory, path, visitedIds)
          if (result.length > 0) {
            return result
          }
        }
      }
      return []
    }
    
    // 处理搜索
    const handleSearch = () => {
      currentPage.value = 1 // 搜索时重置到第一页
      getProductList()
    }

    // 检查多个商品的收藏状态
    const checkFavoritesStatus = async () => {
      if (!user.value || !user.value.id || products.value.length === 0) {
        return
      }

      for (const product of products.value) {
        try {
          const response = await favoriteApi.isFavorite(user.value.id, product.id)
          favoriteMap.value[product.id] = response.data
        } catch (error) {
          console.error(`检查商品${product.id}收藏状态失败:`, error)
          // 对于收藏检查失败，不应该影响整体应用状态
          // 只有在明确是认证错误时才需要特殊处理
          if (error.response && error.response.status === 401) {
            // 如果是认证错误，但用户实际是登录的，可能是token问题
            // 这里不改变收藏状态，保持默认值
            console.warn(`收藏服务认证失败，但不影响页面状态，商品ID: ${product.id}`)
          }
          favoriteMap.value[product.id] = false
        }
      }
    }

    // 检查单个商品是否已收藏
    const isFavorite = (productId) => {
      return favoriteMap.value[productId] || false
    }

    // 切换收藏状态
    const toggleFavorite = async (productId) => {
      if (!user.value || !user.value.id) {
        ElMessage.warning('请先登录')
        return
      }

      try {
        if (isFavorite(productId)) {
          // 取消收藏
          await favoriteApi.removeFavorite(user.value.id, productId)
          favoriteMap.value[productId] = false
          ElMessage.success('已取消收藏')
        } else {
          // 添加收藏
          await favoriteApi.addFavorite(user.value.id, productId)
          favoriteMap.value[productId] = true
          ElMessage.success('收藏成功')
        }
      } catch (error) {
        console.error('操作收藏失败:', error)
        ElMessage.error('操作失败，请稍后重试')
      }
    }

    // 跳转到商品详情页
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
      getProductList()
    }

    // 当前页改变
    const handleCurrentChange = (page) => {
      currentPage.value = page
      getProductList()
    }

    onMounted(() => {
      getUserInfo()
      getCategories()
      getProductList()
    })

    return {
      products,
      currentPage,
      pageSize,
      total,
      user,
      favoriteMap,
      isFavorite,
      getFirstImage,
      goToProductDetail,
      handleSizeChange,
      handleCurrentChange,
      handleImageError,
      toggleFavorite,
      Star,
      Search,
      // 搜索和分类相关
      searchKeyword,
      selectedCategoryId,
      expandedCategoryIds,
      categories,
      categoryProps,
      handleCategoryClick,
      handleSearch
    }
  }
}
</script>

<style scoped>
.product-list {
  padding: 24px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: calc(100vh - 120px);
}

/* 搜索和筛选容器 */
.search-filter-container {
  width: 100%;
}

/* 左侧分类区域 */
.filter-card {
  margin-bottom: 20px;
  height: fit-content;
}

.filter-title {
  margin: 0 0 15px 0;
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.category-tree {
  max-height: 500px;
  overflow-y: auto;
}

/* 右侧内容区域样式 */
.el-col-19 {
  min-width: 0;
}

/* 搜索容器样式 */
.search-container {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.search-input {
  flex: 1;
  height: 40px;
}

.search-input :deep(.el-input__wrapper) {
  background-color: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  box-shadow: none;
  transition: all 0.3s ease;
}

.search-input :deep(.el-input__wrapper:hover) {
  border-color: #c0c4cc;
}

.search-input :deep(.el-input__wrapper:focus-within) {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
}

.search-input :deep(.el-input__inner) {
  color: #333;
  font-size: 14px;
  height: 38px;
  line-height: 38px;
}

.search-input :deep(.el-input__inner::placeholder) {
  color: #c0c4cc;
}

.search-input :deep(.el-input__prefix) {
  display: flex;
  align-items: center;
  padding-left: 12px;
}

.search-icon {
  color: #909399;
  font-size: 16px;
}

.search-btn {
  height: 40px;
  padding: 0 20px;
  background-color: #409eff;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.search-btn:hover {
  background-color: #66b1ff;
}

.search-btn:active {
  background-color: #3a8ee6;
}

/* 商品网格 */
.products-grid {
  margin-bottom: 20px;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  min-height: 300px;
}

/* 商品包装器样式 */
.product-wrapper {
  display: flex;
  flex-direction: column;
}

/* 空状态样式 */
.empty-state {
  grid-column: 1 / -1;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 300px;
}

/* 商品卡片样式 */
.product-card {
  cursor: pointer;
  transition: all 0.3s ease;
  margin-bottom: 0;
  position: relative;
  height: 100%;
  flex: 1;
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid #e2e8f0;
}

.product-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 0 12px 30px rgba(59, 130, 246, 0.15);
  border-color: #3b82f6;
}

.image-container {
  text-align: center;
  padding: 10px;
  position: relative;
}

.favorite-btn {
  position: absolute;
  top: 10px;
  right: 10px;
  z-index: 10;
}

.product-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 4px;
}

.product-info {
  padding: 15px;
}

.product-name {
  margin: 0 0 10px 0;
  font-size: 16px;
  font-weight: bold;
  color: #333;
  height: 40px;
  overflow: hidden;
}

.product-price {
  margin: 0 0 10px 0;
  font-size: 18px;
  color: #e74c3c;
  font-weight: bold;
}

.product-description {
  margin: 0;
  font-size: 14px;
  color: #666;
  height: 60px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

/* 分页样式 */
.pagination {
  margin-top: 20px;
  text-align: center;
}
</style>
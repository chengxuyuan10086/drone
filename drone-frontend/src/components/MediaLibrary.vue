<template>
  <div class="media-library">
    <h2>素材库</h2>
    
    <!-- 筛选条件 -->
    <div class="filter-section">
      <el-select v-model="selectedCategory" placeholder="请选择分类" clearable @change="loadMedia">
        <el-option label="全部分类" value=""></el-option>
        <el-option label="Banner" value="banner"></el-option>
        <el-option label="产品图片" value="product"></el-option>
        <el-option label="视频" value="video"></el-option>
        <el-option label="文档" value="document"></el-option>
      </el-select>
      
      <el-select v-model="selectedFileType" placeholder="请选择文件类型" clearable @change="loadMedia">
        <el-option label="全部类型" value=""></el-option>
        <el-option label="图片" :value="1"></el-option>
        <el-option label="视频" :value="2"></el-option>
        <el-option label="文档" :value="3"></el-option>
      </el-select>
      
      <el-input
        v-model="searchKeyword"
        placeholder="搜索文件名"
        style="width: 200px; margin-left: 10px;"
        @keyup.enter="searchMedia"
      >
        <template #append>
          <el-button icon="el-icon-search" @click="searchMedia"></el-button>
        </template>
      </el-input>
      
      <el-button type="primary" @click="loadMedia" style="margin-left: 10px;">刷新</el-button>
    </div>
    
    <!-- 媒体列表 -->
    <div class="media-grid">
      <div 
        v-for="media in mediaList" 
        :key="media.id" 
        class="media-item"
        @click="selectMedia(media)"
      >
        <div class="media-preview">
          <!-- 图片预览 -->
          <img 
            v-if="media.fileType === 1" 
            :src="media.fileUrl" 
            :alt="media.fileName"
            class="media-image"
            @error="handleImageError"
          >
          
          <!-- 视频预览 -->
          <div v-else-if="media.fileType === 2" class="media-video">
            <i class="el-icon-video-play"></i>
            <span>视频文件</span>
          </div>
          
          <!-- 文档预览 -->
          <div v-else class="media-document">
            <i class="el-icon-document"></i>
            <span>文档文件</span>
          </div>
        </div>
        
        <div class="media-info">
          <div class="media-name" :title="media.fileName">
            {{ media.fileName }}
          </div>
          <div class="media-meta">
            <span>分类: {{ media.category }}</span>
            <span>类型: {{ getFileTypeName(media.fileType) }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="currentPage"
        @current-change="handlePageChange"
      />
    </div>
    
    <!-- 选中媒体详情 -->
    <div v-if="selectedMedia" class="selected-media">
      <h3>选中的媒体</h3>
      <div class="media-detail">
        <img v-if="selectedMedia.fileType === 1" :src="selectedMedia.fileUrl" :alt="selectedMedia.fileName">
        <div v-else>
          <p>文件名: {{ selectedMedia.fileName }}</p>
          <p>URL: {{ selectedMedia.fileUrl }}</p>
        </div>
      </div>
      <el-button type="primary" @click="useMedia">使用此媒体</el-button>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { mediaLibraryApi } from '../api/index.js'
import { ElMessage } from 'element-plus'

export default {
  name: 'MediaLibrary',
  emits: ['media-selected'],
  setup(props, { emit }) {
    // 响应式数据
    const mediaList = ref([])
    const selectedMedia = ref(null)
    const selectedCategory = ref('')
    const selectedFileType = ref('')
    const searchKeyword = ref('')
    const total = ref(0)
    const pageSize = ref(20)
    const currentPage = ref(1)
    
    // 加载媒体列表
    const loadMedia = async () => {
      try {
        let response;
        
        if (selectedCategory.value && selectedFileType.value) {
          // 同时按分类和文件类型筛选
          response = await mediaLibraryApi.getMediaByCategoryAndType(
            selectedCategory.value, 
            selectedFileType.value
          )
        } else if (selectedCategory.value) {
          // 按分类筛选
          response = await mediaLibraryApi.getMediaByCategory(selectedCategory.value)
        } else if (selectedFileType.value) {
          // 按文件类型筛选
          response = await mediaLibraryApi.getMediaByFileType(selectedFileType.value)
        } else {
          // 获取所有媒体
          response = await mediaLibraryApi.getAllMedia()
        }
        
        mediaList.value = response.data
        total.value = response.data.length
      } catch (error) {
        ElMessage.error('加载媒体失败: ' + error.message)
      }
    }
    
    // 搜索媒体
    const searchMedia = async () => {
      if (!searchKeyword.value.trim()) {
        loadMedia()
        return
      }
      
      try {
        const response = await mediaLibraryApi.searchMedia(searchKeyword.value)
        mediaList.value = response.data
        total.value = response.data.length
      } catch (error) {
        ElMessage.error('搜索媒体失败: ' + error.message)
      }
    }
    
    // 处理分页变化
    const handlePageChange = (page) => {
      currentPage.value = page
      // 这里可以实现分页逻辑
      loadMedia()
    }
    
    // 选择媒体
    const selectMedia = (media) => {
      selectedMedia.value = media
    }
    
    // 使用媒体
    const useMedia = () => {
      if (selectedMedia.value) {
        emit('media-selected', selectedMedia.value)
        ElMessage.success('已选择媒体: ' + selectedMedia.value.fileName)
      }
    }
    
    // 获取文件类型名称
    const getFileTypeName = (fileType) => {
      switch (fileType) {
        case 1: return '图片'
        case 2: return '视频'
        case 3: return '文档'
        default: return '未知'
      }
    }
    
    // 图片加载错误处理
    const handleImageError = (event) => {
      event.target.src = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="200" height="200" viewBox="0 0 200 200"><rect width="200" height="200" fill="#f0f0f0"/><text x="100" y="100" font-family="Arial" font-size="14" fill="#999" text-anchor="middle" dominant-baseline="middle">图片加载失败</text></svg>';
    }
    
    // 组件挂载时加载数据
    onMounted(() => {
      loadMedia()
    })
    
    return {
      mediaList,
      selectedMedia,
      selectedCategory,
      selectedFileType,
      searchKeyword,
      total,
      pageSize,
      currentPage,
      loadMedia,
      searchMedia,
      handlePageChange,
      selectMedia,
      useMedia,
      getFileTypeName,
      handleImageError
    }
  }
}
</script>

<style scoped>
.media-library {
  padding: 20px;
}

.filter-section {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 10px;
}

.media-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 15px;
  margin-bottom: 20px;
}

.media-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.media-item:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.media-preview {
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  overflow: hidden;
}

.media-image {
  max-width: 100%;
  max-height: 100%;
  object-fit: cover;
}

.media-video, .media-document {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #909399;
}

.media-video i, .media-document i {
  font-size: 32px;
  margin-bottom: 5px;
}

.media-info {
  padding: 10px;
}

.media-name {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.media-meta {
  font-size: 12px;
  color: #909399;
}

.media-meta span {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
}

.selected-media {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.media-detail img {
  max-width: 100%;
  max-height: 300px;
  object-fit: contain;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
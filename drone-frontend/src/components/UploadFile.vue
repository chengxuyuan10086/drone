<template>
  <div class="upload-container">
    <el-upload
      class="upload-demo"
      :action="uploadUrl"
      :headers="authHeaders"
      :on-success="handleSuccess"
      :on-error="handleError"
      :before-upload="beforeUpload"
      :file-list="fileList"
      :multiple="multiple"
      :limit="limit"
      :accept="accept"
      :on-exceed="handleExceed"
      :on-change="handleChange"
      :auto-upload="false"
      :http-request="customUpload"
    >
      <slot name="trigger">
        <el-button type="primary" :icon="Upload">点击上传</el-button>
      </slot>
      <template #tip>
        <div class="el-upload__tip">
          <slot name="tip">
            {{ tipText }}
          </slot>
        </div>
      </template>
    </el-upload>
    
    <div v-if="uploadedFiles.length > 0" class="uploaded-files">
      <h4>已上传文件</h4>
      <div class="file-list">
        <div 
          v-for="(file, index) in uploadedFiles" 
          :key="index" 
          class="file-item"
          :class="{ 'file-image': file.fileType === 1, 'file-video': file.fileType === 2 }"
        >
          <div class="file-info">
            <div class="file-name">{{ file.fileName }}</div>
            <div class="file-url">
              <a :href="file.fileUrl" target="_blank">{{ file.fileUrl }}</a>
            </div>
          </div>
          <el-button 
            type="danger" 
            size="small" 
            @click="removeFile(index)"
            :icon="Delete"
          >
            删除
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed } from 'vue'
import { Upload, Delete } from '@element-plus/icons-vue'
import { mediaLibraryApi } from '../api/index.js'
import { ElMessage } from 'element-plus'

export default {
  name: 'UploadFile',
  props: {
    // 上传的分类
    category: {
      type: String,
      default: 'default'
    },
    // 是否支持多文件上传
    multiple: {
      type: Boolean,
      default: false
    },
    // 文件上传数量限制
    limit: {
      type: Number,
      default: 1
    },
    // 接受的文件类型
    accept: {
      type: String,
      default: '' // 例如: 'image/*,video/*,.pdf'
    },
    // 上传者ID
    uploaderId: {
      type: Number,
      default: 0
    },
    // 初始文件列表
    initialFiles: {
      type: Array,
      default: () => []
    }
  },
  emits: ['upload-success', 'upload-error', 'file-change'],
  setup(props, { emit }) {
    const fileList = ref([])
    const uploadedFiles = ref([...props.initialFiles])
    const uploadUrl = ref('') // 不使用action，使用自定义上传

    // 认证头部
    const authHeaders = computed(() => {
      const user = localStorage.getItem('user')
      if (user) {
        const userData = JSON.parse(user)
        return {
          'Authorization': `Bearer ${userData.token}`
        }
      }
      return {}
    })

    // 根据accept属性生成提示文本
    const tipText = computed(() => {
      if (props.accept.includes('image')) {
        return '支持上传图片文件，如：JPG, PNG, GIF, WEBP 等'
      } else if (props.accept.includes('video')) {
        return '支持上传视频文件，如：MP4, AVI, MOV, MKV 等'
      } else {
        return '支持上传文件，具体类型请参考接受类型'
      }
    })

    // 自定义上传方法
    const customUpload = async (options) => {
      try {
        const response = await mediaLibraryApi.uploadFile(
          options.file,
          props.category,
          props.uploaderId
        )
        
        if (response.data) {
          uploadedFiles.value.push(response.data)
          emit('upload-success', response.data)
          emit('file-change', [...uploadedFiles.value])
          ElMessage.success('文件上传成功')
        } else {
          ElMessage.error('文件上传失败')
          emit('upload-error', '上传失败')
        }
      } catch (error) {
        console.error('上传错误:', error)
        ElMessage.error('文件上传失败: ' + error.message)
        emit('upload-error', error)
      }
    }

    // 文件状态改变时的处理
    const handleChange = (file, fileList) => {
      // 这里可以处理文件列表的变化
    }

    // 上传成功处理
    const handleSuccess = (response, file, fileList) => {
      // 这个方法不会被调用，因为我们使用了自定义上传
    }

    // 上传失败处理
    const handleError = (error, file, fileList) => {
      // 这个方法不会被调用，因为我们使用了自定义上传
    }

    // 上传前的检查
    const beforeUpload = (file) => {
      // 检查文件类型
      if (props.accept) {
        const acceptTypes = props.accept.split(',').map(type => type.trim())
        const fileType = file.type
        const fileName = file.name.toLowerCase()
        
        const isValidType = acceptTypes.some(acceptType => {
          if (acceptType.startsWith('.')) {
            // 检查文件扩展名
            return fileName.endsWith(acceptType.toLowerCase())
          } else if (acceptType.endsWith('/*')) {
            // 检查MIME类型前缀
            const mimeTypePrefix = acceptType.slice(0, -1) // 去掉 '*'
            return fileType.startsWith(mimeTypePrefix)
          } else {
            // 精确匹配MIME类型
            return fileType === acceptType
          }
        })
        
        if (!isValidType) {
          ElMessage.error(`不支持的文件类型: ${file.type}`)
          return false
        }
      }
      
      // 检查文件大小（限制为100MB）
      const isLt100M = file.size / 1024 / 1024 < 100
      if (!isLt100M) {
        ElMessage.error('文件大小不能超过 100MB!')
        return false
      }
      
      return true
    }

    // 文件超出限制时的处理
    const handleExceed = (files, fileList) => {
      ElMessage.warning(`当前限制选择 ${props.limit} 个文件`)
    }

    // 删除已上传的文件
    const removeFile = (index) => {
      uploadedFiles.value.splice(index, 1)
      emit('file-change', [...uploadedFiles.value])
      ElMessage.success('文件已删除')
    }

    return {
      Upload,
      Delete,
      fileList,
      uploadedFiles,
      uploadUrl,
      authHeaders,
      tipText,
      customUpload,
      handleChange,
      handleSuccess,
      handleError,
      beforeUpload,
      handleExceed,
      removeFile
    }
  }
}
</script>

<style scoped>
.upload-container {
  width: 100%;
}

.uploaded-files {
  margin-top: 20px;
}

.file-list {
  margin-top: 10px;
}

.file-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 10px;
  background-color: #fafafa;
}

.file-item.file-image {
  border-left: 4px solid #409eff;
}

.file-item.file-video {
  border-left: 4px solid #f56c6c;
}

.file-info {
  flex: 1;
}

.file-name {
  font-weight: 500;
  color: #303133;
}

.file-url {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.file-url a {
  color: #409eff;
  text-decoration: none;
}

.file-url a:hover {
  text-decoration: underline;
}
</style>
/**
 * 媒体资源处理工具函数
 */

/**
 * 获取第一张图片URL
 * @param {string|Array} pictures - 图片URL字符串或数组
 * @returns {string} 第一张图片的URL
 */
export function getFirstImageUrl(pictures) {
  if (!pictures) {
    return ''
  }

  // 如果是字符串且以 [ 开头，说明是JSON格式的数组
  if (typeof pictures === 'string' && pictures.startsWith('[') && pictures.endsWith(']')) {
    try {
      const imageArray = JSON.parse(pictures)
      if (Array.isArray(imageArray) && imageArray.length > 0) {
        return imageArray[0]
      }
    } catch (e) {
      console.error('解析图片数组失败:', e)
      // 如果解析失败，直接返回原字符串
      return pictures
    }
  }

  // 如果是逗号分隔的字符串
  if (typeof pictures === 'string' && pictures.includes(',')) {
    const imageArray = pictures.split(',')
    return imageArray[0].trim()
  }

  // 如果是数组
  if (Array.isArray(pictures) && pictures.length > 0) {
    return pictures[0]
  }

  // 如果是单个URL字符串
  if (typeof pictures === 'string') {
    return pictures
  }

  return ''
}

/**
 * 处理图片URL数组
 * @param {string|Array} pictures - 图片URL字符串或数组
 * @returns {Array} 图片URL数组
 */
export function processImageUrlArray(pictures) {
  if (!pictures) {
    return []
  }

  // 如果是字符串且以 [ 开头，说明是JSON格式的数组
  if (typeof pictures === 'string' && pictures.startsWith('[') && pictures.endsWith(']')) {
    try {
      return JSON.parse(pictures)
    } catch (e) {
      console.error('解析图片数组失败:', e)
      // 如果解析失败，尝试逗号分隔
      if (pictures.includes(',')) {
        return pictures.split(',').map(url => url.trim())
      }
      return [pictures]
    }
  }

  // 如果是逗号分隔的字符串
  if (typeof pictures === 'string' && pictures.includes(',')) {
    return pictures.split(',').map(url => url.trim())
  }

  // 如果是数组，直接返回
  if (Array.isArray(pictures)) {
    return pictures
  }

  // 如果是单个URL字符串
  if (typeof pictures === 'string') {
    return [pictures]
  }

  return []
}

/**
 * 获取相对路径的完整URL
 * @param {string} url - 相对路径或完整URL
 * @returns {string} 完整URL
 */
export function getFullImageUrl(url) {
  if (!url) {
    return ''
  }

  // 如果是相对路径（以 /images/、/videos/、/uploads/images/ 或 /uploads/videos/ 开头），直接返回（通过网关代理）
  if (url.startsWith('/images/') || 
      url.startsWith('/videos/') || 
      url.startsWith('/uploads/images/') || 
      url.startsWith('/uploads/videos/')) {
    return url
  }

  // 如果已经是完整URL，直接返回
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url
  }

  // 如果是相对路径但没有以 / 开头，尝试添加 /uploads/images/ 前缀
  if (!url.startsWith('/')) {
    return `/uploads/images/${url}`
  }

  // 其他情况，返回原路径
  return url
}

/**
 * 统一处理产品图片字段
 * @param {string|Array} imageStr - 图片字段值
 * @returns {string} 处理后的图片URL
 */
export function getProductImage(imageStr) {
  if (!imageStr) return ''
  
  // 如果是图片URL数组（JSON格式）
  if (imageStr.startsWith('[') && imageStr.endsWith(']')) {
    try {
      const imageArray = JSON.parse(imageStr)
      return Array.isArray(imageArray) && imageArray.length > 0 ? imageArray[0] : ''
    } catch (e) {
      console.error('解析图片数组失败:', e)
      return ''
    }
  }
  
  // 如果是逗号分隔的图片URL
  if (imageStr.includes(',')) {
    const imageArray = imageStr.split(',')
    return imageArray[0].trim()
  }
  
  // 直接返回图片URL
  return imageStr
}
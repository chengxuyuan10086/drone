import axios from 'axios'

// 全局登录状态跟踪器
let lastLoginTime = 0;

// 设置最后登录时间的全局方法
window.setLastLoginTime = function() {
  lastLoginTime = Date.now();
};

// 创建axios实例
const api = axios.create({
  baseURL: '/api', // 使用/api前缀，让Vite代理处理
  timeout: 30000, // 30秒超时时间
  headers: {
    'Content-Type': 'application/json'
  },
  withCredentials: true // 允许携带凭证（Cookie等）
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    console.log('Sending request:', config.method?.toUpperCase(), config.url)
    // 从localStorage获取用户信息
    const userStr = localStorage.getItem('user')
    if (userStr) {
      try {
        const user = JSON.parse(userStr)
        // 只有当token存在且未过期时才添加到请求头
        if (user.token) {
          // 简单检查token格式是否有效
          if (user.token.split('.').length === 3) {
            config.headers.Authorization = `Bearer ${user.token}`
          } else {
            console.warn('无效的token格式，不添加Authorization头')
          }
        }
      } catch (e) {
        console.error('解析用户信息失败:', e)
      }
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器 - 自动处理统一响应格式
api.interceptors.response.use(
  response => {
    console.log('Received response:', response.status, response.config.url);

    // 检查响应是否为统一的ApiResponse格式
    if (response.data && typeof response.data === 'object' && 'code' in response.data && 'message' in response.data) {
      // 这是统一响应格式，检查业务状态码
      if (response.data.code === 200) {
        // 成功响应，返回data部分
        response.data = response.data.data;
        return response;
      } else {
        // 业务错误，抛出错误
        const error = new Error(response.data.message || '请求失败');
        error.code = response.data.code;
        error.data = response.data;
        return Promise.reject(error);
      }
    } else {
      // 这是原始格式，为了兼容性，包装成统一格式
      console.warn('Received non-uniform response format, consider updating backend to use ApiResponse:', response.config.url);
      return response;
    }
  },
  error => {
    console.error('Response error:', error.response?.status, error.response?.data || error.message);

    // 检查是否为超时错误
    if (error.code === 'ECONNABORTED' && error.message.includes('timeout')) {
      console.error('请求超时:', error.config.url);
    }

    if (error.response && error.response.status === 401) {
      // 检查当前请求是否是登录相关的，避免清除登录状态
      const isLoginRequest = error.config.url.includes('/login') ||
                           error.config.url.includes('/users/register');

      // 检查是否是公共API（不需要登录的API）
      const isPublicApi = error.config.url.includes('/marketing/') ||
                         error.config.url.includes('/products/hot') ||
                         error.config.url.includes('/products/recommended') ||
                         error.config.url.includes('/products/search') ||
                         error.config.url.includes('/products/category') ||
                         error.config.url.includes('/reviews/') ||
                         error.config.url.includes('/products');

      if (!isLoginRequest && !isPublicApi) {
        // 检查当前请求是否是收藏相关的
        const isFavoriteRequest = error.config.url.includes('/favorites/');

        // 检查是否在登录后短时间内（5秒内），如果是，不立即清除状态
        const isWithinLoginWindow = (Date.now() - lastLoginTime) < 5000;

        // 检查是否是获取用户信息的请求失败，这种情况下才清除登录状态
        const isUserInfoRequest = error.config.url.includes('/users/profile/') ||
                                 error.config.url.includes('/carts/total-quantity/') ||
                                 error.config.url.includes('/carts/') ||
                                 error.config.url.includes('/profile');

        const currentUser = localStorage.getItem('user');

        // 对于收藏请求，即使返回401也不应清除登录状态
        // 因为这可能只是表示用户未登录或token有问题，但不应影响当前登录状态
        if (isFavoriteRequest) {
          // 对收藏请求的401错误，我们只记录，不处理为登录状态变更
          console.warn('收藏服务返回401，但不改变登录状态:', error.config.url);
          // 不做任何处理，保持当前登录状态
        } else if (currentUser) {
          if (isUserInfoRequest && !isWithinLoginWindow) {
            // 如果是用户相关请求失败，且不在登录后的时间窗口内，可能确实是token问题，清除状态
            localStorage.removeItem('user')
            // 触发storage事件，让App.vue更新状态
            window.dispatchEvent(new StorageEvent('storage', {
              key: 'user',
              newValue: null
            }))

            // 重定向到登录页
            if (typeof window !== 'undefined' && window.location) {
              window.location.href = '/login';
            }
          }
          // 其他401错误（如订单、商品等）不应当清除登录状态
        } else if (!currentUser && !isFavoriteRequest) {
          // 如果没有用户信息且不是收藏请求，重定向到登录页
          if (typeof window !== 'undefined' && window.location) {
            window.location.href = '/login';
          }
        }
      }
    } else if (error.code === 'ECONNABORTED' || error.response?.status === 500) {
      // 检查是否是连接超时或500错误，这可能意味着后端服务未启动或配置错误
      console.warn('后端服务可能未启动、配置错误或数据库连接问题:', error.config.url);
      // 这种情况下不应当清除登录状态
    }
    return Promise.reject(error)
  }
)

// 商品相关API
export const productApi = {
  // 获取热门商品
  getHotProducts: (size = 10) =>
    api.get(`/products/hot`, { params: { size } }),

  // 获取推荐商品
  getRecommendedProducts: (size = 10) =>
    api.get(`/products/recommended`, { params: { size } }),

  // 根据分类获取商品
  getProductsByCategory: (categoryId, page = 1, size = 10) =>
    api.get(`/products/category/${categoryId}`, { params: { page, size } }),

  // 搜索商品
  searchProducts: (keyword, page = 1, size = 10, sortBy = '') => {
    const params = { keyword, page, size }
    if (sortBy) {
      params.sortBy = sortBy
    }
    return api.get(`/products/search`, { params })
  },

  // 获取商品详情
  getProductDetail: (productId) =>
    api.get(`/products/${productId}`)
}

// 分类相关API
export const categoryApi = {
  // 获取分类树
  getCategoryTree: () =>
    api.get('/products/categories'),

  // 根据ID获取分类
  getCategoryById: (id) =>
    api.get(`/products/categories/${id}`),

  // 根据父ID获取子分类
  getChildrenByParentId: (parentId) =>
    api.get(`/products/categories/children/${parentId}`)
}

// 购物车相关API
export const cartApi = {
  // 添加商品到购物车
  addToCart: (data) =>
    api.post('/carts', data),

  // 获取用户购物车列表
  getCartList: (userId) =>
    api.get(`/carts/${userId}`),

  // 更新购物车商品数量
  updateQuantity: (cartId, data) =>
    api.put(`/carts/${cartId}`, data),

  // 从购物车删除商品
  removeFromCart: (cartId, userId) =>
    api.delete(`/carts/${cartId}?userId=${userId}`),

  // 批量删除购物车项
  batchRemoveFromCart: (userId, cartIds) =>
    api.delete('/carts/batch', { params: { userId, cartIds } }),

  // 清空用户购物车
  clearCart: (userId) =>
    api.delete(`/carts/clear/${userId}`),

  // 选中/取消选中购物车项
  selectCartItem: (cartId, data) =>
    api.put(`/carts/${cartId}/select`, data),

  // 全选/取消全选购物车项
  selectAllItems: (userId, selected) =>
    api.put(`/carts/select-all/${userId}?selected=${selected}`),

  // 获取购物车商品总数
  getTotalQuantity: (userId) =>
    api.get(`/carts/total-quantity/${userId}`)
}

// 订单相关API
export const orderApi = {
  // 创建订单
  createOrder: (userId, cartIds, shippingAddress, consignee, phone, note) =>
    api.post('/orders', null, {
      params: { 
        userId, 
        cartIds: cartIds.join(','), // 将数组转换为逗号分隔的字符串
        shippingAddress, 
        consignee, 
        phone, 
        note 
      }
    }),

  // 获取用户订单列表
  getOrderList: (userId, page = 1, size = 10) =>
    api.get(`/orders/user/${userId}?page=${page}&size=${size}`),

  // 获取订单详情
  getOrderDetail: (orderId) =>
    api.get(`/orders/detail/${orderId}`),

  // 取消订单
  cancelOrder: (orderId, userId) =>
    api.put(`/orders/cancel/${orderId}?userId=${userId}`),

  // 删除订单
  deleteOrder: (orderId, userId) =>
    api.delete(`/orders/${orderId}?userId=${userId}`),

  // 根据订单状态获取订单列表
  getOrdersByStatus: (userId, status, page = 1, size = 10) =>
    api.get(`/orders/status/${userId}?status=${status}&page=${page}&size=${size}`),

  // 确认收货
  confirmReceipt: (orderId, userId) =>
    api.put(`/orders/confirm/${orderId}?userId=${userId}`),

  // 获取最近的订单
  getRecentOrders: (userId, size = 5) =>
    api.get(`/orders/recent/${userId}?size=${size}`),
    
  // 申请退款
  applyRefund: (orderId, userId, reason) =>
    api.put(`/orders/refund/apply/${orderId}?userId=${userId}&reason=${reason}`),
    
  // 处理退款
  processRefund: (orderId, refundStatus) =>
    api.put(`/orders/refund/process/${orderId}?refundStatus=${refundStatus}`),
    
  // 关闭订单
  closeOrder: (orderId, userId) =>
    api.put(`/orders/close/${orderId}?userId=${userId}`),
    
  // 获取订单统计信息
  getOrderStatistics: (userId) =>
    api.get(`/orders/statistics/${userId}`),
    
  // 处理支付成功
  handlePaymentSuccess: (orderId, transactionId) =>
    api.put(`/orders/payment-success/${orderId}?transactionId=${transactionId}`)
}

// 营销相关API
export const marketingApi = {
  // 获取启用的轮播图列表
  getActiveBanners: () =>
    api.get('/marketing/banners/active'),

  // 获取推荐视频列表
  getRecommendedVideos: (page = 1, size = 6) =>
    api.get('/marketing/videos/recommended', { params: { page, size } }),

  // 更新视频观看次数
  updateVideoViewCount: (videoId) =>
    api.post(`/marketing/videos/${videoId}/view`),

  // 获取有效的优惠券列表
  getAvailableCoupons: () =>
    api.get('/marketing/coupons/available'),

  // 用户领取优惠券
  claimCoupon: (userId, couponId) =>
    api.post(`/marketing/coupons/${couponId}/claim?userId=${userId}`),

  // 获取用户可用的优惠券列表
  getUserAvailableCoupons: (userId, amount) =>
    api.get(`/marketing/coupons/user/${userId}?amount=${amount}`)
}

// 评论相关API
export const reviewApi = {
  // 根据商品ID获取评价列表
  getCommentsByProductId: (productId, page = 1, size = 10) =>
    api.get(`/reviews/product/${productId}`, { params: { page, size } }),

  // 获取商品平均评分
  getAverageRatingByProductId: (productId) =>
    api.get(`/reviews/product/${productId}/average-rating`),

  // 添加商品评价
  addComment: (comment) =>
    api.post('/reviews', comment)
}

// 用户相关API
export const userApi = {
  // 登录
  login: (username, password) =>
    api.post('/login', { username, password }),

  // 注册
  register: (userData) =>
    api.post('/users/register', userData),

  // 获取用户信息
  getUserInfo: (userId) =>
    api.get(`/users/profile/${userId}`),

  // 更新用户信息
  updateUserInfo: (userData) =>
    api.put(`/users/profile`, userData),

  // 更新密码
  updatePassword: (oldPassword, newPassword) =>
    api.put('/users/password', null, { params: { oldPassword, newPassword } })
}

// 收藏相关API
export const favoriteApi = {
  // 添加收藏
  addFavorite: (userId, spuId) =>
    api.post('/favorites', null, { params: { userId, spuId } }),

  // 删除收藏
  removeFavorite: (userId, spuId) =>
    api.delete('/favorites', { params: { userId, spuId } }),

  // 检查是否已收藏
  isFavorite: (userId, spuId) =>
    api.get('/favorites/check', { params: { userId, spuId } }),

  // 获取用户收藏列表
  getFavoritesByUser: (userId, page = 1, size = 10) =>
    api.get(`/favorites/${userId}`, { params: { page, size } }),

  // 批量删除收藏
  batchRemoveFavorites: (userId, spuIds) =>
    api.delete('/favorites/batch', { params: { userId, spuIds } })
}

// 支付相关API
export const paymentApi = {
  // 创建支付记录
  createPayment: (paymentData) =>
    api.post('/payments', paymentData),

  // 根据订单ID获取支付信息
  getPaymentByOrder: (orderId) =>
    api.get(`/payments/order/${orderId}`),

  // 更新支付状态
  updatePayment: (paymentId, paymentData) =>
    api.put(`/payments/${paymentId}`, paymentData),
  
  // 处理支付
  processPayment: (paymentId, paymentType) =>
    api.post('/payments/process', null, { params: { paymentId, paymentType } }),
  
  // 支付回调
  handlePaymentCallback: (paymentId, status, transactionId, callbackContent) =>
    api.post('/payments/callback', null, { 
      params: { 
        paymentId, 
        status, 
        transactionId: transactionId || undefined, 
        callbackContent: callbackContent || undefined 
      } 
    }),
  
  // 创建支付订单（沙箱支付）
  createPayOrder: (orderNo, amount, payType) =>
    api.post('/payments/create-pay-order', null, {
      params: {
        orderNo,
        amount,
        payType
      }
    }),
  
  // 查询支付状态
  queryPayStatus: (orderNo, payType) =>
    api.get('/payments/status', {
      params: {
        orderNo,
        payType
      }
    })
}

// 地址管理相关API
export const addressApi = {
  // 添加地址
  addAddress: (address) =>
    api.post('/users/addresses', address),
  
  // 更新地址
  updateAddress: (address) =>
    api.put('/users/addresses', address),
  
  // 删除地址
  deleteAddress: (addressId) =>
    api.delete(`/users/addresses/${addressId}`),
  
  // 获取用户地址列表
  getAddressList: (userId) =>
    api.get(`/users/addresses/${userId}`),
  
  // 获取用户默认地址
  getDefaultAddress: (userId) =>
    api.get(`/users/addresses/default/${userId}`),
  
  // 设置默认地址
  setDefaultAddress: (addressId) =>
    api.put(`/users/addresses/default/${addressId}`)
}

// 素材库相关API
export const mediaLibraryApi = {
  // 上传单个文件
  uploadFile: (file, category = 'default', uploaderId = 0) => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('category', category);
    formData.append('uploaderId', uploaderId);
    return api.post('/media-library/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  // 批量上传文件
  uploadFiles: (files, category = 'default', uploaderId = 0) => {
    const formData = new FormData();
    for (let i = 0; i < files.length; i++) {
      formData.append('files', files[i]);
    }
    formData.append('category', category);
    formData.append('uploaderId', uploaderId);
    return api.post('/media-library/upload/batch', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  // 获取所有素材
  getAllMedia: () =>
    api.get('/media-library'),

  // 根据分类获取素材
  getMediaByCategory: (category) =>
    api.get(`/media-library/category/${category}`),

  // 根据文件类型获取素材 (1:图片, 2:视频, 3:文档)
  getMediaByFileType: (fileType) =>
    api.get(`/media-library/type/${fileType}`),

  // 根据分类和文件类型获取素材
  getMediaByCategoryAndType: (category, fileType) =>
    api.get(`/media-library/category/${category}/type/${fileType}`),

  // 搜索素材
  searchMedia: (fileName) =>
    api.get(`/media-library/search`, { params: { fileName } }),

  // 根据ID获取素材
  getMediaById: (id) =>
    api.get(`/media-library/${id}`)
}

export default api
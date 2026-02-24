<template>
  <div class="user-profile">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="user-card">
          <div class="user-avatar">
            <el-upload
              action=""
              :show-file-list="false"
              accept="image/*"
              :before-upload="beforeUploadAvatar"
              :auto-upload="false"
              @change="handleAvatarChange"
              class="avatar-upload-wrapper"
            >
              <el-avatar :size="100" :src="user.avatar || defaultAvatar" class="avatar-upload-trigger" />
            </el-upload>
          </div>
          <div class="user-basic-info">
            <h3>{{ user.name || '未设置用户名' }}</h3>
          <p>邮箱: {{ user.email || '未设置' }}</p>
          <p>手机号: {{ user.phone || '未设置' }}</p>
          <p>性别: {{ user.gender === 1 ? '男' : '女' }}</p>
          <p>生日: {{ formatBirthday(user.birthday) || '未设置' }}</p>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="18">
        <el-tabs type="border-card" class="profile-tabs">
          <el-tab-pane label="基本信息">
            <div class="basic-info-form">
              <el-form :model="form" label-width="100px">
              <el-form-item label="用户名">
                <el-input v-model="form.name" placeholder="请输入用户名" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="form.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="form.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="性别" required>
                <el-radio-group v-model="form.gender">
                  <el-radio label="1">男</el-radio>
                  <el-radio label="0">女</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="生日">
                <el-date-picker
                    v-model="form.birthday"
                    type="date"
                    placeholder="请选择生日"
                    style="width: 100%"
                    value-format="YYYY-MM-DD"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="updateUserInfo">保存修改</el-button>
                <el-button @click="resetForm">重置</el-button>
              </el-form-item>
            </el-form>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="优惠券">
            <div class="coupons-section">
              <h3>我的优惠券</h3>
              <div v-if="coupons.length > 0" class="coupon-grid">
                <div 
                  v-for="coupon in coupons" 
                  :key="coupon.id" 
                  class="coupon-card"
                >
                  <div class="coupon-content">
                    <div class="coupon-value">¥{{ coupon.amount }}</div>
                    <div class="coupon-info">
                      <h4>{{ coupon.name }}</h4>
                      <p>{{ coupon.description }}</p>
                      <p class="coupon-expiry">有效期至: {{ coupon.expiryDate }}</p>
                    </div>
                  </div>
                </div>
              </div>
              <div v-else class="no-coupons">
                <p>暂无优惠券</p>
              </div>
            </div>
            
            <div class="coupons-section mt-40">
              <h3>可领取优惠券</h3>
              <div v-if="availableCoupons.length > 0" class="coupon-grid">
                <div 
                  v-for="coupon in availableCoupons" 
                  :key="coupon.id" 
                  class="coupon-card available"
                >
                  <div class="coupon-content">
                    <div class="coupon-value">¥{{ coupon.amount }}</div>
                    <div class="coupon-info">
                      <h4>{{ coupon.name }}</h4>
                      <p>{{ coupon.description }}</p>
                      <p>有效期至: {{ coupon.expiryDate }}</p>
                    </div>
                  </div>
                  <el-button 
                    type="primary" 
                    size="small" 
                    @click="claimCoupon(coupon.id)"
                    :loading="claimingCouponId === coupon.id"
                  >
                    立即领取
                  </el-button>
                </div>
              </div>
              <div v-else class="no-coupons">
                <p>暂无可领取的优惠券</p>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="我的收藏">
            <div class="favorites-section">
              <h3>我的收藏</h3>
              <div v-if="favorites.length > 0" class="favorites-grid">
                <div 
                  v-for="item in favorites" 
                  :key="item.productId" 
                  class="favorite-item"
                >
                  <el-card class="favorite-product-card">
                    <div class="favorite-product-image">
                      <img 
                        :src="getFirstImage(item.productPictures)" 
                        :alt="item.productName" 
                        @click="goToProductDetail(item.productId)"
                      />
                    </div>
                    <div class="favorite-product-info">
                      <h4 @click="goToProductDetail(item.productId)">{{ item.productName }}</h4>
                      <p class="product-price">¥{{ item.productPrice }}</p>
                      <el-button 
                        type="danger" 
                        size="small" 
                        @click.stop="removeFavorite(item.productId)"
                        :loading="removingFavoriteId === item.productId"
                      >
                        取消收藏
                      </el-button>
                    </div>
                  </el-card>
                </div>
              </div>
              <div v-else class="no-favorites">
                <p>暂无收藏的商品</p>
                <el-button type="primary" @click="$router.push('/products')">去购物</el-button>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="我的订单">
            <div class="orders-section">
              <h3>我的订单</h3>
              <div class="order-status-tabs">
                <el-radio-group v-model="activeOrderStatus" @change="handleOrderStatusChange">
                  <el-radio-button label="all">全部</el-radio-button>
                  <el-radio-button label="1">待支付</el-radio-button>
                  <el-radio-button label="2">待发货</el-radio-button>
                  <el-radio-button label="3">待收货</el-radio-button>
                  <el-radio-button label="4">已完成</el-radio-button>
                  <el-radio-button label="5">已取消</el-radio-button>
                </el-radio-group>
              </div>
              
              <div v-if="orders.length > 0" class="orders-list">
                <div 
                  v-for="order in orders" 
                  :key="order.id" 
                  class="order-item-card"
                >
                  <div class="order-header">
                    <div class="order-info">
                      <span class="order-id">订单号: {{ order.orderNo }}</span>
                      <span class="order-time">{{ order.createTime }}</span>
                    </div>
                    <div class="order-status">
                      <span :class="getOrderStatusClass(order.status)">
                        {{ getOrderStatusText(order.status) }}
                      </span>
                    </div>
                  </div>
                  
                  <div class="order-products">
                    <div 
                      v-for="item in order.orderItems" 
                      :key="item.id" 
                      class="order-product-item"
                    >
                      <div class="product-image">
                        <img 
                          :src="getFirstImage(item.productPictures)" 
                          :alt="item.productName" 
                          @click="goToProductDetail(item.productId)"
                        />
                      </div>
                      <div class="product-info">
                        <h5 @click="goToProductDetail(item.productId)">{{ item.productName }}</h5>
                        <p class="product-spec">{{ item.productSpec || '默认' }}</p>
                        <div class="product-price-quantity">
                          <span class="price">¥{{ item.price }}</span>
                          <span class="quantity">×{{ item.quantity }}</span>
                        </div>
                      </div>
                    </div>
                  </div>
                  
                  <div class="order-footer">
                    <div class="order-total">
                      共{{ order.orderItems.length }}件商品 总计: <span class="total-price">¥{{ order.totalAmount }}</span>
                    </div>
                    <div class="order-actions">
                      <el-button 
                        v-if="order.status === 1" 
                        type="primary" 
                        size="small" 
                        @click="goToPay(order.id)"
                      >
                        立即支付
                      </el-button>
                      <el-button 
                        v-if="order.status === 1" 
                        size="small" 
                        @click="cancelOrder(order.id)"
                        :loading="cancellingOrderId === order.id"
                      >
                        取消订单
                      </el-button>
                      <el-button 
                        v-if="order.status === 3" 
                        type="primary" 
                        size="small" 
                        @click="confirmReceipt(order.id)"
                        :loading="confirmingOrderId === order.id"
                      >
                        确认收货
                      </el-button>
                      <el-button 
                        v-if="order.status === 4" 
                        size="small" 
                        @click="goToProductDetail(order.orderItems[0].productId)"
                      >
                        再次购买
                      </el-button>
                      <el-button 
                        size="small" 
                        @click="viewOrderDetail(order.id)"
                      >
                        查看详情
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>
              
              <div v-else class="no-orders">
                <p>暂无订单</p>
                <el-button type="primary" @click="$router.push('/products')">去购物</el-button>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { userApi, marketingApi, favoriteApi, orderApi } from '@/api'
import { useRouter } from 'vue-router'
import { Upload } from '@element-plus/icons-vue'

export default {
  name: 'UserProfile',
  setup() {
    const user = ref({})
    const form = ref({})
    const coupons = ref([])
    const availableCoupons = ref([])
    const claimingCouponId = ref(null)
    const favorites = ref([])
    const removingFavoriteId = ref(null)
    const orders = ref([])
    const activeOrderStatus = ref('all')
    const cancellingOrderId = ref(null)
    const confirmingOrderId = ref(null)
    
    const defaultAvatar = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="100" height="100" viewBox="0 0 100 100"><rect width="100" height="100" fill="%23c9c9c9"/><text x="50" y="60" font-family="Arial" font-size="20" fill="white">U</text></svg>'
    
    const router = useRouter()
    
    // 获取用户信息
    const getUserInfo = async () => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        try {
          const localUser = JSON.parse(userStr)
          user.value = localUser
          
          // 调用后端API获取完整用户信息
          if (localUser.id) {
            try {
              const response = await userApi.getUserInfo(localUser.id)
              let fullUserInfo = response.data
              
              // 检查是否是统一响应格式 {code, message, data}
              if (fullUserInfo && typeof fullUserInfo === 'object' && fullUserInfo.code !== undefined && fullUserInfo.message !== undefined) {
                console.log('检测到统一响应格式，提取data部分:', fullUserInfo.data);
                // 这是统一响应格式，实际数据在data字段中
                fullUserInfo = fullUserInfo.data || {};
              }
              
              // 更新用户信息，合并本地存储的token和后端返回的完整信息
              const updatedUser = {
                ...localUser,
                ...fullUserInfo,
                name: fullUserInfo.username || localUser.name, // 确保name字段正确
                birthday: formatBirthday(fullUserInfo.birthday), // 格式化生日日期
                avatar: fullUserInfo.avatar // 确保头像字段正确
              }
              
              user.value = updatedUser
              localStorage.setItem('user', JSON.stringify(updatedUser))
              console.log('获取到完整用户信息:', updatedUser)
              
              // 更新全局用户状态，确保导航栏头像同步更新
              if (window.updateAppUserState && typeof window.updateAppUserState === 'function') {
                window.updateAppUserState(updatedUser)
              }
            } catch (apiError) {
              console.error('获取完整用户信息失败:', apiError)
              // 如果API调用失败，仍使用本地存储的用户信息
            }
          }
          
          // 初始化表单
          form.value = {
            name: user.value.name || user.value.username || '',
            email: user.value.email || '',
            phone: user.value.phone || '',
            gender: user.value.gender?.toString() || '1', // 转换为字符串，默认男(1)
            birthday: user.value.birthday || ''
          }
        } catch (e) {
          console.error('解析用户信息失败:', e)
        }
      } else {
        // 不强制跳转，而是显示提示
        console.log('请先登录以查看用户信息')
      }
    }
    
    // 获取用户优惠券
    const getUserCoupons = async () => {
      if (!user.value || !user.value.id) {
        return
      }
      
      try {
        const response = await marketingApi.getUserAvailableCoupons(user.value.id, 0)
        coupons.value = response.data
      } catch (error) {
        console.error('获取优惠券失败:', error)
        if (error.response && error.response.status === 401) {
          // 未授权，提示用户登录
          console.log('请先登录以获取优惠券信息')
        } else {
          ElMessage.warning('暂无优惠券或优惠券服务不可用')
        }
      }
    }
    
    // 获取可领取优惠券
    const getAvailableCoupons = async () => {
      try {
        const response = await marketingApi.getAvailableCoupons()
        availableCoupons.value = response.data
      } catch (error) {
        console.error('获取可领取优惠券失败:', error)
      }
    }
    
    // 领取优惠券
    const claimCoupon = async (couponId) => {
      if (!user.value || !user.value.id) {
        ElMessage.warning('请先登录')
        return
      }
      
      try {
        claimingCouponId.value = couponId
        await marketingApi.claimCoupon(user.value.id, couponId)
        ElMessage.success('优惠券领取成功')
        
        // 更新优惠券列表
        await getUserCoupons()
        await getAvailableCoupons()
      } catch (error) {
        console.error('领取优惠券失败:', error)
        ElMessage.error(error.message || '优惠券领取失败')
      } finally {
        claimingCouponId.value = null
      }
    }
    
    // 获取用户收藏列表
    const getUserFavorites = async () => {
      if (!user.value || !user.value.id) {
        return
      }
      
      try {
        const response = await favoriteApi.getFavoritesByUser(user.value.id)
        favorites.value = response.data
      } catch (error) {
        console.error('获取收藏列表失败:', error)
      }
    }
    
    // 取消收藏
    const removeFavorite = async (productId) => {
      if (!user.value || !user.value.id) {
        ElMessage.warning('请先登录')
        return
      }
      
      try {
        removingFavoriteId.value = productId
        await favoriteApi.removeFavorite(user.value.id, productId)
        ElMessage.success('已取消收藏')
        
        // 更新收藏列表
        await getUserFavorites()
      } catch (error) {
        console.error('取消收藏失败:', error)
        ElMessage.error('取消收藏失败，请稍后重试')
      } finally {
        removingFavoriteId.value = null
      }
    }
    
    // 跳转到商品详情页
    const goToProductDetail = (productId) => {
      router.push(`/product/${productId}`)
    }
    
    // 获取第一张图片
    const getFirstImage = (pictures) => {
      if (!pictures) return ''
      try {
        const pics = JSON.parse(pictures)
        return pics.length > 0 ? pics[0] : ''
      } catch (e) {
        return ''
      }
    }
    
    // 获取用户订单列表
    const getUserOrders = async () => {
      if (!user.value || !user.value.id) {
        return
      }
      
      try {
        let response
        if (activeOrderStatus.value === 'all') {
          // 获取所有状态的订单
          response = await orderApi.getOrderList(user.value.id)
        } else {
          // 获取指定状态的订单
          response = await orderApi.getOrdersByStatus(user.value.id, activeOrderStatus.value)
        }
        orders.value = response.data
      } catch (error) {
        console.error('获取订单列表失败:', error)
      }
    }
    
    // 处理订单状态切换
    const handleOrderStatusChange = () => {
      getUserOrders()
    }
    
    // 获取订单状态文本
    const getOrderStatusText = (status) => {
      const statusMap = {
        1: '待支付',
        2: '待发货',
        3: '待收货',
        4: '已完成',
        5: '已取消'
      }
      return statusMap[status] || '未知状态'
    }
    
    // 获取订单状态CSS类
    const getOrderStatusClass = (status) => {
      const classMap = {
        1: 'status-pending',
        2: 'status-processing',
        3: 'status-shipping',
        4: 'status-completed',
        5: 'status-cancelled'
      }
      return classMap[status] || ''
    }
    
    // 去支付
    const goToPay = (orderId) => {
      router.push(`/payment/confirmation?orderId=${orderId}`)
    }
    
    // 取消订单
    const cancelOrder = async (orderId) => {
      if (!user.value || !user.value.id) {
        ElMessage.warning('请先登录')
        return
      }
      
      try {
        cancellingOrderId.value = orderId
        await orderApi.cancelOrder(orderId, user.value.id)
        ElMessage.success('订单已取消')
        getUserOrders()
      } catch (error) {
        console.error('取消订单失败:', error)
        ElMessage.error('取消订单失败，请稍后重试')
      } finally {
        cancellingOrderId.value = null
      }
    }
    
    // 确认收货
    const confirmReceipt = async (orderId) => {
      if (!user.value || !user.value.id) {
        ElMessage.warning('请先登录')
        return
      }
      
      try {
        confirmingOrderId.value = orderId
        await orderApi.confirmReceipt(orderId, user.value.id)
        ElMessage.success('已确认收货')
        getUserOrders()
      } catch (error) {
        console.error('确认收货失败:', error)
        ElMessage.error('确认收货失败，请稍后重试')
      } finally {
        confirmingOrderId.value = null
      }
    }
    
    // 查看订单详情
    const viewOrderDetail = (orderId) => {
      // 目前没有订单详情页，先跳转到订单列表
      ElMessage.info('订单详情功能开发中')
    }
    
    // 更新用户信息
    const updateUserInfo = async () => {
      if (!user.value || !user.value.id) {
        ElMessage.warning('请先登录')
        // 不强制跳转，让用户可以选择登录
        return
      }
      
      try {
        // 准备更新的数据
        const updateData = {
          username: form.value.name,
          email: form.value.email,
          phone: form.value.phone,
          gender: parseInt(form.value.gender), // 转换为数字，与后端保持一致
          birthday: form.value.birthday
        }
        
        // 调用后端API更新用户信息（不再需要传递userId，后端从JWT中提取）
        await userApi.updateUserInfo(updateData)
        
        // 更新成功后，获取最新的用户信息
        const response = await userApi.getUserInfo(user.value.id)
        const updatedUser = {
          ...user.value,
          ...response.data,
          name: response.data.username || form.value.name,
          birthday: formatBirthday(response.data.birthday)
        }
        
        // 更新本地状态和存储
        user.value = updatedUser
        localStorage.setItem('user', JSON.stringify(updatedUser))
        
        // 更新全局用户状态，确保页面右上角的欢迎信息同步更新
        if (window.updateAppUserState && typeof window.updateAppUserState === 'function') {
          window.updateAppUserState(updatedUser)
        }
        
        ElMessage.success('信息更新成功')
      } catch (error) {
        console.error('更新用户信息失败:', error)
        if (error.response && error.response.status === 401) {
          // 未授权，提示用户登录
          ElMessage.warning('请先登录')
        } else {
          ElMessage.error(error.message || '更新用户信息失败')
        }
      }
    }
    
    // 重置表单
    const resetForm = () => {
      form.value = {
        name: user.value.name || user.value.username || '',
        email: user.value.email || '',
        phone: user.value.phone || '',
        gender: user.value.gender?.toString() || '1', // 转换为字符串，默认男(1)
        birthday: formatBirthday(user.value.birthday) || ''
      }
    }
    
    // 格式化生日日期，确保统一显示为YYYY-MM-DD格式，并处理时区问题
    const formatBirthday = (birthday) => {
      if (!birthday) {
        return ''
      }
      
      // 处理字符串类型的生日
      if (typeof birthday === 'string') {
        // 如果是ISO 8601格式（带时间），需要正确处理时区
        if (birthday.includes('T')) {
          // 创建日期对象并转换为本地时间
          const date = new Date(birthday)
          // 使用toLocaleDateString获取本地日期，然后格式化为YYYY-MM-DD
          const year = date.getFullYear()
          const month = String(date.getMonth() + 1).padStart(2, '0')
          const day = String(date.getDate()).padStart(2, '0')
          return `${year}-${month}-${day}`
        }
        
        // 如果已经是YYYY-MM-DD格式，直接返回
        if (/^\d{4}-\d{2}-\d{2}$/.test(birthday)) {
          return birthday
        }
      }
      
      // 如果是日期对象，转换为YYYY-MM-DD格式（本地时间）
      if (birthday instanceof Date) {
        const year = birthday.getFullYear()
        const month = String(birthday.getMonth() + 1).padStart(2, '0')
        const day = String(birthday.getDate()).padStart(2, '0')
        return `${year}-${month}-${day}`
      }
      
      return birthday
    }
    
    onMounted(() => {
      getUserInfo()
      getUserCoupons()
      getAvailableCoupons()
      getUserFavorites()
      getUserOrders()
    })
    
    // 头像上传前校验
    const beforeUploadAvatar = (file) => {
      const isImage = file.type.startsWith('image/')
      if (!isImage) {
        ElMessage.error('只能上传图片文件')
        return false
      }
      const maxSize = 2 * 1024 * 1024 // 2MB
      if (file.size > maxSize) {
        ElMessage.error('图片大小不能超过2MB')
        return false
      }
      return true
    }
    
    // 处理头像上传
    const handleAvatarChange = (file) => {
      const rawFile = file.raw
      if (!rawFile) return
      
      const reader = new FileReader()
      reader.onload = async (e) => {
        const avatarUrl = e.target.result
        
        // 更新本地用户状态
        const updatedUser = {
          ...user.value,
          avatar: avatarUrl
        }
        user.value = updatedUser
        localStorage.setItem('user', JSON.stringify(updatedUser))
        
        // 更新全局用户状态
        if (window.updateAppUserState && typeof window.updateAppUserState === 'function') {
          window.updateAppUserState(updatedUser)
        }
        
        // 调用后端API保存头像
        try {
          // 使用updateUserInfo API，将头像URL传递给后端
          await userApi.updateUserInfo({ 
            username: user.value.name || user.value.username, 
            email: user.value.email, 
            phone: user.value.phone, 
            gender: user.value.gender, 
            birthday: user.value.birthday, 
            avatar: avatarUrl 
          })
          ElMessage.success('头像上传成功')
        } catch (error) {
          console.error('保存头像到后端失败:', error)
          ElMessage.success('头像已更新（仅本地）')
        }
      }
      reader.readAsDataURL(rawFile)
    }
    
    return {
      user,
      form,
      coupons,
      availableCoupons,
      claimingCouponId,
      favorites,
      removingFavoriteId,
      orders,
      activeOrderStatus,
      cancellingOrderId,
      confirmingOrderId,
      defaultAvatar,
      updateUserInfo,
      resetForm,
      formatBirthday,
      beforeUploadAvatar,
      handleAvatarChange,
      Upload,
      claimCoupon,
      removeFavorite,
      goToProductDetail,
      getFirstImage,
      getUserOrders,
      handleOrderStatusChange,
      getOrderStatusText,
      getOrderStatusClass,
      goToPay,
      cancelOrder,
      confirmReceipt,
      viewOrderDetail
    }
  }
}
</script>

<style scoped>
/* 个人中心页面 - 现代简约风格 */
.user-profile {
  padding: 24px;
  background: #f8fafc;
  min-height: calc(100vh - 120px);
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.user-card {
  text-align: center;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  transition: all 0.3s ease;
}

.user-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
}

:deep(.user-card .el-card__body) {
  background: white;
  padding: 24px;
}

.user-avatar {
  margin-bottom: 20px;
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
}

.avatar-upload-wrapper {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.avatar-upload-trigger {
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  border-radius: 50%;
}

.avatar-upload-wrapper:hover .avatar-upload-trigger {
  border-color: #3b82f6;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
}

.user-basic-info h3 {
  margin: 10px 0;
  font-size: 20px;
  color: #1e293b;
  font-weight: 700;
}

.user-basic-info p {
  margin: 8px 0;
  color: #64748b;
  font-size: 14px;
}

.profile-tabs {
  height: 100%;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

:deep(.profile-tabs .el-tabs__header) {
  background: #f8fafc;
  border-bottom: 2px solid #e2e8f0;
}

:deep(.profile-tabs .el-tabs__nav) {
  margin: 0;
}

:deep(.profile-tabs .el-tabs__item) {
  color: #64748b;
  padding: 0 24px;
  height: 56px;
  line-height: 56px;
  border-bottom: 2px solid transparent;
  transition: all 0.3s ease;
  font-weight: 500;
  font-size: 14px;
}

:deep(.profile-tabs .el-tabs__item:hover) {
  color: #3b82f6;
}

:deep(.profile-tabs .el-tabs__item.is-active) {
  color: #3b82f6;
  border-bottom-color: #3b82f6;
  font-weight: 600;
}

:deep(.profile-tabs .el-tabs__content) {
  background: white;
}

:deep(.profile-tabs .el-tabs__content .el-tab-pane) {
  padding: 0;
}

.basic-info-form {
  padding: 24px;
}

:deep(.el-form-item__label) {
  color: #475569;
  font-weight: 600;
  font-size: 14px;
}

:deep(.el-input__wrapper) {
  background: white;
  border-color: #cbd5e1;
  box-shadow: none;
  border-radius: 8px;
}

:deep(.el-input__wrapper:hover), :deep(.el-input__wrapper.is-focus) {
  border-color: #3b82f6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.2);
}

:deep(.el-input__inner) {
  color: #334155;
  font-size: 14px;
}

:deep(.el-button) {
  border-radius: 8px;
  transition: all 0.3s ease;
  font-weight: 600;
  font-size: 14px;
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #3b82f6, #60a5fa);
  border: none;
  color: white;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.3);
}

:deep(.el-button--primary:hover) {
  transform: scale(1.02);
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.4);
}

:deep(.el-button--default) {
  background: white;
  border-color: #cbd5e1;
  color: #64748b;
}

:deep(.el-button--default:hover) {
  background: #f8fafc;
  border-color: #3b82f6;
  color: #3b82f6;
}

.coupons-section {
  padding: 24px;
}

.coupons-section h3 {
  margin: 0 0 24px 0;
  color: #1e293b;
  font-size: 18px;
  font-weight: 700;
}

.coupon-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.coupon-card {
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 24px;
  background: white;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  overflow: hidden;
}

.coupon-card:before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(135deg, #3b82f6, #60a5fa);
}

.coupon-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 20px -5px rgba(0, 0, 0, 0.15), 0 8px 10px -6px rgba(0, 0, 0, 0.1);
  border-color: #3b82f6;
}

.coupon-content {
  display: flex;
  flex: 1;
  align-items: center;
  gap: 20px;
}

.coupon-value {
  font-size: 32px;
  color: #3b82f6;
  font-weight: bold;
  min-width: 80px;
  text-align: center;
  line-height: 1;
}

.coupon-info {
  flex: 1;
}

.coupon-info h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #1e293b;
  font-weight: 700;
}

.coupon-info p {
  margin: 4px 0;
  font-size: 14px;
  color: #64748b;
  line-height: 1.4;
}

.coupon-expiry {
  color: #3b82f6 !important;
  font-size: 13px;
  margin-top: 8px;
  font-weight: 600;
}

.no-coupons {
  text-align: center;
  padding: 60px 20px;
  color: #64748b;
  background: #f8fafc;
  border-radius: 12px;
  border: 2px dashed #cbd5e1;
}

.orders-section {
  padding: 24px;
  color: #64748b;
}

.mt-40 {
  margin-top: 40px;
}

.coupon-card.available {
  border-color: #10b981;
}

.coupon-card.available:before {
  background: linear-gradient(135deg, #10b981, #34d399);
}

.coupon-card.available .coupon-value {
  color: #10b981;
}

.favorites-section {
  padding: 24px;
}

.favorites-section h3 {
  margin: 0 0 24px 0;
  color: #1e293b;
  font-size: 18px;
  font-weight: 700;
}

.favorites-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.favorite-product-card {
  cursor: default;
  transition: all 0.3s ease;
  height: 100%;
}

.favorite-product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
}

.favorite-product-image {
  text-align: center;
  padding: 12px;
}

.favorite-product-image img {
  width: 100%;
  height: 180px;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.favorite-product-image img:hover {
  transform: scale(1.05);
}

.favorite-product-info {
  padding: 12px;
}

.favorite-product-info h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  cursor: pointer;
  transition: color 0.3s ease;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.favorite-product-info h4:hover {
  color: #3b82f6;
}

.product-price {
  margin: 0 0 12px 0;
  font-size: 18px;
  font-weight: 700;
  color: #ef4444;
}

.no-favorites {
  text-align: center;
  padding: 60px 20px;
  color: #64748b;
  background: #f8fafc;
  border-radius: 12px;
  border: 2px dashed #cbd5e1;
}

.no-favorites p {
  margin: 0 0 20px 0;
  font-size: 16px;
}

.favorites-section p {
  margin: 12px 0 0 0;
  color: #64748b;
  font-size: 14px;
}

.orders-section {
  padding: 24px;
}

.orders-section h3 {
  margin: 0 0 24px 0;
  color: #1e293b;
  font-size: 18px;
  font-weight: 700;
}

.order-status-tabs {
  margin-bottom: 20px;
}

.orders-list {
  margin-top: 20px;
}

.order-item-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  margin-bottom: 20px;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.order-item-card:hover {
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
}

.order-info {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #64748b;
}

.order-id {
  font-weight: 600;
  color: #475569;
}

.order-time {
  color: #64748b;
}

.order-status {
  font-size: 14px;
  font-weight: 600;
}

.status-pending {
  color: #f59e0b;
}

.status-processing {
  color: #3b82f6;
}

.status-shipping {
  color: #10b981;
}

.status-completed {
  color: #8b5cf6;
}

.status-cancelled {
  color: #ef4444;
}

.order-products {
  padding: 20px;
}

.order-product-item {
  display: flex;
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px solid #f1f5f9;
}

.order-product-item:last-child {
  border-bottom: none;
}

.order-product-item .product-image {
  width: 80px;
  height: 80px;
  flex-shrink: 0;
}

.order-product-item .product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.order-product-item .product-image img:hover {
  transform: scale(1.05);
}

.order-product-item .product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.order-product-item .product-info h5 {
  margin: 0 0 8px 0;
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  cursor: pointer;
  transition: color 0.3s ease;
}

.order-product-item .product-info h5:hover {
  color: #3b82f6;
}

.product-spec {
  margin: 0 0 8px 0;
  font-size: 13px;
  color: #64748b;
}

.product-price-quantity {
  display: flex;
  gap: 12px;
  font-size: 14px;
}

.product-price-quantity .price {
  font-weight: 700;
  color: #ef4444;
}

.product-price-quantity .quantity {
  color: #64748b;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #f8fafc;
  border-top: 1px solid #e2e8f0;
}

.order-total {
  font-size: 14px;
  color: #64748b;
}

.total-price {
  font-size: 16px;
  font-weight: 700;
  color: #ef4444;
}

.order-actions {
  display: flex;
  gap: 10px;
}

.no-orders {
  text-align: center;
  padding: 60px 20px;
  color: #64748b;
  background: #f8fafc;
  border-radius: 12px;
  border: 2px dashed #cbd5e1;
}

.no-orders p {
  margin: 0 0 20px 0;
  font-size: 16px;
}
</style>
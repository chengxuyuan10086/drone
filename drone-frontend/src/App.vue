<template>
  <div id="app">
    <el-container class="app-container">
      <el-header class="app-header">
        <div class="header-content">
          <div class="logo">
            <h1>翱翔</h1>
          </div>

          <!-- 主导航栏 -->
          <el-menu
              :default-active="activeIndex"
              mode="horizontal"
              router
              class="nav-menu"
              :ellipsis="false"
          >
            <el-menu-item index="/">首页</el-menu-item>
            <el-menu-item index="/products">商品</el-menu-item>
            <el-menu-item index="/cart" v-if="isLoggedIn">购物车</el-menu-item>
            <el-menu-item index="/favorites" v-if="isLoggedIn">我的收藏</el-menu-item>
            <el-menu-item index="/orders" v-if="isLoggedIn">我的订单</el-menu-item>
            <el-menu-item index="/profile" v-if="isLoggedIn">个人中心</el-menu-item>
          </el-menu>

          <div class="user-section">
            <div class="user-info" v-if="isLoggedIn" @click="$router.push('/profile')">
              <el-avatar :size="32" :src="user?.avatar" icon="el-icon-user-solid" class="avatar-link" />
              <span class="username">{{ user?.name || '用户' }}</span>
            </div>
            <div class="logout-section" v-if="isLoggedIn">
              <el-button @click.stop="logout" type="primary" size="small" plain>退出</el-button>
            </div>
            <div class="login-link" v-else>
              <el-button @click="$router.push('/login')" type="primary" plain>登录</el-button>
              <el-button @click="$router.push('/register')" type="default" plain>注册</el-button>
            </div>
          </div>
        </div>
      </el-header>

      <el-main class="app-main">
        <router-view></router-view>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted, watch, computed, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { cartApi } from './api/index.js'
import { ElMessage } from 'element-plus'
import { jwtUtils } from './utils/jwtUtils.js'

export default {
  name: 'App',
  setup() {
    const router = useRouter()
    const route = useRoute()

    // 响应式状态
    const user = ref(null)
    const cartItemCount = ref(0)
    const activeIndex = ref('/')
    const isStateUpdating = ref(false)
    const lastLoginTime = ref(0) // 记录最后登录时间

    // 计算属性：严格的登录状态判断
    const isLoggedIn = computed(() => {
      // 检查用户对象和token是否存在
      if (!user.value || !user.value.token) {
        return false;
      }

      // 严格检查token是否有效
      try {
        const isExpired = jwtUtils.isTokenExpired(user.value.token);
        if (isExpired) {
          // token过期，清除用户状态
          console.log('检测到token已过期，清除登录状态');
          updateUserState(null);
          return false;
        }
        return true;
      } catch (error) {
        // 解析token失败，清除用户状态
        console.error('token解析失败，清除登录状态:', error);
        updateUserState(null);
        return false;
      }
    })

    // 监听路由变化
    watch(
        () => route.path,
        (newPath) => {
          activeIndex.value = newPath
        },
        { immediate: true }
    )

    // 获取购物车商品数量（增加容错）
    const loadCartItemCount = async () => {
      if (!isLoggedIn.value || !user.value?.id) {
        cartItemCount.value = 0
        return
      }
      try {
        const response = await cartApi.getTotalQuantity(user.value.id)
        cartItemCount.value = Number(response.data || 0)
      } catch (error) {
        console.error('获取购物车数量失败:', error)
        // 显示错误消息
        if (error.code) {
          console.error(`业务错误 [${error.code}]:`, error.message);
        }
        cartItemCount.value = 0
      }
    }

    // 修复后的状态更新逻辑
    const updateUserState = async (userData) => {
      if (isStateUpdating.value) return

      try {
        isStateUpdating.value = true
        console.log('更新用户状态:', userData?.name)

        // 1. 更新响应式状态（深度克隆避免引用问题）
        user.value = userData ? JSON.parse(JSON.stringify(userData)) : null

        // 2. 更新localStorage
        if (userData) {
          localStorage.setItem('user', JSON.stringify(userData))
          // 记录登录时间
          lastLoginTime.value = Date.now()
        } else {
          localStorage.removeItem('user')
          lastLoginTime.value = 0
        }

        await nextTick()
        // 3. 延迟加载购物车数量，避免立即请求导致的401错误
        // 延迟加载购物车数量，避免与登录请求冲突
        setTimeout(() => {
          loadCartItemCount().catch(() => {
            // 加载购物车数量失败不影响登录状态
          });
        }, 500);

        // 4. 触发自定义事件
        window.dispatchEvent(new CustomEvent('user-state-changed', {
          detail: { user: userData }
        }))

      } catch (error) {
        console.error('更新用户状态失败:', error)
      } finally {
        setTimeout(() => {
          isStateUpdating.value = false
        }, 100)
      }
    }

    // 初始化用户状态（增加容错）
    const initUserState = () => {
      try {
        const storedUser = localStorage.getItem('user')
        if (storedUser) {
          const parsedUser = JSON.parse(storedUser)
          // 宽松的token检查：如果token解析失败或过期，仍允许显示用户信息
          // 后端API调用时会处理token过期问题
          if (parsedUser?.token) {
            try {
              if (!jwtUtils.isTokenExpired(parsedUser.token)) {
                user.value = parsedUser
              } else {
                // 如果token已过期，仍保留用户信息，让用户继续使用
                // 后端API调用时会处理token过期问题
                user.value = parsedUser
              }
            } catch (e) {
              // 解析token失败时，仍保留用户信息
              console.error('解析token失败:', e)
              user.value = parsedUser
            }
          } else {
            // 如果没有token，清除本地存储
            localStorage.removeItem('user')
            user.value = null
          }
        }
      } catch (error) {
        console.error('恢复用户状态失败:', error)
        // 即使解析失败，也不清除localStorage，让用户可以手动处理
      }
    }

    // 监听storage事件（跨标签页同步）
    const handleStorageChange = (e) => {
      if (e.key === 'user' && !isStateUpdating.value) {
        console.log('检测到跨标签页用户状态变化')
        try {
          let newUser = null
          if (e.newValue) {
            newUser = JSON.parse(e.newValue)
          }

          // 只有状态不同时才更新
          if (JSON.stringify(user.value) !== JSON.stringify(newUser)) {
            user.value = newUser
            setTimeout(loadCartItemCount, 0)
          }
        } catch (error) {
          console.error('处理storage事件失败:', error)
        }
      }
    }

    // 检查并刷新token（如果接近过期）
    const checkAndRefreshToken = () => {
      if (!user.value || !user.value.token) return
      
      try {
        // 如果token将在1小时内过期，考虑刷新
        const payload = JSON.parse(atob(user.value.token.split('.')[1]))
        const exp = payload.exp * 1000 // 转换为毫秒
        const now = Date.now()
        const timeUntilExpiry = exp - now
        
        // 如果距离过期还有不到1小时
        if (timeUntilExpiry > 0 && timeUntilExpiry < 3600000) {
          console.log('检测到token即将过期，建议刷新')
          // 这里可以调用刷新token的API
        }
      } catch (error) {
        console.error('检查token过期时间失败:', error)
      }
    }

    // 注册全局方法
    const registerGlobalMethods = () => {
      window.updateAppUserState = (userData) => {
        console.log('全局更新用户状态方法被调用')
        updateUserState(userData)
      }
    }

    onMounted(() => {
      console.log('App.vue 挂载完成')
      // 1. 初始化用户状态
      initUserState()
      // 2. 注册全局方法
      registerGlobalMethods()
      // 3. 监听storage事件
      window.addEventListener('storage', handleStorageChange)
      // 4. 加载购物车数量
      setTimeout(loadCartItemCount, 100)
      // 5. 定期检查token状态
      setInterval(checkAndRefreshToken, 300000) // 每5分钟检查一次
    })

    onUnmounted(() => {
      window.removeEventListener('storage', handleStorageChange)
      delete window.updateAppUserState
    })

    // 退出登录
    const logout = () => {
      updateUserState(null)
      ElMessage.success('已退出登录')
      router.push('/')
    }

    return {
      user,
      cartItemCount,
      activeIndex,
      isLoggedIn, // 暴露计算属性
      updateUserState,
      logout
    }
  }
}
</script>

<style scoped>
/* 现代化浅色主题样式 */
.app-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
}

.app-header {
  padding: 0;
  background: linear-gradient(135deg, #ffffff 0%, #f8f9ff 100%);
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 1000;
  border-bottom: 1px solid #e2e8f0;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
}

.logo h1 {
  margin: 0;
  color: #1e293b;
  font-size: 24px;
  font-weight: 700;
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.nav-menu {
  flex: 1;
  margin: 0 30px;
  background-color: transparent;
}

.user-section {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 24px;
  transition: all 0.3s ease;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1) 0%, rgba(96, 165, 250, 0.1) 100%);
  border: 1px solid rgba(59, 130, 246, 0.2);
}

.user-info:hover {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.2) 0%, rgba(96, 165, 250, 0.2) 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.15);
}

.avatar-link {
  cursor: pointer;
}

.logout-section {
  margin-left: 10px;
}

.username {
  font-weight: 600;
  color: #1e293b;
}

.app-main {
  width: 100%;
  padding: 0;
  margin: 0;
  max-width: 100%;
  background-color: inherit;
}

/* 导航菜单样式 */
:deep(.el-menu--horizontal) {
  background-color: transparent !important;
  border-bottom: none !important;
}

:deep(.el-menu-item) {
  height: 60px;
  line-height: 60px;
  color: #475569 !important;
  background-color: transparent !important;
  font-weight: 500;
  transition: all 0.3s ease;
  position: relative;
}

:deep(.el-menu-item:hover) {
  color: #3b82f6 !important;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1) 0%, rgba(96, 165, 250, 0.1) 100%) !important;
  border-radius: 8px;
  transform: translateY(-1px);
}

:deep(.el-menu-item.is-active) {
  color: #3b82f6 !important;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.15) 0%, rgba(96, 165, 250, 0.15) 100%) !important;
  border-radius: 8px;
  font-weight: 600;
}

:deep(.el-menu-item.is-active)::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  height: 3px;
  background: linear-gradient(90deg, #3b82f6, #60a5fa);
  border-radius: 2px;
}

:deep(.el-badge__content--danger) {
  background-color: #f56c6c;
}

/* 按钮样式 */
:deep(.el-button--primary) {
  background-color: #409eff;
  border-color: #409eff;
}

:deep(.el-button--primary:hover) {
  background-color: #66b1ff;
  border-color: #66b1ff;
}

:deep(.el-button--plain) {
  color: #3b82f6;
  border-color: #3b82f6;
  background-color: rgba(59, 130, 246, 0.1);
  font-weight: 500;
}

:deep(.el-button--plain:hover) {
  color: #ffffff;
  border-color: #3b82f6;
  background: linear-gradient(135deg, #3b82f6, #60a5fa);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

/* 下拉菜单样式 */
:deep(.el-dropdown-menu) {
  background-color: #1a1a1a;
  border: 1px solid #222;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

:deep(.el-dropdown-menu__item) {
  color: #ffffff;
  background-color: #1a1a1a;
  transition: all 0.3s ease;
}

:deep(.el-dropdown-menu__item:hover) {
  background-color: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

/* 登录/注册按钮 */
.login-link :deep(.el-button--primary) {
  background-color: #409eff;
  border-color: #409eff;
}

.login-link :deep(.el-button--default) {
  color: #3b82f6;
  border-color: #3b82f6;
  background-color: rgba(59, 130, 246, 0.1);
  font-weight: 500;
}

.login-link :deep(.el-button--default:hover) {
  color: #ffffff;
  border-color: #3b82f6;
  background: linear-gradient(135deg, #3b82f6, #60a5fa);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}
</style>
import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import { jwtUtils } from './utils/jwtUtils.js'

// 导入组件
import HomePage from './components/HomePage.vue'
import ProductList from './components/ProductList.vue'
import ProductDetail from './components/ProductDetail.vue'
import ShoppingCart from './components/ShoppingCart.vue'
import OrderList from './components/OrderList.vue'
import OrderDetail from './components/OrderDetail.vue'
import UserProfile from './components/UserProfile.vue'
import UserRegister from './components/UserRegister.vue'
import LoginForm from './components/LoginForm.vue'
import FavoritesList from './components/FavoritesList.vue'
import PaymentConfirmation from './components/PaymentConfirmation.vue'
import PaymentResult from './components/PaymentResult.vue'
import PaymentProcessing from './components/PaymentProcessing.vue'

// 创建路由
const routes = [
  { path: '/', component: HomePage },
  { path: '/products', component: ProductList },
  { path: '/product/:id', component: ProductDetail, props: true },
  { path: '/cart', component: ShoppingCart },
  { path: '/orders', component: OrderList },
  { path: '/order-detail/:id', component: OrderDetail, props: true },
  { path: '/profile', component: UserProfile },
  { path: '/favorites', component: FavoritesList },
  { path: '/login', component: LoginForm },
  { path: '/register', component: UserRegister },
  { path: '/payment/confirmation', component: PaymentConfirmation },
  { path: '/payment/result', component: PaymentResult },
  { path: '/payment/process', component: PaymentProcessing }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 修复后的路由守卫 - 验证token有效性
router.beforeEach((to, from, next) => {
  // 定义完全公开的路由（无需登录）
  const publicRoutes = ['/', '/products', '/product/:id', '/register', '/login', '/payment/process', '/payment/result', '/payment/confirmation'];

  // 检查当前路由是否为公开路由
  const isPublic = publicRoutes.some(route => {
    // 处理动态路由（商品详情页）
    if (route.includes(':id')) {
      return to.path.startsWith('/product/');
    }
    return to.path === route;
  });

  // 检查登录状态（严格验证token）
  let isLoggedIn = false;
  let token = null;
  try {
    const userStr = localStorage.getItem('user');
    if (userStr) {
      const user = JSON.parse(userStr);
      // 验证用户对象是否包含有效的token（未过期）
      if (user && typeof user === 'object' && user.token && !jwtUtils.isTokenExpired(user.token)) {
        token = user.token;
        isLoggedIn = true;
      }
    }
  } catch (e) {
    console.error('校验登录状态失败:', e);
    isLoggedIn = false;
  }

  // 核心逻辑：
  // 1. 公开路由：直接放行
  // 2. 非公开路由但已登录：放行
  // 3. 非公开路由且未登录：跳登录页
  // 4. 已登录但访问登录页：跳首页
  if (isPublic) {
    // 已登录用户访问登录页，跳转到首页
    if (isLoggedIn && token && to.path === '/login') {
      next('/');
    } else {
      next();
    }
  } else if (isLoggedIn && token) {
    next();
  } else if (to.path === '/login') {
    next();
  } else {
    next('/login');
  }
})

const app = createApp(App)

app.use(ElementPlus)
app.use(router)
app.mount('#app')
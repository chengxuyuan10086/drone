<template>
  <div class="login-form-wrapper">
    <div class="login-header">
      <i class="el-icon-user" style="font-size: 48px; color: #409eff;"></i>
      <h2>用户登录</h2>
      <p>欢迎回到翱翔</p>
    </div>

    <el-form :model="loginForm" :rules="rules" ref="loginFormRef" label-width="0px" class="login-form">
      <el-form-item prop="username">
        <el-input
          v-model="loginForm.username"
          placeholder="请输入用户名"
          size="large"
          prefix-icon="el-icon-user"
          @keyup.enter="submitForm"
        />
      </el-form-item>

      <el-form-item prop="password">
        <el-input
          v-model="loginForm.password"
          type="password"
          placeholder="请输入密码"
          size="large"
          prefix-icon="el-icon-lock"
          @keyup.enter="submitForm"
        />
      </el-form-item>

      <el-form-item>
        <el-checkbox v-model="rememberMe">记住我</el-checkbox>
      </el-form-item>

      <el-form-item>
        <el-button
          type="primary"
          @click="submitForm"
          :loading="loading"
          size="large"
          class="login-button"
        >
          登录
        </el-button>
      </el-form-item>

      <div class="login-footer">
        <el-link type="primary" @click="handleRegister">立即注册</el-link>
        <el-link type="info" @click="handleForgotPassword">忘记密码？</el-link>
      </div>
    </el-form>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { userApi } from '../api/index.js'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

export default {
  name: 'LoginForm',
  emits: ['login-success'],
  setup(props, { emit }) {
    const router = useRouter()
    const loginFormRef = ref(null)
    const loading = ref(false)
    const rememberMe = ref(false)

    const loginForm = reactive({
      username: '',
      password: ''
    })

    const rules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' }
      ]
    }

    /**
     * 格式化生日日期
     * @param {string} birthday - 生日日期字符串
     * @returns {string} 格式化后的生日日期
     */
    const formatBirthday = (birthday) => {
      if (!birthday) return birthday;
      if (typeof birthday === 'string' && birthday.includes('T')) {
        const date = new Date(birthday);
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        return `${year}-${month}-${day}`;
      }
      return birthday;
    };

    /**
     * 更新用户状态
     * @param {Object} userData - 用户数据
     */
    const updateUserState = (userData) => {
      // 更新localStorage，包含完整用户信息
      localStorage.setItem('user', JSON.stringify(userData))
      
      // 更新全局用户状态，确保导航栏头像立即显示
      if (window.updateAppUserState && typeof window.updateAppUserState === 'function') {
        window.updateAppUserState(userData)
      } else {
        // 触发storage事件
        window.dispatchEvent(new StorageEvent('storage', {
          key: 'user',
          newValue: JSON.stringify(userData),
          oldValue: null
        }))
      }
    };

    /**
     * 提交登录表单
     */
    const submitForm = async () => {
      try {
        await loginFormRef.value.validate()
        loading.value = true

        const response = await userApi.login(loginForm.username, loginForm.password)
        
        // 检查响应结构，兼容不同的响应格式
        let loginData = response.data;

        // 检查是否是统一响应格式 {code, message, data}
        if (loginData && typeof loginData === 'object' && loginData.code !== undefined && loginData.message !== undefined) {
          // 这是统一响应格式，实际数据在data字段中
          loginData = loginData.data || {};
        }

        // 验证登录数据
        if (!loginData.userId || !loginData.username || !loginData.token) {
          throw new Error('登录响应数据不完整')
        }

        // 创建基本用户数据
        const basicUserData = {
          id: loginData.userId,
          name: loginData.username,
          token: loginData.token
        };
        
        // 先更新localStorage，确保请求头中有token
        localStorage.setItem('user', JSON.stringify(basicUserData))
        
        // 设置登录时间
        if (window.setLastLoginTime) {
          window.setLastLoginTime();
        }

        // 尝试获取完整用户信息，包含头像
        let fullUserInfo = {};
        try {
          const userInfoResponse = await userApi.getUserInfo(loginData.userId)
          fullUserInfo = userInfoResponse.data || {}
        } catch (error) {
          // 获取完整用户信息失败，不影响登录流程
          console.warn('获取完整用户信息失败:', error);
        }
        
        // 合并用户信息，确保包含头像
        const userData = {
          ...basicUserData,
          ...fullUserInfo,
          name: fullUserInfo.username || basicUserData.name,
          birthday: formatBirthday(fullUserInfo.birthday),
          avatar: fullUserInfo.avatar // 确保头像字段正确
        };
        
        // 更新用户状态
        updateUserState(userData)
        
        // 登录成功提示并跳转
        ElMessage.success('登录成功')
        if (router.currentRoute.value.path === '/login') {
          router.push('/')
        }
        
        // 触发登录成功事件
        emit('login-success', userData)
      } catch (error) {
        console.error('登录失败:', error)
        if (error.code) {
          // 业务错误
          ElMessage.error(error.message || '登录失败')
        } else {
          // 网络或其他错误
          ElMessage.error(error.message || '网络错误，请稍后重试')
        }
      } finally {
        loading.value = false
      }
    }

    /**
     * 重置登录表单
     */
    const resetForm = () => {
      if (loginFormRef.value) {
        loginFormRef.value.resetFields()
      }
    }

    /**
     * 跳转到注册页面
     */
    const handleRegister = () => {
      router.push('/register')
    }

    /**
     * 处理忘记密码
     */
    const handleForgotPassword = () => {
      ElMessage.info('跳转到找回密码页面')
      // 这里可以跳转到找回密码页面
      // router.push('/forgot-password')
    }

    return {
      loginFormRef,
      loginForm,
      rules,
      loading,
      rememberMe,
      submitForm,
      resetForm,
      handleRegister,
      handleForgotPassword
    }
  }
}
</script>

<style scoped>
.login-form-wrapper {
  padding: 20px;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h2 {
  margin: 15px 0 10px 0;
  color: #333;
  font-size: 24px;
}

.login-header p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.login-form {
  max-width: 350px;
  margin: 0 auto;
}

:deep(.el-form-item) {
  margin-bottom: 22px;
}

.login-button {
  width: 100%;
  margin-top: 10px;
}

.login-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
}
</style>
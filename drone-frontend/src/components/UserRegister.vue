<template>
  <div class="register-container">
    <el-card class="register-card">
      <h2>用户注册</h2>
      <el-form
          :model="registerForm"
          :rules="rules"
          ref="registerFormRef"
          label-width="100px"
          class="register-form"
      >
        <el-form-item label="用户名" prop="name">
          <el-input
              v-model="registerForm.name"
              placeholder="请输入用户名"
              :prefix-icon="User"
          />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input
              v-model="registerForm.email"
              placeholder="请输入邮箱"
              :prefix-icon="Message"
          />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input
              v-model="registerForm.phone"
              placeholder="请输入手机号"
              :prefix-icon="Iphone"
          />
        </el-form-item>

        <el-form-item label="性别" prop="gender" required>
          <el-radio-group v-model="registerForm.gender">
            <el-radio label="1">男</el-radio>
            <el-radio label="0">女</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="生日" prop="birthday">
          <el-date-picker
              v-model="registerForm.birthday"
              type="date"
              placeholder="请选择生日"
              style="width: 100%"
              value-format="YYYY-MM-DD"
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="请输入密码"
              show-password
              :prefix-icon="Lock"
          />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              show-password
              :prefix-icon="Lock"
          />
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              @click="handleRegister"
              :loading="loading"
              class="register-button"
          >
            注册
          </el-button>
          <el-button @click="goToLogin">
            已有账号？去登录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus' // 确保完整导入
import { userApi } from '@/api'
import { User, Message, Iphone, Lock } from '@element-plus/icons-vue'

export default {
  name: 'UserRegister',
  setup() {
    const router = useRouter()
    const registerFormRef = ref()

    const registerForm = ref({
      name: '',
      email: '',
      phone: '',
      password: '',
      confirmPassword: '',
      gender: '', // 性别必填，无默认值
      birthday: '' // 生日字段
    })

    const loading = ref(false)

    // 验证规则
    const rules = {
      name: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度应在3-20个字符之间', trigger: 'blur' }
      ],
      email: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
      ],
      phone: [
        { required: true, message: '请输入手机号', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
      ],
      gender: [
        { required: true, message: '请选择性别', trigger: 'change' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度应在6-20个字符之间', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请再次输入密码', trigger: 'blur' },
        {
          validator: (rule, value, callback) => {
            if (value !== registerForm.value.password) {
              callback(new Error('两次输入的密码不一致'))
            } else {
              callback()
            }
          },
          trigger: 'blur'
        }
      ]
    }

    // 修复后的注册逻辑
    const handleRegister = async () => {
      try {
        // 1. 表单验证
        await registerFormRef.value.validate()
        loading.value = true

        // 2. 调用注册API
        const response = await userApi.register(registerForm.value)

        // 3. 由于使用统一响应格式，注册成功时后端会返回用户数据，没有错误即为成功
        // 响应拦截器会自动处理ApiResponse格式，提取data部分
        if (response.data) {
          // 修复提示显示问题
          ElMessage({
            type: 'success',
            message: '注册成功！即将为您自动登录...',
            duration: 2000
          })

          // 4. 简化自动登录逻辑（容错处理）
          try {
            // 使用用户名/密码登录
            const loginResponse = await userApi.login(
                registerForm.value.name,
                registerForm.value.password
            )

            // 兼容登录API返回格式
            if (loginResponse.data) {
              // 登录成功，从响应中获取用户信息和token
              // 后端返回UserLoginResponse对象，包含token、userId、username等信息
              const loginData = loginResponse.data; // 这是经过拦截器处理后的UserLoginResponse对象
              const token = loginData.token || '';
              const userId = loginData.userId || loginData.id;
              const username = loginData.username || registerForm.value.name;

              // 先创建基本用户数据
              const basicUserInfo = {
                id: userId,
                username: username,
                token: token,
                name: loginData.username || registerForm.value.name
              }

              // 尝试获取完整用户信息
              try {
                console.log('尝试获取完整用户信息')
                const response = await userApi.getUserInfo(userId)
                const fullUserInfo = response.data
                
                console.log('获取到的完整用户信息:', fullUserInfo)
                
                // 格式化生日日期，处理时区问题
                const formatBirthday = (birthday) => {
                  if (!birthday) return birthday;
                  if (typeof birthday === 'string' && birthday.includes('T')) {
                    // 创建日期对象并转换为本地时间，避免时区偏移
                    const date = new Date(birthday);
                    const year = date.getFullYear();
                    const month = String(date.getMonth() + 1).padStart(2, '0');
                    const day = String(date.getDate()).padStart(2, '0');
                    return `${year}-${month}-${day}`;
                  }
                  return birthday;
                };
                
                // 合并完整用户信息
        const userInfo = {
          ...basicUserInfo,
          ...fullUserInfo,
          name: fullUserInfo.username || basicUserInfo.name, // 确保name字段正确
          birthday: formatBirthday(fullUserInfo.birthday) // 格式化生日日期
        };
                
                console.log('最终的用户数据:', userInfo);

                // 5. 更新全局状态（优先使用全局方法）
                if (window.updateAppUserState && typeof window.updateAppUserState === 'function') {
                  window.updateAppUserState(userInfo)
                } else {
                  // 备用方案
                  localStorage.setItem('user', JSON.stringify(userInfo))
                  window.dispatchEvent(new StorageEvent('storage', {
                    key: 'user',
                    newValue: JSON.stringify(userInfo)
                  }))
                }
              } catch (error) {
                console.error('获取完整用户信息失败:', error)
                // 如果获取完整用户信息失败，使用基本用户数据
                console.log('使用基本用户数据更新状态')
                
                // 5. 更新全局状态（优先使用全局方法）
                if (window.updateAppUserState && typeof window.updateAppUserState === 'function') {
                  window.updateAppUserState(basicUserInfo)
                } else {
                  // 备用方案
                  localStorage.setItem('user', JSON.stringify(basicUserInfo))
                  window.dispatchEvent(new StorageEvent('storage', {
                    key: 'user',
                    newValue: JSON.stringify(basicUserInfo)
                  }))
                }
              }

              // 6. 延迟跳转首页
              setTimeout(() => {
                router.push('/')
              }, 1500)
            } else {
              // 自动登录失败，提示手动登录
              ElMessage.warning('自动登录失败，请手动登录')
              setTimeout(() => {
                router.push('/login')
              }, 1500)
            }
          } catch (loginError) {
            console.error('自动登录失败:', loginError)
            ElMessage.warning('自动登录失败，请手动登录')
            setTimeout(() => {
              router.push('/login')
            }, 1500)
          }
        } else {
          // 注册失败提示
          const errorMsg = response.data?.message || response.message || '注册失败'
          ElMessage.error(errorMsg)
        }
      } catch (error) {
        console.error('注册失败:', error)
        // 详细的错误提示
        const errorMsg = error.response?.data?.message ||
            error.message ||
            '网络错误，请稍后重试'
        ElMessage.error(errorMsg)
      } finally {
        loading.value = false
      }
    }

    // 跳转到登录页
    const goToLogin = () => {
      router.push('/login')
    }

    return {
      registerFormRef,
      registerForm,
      rules,
      loading,
      handleRegister,
      goToLogin,
      User,
      Message,
      Iphone,
      Lock
    }
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
}

.register-card {
  width: 100%;
  max-width: 450px;
  padding: 20px;
}

.register-form {
  margin-top: 20px;
}

.register-button {
  width: 100%;
  margin-bottom: 10px;
}
</style>
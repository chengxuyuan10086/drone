<template>
  <div class="payment-processing">
    <div class="processing-container">
      <div class="processing-icon">
        <el-icon :size="60" class="icon">
          <Loading />
        </el-icon>
      </div>
      
      <h2 class="processing-title">正在支付</h2>
      <p class="processing-desc">请勿关闭页面，正在处理您的支付请求...</p>
      
      <div class="progress-container">
        <el-progress 
          :percentage="progress" 
          :status="progressStatus"
          :stroke-width="8"
          :show-text="true"
        />
      </div>
      
      <div class="step-info">
        <p class="current-step">{{ currentStep }}</p>
      </div>
      
      <div class="payment-info" v-if="paymentInfo">
        <p class="info-item"><strong>订单号：</strong>{{ paymentInfo.orderNo }}</p>
        <p class="info-item"><strong>支付金额：</strong>¥{{ paymentInfo.amount }}</p>
        <p class="info-item"><strong>支付方式：</strong>{{ paymentInfo.payTypeText }}</p>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { paymentApi } from '@/api'
import { pollPaymentStatus, getPaymentTypeName } from '@/utils/paymentUtils'

export default {
  name: 'PaymentProcessing',
  components: {
    Loading
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    
    const progress = ref(10)
    const progressStatus = ref('success')
    const currentStep = ref('准备支付请求...')
    const paymentInfo = ref(null)
    
    // 用于控制轮询
    let pollIntervalId = null;
    
    // 清理轮询定时器
    const cleanupPolling = () => {
      if (pollIntervalId) {
        clearInterval(pollIntervalId);
        pollIntervalId = null;
      }
    };
    
    // 创建并提交支付宝支付表单
    const createAndSubmitAlipayForm = (payForm) => {
      try {
        // 创建表单元素
        const form = document.createElement('form');
        form.method = 'POST';
        form.style.display = 'none';
        form.innerHTML = payForm;
        
        // 添加到文档并提交
        document.body.appendChild(form);
        form.submit();
        
        // 提交后移除表单
        setTimeout(() => {
          document.body.removeChild(form);
        }, 1000);
      } catch (error) {
        console.error('创建支付宝支付表单失败:', error);
        ElMessage.error('跳转到支付宝支付页面失败，请稍后重试');
      }
    };
    
    // 使用沙箱支付的新流程
    const sandboxPaymentProcess = async () => {
      const orderId = route.query.orderId
      const orderNo = route.query.orderNo
      const amount = parseFloat(route.query.amount)
      const paymentType = parseInt(route.query.paymentType)
      
      if (!orderId || !orderNo || !amount || !paymentType) {
        ElMessage.error('支付参数不完整')
        router.push('/cart')
        return
      }
      
      // 初始化支付信息显示
      paymentInfo.value = {
        orderNo: orderNo,
        amount: amount.toFixed(2),
        payTypeText: getPaymentTypeName(paymentType)
      }
      
      try {
        // 步骤1: 创建支付订单
        progress.value = 20
        currentStep.value = '正在创建支付订单...'
        await new Promise(resolve => setTimeout(resolve, 1000))
        
        // 调用后端创建支付订单接口
        const createPayResponse = await paymentApi.createPayOrder(orderNo, amount, paymentType)
        const payData = createPayResponse.data
        
        if (!payData) {
          throw new Error('创建支付订单失败')
        }
        
        // 步骤2: 处理支付参数
        progress.value = 40
        currentStep.value = '正在处理支付参数...'
        await new Promise(resolve => setTimeout(resolve, 1000))
        
        // 处理支付宝支付
        if (paymentType === 1) { // 支付宝支付
          if (payData.payParams) {
            // 步骤3: 提交支付宝支付表单
            progress.value = 60
            currentStep.value = '正在跳转到支付宝支付页面...'
            await new Promise(resolve => setTimeout(resolve, 500))
            
            // 创建并提交支付宝支付表单
            createAndSubmitAlipayForm(payData.payParams)
            
            // 步骤4: 开始轮询支付状态
            progress.value = 80
            currentStep.value = '等待您完成支付...'
          }
        } else {
          // 其他支付方式处理
          progress.value = 60
          currentStep.value = '等待您完成支付...'
          await new Promise(resolve => setTimeout(resolve, 1000))
        }
        
        // 开始轮询支付状态
        const stopPolling = pollPaymentStatus(
          orderNo,
          paymentType,
          // 支付成功回调
          (statusData) => {
            progress.value = 100
            progressStatus.value = 'success'
            currentStep.value = '支付成功！正在跳转...'
            
            // 延迟跳转到结果页面
            setTimeout(() => {
              router.push(`/payment/result?orderId=${orderId}&status=success&orderNo=${orderNo}`)
            }, 1500)
          },
          // 支付失败回调
          (errorData) => {
            progressStatus.value = 'exception'
            currentStep.value = errorData.message || '支付失败或已取消'
            
            // 延迟跳转到失败结果页面
            setTimeout(() => {
              router.push(`/payment/result?orderId=${orderId}&status=failed&msg=${encodeURIComponent(errorData.message || '支付失败')}&orderNo=${orderNo}`)
            }, 1500)
          },
          3000, // 每3秒查询一次
          30    // 最多查询30次
        )
        
        // 如果需要手动停止轮询，可以在组件卸载时调用stopPolling()
        // 这里我们可以将其存储以便在需要时使用
        // 例如：window.stopPaymentPolling = stopPolling;
      } catch (error) {
        console.error('沙箱支付处理异常:', error)
        progressStatus.value = 'exception'
        currentStep.value = '支付异常，正在处理错误...'
        
        // 显示错误信息
        if (error.code) {
          ElMessage.error(`支付失败 [${error.code}]: ${error.message}`)
        } else {
          ElMessage.error('支付处理失败: ' + error.message)
        }
        
        // 延迟跳转到失败结果页面
        setTimeout(() => {
          router.push(`/payment/result?orderId=${orderId}&status=failed&msg=${encodeURIComponent(error.message || '支付异常')}&orderNo=${orderNo}`)
        }, 1500)
      }
    }
    
    // 模拟支付流程
    const simulatePaymentProcess = async () => {
      const paymentId = route.query.paymentId
      const paymentType = route.query.paymentType
      const orderId = route.query.orderId
      const orderNo = route.query.orderNo // 新增订单号参数
      
      if (!paymentId || !paymentType || !orderId) {
        ElMessage.error('支付参数不完整')
        router.push('/cart')
        return
      }
      
      // 初始化支付信息显示
      paymentInfo.value = {
        orderNo: orderNo || `ORDER_${Date.now()}`,
        amount: route.query.amount || '0.00',
        payTypeText: getPaymentTypeName(parseInt(paymentType))
      }
      
      try {
        // 步骤1: 准备支付
        progress.value = 20
        currentStep.value = '正在准备支付...'
        await new Promise(resolve => setTimeout(resolve, 1000))
        
        // 步骤2: 发起支付请求
        progress.value = 40
        currentStep.value = '正在发起支付请求...'
        await new Promise(resolve => setTimeout(resolve, 1500))
        
        // 步骤3: 处理支付
        progress.value = 60
        currentStep.value = '正在处理支付...'
        await new Promise(resolve => setTimeout(resolve, 1500))
        
        // 步骤4: 验证支付结果
        progress.value = 80
        currentStep.value = '正在验证支付结果...'
        
        // 调用后端支付处理接口
        const response = await paymentApi.processPayment(paymentId, parseInt(paymentType))
        
        // 步骤5: 完成支付
        progress.value = 100
        currentStep.value = '支付处理完成...'
        
        // 根据后端返回结果判断支付是否成功
        if (response.data && response.data.includes('成功')) {
          progressStatus.value = 'success'
          currentStep.value = '支付成功！正在跳转...'
          
          // 延迟跳转到结果页面
          setTimeout(() => {
            router.push(`/payment/result?orderId=${orderId}&status=success&orderNo=${paymentInfo.value.orderNo}`)
          }, 1500)
        } else {
          progressStatus.value = 'exception'
          currentStep.value = '支付失败，正在处理异常...'
          
          // 显示错误信息
          if (response.data) {
            ElMessage.error(`支付失败: ${response.data}`)
          } else {
            ElMessage.error('支付处理失败')
          }
          
          // 延迟跳转到失败结果页面
          setTimeout(() => {
            router.push(`/payment/result?orderId=${orderId}&status=failed&msg=${encodeURIComponent(response.data || '支付失败')}&orderNo=${paymentInfo.value.orderNo}`)
          }, 1500)
        }
      } catch (error) {
        console.error('支付处理异常:', error)
        progressStatus.value = 'exception'
        currentStep.value = '支付异常，正在处理错误...'
        
        // 显示错误信息
        if (error.code) {
          ElMessage.error(`支付失败 [${error.code}]: ${error.message}`)
        } else {
          ElMessage.error('支付处理失败: ' + error.message)
        }
        
        // 延迟跳转到失败结果页面
        setTimeout(() => {
          router.push(`/payment/result?orderId=${orderId}&status=failed&msg=${encodeURIComponent(error.message || '支付异常')}&orderNo=${orderNo}`)
        }, 1500)
      }
    }
    
    onMounted(() => {
      // 根据参数决定使用哪种支付流程
      const useSandbox = route.query.useSandbox === 'true'
      if (useSandbox) {
        sandboxPaymentProcess()
      } else {
        simulatePaymentProcess()
      }
    })
    
    // 组件卸载时清理轮询
    onUnmounted(() => {
      cleanupPolling();
    })
    
    return {
      progress,
      progressStatus,
      currentStep,
      paymentInfo
    }
  }
}
</script>

<style scoped>
.payment-processing {
  min-height: 500px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background-color: #f5f7fa;
}

.processing-container {
  max-width: 500px;
  width: 100%;
  background: white;
  border-radius: 8px;
  padding: 40px 20px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.processing-icon {
  margin: 0 auto 20px;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f0f9ff;
  color: #409eff;
}

.processing-icon .icon {
  display: flex;
  align-items: center;
  justify-content: center;
}

.processing-title {
  font-size: 24px;
  margin: 0 0 15px;
  color: #303133;
}

.processing-desc {
  font-size: 16px;
  color: #606266;
  margin: 0 0 30px;
  line-height: 1.6;
}

.progress-container {
  margin: 30px 0;
}

.step-info {
  margin-top: 20px;
}

.current-step {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.payment-info {
  margin-top: 20px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 6px;
  text-align: left;
}

.info-item {
  margin: 8px 0;
  font-size: 14px;
  color: #606266;
}
</style>
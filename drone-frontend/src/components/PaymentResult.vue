<template>
  <div class="payment-result">
    <div class="result-container">
      <div class="result-icon" :class="resultClass">
        <el-icon :size="60" class="icon">
          <CircleCheck v-if="paymentStatus === 'success'" />
          <CircleClose v-else-if="paymentStatus === 'failed'" />
          <Warning v-else-if="paymentStatus === 'pending'" />
        </el-icon>
      </div>
      
      <h2 class="result-title">{{ resultTitle }}</h2>
      <p class="result-desc">{{ resultDesc }}</p>
      
      <div class="result-info" v-if="orderInfo">
        <div class="info-item">
          <span class="label">订单号:</span>
          <span class="value">{{ orderInfo.orderNo }}</span>
        </div>
        <div class="info-item">
          <span class="label">订单金额:</span>
          <span class="value">¥{{ orderInfo.paymentAmount ? orderInfo.paymentAmount.toFixed(2) : '0.00' }}</span>
        </div>
        <div class="info-item" v-if="paymentInfo">
          <span class="label">支付方式:</span>
          <span class="value">{{ getPaymentMethodText(paymentInfo.paymentType) }}</span>
        </div>
        <div class="info-item" v-if="paymentInfo && paymentInfo.paymentTime">
          <span class="label">支付时间:</span>
          <span class="value">{{ formatDate(paymentInfo.paymentTime) }}</span>
        </div>
      </div>
      
      <div class="result-actions">
        <el-button 
          type="primary" 
          size="large" 
          @click="viewOrder"
          class="action-btn"
        >
          查看订单
        </el-button>
        <el-button 
          size="large" 
          @click="goHome"
          class="action-btn"
        >
          返回首页
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CircleCheck, CircleClose, Warning } from '@element-plus/icons-vue'
import { orderApi, paymentApi } from '@/api'

export default {
  name: 'PaymentResult',
  components: {
    CircleCheck, CircleClose, Warning
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    
    const paymentStatus = ref('') // success, failed, pending
    const orderInfo = ref(null)
    const paymentInfo = ref(null)
    
    // 根据路由参数初始化支付结果
    const initPaymentResult = async () => {
      const orderId = route.query.orderId
      const status = route.query.status
      
      if (!orderId) {
        ElMessage.error('缺少订单ID')
        router.push('/cart')
        return
      }
      
      // 设置支付状态
      paymentStatus.value = status || 'pending'
      
      try {
        // 获取订单信息
        const orderResponse = await orderApi.getOrderDetail(orderId)
        orderInfo.value = orderResponse.data
        
        // 获取支付信息
        const paymentResponse = await paymentApi.getPaymentByOrder(orderId)
        paymentInfo.value = paymentResponse.data
      } catch (error) {
        console.error('获取订单或支付信息失败:', error)
        ElMessage.error('获取订单信息失败: ' + error.message)
      }
    }
    
    // 计算结果类名
    const resultClass = computed(() => {
      return `result-${paymentStatus.value}`
    })
    
    // 计算结果标题
    const resultTitle = computed(() => {
      switch (paymentStatus.value) {
        case 'success':
          return '支付成功'
        case 'failed':
          return '支付失败'
        case 'pending':
          return '支付处理中'
        default:
          return '支付结果'
      }
    })
    
    // 计算结果描述
    const resultDesc = computed(() => {
      // 检查是否有错误信息
      const errorMsg = route.query.msg
      
      switch (paymentStatus.value) {
        case 'success':
          return '您的订单已支付成功，我们会尽快为您安排发货。'
        case 'failed':
          return errorMsg ? `支付失败: ${decodeURIComponent(errorMsg)}` : '支付未能成功，请稍后重试或联系客服。'
        case 'pending':
          return '支付正在处理中，请稍后查看订单状态。'
        default:
          return ''
      }
    })
    
    // 获取支付方式文本
    const getPaymentMethodText = (paymentType) => {
      switch (paymentType) {
        case 1: return '支付宝'
        case 2: return '微信支付'
        case 3: return '银联支付'
        default: return '未知支付方式'
      }
    }
    
    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
    
    // 查看订单
    const viewOrder = () => {
      if (orderInfo.value && orderInfo.value.id) {
        router.push(`/order/${orderInfo.value.id}`)
      } else {
        router.push('/orders')
      }
    }
    
    // 返回首页
    const goHome = () => {
      router.push('/')
    }
    
    onMounted(() => {
      initPaymentResult()
    })
    
    return {
      paymentStatus,
      orderInfo,
      paymentInfo,
      resultClass,
      resultTitle,
      resultDesc,
      getPaymentMethodText,
      formatDate,
      viewOrder,
      goHome
    }
  }
}
</script>

<style scoped>
.payment-result {
  min-height: 500px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background-color: #f5f7fa;
}

.result-container {
  max-width: 500px;
  width: 100%;
  background: white;
  border-radius: 8px;
  padding: 40px 20px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.result-icon {
  margin: 0 auto 20px;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.result-success {
  background-color: #f0f9ff;
  color: #67c23a;
}

.result-failed {
  background-color: #fef0f0;
  color: #f56c6c;
}

.result-pending {
  background-color: #fdf6ec;
  color: #e6a23c;
}

.result-icon .icon {
  display: flex;
  align-items: center;
  justify-content: center;
}

.result-title {
  font-size: 24px;
  margin: 0 0 15px;
  color: #303133;
}

.result-desc {
  font-size: 16px;
  color: #606266;
  margin: 0 0 30px;
  line-height: 1.6;
}

.result-info {
  background-color: #fafafa;
  border-radius: 8px;
  padding: 20px;
  margin: 0 auto 30px;
  max-width: 400px;
  text-align: left;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #ebeef5;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item .label {
  color: #909399;
}

.info-item .value {
  color: #303133;
  font-weight: 500;
}

.result-actions {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.action-btn {
  width: 100%;
  height: 48px;
}

.action-btn:first-child {
  background-color: #409eff;
  border-color: #409eff;
}
</style>
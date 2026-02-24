<template>
  <div class="order-detail">
    <el-card class="order-card">
      <template #header>
        <div class="order-header">
          <span class="order-title">📦 订单详情</span>
          <el-tag :type="getStatusType(order.status)" effect="dark" size="large">
            {{ getStatusText(order.status) }}
          </el-tag>
        </div>
      </template>
      
      <!-- 订单基本信息 -->
      <div class="order-info-section">
        <h3 class="section-title">订单信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <span class="label">订单编号：</span>
            <span class="value">{{ order.orderNo || order.id }}</span>
          </div>
          <div class="info-item">
            <span class="label">创建时间：</span>
            <span class="value">{{ formatDate(order.createTime) }}</span>
          </div>
          <div class="info-item">
            <span class="label">支付方式：</span>
            <span class="value">{{ getPayTypeText(order.paymentType) }}</span>
          </div>
          <div class="info-item">
            <span class="label">支付时间：</span>
            <span class="value">{{ order.paymentTime ? formatDate(order.paymentTime) : '未支付' }}</span>
          </div>
        </div>
      </div>
      
      <!-- 订单金额信息 -->
      <div class="order-amount-section">
        <h3 class="section-title">金额信息</h3>
        <div class="amount-grid">
          <div class="amount-item">
            <span class="label">商品总金额：</span>
            <span class="value">¥{{ order.totalAmount }}</span>
          </div>
          <div class="amount-item">
            <span class="label">优惠金额：</span>
            <span class="value discount">-¥{{ order.discountAmount || 0 }}</span>
          </div>
          <div class="amount-item">
            <span class="label">运费：</span>
            <span class="value">¥{{ order.shippingFee || 0 }}</span>
          </div>
          <div class="amount-item total">
            <span class="label">实付金额：</span>
            <span class="value total-amount">¥{{ order.paymentAmount }}</span>
          </div>
        </div>
      </div>
      
      <!-- 收货地址信息 -->
      <div class="order-address-section">
        <h3 class="section-title">收货信息</h3>
        <div class="address-card">
          <div class="address-info">
            <div class="consignee-info">
              <span class="consignee">{{ order.consignee }}</span>
              <span class="phone">{{ order.phone }}</span>
            </div>
            <div class="address-detail">{{ order.shippingAddress }}</div>
          </div>
        </div>
      </div>
      
      <!-- 订单商品列表 -->
      <div class="order-items-section">
        <h3 class="section-title">商品列表</h3>
        <el-table :data="order.orderItems || []" style="width: 100%">
          <el-table-column prop="productName" label="商品名称" min-width="200">
            <template #default="scope">
              <div class="product-info">
                <img v-if="scope.row.productImage" :src="scope.row.productImage" alt="商品图片" class="product-image">
                <span class="product-name">{{ scope.row.productName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="productSpec" label="规格" min-width="150">
            <template #default="scope">
              <span>{{ scope.row.productSpec || '无' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="price" label="单价" width="100" align="right">
            <template #default="scope">
              <span class="price">¥{{ scope.row.price }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" align="center">
            <template #default="scope">
              <span class="quantity">{{ scope.row.quantity }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="totalPrice" label="小计" width="120" align="right">
            <template #default="scope">
              <span class="total-price">¥{{ scope.row.totalPrice }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 状态流转记录 -->
      <div class="order-status-section">
        <h3 class="section-title">订单状态流转</h3>
        <div class="status-timeline">
          <div class="timeline-item active">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-title">订单创建</div>
              <div class="timeline-time">{{ formatDate(order.createTime) }}</div>
            </div>
          </div>
          <div class="timeline-item" :class="{ active: order.status >= 1 || order.status === 4 || order.status === 5 }">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-title">订单支付</div>
              <div class="timeline-time">{{ order.paymentTime ? formatDate(order.paymentTime) : '待支付' }}</div>
            </div>
          </div>
          <div class="timeline-item" :class="{ active: order.status >= 2 || order.status === 5 }">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-title">商品发货</div>
              <div class="timeline-time">{{ order.shippingTime ? formatDate(order.shippingTime) : '待发货' }}</div>
            </div>
          </div>
          <div class="timeline-item" :class="{ active: order.status >= 3 }">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-title">确认收货</div>
              <div class="timeline-time">{{ order.completeTime ? formatDate(order.completeTime) : '待收货' }}</div>
            </div>
          </div>
          <div class="timeline-item" :class="{ active: order.status === 5 }">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-title">退款完成</div>
              <div class="timeline-time">{{ order.status === 5 ? formatDate(order.updateTime) : '未退款' }}</div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 订单操作 -->
      <div class="order-actions">
        <el-button v-if="order.status === 0" @click="cancelOrder" type="warning" size="large" plain>
          取消订单
        </el-button>
        <el-button v-if="order.status === 2" @click="confirmReceipt" type="success" size="large" plain>
          确认收货
        </el-button>
        <el-button v-if="order.status === 1 || order.status === 2" @click="showRefundDialog = true" type="danger" size="large" plain>
          申请退款
        </el-button>
        <el-button @click="goBack" type="info" size="large">
          返回列表
        </el-button>
      </div>
    </el-card>
    
    <!-- 退款申请对话框 -->
    <el-dialog
      v-model="showRefundDialog"
      title="申请退款"
      width="500px"
      center
    >
      <el-form ref="refundForm" :model="refundForm" label-width="100px">
        <el-form-item label="订单金额">
          <span class="order-amount">¥{{ order.paymentAmount }}</span>
        </el-form-item>
        <el-form-item label="退款原因" required>
          <el-select v-model="refundForm.reason" placeholder="请选择退款原因">
            <el-option label="商品质量问题" value="商品质量问题"></el-option>
            <el-option label="商品描述不符" value="商品描述不符"></el-option>
            <el-option label="商品破损" value="商品破损"></el-option>
            <el-option label="拍错/多拍" value="拍错/多拍"></el-option>
            <el-option label="其他原因" value="其他原因"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="退款说明">
          <el-input
            v-model="refundForm.description"
            type="textarea"
            placeholder="请详细描述退款原因（可选）"
            rows="3"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showRefundDialog = false">取消</el-button>
          <el-button type="danger" @click="applyRefund">提交申请</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { orderApi } from '../api/index.js'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'

export default {
  name: 'OrderDetail',
  setup() {
    const order = ref({})
    const loading = ref(false)
    const showRefundDialog = ref(false)
    const router = useRouter()
    const route = useRoute()
    
    const refundForm = reactive({
      reason: '',
      description: ''
    })
    
    const orderId = computed(() => route.params.id)
    
    // 格式化日期
    const formatDate = (date) => {
      return new Date(date).toLocaleString('zh-CN')
    }
    
    // 获取订单状态文本
    const getStatusText = (status) => {
      const statusMap = {
        0: '待付款',
        1: '待发货',
        2: '待收货',
        3: '已完成',
        4: '已取消',
        5: '已退款'
      }
      return statusMap[status] || '未知状态'
    }
    
    // 获取订单状态类型
    const getStatusType = (status) => {
      const typeMap = {
        0: 'info',
        1: 'warning',
        2: 'primary',
        3: 'success',
        4: 'danger',
        5: 'danger'
      }
      return typeMap[status] || 'info'
    }
    
    // 获取支付方式文本
    const getPayTypeText = (paymentType) => {
      const payTypeMap = {
        1: '支付宝',
        2: '微信支付',
        3: '银联支付'
      }
      return payTypeMap[paymentType] || '未知支付方式'
    }
    
    // 获取订单详情
    const loadOrderDetail = async () => {
      if (!orderId.value) return
      
      loading.value = true
      try {
        const response = await orderApi.getOrderDetail(orderId.value)
        order.value = response || {}
      } catch (error) {
        if (error.code) {
          console.error(`业务错误 [${error.code}]:`, error.message);
          ElMessage.error(error.message || '获取订单详情失败')
        } else {
          ElMessage.error('获取订单详情失败: ' + error.message)
        }
      } finally {
        loading.value = false
      }
    }
    
    // 取消订单
    const cancelOrder = async () => {
      try {
        await ElMessageBox.confirm('确定要取消该订单吗？', '取消订单', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await orderApi.cancelOrder(order.value.id, order.value.userId || JSON.parse(localStorage.getItem('user') || '{}').id)
        ElMessage.success('订单已取消')
        loadOrderDetail()
      } catch (error) {
        if (error !== 'cancel') {
          if (error.code) {
            console.error(`业务错误 [${error.code}]:`, error.message);
            ElMessage.error(error.message || '取消订单失败')
          } else {
            ElMessage.error('取消订单失败: ' + error.message)
          }
        }
      }
    }
    
    // 确认收货
    const confirmReceipt = async () => {
      try {
        await ElMessageBox.confirm('确定已收到商品吗？', '确认收货', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'success'
        })
        
        await orderApi.confirmReceipt(order.value.id, order.value.userId || JSON.parse(localStorage.getItem('user') || '{}').id)
        ElMessage.success('已确认收货')
        loadOrderDetail()
      } catch (error) {
        if (error !== 'cancel') {
          if (error.code) {
            console.error(`业务错误 [${error.code}]:`, error.message);
            ElMessage.error(error.message || '确认收货失败')
          } else {
            ElMessage.error('确认收货失败: ' + error.message)
          }
        }
      }
    }
    
    // 申请退款
    const applyRefund = async () => {
      try {
        if (!refundForm.reason) {
          ElMessage.warning('请选择退款原因')
          return
        }
        
        await orderApi.applyRefund(
          order.value.id, 
          order.value.userId || JSON.parse(localStorage.getItem('user') || '{}').id, 
          refundForm.reason
        )
        ElMessage.success('申请退款成功')
        showRefundDialog.value = false
        loadOrderDetail()
      } catch (error) {
        if (error.code) {
          console.error(`业务错误 [${error.code}]:`, error.message);
          ElMessage.error(error.message || '申请退款失败')
        } else {
          ElMessage.error('申请退款失败: ' + error.message)
        }
      }
    }
    
    // 返回订单列表
    const goBack = () => {
      router.push('/orders')
    }
    
    onMounted(() => {
      loadOrderDetail()
    })
    
    return {
      order,
      loading,
      showRefundDialog,
      refundForm,
      formatDate,
      getStatusText,
      getStatusType,
      getPayTypeText,
      cancelOrder,
      confirmReceipt,
      applyRefund,
      goBack
    }
  }
}
</script>

<style scoped>
.order-detail {
  padding: 20px 0;
}

.order-card {
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.section-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin-bottom: 15px;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
}

.order-info-section,
.order-amount-section,
.order-address-section,
.order-items-section,
.order-status-section {
  margin-bottom: 30px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 15px;
}

.info-item {
  display: flex;
  align-items: center;
}

.label {
  font-weight: 500;
  color: #666;
  margin-right: 10px;
  min-width: 80px;
}

.value {
  color: #333;
}

.amount-grid {
  display: flex;
  flex-direction: column;
  gap: 10px;
  background-color: #fafafa;
  padding: 20px;
  border-radius: 8px;
}

.amount-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.amount-item.total {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #ddd;
  font-weight: 600;
}

.total-amount {
  font-size: 18px;
  color: #fa4f00;
}

.discount {
  color: #f56c6c;
}

.address-card {
  background-color: #fafafa;
  padding: 20px;
  border-radius: 8px;
  border-left: 4px solid #409eff;
}

.consignee-info {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.consignee {
  font-weight: 600;
  margin-right: 20px;
}

.phone {
  color: #666;
}

.address-detail {
  color: #333;
  line-height: 1.5;
}

.product-info {
  display: flex;
  align-items: center;
}

.product-image {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 15px;
}

.product-name {
  color: #333;
  max-width: 200px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.price {
  color: #666;
}

.quantity {
  font-weight: 600;
}

.total-price {
  font-weight: 600;
  color: #fa4f00;
}

.status-timeline {
  position: relative;
  padding-left: 20px;
}

.status-timeline::before {
  content: '';
  position: absolute;
  left: 8px;
  top: 0;
  bottom: 0;
  width: 2px;
  background-color: #e0e0e0;
}

.timeline-item {
  position: relative;
  margin-bottom: 30px;
  padding-left: 20px;
}

.timeline-item.active {
  color: #409eff;
}

.timeline-dot {
  position: absolute;
  left: -25px;
  top: 5px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background-color: #e0e0e0;
  border: 2px solid #fff;
  box-shadow: 0 0 0 2px #e0e0e0;
  transition: all 0.3s;
}

.timeline-item.active .timeline-dot {
  background-color: #409eff;
  box-shadow: 0 0 0 2px #d9ecff;
}

.timeline-content {
  background-color: #fafafa;
  padding: 15px;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  transition: all 0.3s;
}

.timeline-item.active .timeline-content {
  background-color: #f0f9ff;
  border-color: #d9ecff;
}

.timeline-title {
  font-weight: 600;
  margin-bottom: 5px;
}

.timeline-time {
  font-size: 12px;
  color: #999;
}

.order-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.order-amount {
  font-size: 18px;
  font-weight: 600;
  color: #fa4f00;
}
</style>
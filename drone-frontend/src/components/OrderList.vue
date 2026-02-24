<template>
  <div class="order-list">
    <el-card class="order-card">
      <template #header>
        <div class="order-header">
          <span class="order-title">📦 我的订单</span>
        </div>
      </template>
      
      <el-tabs v-model="activeStatus" @tab-change="loadOrders" class="order-tabs">
        <el-tab-pane label="全部订单" name="">
          <el-table :data="orders" style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="订单号" width="150">
              <template #default="scope">
                <span class="order-no">{{ scope.row.id }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间" width="180">
              <template #default="scope">
                {{ formatDate(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="totalAmount" label="订单金额" width="120" align="right">
              <template #default="scope">
                <span class="amount-text">¥{{ scope.row.totalAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" effect="dark">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" align="center">
              <template #default="scope">
                <el-button @click="viewOrder(scope.row)" size="small" plain>
                  查看详情
                </el-button>
                <el-button 
                  v-if="scope.row.status === 0" 
                  @click="cancelOrder(scope.row)" 
                  type="warning" 
                  size="small"
                  plain
                >
                  取消订单
                </el-button>
                <el-button 
                  v-if="scope.row.status === 2" 
                  @click="confirmReceipt(scope.row)" 
                  type="success" 
                  size="small"
                  plain
                >
                  确认收货
                </el-button>
                <el-button 
                  v-if="scope.row.status === 1 || scope.row.status === 2" 
                  @click="applyRefund(scope.row)" 
                  type="danger" 
                  size="small"
                  plain
                >
                  申请退款
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        
        <el-tab-pane label="待付款" name="0">
          <el-table v-if="orders.length > 0" :data="orders" style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="订单号" width="150">
              <template #default="scope">
                <span class="order-no">{{ scope.row.id }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间" width="180">
              <template #default="scope">
                {{ formatDate(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="totalAmount" label="订单金额" width="120" align="right">
              <template #default="scope">
                <span class="amount-text">¥{{ scope.row.totalAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" effect="dark">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" align="center">
              <template #default="scope">
                <el-button @click="viewOrder(scope.row)" size="small" plain>
                  查看详情
                </el-button>
                <el-button 
                  @click="cancelOrder(scope.row)" 
                  type="warning" 
                  size="small"
                  plain
                >
                  取消订单
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div v-else class="status-placeholder">
            <i class="el-icon-wallet" style="font-size: 48px; color: #409eff;"></i>
            <p>暂无待付款订单</p>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="待发货" name="1">
          <el-table v-if="orders.length > 0" :data="orders" style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="订单号" width="150">
              <template #default="scope">
                <span class="order-no">{{ scope.row.id }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间" width="180">
              <template #default="scope">
                {{ formatDate(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="totalAmount" label="订单金额" width="120" align="right">
              <template #default="scope">
                <span class="amount-text">¥{{ scope.row.totalAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" effect="dark">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" align="center">
              <template #default="scope">
                <el-button @click="viewOrder(scope.row)" size="small" plain>
                  查看详情
                </el-button>
                <el-button 
                  @click="applyRefund(scope.row)" 
                  type="danger" 
                  size="small"
                  plain
                >
                  申请退款
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div v-else class="status-placeholder">
            <i class="el-icon-truck" style="font-size: 48px; color: #409eff;"></i>
            <p>暂无待发货订单</p>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="待收货" name="2">
          <el-table v-if="orders.length > 0" :data="orders" style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="订单号" width="150">
              <template #default="scope">
                <span class="order-no">{{ scope.row.id }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间" width="180">
              <template #default="scope">
                {{ formatDate(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="totalAmount" label="订单金额" width="120" align="right">
              <template #default="scope">
                <span class="amount-text">¥{{ scope.row.totalAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" effect="dark">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" align="center">
              <template #default="scope">
                <el-button @click="viewOrder(scope.row)" size="small" plain>
                  查看详情
                </el-button>
                <el-button 
                  @click="confirmReceipt(scope.row)" 
                  type="success" 
                  size="small"
                  plain
                >
                  确认收货
                </el-button>
                <el-button 
                  @click="applyRefund(scope.row)" 
                  type="danger" 
                  size="small"
                  plain
                >
                  申请退款
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div v-else class="status-placeholder">
            <i class="el-icon-location" style="font-size: 48px; color: #409eff;"></i>
            <p>暂无待收货订单</p>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="已完成" name="3">
          <el-table v-if="orders.length > 0" :data="orders" style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="订单号" width="150">
              <template #default="scope">
                <span class="order-no">{{ scope.row.id }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间" width="180">
              <template #default="scope">
                {{ formatDate(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="totalAmount" label="订单金额" width="120" align="right">
              <template #default="scope">
                <span class="amount-text">¥{{ scope.row.totalAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" effect="dark">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" align="center">
              <template #default="scope">
                <el-button @click="viewOrder(scope.row)" size="small" plain>
                  查看详情
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div v-else class="status-placeholder">
            <i class="el-icon-circle-check" style="font-size: 48px; color: #67c23a;"></i>
            <p>暂无已完成订单</p>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="已退款" name="5">
          <el-table v-if="orders.length > 0" :data="orders" style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="订单号" width="150">
              <template #default="scope">
                <span class="order-no">{{ scope.row.id }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间" width="180">
              <template #default="scope">
                {{ formatDate(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="totalAmount" label="订单金额" width="120" align="right">
              <template #default="scope">
                <span class="amount-text">¥{{ scope.row.totalAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" effect="dark">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" align="center">
              <template #default="scope">
                <el-button @click="viewOrder(scope.row)" size="small" plain>
                  查看详情
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div v-else class="status-placeholder">
            <i class="el-icon-refresh-right" style="font-size: 48px; color: #f56c6c;"></i>
            <p>暂无已退款订单</p>
          </div>
        </el-tab-pane>
      </el-tabs>
      
      <div class="pagination-wrapper" v-if="orders.length > 0">
        <el-pagination
          @current-change="handlePageChange"
          :current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next, jumper, ->, total"
          background
        />
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { orderApi } from '../api/index.js'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

export default {
  name: 'OrderList',
  setup() {
    const orders = ref([])
    const activeStatus = ref('')
    const currentPage = ref(1)
    const pageSize = ref(5)
    const total = ref(0)
    const loading = ref(false)
    const router = useRouter()
    
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    
    // 检查用户是否已登录
    if (!user || !user.id) {
      // 不强制跳转，而是显示提示
      console.log('请先登录以查看订单')
    }
    
    const formatDate = (date) => {
      return new Date(date).toLocaleString('zh-CN')
    }
    
    const loadOrders = async () => {
      if (!user || !user.id) return
      
      loading.value = true
      try {
        let response
        if (activeStatus.value !== '') {
          response = await orderApi.getOrdersByStatus(user.id, parseInt(activeStatus.value), currentPage.value, pageSize.value)
        } else {
          response = await orderApi.getOrderList(user.id, currentPage.value, pageSize.value)
        }
        
        console.log('API Response:', response) // 添加调试日志
        console.log('API Response data:', response.data) // 添加调试日志
        
        // 处理响应数据 - 根据实际API返回结构调整
        if (response.data && response.data.data && response.data.data.records) {
          // 如果是分页数据格式 { data: { records: [...], total: xxx } }
          orders.value = response.data.data.records
          total.value = response.data.data.total
        } else if (response.data && response.data.records) {
          // 如果是 { records: [...], total: xxx } 格式
          orders.value = response.data.records
          total.value = response.data.total
        } else if (Array.isArray(response.data)) {
          // 如果直接返回数组
          orders.value = response.data
          total.value = response.data.length
        } else if (response.data && Array.isArray(response.data.data)) {
          // 如果返回的是 { data: [...] }
          orders.value = response.data.data
          total.value = response.data.data.length
        } else {
          // 默认处理
          orders.value = response.data.records || response.data
          total.value = response.data.total || (response.data.records ? response.data.records.length : (response.data ? response.data.length : 0))
        }
      } catch (error) {
        console.error('获取订单列表失败:', error)
        if (error.code) {
          console.error(`业务错误 [${error.code}]:`, error.message);
          ElMessage.error(error.message || '获取订单列表失败')
        } else {
          ElMessage.error('获取订单列表失败: ' + error.message)
        }
      } finally {
        loading.value = false
      }
    }
    
    const handlePageChange = (page) => {
      currentPage.value = page
      loadOrders()
    }
    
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
    
    const viewOrder = (order) => {
      // ElMessage.info(`查看订单详情: ${order.id}`)
      // 跳转到订单详情页面
      router.push(`/order-detail/${order.id}`)
    }
    
    const cancelOrder = async (order) => {
      try {
        await orderApi.cancelOrder(order.id, user.id)
        ElMessage.success('订单已取消')
        loadOrders()
      } catch (error) {
        if (error.code) {
          console.error(`业务错误 [${error.code}]:`, error.message);
          ElMessage.error(error.message || '取消订单失败')
        } else {
          ElMessage.error('取消订单失败: ' + error.message)
        }
      }
    }
    
    const confirmReceipt = async (order) => {
      try {
        await orderApi.confirmReceipt(order.id, user.id)
        ElMessage.success('已确认收货')
        loadOrders()
      } catch (error) {
        if (error.code) {
          console.error(`业务错误 [${error.code}]:`, error.message);
          ElMessage.error(error.message || '确认收货失败')
        } else {
          ElMessage.error('确认收货失败: ' + error.message)
        }
      }
    }
    
    const applyRefund = async (order) => {
      try {
        // 可以添加退款原因输入框，这里简化处理，使用固定原因
        const reason = '商品质量问题'
        await orderApi.applyRefund(order.id, user.id, reason)
        ElMessage.success('申请退款成功')
        loadOrders()
      } catch (error) {
        if (error.code) {
          console.error(`业务错误 [${error.code}]:`, error.message);
          ElMessage.error(error.message || '申请退款失败')
        } else {
          ElMessage.error('申请退款失败: ' + error.message)
        }
      }
    }
    
    onMounted(() => {
      if (user && user.id) {
        loadOrders()
      }
    })
    
    return {
      orders,
      activeStatus,
      currentPage,
      pageSize,
      total,
      loading,
      loadOrders,
      handlePageChange,
      getStatusText,
      getStatusType,
      viewOrder,
      cancelOrder,
      confirmReceipt,
      applyRefund,
      formatDate
    }
  }
}
</script>

<style scoped>
.order-list {
  padding: 24px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: calc(100vh - 120px);
}

.order-card {
  border-radius: 16px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.1);
  border: 1px solid #e2e8f0;
  background: white;
  overflow: hidden;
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

.order-tabs {
  margin-top: 20px;
}

.order-tabs :deep(.el-tabs__header) {
  margin-bottom: 30px;
}

.order-tabs :deep(.el-tabs__nav-wrap)::after {
  height: 1px;
}

.order-no {
  font-family: 'Courier New', monospace;
  color: #409eff;
  font-weight: 500;
}

.amount-text {
  font-weight: 600;
  color: #fa4f00;
  font-size: 16px;
}

.status-placeholder {
  text-align: center;
  padding: 60px 0;
  color: #999;
}

.status-placeholder p {
  margin: 15px 0 0 0;
  font-size: 16px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

:deep(.el-table th) {
  background-color: #f5f7fa;
}

:deep(.el-table__header th) {
  font-weight: 500;
}

:deep(.el-tabs__item) {
  font-weight: 500;
}
</style>
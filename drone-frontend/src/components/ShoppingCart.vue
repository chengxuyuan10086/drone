<template>
  <div class="shopping-cart">
    <el-card class="cart-card">
      <template #header>
        <div class="cart-header">
          <span class="cart-title">🛒 购物车</span>
        </div>
      </template>
      
      <el-table 
        :data="cartItems" 
        style="width: 100%"
        @selection-change="handleSelectionChange"
        class="cart-table"
        ref="tableRef"
      >
      <el-table-column type="selection" width="55"></el-table-column>
      <el-table-column label="商品图片" width="120">
        <template #default="scope">
          <img 
            :src="getProductImage(scope.row?.productImage) || placeholderImage" 
            :alt="scope.row?.productName" 
            class="product-image" 
            @error="handleImageError"
            @click="toggleSelection(scope.row)"
            style="cursor: pointer"
          />
        </template>
      </el-table-column>
      <el-table-column label="商品名称" class="product-name-col">
        <template #default="scope">
          <span @click="toggleSelection(scope.row)" style="cursor: pointer">{{ scope.row?.productName }}</span>
        </template>
      </el-table-column>
      <el-table-column label="单价" width="120">
        <template #default="scope">
          <span @click="toggleSelection(scope.row)" style="cursor: pointer">¥{{ scope.row?.price ? parseFloat(scope.row?.price).toFixed(2) : '0.00' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="数量" width="150">
        <template #default="scope">
          <div class="quantity-center" @click="toggleSelection(scope.row)" style="cursor: pointer">
            <el-input-number 
              v-model="scope.row.quantity" 
              :min="1" 
              :max="scope.row?.stock || 999"
              @change="updateQuantity(scope.row)"
              size="small"
              class="quantity-input"
              @click.stop
            ></el-input-number>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="小计" width="120">
        <template #default="scope">
          <span @click="toggleSelection(scope.row)" style="cursor: pointer">¥{{ (parseFloat(scope.row?.price || 0) * scope.row?.quantity).toFixed(2) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button 
            size="small" 
            type="danger" 
            @click="removeFromCart(scope.row?.id)"
            class="delete-btn"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="cart-footer">
      <div class="total-info">
        <p>已选商品 {{ selectedItems.length }} 件</p>
        <p class="total-amount">合计: <span class="gold-text">¥{{ totalAmount.toFixed(2) }}</span></p>
      </div>
      <el-button 
        type="primary" 
        size="large"
        :disabled="selectedItems.length === 0"
        @click="checkout"
        class="checkout-btn"
      >
        去结算
      </el-button>
    </div>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted, computed, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { cartApi } from '@/api'
import { useRouter } from 'vue-router'
import { getProductImage } from '@/utils/mediaUtils'

export default {
  name: 'ShoppingCart',
  setup() {
    const cartItems = ref([])
    const selectedItems = ref([])
    const tableRef = ref(null)
    
    // 定义占位图
    const placeholderImage = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="200" height="200" viewBox="0 0 200 200"><rect width="200" height="200" fill="#f0f0f0"/><text x="100" y="100" font-family="Arial" font-size="14" fill="#999" text-anchor="middle" dominant-baseline="middle">暂无图片</text></svg>'
    
    // 获取购物车列表
    const router = useRouter()
    
    // 处理商品点击事件，切换选中状态
    const toggleSelection = (row) => {
      // 确保tableRef存在且具有toggleRowSelection方法
      if (tableRef.value && typeof tableRef.value.toggleRowSelection === 'function') {
        // 使用Element Plus的toggleRowSelection方法切换行的选中状态
        tableRef.value.toggleRowSelection(row);
      }
    }
    
    const getCartList = async () => {
      try {
        const userStr = localStorage.getItem('user')
        if (!userStr) {
          // 如果用户未登录，清空购物车列表但不显示错误
          cartItems.value = []
          return
        }
        
        const user = JSON.parse(userStr)
        const response = await cartApi.getCartList(user?.id)
        cartItems.value = response?.data
      } catch (error) {
        console.error('获取购物车列表失败:', error)
        // 显示错误消息
        if (error.code) {
          console.error(`业务错误 [${error.code}]:`, error.message);
          ElMessage.error(error.message || '获取购物车列表失败')
        } else {
          // 只有在登录状态下才显示错误
          const userStr = localStorage.getItem('user')
          if (userStr) {
            ElMessage.error('获取购物车列表失败')
          }
        }
      }
    }
    
    // 更新商品数量
    const updateQuantity = async (cartItem) => {
      // 库存校验
      const productStock = cartItem?.stock || 999;
      if (cartItem.quantity > productStock) {
        ElMessage.warning(`库存不足，当前库存仅${productStock}件`);
        cartItem.quantity = productStock;
        return;
      }
      
      try {
        const userStr = localStorage.getItem('user')
        if (!userStr) {
          ElMessage.warning('请先登录')
          router.push('/login')
          return
        }
        
        const user = JSON.parse(userStr)
        await cartApi.updateQuantity(cartItem?.id, { 
          userId: user?.id, 
          quantity: cartItem?.quantity 
        })
        ElMessage.success('数量已更新')
      } catch (error) {
        console.error('更新数量失败:', error)
        if (error.code) {
          console.error(`业务错误 [${error.code}]:`, error.message);
          ElMessage.error(error.message || '更新数量失败')
        } else {
          ElMessage.error('更新数量失败')
        }
        // 如果更新失败，重新加载购物车数据以恢复原值
        await getCartList()
      }
    }
    
    // 从购物车删除商品
    const removeFromCart = async (cartId) => {
      try {
        await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const userStr = localStorage.getItem('user')
        if (!userStr) {
          ElMessage.warning('请先登录')
          router.push('/login')
          return
        }
        
        const user = JSON.parse(userStr)
        await cartApi.removeFromCart(cartId, user?.id)
        ElMessage.success('删除成功')
        // 重新加载购物车数据
        await getCartList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
          if (error.code) {
            console.error(`业务错误 [${error.code}]:`, error.message);
            ElMessage.error(error.message || '删除失败')
          } else {
            // 只有在登录状态下才显示错误
            const userStr = localStorage.getItem('user')
            if (userStr) {
              ElMessage.error('删除失败')
            }
          }
        }
      }
    }
    
    // 选择商品
    const handleSelectionChange = (selection) => {
      selectedItems.value = selection
    }
    
    // 计算总金额
    const totalAmount = computed(() => {
      return selectedItems.value.reduce((total, item) => {
        return total + (item?.price * item?.quantity)
      }, 0)
    })
    
    // 去结算
    const checkout = () => {
      let itemsToCheckout = []
      
      if (selectedItems.value.length === 0) {
        // 如果没有选中任何商品，使用所有商品
        itemsToCheckout = [...cartItems.value]
        ElMessage.info('已选择所有商品进行结算')
      } else {
        // 使用用户已选择的商品
        itemsToCheckout = [...selectedItems.value]
      }
      
      // 获取要结算的商品ID列表
      const cartIds = itemsToCheckout.map(item => item?.id)
      
      // 跳转到支付确认页面
      router.push(`/payment/confirmation?cartIds=${cartIds.join(',')}`)
    }
    
    // 图片加载错误处理
    const handleImageError = (event) => {
      if(event && event.target) {
        event.target.src = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="200" height="200" viewBox="0 0 200 200"><rect width="200" height="200" fill="#f0f0f0"/><text x="100" y="100" font-family="Arial" font-size="14" fill="#999" text-anchor="middle" dominant-baseline="middle">图片加载失败</text></svg>';
      }
    }
    
    onMounted(async () => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        await getCartList()
      } else {
        // 未登录时，初始化空购物车
        cartItems.value = []
      }
    })
    
    return {
      cartItems,
      selectedItems,
      getCartList,
      updateQuantity,
      removeFromCart,
      handleSelectionChange,
      toggleSelection,
      totalAmount,
      checkout,
      getProductImage,
      placeholderImage,
      handleImageError,
      tableRef
    }
  }
}
</script>

<style scoped>
/* 购物车页面 - 现代化渐变风格 */
.shopping-cart {
  padding: 24px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: calc(100vh - 120px);
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.cart-card {
  border-radius: 16px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.1);
  margin-bottom: 0;
  border: 1px solid #e2e8f0;
  background: white;
  overflow: hidden;
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.cart-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.cart-table {
  background: white;
  border-radius: 0;
  overflow: hidden;
  box-shadow: none;
  border: none;
  margin-top: 20px;
}

:deep(.el-table__header) {
  background: #f1f5f9;
}

:deep(.el-table th) {
  background: transparent;
  color: #475569;
  border-bottom: 2px solid #e2e8f0;
  font-weight: 600;
  font-size: 14px;
  padding: 16px 12px;
}

:deep(.el-table tr) {
  border-bottom: 1px solid #f1f5f9;
  transition: all 0.2s ease;
}

:deep(.el-table td) {
  background: white;
  color: #334155;
  padding: 20px 12px;
  border-bottom: 1px solid #f1f5f9;
  text-align: center;
}

:deep(.el-table th) {
  text-align: center;
}

:deep(.el-table tr:hover td) {
  background: #f8fafc;
  transform: translateY(-1px);
}

.product-image {
  width: 90px;
  height: 90px;
  object-fit: cover;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.product-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.product-name-col {
  color: #1e293b;
  font-size: 15px;
  font-weight: 500;
}

.quantity-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

.quantity-input {
  --el-input-number-bg-color: white;
  --el-input-number-border-color: #cbd5e1;
  --el-input-number-text-color: #334155;
  --el-input-number-hover-border-color: #3b82f6;
  width: 140px;
  border-radius: 8px;
  overflow: hidden;
}

:deep(.el-input-number__decrease), :deep(.el-input-number__increase) {
  background: #f1f5f9;
  border-color: #cbd5e1;
  color: #64748b;
  width: 40px;
  transition: all 0.2s ease;
}

:deep(.el-input-number__decrease:hover), :deep(.el-input-number__increase:hover) {
  background: #3b82f6;
  color: white;
  border-color: #3b82f6;
}

:deep(.el-input__inner) {
  background: white;
  border-color: #cbd5e1;
  color: #334155;
}

:deep(.el-input__inner:hover), :deep(.el-input__inner:focus) {
  border-color: #3b82f6;
}

.delete-btn {
  background: #fef2f2;
  border-color: #fecaca;
  color: #dc2626;
  transition: all 0.3s ease;
  border-radius: 6px;
  padding: 6px 16px;
  font-weight: 500;
}

.delete-btn:hover {
  background: #fee2e2;
  box-shadow: 0 0 12px rgba(220, 38, 38, 0.2);
  transform: translateY(-1px);
}

.cart-footer {
  margin-top: 32px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 32px;
  background: white;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

.total-info {
  text-align: right;
}

.total-info p {
  margin: 8px 0;
  font-size: 16px;
  color: #64748b;
  font-weight: 500;
}

.total-amount {
  font-weight: 700;
  font-size: 20px;
  margin-top: 8px;
}

.gold-text {
  color: #3b82f6;
  font-size: 28px;
  font-weight: 700;
}

.checkout-btn {
  background: linear-gradient(135deg, #3b82f6, #60a5fa);
  border: none;
  color: white;
  font-weight: 700;
  padding: 0 40px;
  height: 56px;
  border-radius: 12px;
  transition: all 0.3s ease;
  font-size: 16px;
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.3);
  min-width: 180px;
}

.checkout-btn:hover {
  transform: translateY(-2px) scale(1.05);
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.4);
}

.checkout-btn:active {
  transform: translateY(0) scale(1.02);
}

.checkout-btn:disabled {
  background: #cbd5e1;
  color: white;
  transform: none;
  box-shadow: none;
  cursor: not-allowed;
}

/* 空购物车样式 */
.empty-cart {
  text-align: center;
  padding: 80px 20px;
  color: #64748b;
  background: white;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

.empty-cart .empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
  color: #3b82f6;
}

.empty-cart p {
  font-size: 18px;
  margin-bottom: 24px;
}

.empty-cart .go-shopping-btn {
  background: linear-gradient(135deg, #3b82f6, #60a5fa);
  border: none;
  color: white;
  font-weight: 600;
  padding: 12px 32px;
  border-radius: 8px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.3);
}

.empty-cart .go-shopping-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.4);
}
</style>
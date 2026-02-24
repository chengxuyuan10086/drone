/**
 * 支付相关工具函数
 */
import api from '../api';

/**
 * 轮询支付状态
 * @param {string} orderNo - 订单号
 * @param {number} payType - 支付类型
 * @param {function} onSuccess - 支付成功回调
 * @param {function} onFailure - 支付失败回调
 * @param {number} interval - 轮询间隔（毫秒）
 * @param {number} maxAttempts - 最大尝试次数
 */
export async function pollPaymentStatus(orderNo, payType, onSuccess, onFailure, interval = 3000, maxAttempts = 20) {
  let attempts = 0;
  let polling = true; // 控制轮询的标志
  
  const checkStatus = async () => {
    if (!polling) return; // 如果轮询已停止，则退出
    
    try {
      const result = await api.get('/payments/status', {
        params: {
          orderNo,
          payType
        }
      });
      
      if (result.data && result.data.status !== undefined) {
        const status = result.data.status;
        
        if (status === 1) { // 支付成功
          polling = false; // 停止轮询
          onSuccess && onSuccess(result.data);
          return;
        } else if (status === 2) { // 支付失败
          polling = false; // 停止轮询
          onFailure && onFailure(result.data);
          return;
        } else if (status === 3) { // 已取消
          polling = false; // 停止轮询
          onFailure && onFailure({...result.data, message: '支付已取消'});
          return;
        }
      }
      
      // 继续轮询
      attempts++;
      if (attempts < maxAttempts && polling) {
        setTimeout(checkStatus, interval);
      } else if (attempts >= maxAttempts) {
        polling = false; // 达到最大尝试次数，停止轮询
        onFailure && onFailure({message: '支付状态查询超时'});
      }
    } catch (error) {
      console.error('查询支付状态失败:', error);
      attempts++;
      if (attempts < maxAttempts && polling) {
        setTimeout(checkStatus, interval);
      } else if (attempts >= maxAttempts) {
        polling = false; // 达到最大尝试次数，停止轮询
        onFailure && onFailure({message: '支付状态查询失败'});
      }
    }
  };
  
  // 开始轮询
  setTimeout(checkStatus, interval);
  
  // 返回一个函数用于手动停止轮询
  return () => {
    polling = false;
  };
}

/**
 * 根据支付类型获取支付名称
 * @param {number} payType - 支付类型
 * @returns {string} 支付名称
 */
export function getPaymentTypeName(payType) {
  switch (payType) {
    case 1:
      return '支付宝';
    case 2:
      return '微信支付';
    case 3:
      return '银联支付';
    default:
      return '未知支付方式';
  }
}

/**
 * 根据支付状态获取状态描述
 * @param {number} status - 支付状态
 * @returns {string} 状态描述
 */
export function getPaymentStatusDesc(status) {
  switch (status) {
    case 0:
      return '未支付';
    case 1:
      return '支付成功';
    case 2:
      return '支付失败';
    case 3:
      return '已取消';
    case 4:
      return '退款中';
    default:
      return '未知状态';
  }
}
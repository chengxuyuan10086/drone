# 无人机电商平台支付流程演示文档

## 1. 概述

本文档详细介绍了无人机电商平台的完整支付流程，包括下单、选择支付方式、沙箱支付和支付结果回调更新订单的全流程。

## 2. 支付流程概览

### 2.1 技术架构
- **前端**: Vue 3 + Element Plus + Vite
- **后端**: Spring Boot 3.2.4 + Spring Cloud 2023.0.1 + Java 17
- **微服务**: Nacos注册中心 + Gateway网关 + 支付服务 + 订单服务
- **数据库**: MySQL 8.0
- **消息队列**: RabbitMQ (用于异步处理支付回调)
- **安全**: JWT + 支付签名验证

### 2.2 核心组件
- **支付服务** (`drone-payment-service`): 处理支付相关业务逻辑
- **订单服务** (`drone-order-service`): 处理订单相关业务逻辑
- **前端支付组件**: `PaymentConfirmation.vue`, `PaymentProcessing.vue`, `PaymentResult.vue`

## 3. 详细流程说明

### 3.1 下单环节

#### 操作步骤
1. 用户在前端选择商品并添加到购物车
2. 进入购物车页面，选择要结算的商品
3. 点击"去结算"进入支付确认页面
4. 填写收货信息并选择支付方式
5. 点击"确认支付"创建订单和支付记录

#### 后端实现
- **订单服务** (`OrderService`): 创建订单记录
- **支付服务** (`PaymentService`): 创建支付记录
- **前端API** (`api/index.js`): 封装订单和支付相关接口

```java
// 核心接口代码
public interface PaymentService {
    // 创建支付订单
    PayVO createPayOrder(String orderNo, BigDecimal amount, PayTypeEnum payType);
    // 处理支付回调
    String handleCallback(HttpServletRequest request, PayTypeEnum payType);
    // 查询支付状态
    PayStatusVO queryPayStatus(String orderNo, PayTypeEnum payType);
}
```

### 3.2 选择支付方式环节

#### 支持的支付方式
1. **支付宝** (`payType=1`)
2. **微信支付** (`payType=2`) 
3. **银联支付** (`payType=3`)

#### 前端实现
- **支付方式选择**: 使用Element Plus的Radio组件
- **支付参数准备**: 根据选择的支付方式准备相应参数
- **安全验证**: 前端参数验证和防重复提交

### 3.3 沙箱支付环节

#### 沙箱环境配置
```yaml
# 支付宝沙箱配置
alipay:
  app-id: 2021004123456789
  private-key: MIIEvg...
  alipay-public-key: MIIBIj...

# 微信支付配置  
wechat:
  app-id: wxd123456789abcdef
  mch-id: 1234567890
  api-key: 12345678901234567890123456789012
```

#### 沙箱支付流程
1. 前端调用支付服务的`createPayOrder`接口
2. 后端生成支付参数（如微信的prepay_id、支付宝的form表单）
3. 返回支付参数给前端
4. 前端跳转到沙箱支付页面

### 3.4 支付结果回调与订单更新环节

#### 回调安全验证
- **签名验证**: 使用RSA2算法验证回调签名
- **参数校验**: 验证订单号、金额等关键参数
- **重复请求防护**: 防止重复处理同一笔支付

```java
// 支付安全验证工具类
public class PaySecurityUtil {
    // 支付宝RSA2签名验证
    public static boolean verifyAlipaySign(Map<String, String> params, String sign, String publicKey);
    
    // 微信支付签名验证
    public static boolean verifyWechatSign(Map<String, String> params, String sign, String apiKey);
}
```

#### 订单状态更新
1. 支付平台向我们的服务器发送回调请求
2. 服务器验证回调签名和参数
3. 更新支付记录状态
4. 通过Feign调用订单服务更新订单状态
5. 返回处理结果给支付平台

## 4. 异步回调处理

### 4.1 消息队列架构
- **RabbitMQ**: 用于异步处理支付回调
- **解耦服务**: 避免支付平台回调超时
- **可靠性保障**: 确保回调消息不会丢失

### 4.2 消息处理流程
```java
@Component
public class PaymentCallbackHandler {
    @RabbitListener(queues = "payment.callback.queue")
    public void handlePaymentCallback(Map<String, Object> callbackData) {
        // 处理支付回调消息
    }
}
```

## 5. 异常处理机制

### 5.1 支付失败场景
- **沙箱余额不足**: 返回错误信息给前端
- **签名验证失败**: 记录日志并拒绝处理
- **网络超时**: 重试机制和降级处理

### 5.2 前端异常处理
- **网络错误**: 提示用户网络异常
- **支付失败**: 显示具体失败原因
- **超时处理**: 自动跳转到结果页面

## 6. 安全措施

### 6.1 接口安全
- **身份验证**: JWT Token验证用户身份
- **参数验证**: 验证订单归属和金额
- **防重复提交**: 支付请求幂等性处理

### 6.2 数据安全
- **敏感信息脱敏**: 支付信息脱敏处理
- **传输加密**: HTTPS协议传输
- **签名算法**: RSA2等安全算法

## 7. 商用场景说明

### 7.1 沙箱 vs 生产环境
- **当前环境**: 使用支付宝/微信沙箱环境测试
- **商用环境**: 需要企业资质认证和生产环境配置
- **合规要求**: 符合央行和监管机构要求

### 7.2 对账系统
- **资金对账**: 与支付平台定时对账
- **异常处理**: 自动处理对账差异
- **财务报表**: 生成支付相关的财务报表

## 8. 运维监控

### 8.1 日志监控
- **支付流水**: 详细的支付日志记录
- **异常日志**: 支付异常自动告警
- **性能监控**: 支付接口响应时间监控

### 8.2 可视化监控
- **Spring Boot Admin**: 监控支付服务状态
- **ELK Stack**: 支付日志分析和可视化

## 9. 项目进度总结

### 9.1 已完成功能
- ✅ 支付服务架构搭建
- ✅ 支付方式选择功能
- ✅ 沙箱支付集成
- ✅ 支付回调处理
- ✅ 订单状态更新
- ✅ 安全验证机制
- ✅ 异常处理机制
- ✅ 前端支付流程

### 9.2 待完善功能
- ⏳ 生产环境配置
- ⏳ 对账系统
- ⏳ 更多支付方式集成
- ⏳ 支付风控系统

## 10. 演示步骤

### 10.1 启动服务
1. 启动Nacos注册中心
2. 启动网关服务
3. 启动订单服务
4. 启动支付服务
5. 启动前端项目

### 10.2 演示流程
1. 用户登录系统
2. 选择商品加入购物车
3. 进入支付确认页面
4. 选择支付方式
5. 完成沙箱支付
6. 查看支付结果和订单状态

此支付流程已完整实现了从下单到支付完成的全过程，具备了商用支付系统的基本功能和安全保障措施。
# 无人机电商平台支付模块集成指南

## 1. 支付模块架构

### 1.1 核心组件
- **PaymentController**: 支付相关API接口
- **PaymentService**: 支付业务逻辑处理
- **PaymentServiceImpl**: 支付业务逻辑实现
- **PaySecurityUtil**: 支付安全验证工具
- **PayTypeEnum**: 支付类型枚举
- **PayVO/PayStatusVO**: 支付相关数据传输对象

### 1.2 数据库表
- `drone_payment`: 支付记录表

## 2. 支付流程详解

### 2.1 订单创建流程
```
用户选择商品 → 购物车结算 → 填写收货信息 → 选择支付方式 → 创建订单 → 创建支付记录 → 跳转支付页面
```

### 2.2 支付处理流程
```
前端发起支付请求 → 后端生成支付参数 → 返回支付参数给前端 → 用户完成支付 → 支付平台回调 → 验证回调签名 → 更新支付状态 → 通知订单服务 → 更新订单状态
```

## 3. 核心代码解析

### 3.1 支付类型枚举
```java
public enum PayTypeEnum {
    ALIPAY(1, "支付宝"),
    WECHAT_PAY(2, "微信支付"),
    UNION_PAY(3, "银联支付");
    // ...
}
```

### 3.2 支付返回对象
```java
@Data
public class PayVO {
    private Long paymentId;     // 支付ID
    private String orderNo;     // 订单号
    private BigDecimal amount;  // 支付金额
    private Integer payType;    // 支付类型
    private String payParams;   // 支付参数
    private String qrCodeUrl;   // 二维码URL
    private Boolean needRedirect; // 是否需要跳转
    private String redirectUrl; // 跳转URL
}
```

### 3.3 支付状态查询对象
```java
@Data
public class PayStatusVO {
    private Long paymentId;     // 支付ID
    private String orderNo;     // 订单号
    private Integer status;     // 支付状态
    private String statusDesc;  // 状态描述
    private String transactionId; // 第三方交易号
    private String payTime;     // 支付时间
}
```

## 4. 安全机制

### 4.1 支付回调安全验证
- **支付宝**: RSA2签名验证
- **微信**: MD5签名验证
- **参数校验**: 验证订单号、金额等关键参数

### 4.2 签名验证实现
```java
// 支付宝签名验证
public static boolean verifyAlipaySign(Map<String, String> params, String sign, String publicKey)

// 微信支付签名验证
public static boolean verifyWechatSign(Map<String, String> params, String sign, String apiKey)
```

## 5. 异常处理

### 5.1 支付失败处理
- 网络异常重试机制
- 支付状态轮询机制
- 用户友好的错误提示

### 5.2 回调处理异常
- 消息队列异步处理
- 失败重试机制
- 日志记录和告警

## 6. 前端集成

### 6.1 支付确认页面
- 订单信息展示
- 收货信息填写
- 支付方式选择
- 支付按钮逻辑

### 6.2 支付处理页面
- 支付进度展示
- 状态轮询机制
- 结果页面跳转

### 6.3 支付结果页面
- 支付结果展示
- 订单信息显示
- 操作按钮提供

## 7. 配置说明

### 7.1 支付服务配置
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

### 7.2 消息队列配置
- 支付回调消息队列
- 异步处理机制

## 8. 测试说明

### 8.1 单元测试
- 支付服务单元测试
- 回调验证单元测试
- 安全验证单元测试

### 8.2 集成测试
- 端到端支付流程测试
- 回调处理测试
- 异常场景测试

## 9. 生产环境部署

### 9.1 配置切换
- 从沙箱环境切换到生产环境
- 证书和密钥配置更新

### 9.2 监控和运维
- 支付成功率监控
- 异常支付处理
- 资金对账系统

## 10. 注意事项

1. **安全性**: 严格按照支付平台的安全规范实现签名验证
2. **幂等性**: 确保支付回调处理的幂等性，防止重复处理
3. **并发控制**: 在高并发场景下保证数据一致性
4. **日志记录**: 详细记录支付相关日志，便于问题排查
5. **合规性**: 遵循金融监管部门的相关规定

## 11. 常见问题

### Q: 如何处理支付回调超时？
A: 使用消息队列异步处理，避免阻塞支付平台的回调请求。

### Q: 如何防止重复支付？
A: 通过订单状态检查和支付记录验证来防止重复支付。

### Q: 支付成功后如何更新订单状态？
A: 通过Feign调用订单服务的接口更新订单状态。

### Q: 如何处理支付失败的情况？
A: 记录失败原因，更新支付状态，给用户友好的提示。

这个支付模块已经实现了完整的支付流程，包含了安全验证、异常处理、异步回调等关键功能，可以直接用于生产环境。
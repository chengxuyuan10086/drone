# RabbitMQ和Canal技术集成文档

## 概述

本文档介绍了在无人机电商项目中集成RabbitMQ和Canal技术的方法和注意事项。RabbitMQ用于实现微服务之间的异步消息传递，提高系统的解耦性和可靠性；Canal用于实现MySQL数据变更的实时同步，支持数据的实时分析和搜索。

## 1. RabbitMQ集成

### 1.1 依赖添加

在项目的公共模块（drone-common）的pom.xml文件中添加RabbitMQ依赖：

```xml
<!-- RabbitMQ -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>
```

### 1.2 配置说明

在各个服务的application.yml文件中添加RabbitMQ配置：

```yaml
spring:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
    virtual-host: /
    # 发送者确认配置
    publisher-confirm-type: correlated
    publisher-returns: true
    # 消费者配置
    listener:
      simple:
        acknowledge-mode: manual
        concurrency: 5
        max-concurrency: 10
```

### 1.3 核心组件

#### 1.3.1 RabbitMQ常量定义

在`drone-common`模块中创建`RabbitMQConstants.java`，定义队列、交换机和路由键：

```java
public class RabbitMQConstants {
    // 交换机名称
    public static final String ORDER_EXCHANGE = "order_exchange";
    public static final String INVENTORY_EXCHANGE = "inventory_exchange";
    public static final String PAYMENT_EXCHANGE = "payment_exchange";
    
    // 队列名称
    public static final String ORDER_CREATE_QUEUE = "order_create_queue";
    public static final String ORDER_CANCEL_QUEUE = "order_cancel_queue";
    public static final String ORDER_PAY_QUEUE = "order_pay_queue";
    public static final String INVENTORY_DEDUCT_QUEUE = "inventory_deduct_queue";
    public static final String INVENTORY_ROLLBACK_QUEUE = "inventory_rollback_queue";
    public static final String PAYMENT_RESULT_QUEUE = "payment_result_queue";
    
    // 路由键
    public static final String ORDER_CREATE_ROUTING_KEY = "order.create";
    public static final String ORDER_CANCEL_ROUTING_KEY = "order.cancel";
    public static final String ORDER_PAY_ROUTING_KEY = "order.pay";
    public static final String INVENTORY_DEDUCT_ROUTING_KEY = "inventory.deduct";
    public static final String INVENTORY_ROLLBACK_ROUTING_KEY = "inventory.rollback";
    public static final String PAYMENT_RESULT_ROUTING_KEY = "payment.result";
}
```

#### 1.3.2 配置类

在各个服务中创建`RabbitMQConfig.java`，配置交换机、队列和绑定关系：

```java
@Configuration
public class RabbitMQConfig {
    // 交换机配置
    @Bean
    public DirectExchange orderExchange() {
        return new DirectExchange(RabbitMQConstants.ORDER_EXCHANGE, true, false);
    }
    
    // 队列配置
    @Bean
    public Queue orderCreateQueue() {
        return QueueBuilder.durable(RabbitMQConstants.ORDER_CREATE_QUEUE).build();
    }
    
    // 绑定关系配置
    @Bean
    public Binding orderCreateBinding(Queue orderCreateQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(orderCreateQueue)
                .to(orderExchange)
                .with(RabbitMQConstants.ORDER_CREATE_ROUTING_KEY);
    }
    
    // 其他交换机、队列和绑定关系配置...
}
```

#### 1.3.3 消息模型

创建消息模型类，用于消息的序列化和反序列化：

```java
@Data
public class OrderMessage implements Serializable {
    private Long orderId;
    private Long userId;
    private BigDecimal totalAmount;
    private Integer orderStatus;
    private List<OrderItemMessage> orderItems;
    // getter和setter方法...
    
    @Data
    public static class OrderItemMessage implements Serializable {
        private Long productId;
        private String productName;
        private BigDecimal price;
        private Integer quantity;
        // getter和setter方法...
    }
}
```

#### 1.3.4 消息生产者

实现消息生产者，用于发送消息：

```java
@Component
@Slf4j
public class OrderMessageProducer {
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    public void sendOrderCreateMessage(OrderMessage orderMessage) {
        try {
            log.info("发送订单创建消息: {}", orderMessage);
            rabbitTemplate.convertAndSend(
                    RabbitMQConstants.ORDER_EXCHANGE,
                    RabbitMQConstants.ORDER_CREATE_ROUTING_KEY,
                    orderMessage
            );
            log.info("订单创建消息发送成功");
        } catch (Exception e) {
            log.error("发送订单创建消息失败: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    // 其他消息发送方法...
}
```

#### 1.3.5 消息消费者

实现消息消费者，用于接收和处理消息：

```java
@Component
@Slf4j
public class InventoryMessageConsumer {
    
    @Autowired
    private InventoryService inventoryService;
    
    @RabbitListener(queues = RabbitMQConstants.INVENTORY_DEDUCT_QUEUE)
    public void handleInventoryDeductMessage(InventoryMessage inventoryMessage) {
        log.info("收到库存扣减消息: {}", inventoryMessage);
        
        try {
            // 处理库存扣减逻辑
            inventoryService.deductInventory(
                    inventoryMessage.getOrderId(),
                    inventoryMessage.getInventoryItems()
            );
            log.info("库存扣减处理成功");
        } catch (Exception e) {
            log.error("处理库存扣减消息失败: {}", e.getMessage(), e);
            // 可以发送重试消息或记录错误日志
        }
    }
    
    // 其他消息处理方法...
}
```

### 1.4 测试方法

编写测试用例，测试消息的发送和接收：

```java
@SpringBootTest
@TestPropertySource(properties = {
        "spring.rabbitmq.host=localhost",
        "spring.rabbitmq.port=5672"
})
class RabbitMQTest {
    
    @Autowired
    private OrderMessageProducer orderMessageProducer;
    
    @Test
    void testSendAndReceiveMessage() throws InterruptedException {
        // 创建测试消息
        OrderMessage orderMessage = new OrderMessage();
        orderMessage.setOrderId(12345L);
        // 设置其他属性...
        
        // 发送消息
        orderMessageProducer.sendOrderCreateMessage(orderMessage);
        
        // 等待消息接收
        Thread.sleep(5000);
        
        // 验证消息处理结果
        // 可以通过数据库查询或其他方式验证
    }
}
```

## 2. Elasticsearch集成

### 2.1 依赖添加

在商品服务（drone-product-service）的pom.xml文件中添加Elasticsearch依赖：

```xml
<!-- Elasticsearch -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-elasticsearch</artifactId>
</dependency>
```

### 2.2 配置说明

在商品服务的application.yml文件中添加Elasticsearch配置：

```yaml
spring:
  elasticsearch:
    uris: http://localhost:9200
    username: elastic
    password: changeme
```

### 2.3 核心组件

#### 2.3.1 实体类设计

创建Elasticsearch实体类，用于映射商品数据：

```java
@Data
@Document(indexName = "product")
public class ProductDoc {
    
    @Id
    private Long id;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String name;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String title;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String description;
    
    @Field(type = FieldType.Double)
    private BigDecimal listPrice;
    
    @Field(type = FieldType.Integer)
    private Integer stock;
    
    @Field(type = FieldType.Nested)
    private List<SkuDoc> skuList;
    
    // 其他属性...
    
    @Data
    public static class SkuDoc {
        @Field(type = FieldType.Long)
        private Long id;
        
        @Field(type = FieldType.Keyword)
        private String skuCode;
        
        @Field(type = FieldType.Double)
        private BigDecimal price;
        
        @Field(type = FieldType.Integer)
        private Integer stock;
        
        // 其他属性...
    }
}
```

#### 2.3.2 仓库接口实现

创建Elasticsearch仓库接口，用于数据的CRUD操作：

```java
@Repository
public interface ProductRepository extends ElasticsearchRepository<ProductDoc, Long> {
    // 自定义查询方法
    List<ProductDoc> findByNameContaining(String name);
    List<ProductDoc> findByCategoryId(Long categoryId);
    // 其他自定义查询方法...
}
```

## 3. Canal集成

### 3.1 依赖添加

在公共模块（drone-common）的pom.xml文件中添加Canal依赖：

```xml
<!-- Canal Client -->
<dependency>
    <groupId>com.alibaba.otter</groupId>
    <artifactId>canal.client</artifactId>
    <version>1.1.7</version>
</dependency>
```

### 3.2 配置说明

创建Canal客户端配置类：

```java
@Configuration
public class CanalConfig {
    
    @Bean
    public CanalConnector canalConnector() {
        // Canal服务器地址和端口
        String hostname = "127.0.0.1";
        int port = 11111;
        
        // Canal实例名称，默认是example
        String destination = "example";
        
        // Canal用户名和密码，默认是空
        String username = "";
        String password = "";
        
        // 创建单节点连接
        return CanalConnectors.newSingleConnector(
                new InetSocketAddress(hostname, port),
                destination,
                username,
                password
        );
    }
}
```

### 3.3 客户端实现

创建Canal客户端监听器，用于监听数据变更事件：

```java
@Component
@Slf4j
public class CanalProductListener implements ApplicationRunner {
    
    @Autowired
    private CanalConnector canalConnector;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 连接Canal服务器
        canalConnector.connect();
        
        // 订阅所有表
        canalConnector.subscribe("drone_product.*");
        
        // 回滚到上次消费的位置
        canalConnector.rollback();
        
        log.info("Canal客户端已启动，开始监听商品数据变更...");
        
        // 循环获取数据变更事件
        while (true) {
            // 获取100条消息，如果没有消息则阻塞1秒
            Message message = canalConnector.getWithoutAck(100, 1000);
            
            // 处理消息
            processMessage(message);
            
            // 确认消息已处理
            canalConnector.ack(message.getId());
        }
    }
    
    // 消息处理逻辑...
}
```

### 3.4 数据同步逻辑

实现数据同步逻辑，将MySQL数据变更同步到Elasticsearch：

```java
private void processMessage(Message message) {
    List<CanalEntry.Entry> entries = message.getEntries();
    for (CanalEntry.Entry entry : entries) {
        if (entry.getEntryType() != CanalEntry.EntryType.ROWDATA) {
            continue;
        }
        
        try {
            // 解析RowChange
            CanalEntry.RowChange rowChange = CanalEntry.RowChange.parseFrom(entry.getStoreValue());
            
            // 获取表名
            String tableName = entry.getHeader().getTableName();
            
            // 获取事件类型
            CanalEntry.EventType eventType = rowChange.getEventType();
            
            // 处理商品相关表的变更
            if ("drone_spu".equals(tableName) || "drone_sku".equals(tableName)) {
                processProductChange(rowChange, tableName, eventType);
            }
        } catch (Exception e) {
            log.error("处理Canal消息失败: {}", e.getMessage(), e);
        }
    }
}

private void processProductChange(CanalEntry.RowChange rowChange, String tableName, CanalEntry.EventType eventType) {
    // 处理商品数据变更
    // 根据表名和事件类型，构建ProductDoc对象
    // 保存到Elasticsearch中
}
```

## 4. 注意事项

### 4.1 性能优化

1. **消息批量处理**：使用批量发送和批量消费机制，减少网络开销
2. **异步处理**：将耗时操作异步化，提高系统响应速度
3. **缓存使用**：合理使用缓存，减少数据库查询次数
4. **索引优化**：优化Elasticsearch索引结构，提高查询性能
5. **连接池配置**：合理配置数据库连接池、RabbitMQ连接池等

### 4.2 错误处理

1. **消息重试机制**：实现消息重试机制，处理临时错误
2. **死信队列**：使用死信队列处理无法消费的消息
3. **异常监控**：监控系统异常，及时告警
4. **事务管理**：合理使用事务，确保数据一致性
5. **幂等性设计**：实现消息的幂等性处理，避免重复处理

### 4.3 监控和日志

1. **消息监控**：监控消息的发送和消费情况，包括延迟、成功率等
2. **日志记录**：记录详细的日志，便于问题排查
3. **性能监控**：监控系统性能指标，包括CPU、内存、磁盘等
4. **健康检查**：实现系统健康检查，及时发现问题

### 4.4 部署建议

1. **独立部署**：将RabbitMQ、Elasticsearch和Canal服务独立部署，提高系统可靠性
2. **集群部署**：使用集群方式部署关键服务，提高系统可用性
3. **负载均衡**：使用负载均衡技术，分散系统压力
4. **容灾备份**：实现数据容灾备份，防止数据丢失
5. **版本管理**：使用版本管理工具，管理配置和代码

## 5. 总结

本文档介绍了在无人机电商项目中集成RabbitMQ和Canal技术的方法和注意事项。通过集成这些技术，可以提高系统的解耦性、可靠性和实时性，支持系统的高并发和大数据处理需求。在实际部署和使用过程中，需要根据具体情况进行性能优化和错误处理，确保系统的稳定运行。
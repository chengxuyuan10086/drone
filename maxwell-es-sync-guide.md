# Maxwell + RabbitMQ + Elasticsearch 数据同步配置指南

## 一、Maxwell 配置

### 1. 下载 Maxwell

从官方网站下载 Maxwell 1.44.0 版本：
- https://github.com/zendesk/maxwell/releases/download/v1.44.0/maxwell-1.44.0.tar.gz

### 2. 解压 Maxwell

将下载的 tar.gz 文件解压到任意目录，例如：
- `D:\maxwell\maxwell-1.44.0`

### 3. 配置 config.properties

在 Maxwell 解压目录下创建或修改 `config.properties` 文件，配置如下：

```properties
# MySQL连接信息
host=localhost
user=canal
password=canal
port=3306

# 输出到RabbitMQ
producer=rabbitmq
rabbitmq.host=localhost
rabbitmq.port=5672
rabbitmq.user=guest
rabbitmq.password=guest
rabbitmq.virtual_host=/
rabbitmq.exchange=maxwell_exchange
rabbitmq.routing_key_template=%db%.%table%

# 数据库和表过滤
filter=exclude: *.*, include: drone_product.drone_spu, include: drone_product.drone_sku
```

**配置说明**：
- `user` 和 `password`：MySQL 用户名和密码，需要有 SELECT, REPLICATION SLAVE, REPLICATION CLIENT 权限
- `rabbitmq.exchange`：RabbitMQ 交换机名称，必须与项目中配置的一致
- `rabbitmq.routing_key_template`：路由键模板，`%db%` 表示数据库名，`%table%` 表示表名
- `filter`：过滤规则，只监控 `drone_product` 数据库下的 `drone_spu` 和 `drone_sku` 表

## 二、启动 Maxwell

在 Windows 系统上，Maxwell 没有提供 .bat 脚本，需要使用 Java 命令启动。

### 1. 打开命令提示符

以管理员身份打开命令提示符，并切换到 Maxwell 解压目录：

```bash
cd D:\maxwell\maxwell-1.44.0
```

### 2. 执行启动命令

```bash
java -Dlog4j.shutdownCallbackRegistry=com.djdch.log4j.StaticShutdownCallbackRegistry -cp "lib/*" com.zendesk.maxwell.Maxwell --config config.properties
```

### 3. 验证启动

启动成功后，会看到类似以下输出：

```
01:32:45,890 INFO  Maxwell - Maxwell v1.44.0 is booting (StdoutLoggerFactory.java:18)
01:32:46,015 INFO  Maxwell - Starting Maxwell with config: ... (Maxwell.java:224)
01:32:46,015 INFO  Maxwell - Maxwell is booting up. (Maxwell.java:245)
01:32:46,046 INFO  Maxwell - Maxwell is running. (Maxwell.java:261)
```

## 三、项目配置

### 1. 依赖配置

在 `drone-common/pom.xml` 中已添加 RabbitMQ 依赖：

```xml
<!-- RabbitMQ -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>
```

在 `drone-product-service/pom.xml` 中已添加 Elasticsearch 依赖：

```xml
<!-- Elasticsearch -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-elasticsearch</artifactId>
</dependency>
```

### 2. RabbitMQ 配置

在 `drone-product-service` 中已创建 `MaxwellRabbitMQConfig.java` 配置类，用于配置：
- 交换机：`maxwell_exchange`
- 队列：`maxwell_product_queue`
- 路由键：`drone_product.#`（匹配 `drone_product` 数据库下的所有表）

### 3. 监听器配置

在 `drone-product-service` 中已创建 `MaxwellProductListener.java` 监听器，用于：
- 监听 `maxwell_product_queue` 队列中的消息
- 解析 Maxwell 发送的 JSON 消息
- 根据操作类型（insert, update, delete）处理商品数据
- 将商品数据同步到 Elasticsearch

## 四、测试数据同步

### 1. 准备数据

确保 MySQL 中已经有 `drone_product` 数据库和相关表，并已开启 binlog：

```sql
-- 查看 binlog 配置
SHOW VARIABLES LIKE 'log_bin';
SHOW VARIABLES LIKE 'binlog_format';
SHOW VARIABLES LIKE 'binlog_row_image';
```

确保配置如下：
- `log_bin` = ON
- `binlog_format` = ROW
- `binlog_row_image` = FULL

### 2. 启动服务

启动以下服务：
1. MySQL
2. RabbitMQ
3. Elasticsearch
4. Nacos（服务注册中心）
5. drone-product-service

### 3. 测试同步

在 MySQL 中修改 `drone_spu` 或 `drone_sku` 表的数据，例如：

```sql
-- 更新商品信息
UPDATE drone_product.drone_spu SET name = '测试无人机' WHERE id = 1;

-- 插入新商品
INSERT INTO drone_product.drone_spu (name, title, description, is_published) VALUES ('新无人机', '新无人机标题', '新无人机描述', 1);
```

### 4. 验证同步

查看 `drone-product-service` 的日志，会看到类似以下输出：

```
收到Maxwell商品数据变化消息: {"database":"drone_product","table":"drone_spu","type":"update","ts":1674374400000,"data":{"id":1,"name":"测试无人机",...},"old":{"name":"原无人机名称"}}
商品同步到ES成功，SPU ID: 1
```

在 Elasticsearch 中查看同步的数据：

```bash
curl -X GET "http://localhost:9200/product/_doc/1"
```

## 五、常见问题及解决方案

### 1. Maxwell 启动失败

**问题**：Maxwell 启动时出现连接 MySQL 失败的错误

**解决方案**：
- 检查 MySQL 是否正在运行
- 检查 MySQL 连接信息是否正确
- 检查 MySQL 用户是否有正确的权限
- 检查 MySQL binlog 是否开启

### 2. 数据未同步到 Elasticsearch

**问题**：Maxwell 启动成功，但数据未同步到 Elasticsearch

**解决方案**：
- 检查 RabbitMQ 是否正在运行
- 检查 RabbitMQ 交换机和队列是否已创建
- 检查 Maxwell 配置中的交换机名称是否与项目中配置的一致
- 检查监听器是否正常运行
- 查看 `drone-product-service` 的日志，是否有错误信息

### 3. Elasticsearch 连接失败

**问题**：监听器无法连接到 Elasticsearch

**解决方案**：
- 检查 Elasticsearch 是否正在运行
- 检查项目中 Elasticsearch 的配置是否正确
- 检查 Elasticsearch 的版本是否与依赖版本兼容

## 六、相关文件

- `MaxwellRabbitMQConfig.java`：RabbitMQ 配置类
- `MaxwellMessage.java`：Maxwell 消息实体类
- `MaxwellProductListener.java`：Maxwell 监听器
- `ProductDoc.java`：Elasticsearch 文档实体类
- `ProductRepository.java`：Elasticsearch 仓库接口

## 七、总结

通过 Maxwell + RabbitMQ + Elasticsearch 的组合，我们实现了 MySQL 商品数据的实时同步到 Elasticsearch。这种方案具有以下优点：

1. **实时性**：Maxwell 可以实时监控 MySQL binlog 变化，几乎没有延迟
2. **可靠性**：通过 RabbitMQ 消息队列，确保数据不丢失
3. **灵活性**：可以根据需要过滤特定的数据库和表
4. **可扩展性**：可以轻松扩展到其他数据同步场景
5. **低耦合**：各组件之间通过消息队列通信，降低了系统耦合度

这种方案适合需要实时同步 MySQL 数据到 Elasticsearch 的场景，例如电商平台的商品搜索、库存管理等。
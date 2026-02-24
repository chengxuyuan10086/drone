# 本地Canal服务器配置与使用指南

## 概述

本文档介绍如何使用本地已有的 `canal.deployer-1.1.4` 包，在本地环境中配置和启动Canal服务器，实现MySQL数据变更的实时同步功能。

## 1. 环境准备

### 1.1 检查MySQL配置

确保MySQL已开启binlog，并且格式为`ROW`（Canal工作的必要条件）：

```sql
-- 查看binlog是否开启
SHOW VARIABLES LIKE 'log_bin';

-- 查看binlog格式
SHOW VARIABLES LIKE 'binlog_format';

-- 查看binlog_row_image配置
SHOW VARIABLES LIKE 'binlog_row_image';
```

- `log_bin` 应为 `ON`
- `binlog_format` 应为 `ROW`
- `binlog_row_image` 应为 `FULL`

### 1.2 准备MySQL用户

创建一个具有复制权限的MySQL用户，用于Canal服务器连接MySQL：

```sql
-- 创建用户
CREATE USER 'canal'@'%' IDENTIFIED BY 'canal';

-- 授予复制权限
GRANT SELECT, REPLICATION SLAVE, REPLICATION CLIENT ON *.* TO 'canal'@'%';

-- 刷新权限
FLUSH PRIVILEGES;
```

## 2. Canal服务器配置

### 2.1 解压Canal部署包

将 `canal.deployer-1.1.4` 解压到本地目录，例如 `D:\canal\canal.deployer-1.1.4`。

### 2.2 修改主配置文件

编辑 `conf/canal.properties` 文件，主要配置如下：

```properties
# Canal服务器端口
canal.port = 11111

# 实例配置目录
canal.destinations = example

# 打开binlog格式检查
canal.instance.parser.parallel = true
```

### 2.3 修改实例配置文件

编辑 `conf/example/instance.properties` 文件，配置MySQL连接信息：

```properties
# MySQL主库地址
canal.instance.master.address = localhost:3306

# MySQL用户名密码
canal.instance.dbUsername = canal
canal.instance.dbPassword = canal

# MySQL连接URL（可选，用于高可用配置）
canal.instance.connectionCharset = UTF-8

# 要监听的数据库和表，支持正则表达式
# 格式：数据库名.表名，多个表用逗号分隔
canal.instance.filter.regex = drone_product\.drone_spu,drone_product\.drone_sku

# 表字段过滤，不需要可以注释
# canal.instance.filter.black.field = field1,field2

# 忽略的表，不需要可以注释
# canal.instance.filter.black.regex = 
```

### 2.4 配置说明

- `canal.instance.master.address`：MySQL主库地址，格式为 `host:port`
- `canal.instance.dbUsername`/`canal.instance.dbPassword`：MySQL用户名和密码
- `canal.instance.filter.regex`：要监听的数据库和表，支持正则表达式
  - 示例：`drone_product\.drone_spu,drone_product\.drone_sku` 表示监听 `drone_product` 数据库中的 `drone_spu` 和 `drone_sku` 表
  - 支持的正则格式：`数据库名\.表名`，多个表用逗号分隔
  - 支持通配符：`.*` 表示所有数据库所有表

## 3. 启动Canal服务器

### 3.1 Windows环境

在Canal解压目录下执行：

```bash
# 启动Canal服务器
bin\startup.bat

# 停止Canal服务器
bin\stop.bat
```

### 3.2 Linux/Mac环境

在Canal解压目录下执行：

```bash
# 启动Canal服务器
bin/startup.sh

# 停止Canal服务器
bin/stop.sh
```

### 3.3 查看日志

启动后，查看日志确认是否正常运行：

- Canal服务器日志：`logs/canal/canal.log`
- 实例日志：`logs/example/example.log`

## 4. 修改Canal客户端代码（可选）

我们之前编写的Canal客户端代码已经默认连接本地Canal服务器（`127.0.0.1:11111`），实例名称为 `example`，与Canal.deployer的默认配置一致，因此无需修改。

如果需要修改连接信息，可编辑 `CanalConfig.java` 文件：

```java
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
```

## 5. 启用Canal客户端

我们之前编写的Canal客户端代码被注释掉了，需要取消注释以启用：

### 5.1 启用CanalConfig

编辑 `CanalConfig.java`，取消注释 `@Configuration` 和 `@Bean` 注解：

```java
// 取消注释以下行
@Configuration
public class CanalConfig {
    
    // 取消注释以下行
    @Bean
    public CanalConnector canalConnector() {
        // 实现代码...
    }
}
```

### 5.2 启用CanalProductListener

编辑 `CanalProductListener.java`，取消注释 `@Component` 和 `@Autowired` 注解：

```java
// 取消注释以下行
@Component
@Slf4j
public class CanalProductListener implements ApplicationRunner {
    
    // 取消注释以下行
    @Autowired
    private CanalConnector canalConnector;
    
    // 实现代码...
}
```

## 6. 测试数据同步功能

### 6.1 启动相关服务

1. 确保MySQL服务已启动
2. 启动本地Canal服务器
3. 启动商品服务（包含Canal客户端）

### 6.2 测试数据变更

1. 登录MySQL，修改商品数据：

```sql
-- 更新商品名称
UPDATE drone_product.drone_spu SET name = '测试无人机' WHERE id = 1;

-- 新增商品
INSERT INTO drone_product.drone_spu (name, title, description, list_price, stock, brand_id, category_id) 
VALUES ('新无人机', '新无人机标题', '新无人机描述', 1999.99, 100, 1, 1);

-- 删除商品
DELETE FROM drone_product.drone_spu WHERE id = 2;
```

2. 查看商品服务的日志，确认Canal客户端是否接收到了数据变更事件：

```
# 日志示例
Canal客户端已启动，开始监听商品数据变更...
收到表 drone_spu 的 UPDATE 事件
处理商品数据变更，表名: drone_spu, 事件类型: UPDATE
变更前的数据: [字段1=值1, 字段2=值2]
变更后的数据: [字段1=新值1, 字段2=新值2]
```

3. 查看Elasticsearch，确认数据是否已同步：

```bash
# 使用curl命令查询Elasticsearch
curl -X GET "localhost:9200/product/_search?q=name:测试无人机"
```

## 7. 常见问题与解决方案

### 7.1 Canal服务器启动失败

**问题**：启动Canal服务器后，查看日志发现连接MySQL失败。

**解决方案**：
- 检查MySQL是否已启动
- 检查MySQL连接信息是否正确（地址、端口、用户名、密码）
- 检查MySQL用户是否有复制权限
- 检查MySQL是否开启了binlog，并且是ROW格式

### 7.2 Canal客户端无法连接Canal服务器

**问题**：商品服务启动后，Canal客户端无法连接Canal服务器，报错 "Connection refused"。

**解决方案**：
- 检查Canal服务器是否已启动
- 检查Canal服务器端口是否正确（默认11111）
- 检查防火墙是否允许客户端访问Canal服务器端口
- 检查Canal客户端代码中的连接地址和端口是否正确

### 7.3 无法接收到数据变更事件

**问题**：Canal服务器和客户端都已启动，但客户端无法接收到数据变更事件。

**解决方案**：
- 检查Canal服务器配置中的 `canal.instance.filter.regex` 是否正确，确保包含了要监听的数据库和表
- 检查MySQL中执行的数据变更是否在监听范围内
- 查看Canal服务器日志，确认是否接收到了binlog事件
- 查看Canal客户端日志，确认是否有错误信息

### 7.4 Elasticsearch数据同步失败

**问题**：Canal客户端接收到了数据变更事件，但无法同步到Elasticsearch。

**解决方案**：
- 检查Elasticsearch服务是否已启动
- 检查商品服务中的Elasticsearch配置是否正确
- 查看商品服务日志，确认是否有Elasticsearch相关错误
- 检查ProductDoc实体类的字段映射是否正确

## 8. 总结

通过以上步骤，您可以使用本地已有的 `canal.deployer-1.1.4` 包，在本地环境中配置和启动Canal服务器，实现MySQL数据变更的实时同步功能。无需额外的服务器，即可完成Canal技术的集成和测试。

主要步骤包括：
1. 配置MySQL，开启binlog并创建具有复制权限的用户
2. 解压并配置Canal服务器
3. 启动Canal服务器
4. 启用并启动Canal客户端
5. 测试数据同步功能

通过本地Canal服务器的部署和配置，您可以方便地测试和调试数据同步功能，确保在正式环境中稳定运行。
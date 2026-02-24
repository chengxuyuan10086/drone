# Maxwell Windows启动命令

根据maxwell-bootstrap脚本的内容，以下是在Windows系统上启动Maxwell的完整Java命令：

```bash
java -Dlog4j.shutdownCallbackRegistry=com.djdch.log4j.StaticShutdownCallbackRegistry -cp "lib/*" com.zendesk.maxwell.Maxwell --config config.properties
```

## 使用说明

1. 确保你已经在Maxwell解压目录下：
   ```bash
   cd D:\maxwell\maxwell-1.44.0
   ```

2. 确保你已经正确配置了`config.properties`文件，包含MySQL和RabbitMQ的连接信息

3. 执行上述Java命令启动Maxwell

## 命令解释

- `-Dlog4j.shutdownCallbackRegistry=com.djdch.log4j.StaticShutdownCallbackRegistry`：Maxwell使用的Log4j回调注册器
- `-cp "lib/*"`：将lib目录下所有jar包添加到类路径
- `com.zendesk.maxwell.Maxwell`：Maxwell的主类
- `--config config.properties`：指定配置文件路径

## 验证启动

启动成功后，你应该会看到类似以下输出：
```
01:32:45,890 INFO  Maxwell - Maxwell v1.44.0 is booting (StdoutLoggerFactory.java:18)
01:32:46,015 INFO  Maxwell - Starting Maxwell with config: ... (Maxwell.java:224)
01:32:46,015 INFO  Maxwell - Maxwell is booting up. (Maxwell.java:245)
01:32:46,046 INFO  Maxwell - Maxwell is running. (Maxwell.java:261)
```

如果出现连接错误，请检查：
1. MySQL是否开启了binlog（ROW格式）
2. MySQL用户是否有正确的权限（SELECT, REPLICATION SLAVE, REPLICATION CLIENT）
3. RabbitMQ是否正常运行
4. config.properties中的连接信息是否正确
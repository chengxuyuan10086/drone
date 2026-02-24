# 基础镜像
FROM openjdk:17-jdk-alpine

# 维护者信息
LABEL maintainer="drone-team"

# 设置工作目录
WORKDIR /app

# 复制JAR文件到容器中
COPY target/drone-user-service-0.0.1-SNAPSHOT.jar app.jar

# 复制RSA密钥目录
COPY ../rsa/ /app/rsa/

# 暴露端口
EXPOSE 8701

# 环境变量
ENV JAVA_OPTS="-Xms512m -Xmx1024m -Djava.security.egd=file:/dev/./urandom"

# 运行应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

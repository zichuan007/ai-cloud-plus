# 基础镜像
FROM openjdk:11-jre-slim

# 维护者信息
LABEL maintainer="libin"

# 设置工作目录
WORKDIR /app

# 复制 Jar 包
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar

# 暴露端口
EXPOSE 8082

# JVM 参数优化
ENV JAVA_OPTS="-Xms512m -Xmx1024m -Djava.security.egd=file:/dev/./urandom"

# 启动命令
ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar app.jar"]

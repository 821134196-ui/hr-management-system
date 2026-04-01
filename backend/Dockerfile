# 后端 Dockerfile - 多阶段构建，支持 ARM 和 X86
# Stage 1: 构建阶段
FROM --platform=$BUILDPLATFORM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# 复制 pom.xml 并下载依赖（利用缓存）
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源代码并构建
COPY src ./src
RUN mvn package -DskipTests -B

# Stage 2: 运行阶段
FROM eclipse-temurin:17-jre

LABEL maintainer="HRMS Team"
LABEL description="人事管理系统后端服务"

WORKDIR /app

# 创建非 root 用户
RUN groupadd -r hrms && useradd -r -g hrms hrms

# 从构建阶段复制 JAR
COPY --from=builder /app/target/*.jar app.jar

# 设置文件权限
RUN chown -R hrms:hrms /app

USER hrms

# 暴露端口
EXPOSE 8080

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/api/dashboard/stats || exit 1

# JVM 优化参数
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# 启动命令
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

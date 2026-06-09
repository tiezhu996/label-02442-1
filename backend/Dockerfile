# ===== Stage 1: Build =====
# 使用官方镜像，国内/Windows 环境通过 Maven 镜像加速
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# 复制 Maven 配置（阿里云镜像，解决拉取依赖慢/失败）
COPY maven-settings.xml /build/settings.xml

# 复制 pom.xml 并下载依赖
COPY pom.xml .
RUN mvn dependency:go-offline -B -s settings.xml

# 复制源码并构建
COPY src ./src
RUN mvn clean package -DskipTests -B -s settings.xml

# ===== Stage 2: Runtime =====
# eclipse-temurin 官方镜像，跨平台稳定
FROM eclipse-temurin:17-jre

LABEL maintainer="Expense Tracker"
LABEL description="日常开销记录系统后端服务"

WORKDIR /app

RUN mkdir -p /app/data

COPY --from=builder /build/target/*.jar app.jar
COPY entrypoint.sh /app/entrypoint.sh

# 修复 Windows 下 CRLF 导致的脚本执行失败
RUN sed -i 's/\r$//' /app/entrypoint.sh && chmod +x /app/entrypoint.sh

# 健康检查依赖（使用 --no-install-recommends 减少体积和网络请求）
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

EXPOSE 8080

ENTRYPOINT ["/app/entrypoint.sh"]
CMD ["web"]

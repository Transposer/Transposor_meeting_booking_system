# ===== 构建阶段: 编译打包 Spring Boot 应用 =====
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# 先拷贝 pom.xml 预下载依赖, 利用 Docker 层缓存加速二次构建
# maven-settings.xml 配置了阿里云镜像加速依赖下载
COPY maven-settings.xml /root/.m2/settings.xml
COPY pom.xml .
RUN mvn dependency:go-offline -B || true

COPY src ./src
RUN mvn package -DskipTests

# ===== 运行阶段: 精简 JRE 运行 =====
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /app/target/meeting-management-1.0.0.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

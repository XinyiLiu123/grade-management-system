# ===== 构建阶段 =====
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build

# 先复制 pom.xml 单独下载依赖，利用 Docker 层缓存加速二次构建
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ===== 运行阶段 =====
FROM eclipse-temurin:25-jre
WORKDIR /app

ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Xms256m -Xmx512m"

COPY --from=build /build/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]

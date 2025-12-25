FROM eclipse-temurin:23-jdk

# 设置工作目录
WORKDIR /app

# 将刚才打包好的 JAR 文件复制到镜像中
# 注意替换为你 target 目录下实际的 jar 文件名
COPY target/*.jar app.jar

# 暴露后端端口
EXPOSE 5173

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
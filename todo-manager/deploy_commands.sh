#!/bin/bash

# 在服务器上执行的部署命令

# 1. 创建应用目录
mkdir -p /app/todo-manager
cd /app/todo-manager

# 2. 检查端口占用并选择可用端口
PORTS=(10011 10012 10013)
AVAILABLE_PORT=""
for port in "${PORTS[@]}"; do
    if ! netstat -tlnp 2>/dev/null | grep -q ":$port "; then
        AVAILABLE_PORT=$port
        echo "端口 $port 可用"
        break
    else
        echo "端口 $port 已被占用"
    fi
done

if [ -z "$AVAILABLE_PORT" ]; then
    echo "错误: 所有端口都被占用"
    exit 1
fi

echo "使用端口: $AVAILABLE_PORT"

# 3. 检查镜像名称
APP_NAME="todo-manager"
IMAGE_NAME="$APP_NAME"
echo "检查镜像名称..."
if docker images --format "{{.Repository}}" | grep -q "^${IMAGE_NAME}$"; then
    SUFFIX=1
    while docker images --format "{{.Repository}}" | grep -q "^${IMAGE_NAME}${SUFFIX}$"; do
        SUFFIX=$((SUFFIX + 1))
    done
    IMAGE_NAME="${IMAGE_NAME}${SUFFIX}"
    echo "镜像名称已存在，使用新名称: $IMAGE_NAME"
else
    echo "使用镜像名称: $IMAGE_NAME"
fi

# 4. 停止并删除旧容器
echo "停止旧容器..."
OLD_CONTAINERS=$(docker ps -aq --filter "name=todo-manager")
if [ -n "$OLD_CONTAINERS" ]; then
    docker stop $OLD_CONTAINERS 2>/dev/null || true
    docker rm $OLD_CONTAINERS 2>/dev/null || true
fi

# 5. 创建Dockerfile
cat > Dockerfile << 'EOF'
FROM openjdk:11-jre-slim

WORKDIR /app

RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

COPY todo-manager-1.0.0.jar app.jar

RUN mkdir -p /app/data

EXPOSE 10011

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -jar app.jar"]
EOF

# 6. 构建新镜像
echo "构建Docker镜像..."
docker build -t $IMAGE_NAME:latest .

# 7. 运行容器
echo "启动容器..."
docker run -d \
    --name ${IMAGE_NAME}-container \
    -p $AVAILABLE_PORT:10011 \
    -v /app/todo-manager/data:/app/data \
    --restart unless-stopped \
    $IMAGE_NAME:latest

# 8. 等待服务启动
sleep 5

# 9. 测试服务
echo "测试服务..."
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:$AVAILABLE_PORT 2>/dev/null || echo "000")
if [ "$HTTP_CODE" = "200" ] || [ "$HTTP_CODE" = "404" ]; then
    echo "服务运行正常 (HTTP $HTTP_CODE)"
else
    echo "警告: 服务可能未正常启动，检查日志..."
    docker logs ${IMAGE_NAME}-container --tail 30
fi

echo ""
echo "========================================"
echo "部署完成!"
echo "访问地址: http://49.235.161.106:$AVAILABLE_PORT"
echo "镜像名称: $IMAGE_NAME"
echo "容器名称: ${IMAGE_NAME}-container"
echo "========================================"

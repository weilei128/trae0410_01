#!/bin/bash

# 部署脚本
SERVER_IP="49.235.161.106"
APP_NAME="todo-manager"
PORTS=(10011 10012 10013)

# 检查端口占用并选择可用端口
echo "检查端口占用情况..."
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

# 检查镜像名称
IMAGE_NAME="$APP_NAME"
echo "检查镜像名称..."
if docker images --format "{{.Repository}}" | grep -q "^${IMAGE_NAME}$"; then
    # 镜像已存在，添加后缀
    SUFFIX=1
    while docker images --format "{{.Repository}}" | grep -q "^${IMAGE_NAME}${SUFFIX}$"; do
        SUFFIX=$((SUFFIX + 1))
    done
    IMAGE_NAME="${IMAGE_NAME}${SUFFIX}"
    echo "镜像名称已存在，使用新名称: $IMAGE_NAME"
else
    echo "使用镜像名称: $IMAGE_NAME"
fi

# 停止并删除旧容器
echo "停止旧容器..."
OLD_CONTAINER=$(docker ps -q --filter "ancestor=$APP_NAME")
if [ -n "$OLD_CONTAINER" ]; then
    docker stop $OLD_CONTAINER
    docker rm $OLD_CONTAINER
fi

# 删除旧镜像
echo "清理旧镜像..."
docker images --format "{{.Repository}}:{{.Tag}}" | grep "^$APP_NAME" | while read img; do
    docker rmi $img 2>/dev/null || true
done

# 构建新镜像
echo "构建Docker镜像..."
docker build -t $IMAGE_NAME:latest .

# 运行容器
echo "启动容器..."
docker run -d \
    --name ${IMAGE_NAME}-container \
    -p $AVAILABLE_PORT:10011 \
    -v /app/data:/app/data \
    --restart unless-stopped \
    $IMAGE_NAME:latest

# 等待服务启动
sleep 5

# 测试服务
echo "测试服务..."
if curl -s http://localhost:$AVAILABLE_PORT/actuator/health > /dev/null 2>&1; then
    echo "服务运行正常"
elif curl -s http://localhost:$AVAILABLE_PORT > /dev/null 2>&1; then
    echo "服务运行正常"
else
    echo "警告: 服务可能未正常启动，请检查日志"
    docker logs ${IMAGE_NAME}-container --tail 50
fi

echo "部署完成!"
echo "访问地址: http://$SERVER_IP:$AVAILABLE_PORT"

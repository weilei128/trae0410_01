# 部署说明

## 服务器信息
- IP: 49.235.161.106
- 用户名: root
- 密码: Wl1733811

## 部署步骤

### 1. 连接到服务器
```bash
ssh root@49.235.161.106
# 密码: Wl1733811
```

### 2. 创建应用目录
```bash
mkdir -p /app/todo-manager
cd /app/todo-manager
```

### 3. 上传文件
将以下文件上传到 `/app/todo-manager` 目录：
- `todo-manager-1.0.0.jar` (在本地 target 目录中)
- `Dockerfile` (已创建)

### 4. 检查端口占用并选择可用端口
```bash
for port in 10011 10012 10013; do
    if ! netstat -tlnp 2>/dev/null | grep -q ":$port "; then
        echo "端口 $port 可用"
        export AVAILABLE_PORT=$port
        break
    else
        echo "端口 $port 已被占用"
    fi
done
echo "使用端口: $AVAILABLE_PORT"
```

### 5. 检查镜像名称
```bash
APP_NAME="todo-manager"
IMAGE_NAME="$APP_NAME"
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
```

### 6. 停止并删除旧容器
```bash
docker ps -aq --filter "name=todo-manager" | xargs -r docker stop
docker ps -aq --filter "name=todo-manager" | xargs -r docker rm
```

### 7. 创建 Dockerfile
```bash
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
```

### 8. 构建 Docker 镜像
```bash
docker build -t $IMAGE_NAME:latest .
```

### 9. 运行容器
```bash
docker run -d \
    --name ${IMAGE_NAME}-container \
    -p $AVAILABLE_PORT:10011 \
    -v /app/todo-manager/data:/app/data \
    --restart unless-stopped \
    $IMAGE_NAME:latest
```

### 10. 验证部署
```bash
# 查看容器状态
docker ps | grep todo-manager

# 查看日志
docker logs ${IMAGE_NAME}-container --tail 50

# 测试接口
curl http://localhost:$AVAILABLE_PORT/api/users/register -X POST \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"123456"}'
```

## API 接口说明

### 用户模块

#### 1. 用户注册
```bash
POST /api/users/register
Content-Type: application/json

{
    "username": "testuser",
    "password": "123456"
}
```

#### 2. 用户登录
```bash
POST /api/users/login
Content-Type: application/json

{
    "username": "testuser",
    "password": "123456"
}
```

响应示例：
```json
{
    "code": 200,
    "message": "登录成功",
    "data": {
        "token": "a1b2c3d4e5f6...",
        "user": {
            "id": 1,
            "username": "testuser",
            "createTime": "2026-04-11T10:00:00"
        }
    }
}
```

### 待办事项模块（需要携带token）

所有待办事项接口需要在请求头中携带token：
```
Authorization: your_token_here
```

#### 1. 创建待办
```bash
POST /api/todos
Content-Type: application/json
Authorization: your_token

{
    "title": "学习SpringBoot",
    "content": "完成项目开发"
}
```

#### 2. 查询待办列表
```bash
GET /api/todos?pageNum=1&pageSize=10
Authorization: your_token
```

#### 3. 查询单个待办
```bash
GET /api/todos/{id}
Authorization: your_token
```

#### 4. 更新待办
```bash
PUT /api/todos/{id}
Content-Type: application/json
Authorization: your_token

{
    "title": "更新标题",
    "content": "更新内容"
}
```

#### 5. 删除待办
```bash
DELETE /api/todos/{id}
Authorization: your_token
```

#### 6. 更新状态
```bash
PATCH /api/todos/{id}/status?status=1
Authorization: your_token
```

## 数据存储
- 用户数据: `/app/todo-manager/data/users.csv`
- 待办数据: `/app/todo-manager/data/todos.csv`

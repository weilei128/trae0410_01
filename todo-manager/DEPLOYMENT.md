# 部署和测试说明

## 一、本地编译打包

```bash
cd todo-manager
mvn clean package -DskipTests
```

## 二、服务器部署步骤

### 1. 检查端口占用（服务器上执行）
```bash
# 检查10011, 10012, 10013端口占用
ss -tulpn | grep -E ':(10011|10012|10013)\s'

# 如果10011被占用，则使用10012，以此类推
# 本项目默认使用10011端口
```

### 2. 检查镜像名称（服务器上执行）
```bash
# 查看现有镜像
docker images | grep todo-manager

# 如果已有 todo-manager 镜像，则镜像名称改为 todo-manager:v2, todo-manager:v3 等
```

### 3. 构建和运行Docker容器
```bash
# 上传jar包和Dockerfile到服务器
scp -P 22 target/todo-manager-1.0.0.jar root@49.235.161.106:/root/todo-manager/
scp -P 22 Dockerfile root@49.235.161.106:/root/todo-manager/

# 在服务器上构建镜像
cd /root/todo-manager
docker build -t todo-manager:v2 .

# 运行容器（端口10011，如被占用改为10012或10013）
docker run -d -p 10011:10011 --name todo-manager-v2 -v /root/todo-manager/data:/app/data todo-manager:v2
```

## 三、接口测试案例

### 1. 用户注册
```bash
curl -X POST http://49.235.161.106:10011/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user01",
    "password": "123456"
  }'
```

### 2. 用户登录
```bash
curl -X POST http://49.235.161.106:10011/api/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user01",
    "password": "123456"
  }'
```
**响应示例：**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "userId": 1,
    "username": "user01",
    "token": "xxxxxxxxxx"
  }
}
```
*请保存返回的token，后续接口需要使用*

### 3. 创建待办事项（需携带token）
```bash
curl -X POST http://49.235.161.106:10011/api/todos \
  -H "Content-Type: application/json" \
  -H "token: 你的token" \
  -d '{
    "title": "学习SpringBoot",
    "content": "完成用户模块开发"
  }'
```

### 4. 查询自己的待办列表（需携带token）
```bash
curl -X GET "http://49.235.161.106:10011/api/todos?pageNum=1&pageSize=10" \
  -H "token: 你的token"
```

### 5. 更新待办状态（需携带token）
```bash
curl -X PATCH "http://49.235.161.106:10011/api/todos/1/status?status=1" \
  -H "token: 你的token"
```

### 6. 验证token和数据隔离
- 不携带token访问待办接口：应返回401未登录
- 使用用户A的token不能操作用户B的待办事项：应返回"无权操作此待办事项"
- 每个用户只能看到自己创建的待办列表

## 四、项目结构说明

```
src/main/java/com/example/todo/
├── common/                    # 公共类
│   ├── Result.java           # 统一返回结果
│   ├── GlobalExceptionHandler.java  # 全局异常处理
│   ├── TokenManager.java     # Token管理
│   ├── UserContext.java      # 用户上下文
│   └── ...
├── config/
│   └── WebConfig.java        # MVC配置（拦截器注册）
├── controller/
│   ├── UserController.java   # 用户注册登录接口
│   └── TodoController.java   # 待办事项接口
├── dto/                      # 请求响应DTO
├── entity/
│   ├── User.java             # 用户实体
│   └── Todo.java             # 待办实体（含userId关联）
├── interceptor/
│   └── LoginInterceptor.java # 登录拦截器
├── mapper/
│   ├── UserMapper.java       # 用户CSV操作
│   └── TodoMapper.java       # 待办CSV操作
└── service/
    ├── UserService.java      # 用户业务逻辑
    └── TodoService.java      # 待办业务逻辑（数据隔离）
```

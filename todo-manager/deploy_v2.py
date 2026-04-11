#!/usr/bin/env python3
import paramiko
import time

SERVER_IP = "49.235.161.106"
SSH_PORT = 22
USERNAME = "root"
PASSWORD = "Wl1733811"

def ssh_connect():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(SERVER_IP, port=SSH_PORT, username=USERNAME, password=PASSWORD, timeout=30)
    return client

def exec_cmd(client, cmd):
    stdin, stdout, stderr = client.exec_command(cmd)
    out = stdout.read().decode()
    err = stderr.read().decode()
    return out, err

def main():
    print("="*60)
    print("Todo Manager 部署脚本")
    print("="*60)

    client = ssh_connect()
    print("✓ 已连接到服务器")

    # 检查端口
    print("\n1. 检查端口占用...")
    ports = [10011, 10012, 10013]
    available_port = None
    for port in ports:
        out, err = exec_cmd(client, f"netstat -tlnp 2>/dev/null | grep ':{port} '")
        if not out.strip():
            print(f"  ✓ 端口 {port} 可用")
            available_port = port
            break
        else:
            print(f"  ✗ 端口 {port} 已被占用")

    if not available_port:
        print("  ✗ 所有端口都被占用，退出")
        return

    # 检查镜像名称
    print("\n2. 检查镜像名称...")
    base_name = "todo-manager"
    image_name = base_name
    out, _ = exec_cmd(client, f"docker images --format '{{{{.Repository}}}}' | grep '^{base_name}$'")
    if out.strip():
        suffix = 1
        while True:
            new_name = f"{base_name}{suffix:02d}"
            out, _ = exec_cmd(client, f"docker images --format '{{{{.Repository}}}}' | grep '^{new_name}$'")
            if not out.strip():
                image_name = new_name
                break
            suffix += 1
        print(f"  → 镜像名称已存在，使用: {image_name}")
    else:
        print(f"  → 使用镜像名称: {image_name}")

    # 停止旧容器
    print("\n3. 清理旧容器...")
    out, _ = exec_cmd(client, "docker ps -aq --filter 'name=todo-manager'")
    if out.strip():
        containers = out.strip().replace('\n', ' ')
        print(f"  → 停止容器: {containers}")
        exec_cmd(client, f"docker stop {containers}")
        exec_cmd(client, f"docker rm {containers}")
    else:
        print("  → 没有旧容器需要清理")

    # 创建目录并上传文件
    print("\n4. 上传文件...")
    exec_cmd(client, "mkdir -p /app/todo-manager/data")

    sftp = client.open_sftp()

    # 上传JAR
    print("  → 上传 JAR 文件...")
    sftp.put("target/todo-manager-1.0.0.jar", "/app/todo-manager/todo-manager-1.0.0.jar")

    # 创建Dockerfile
    print("  → 创建 Dockerfile...")
    dockerfile = '''FROM openjdk:11-jre-slim
WORKDIR /app
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*
COPY todo-manager-1.0.0.jar app.jar
RUN mkdir -p /app/data
EXPOSE 10011
ENV JAVA_OPTS="-Xms256m -Xmx512m"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -jar app.jar"]
'''
    with sftp.file('/app/todo-manager/Dockerfile', 'w') as f:
        f.write(dockerfile)

    sftp.close()
    print("  ✓ 文件上传完成")

    # 构建镜像
    print(f"\n5. 构建镜像 {image_name}...")
    out, err = exec_cmd(client, f"cd /app/todo-manager && docker build -t {image_name}:latest .")
    if err and "error" in err.lower():
        print(f"  ✗ 构建失败: {err}")
        return
    print("  ✓ 镜像构建完成")

    # 运行容器
    print(f"\n6. 启动容器...")
    container_name = f"{image_name}-container"
    cmd = f"docker run -d --name {container_name} -p {available_port}:10011 -v /app/todo-manager/data:/app/data --restart unless-stopped {image_name}:latest"
    out, err = exec_cmd(client, cmd)
    if err:
        print(f"  ✗ 启动失败: {err}")
        return
    container_id = out.strip()[:12]
    print(f"  ✓ 容器已启动: {container_id}")

    # 等待服务启动
    print("\n7. 等待服务启动...")
    time.sleep(8)

    # 测试服务
    print("\n8. 测试服务...")

    # 测试注册
    test_cmd = f"curl -s -X POST http://localhost:{available_port}/api/users/register -H 'Content-Type: application/json' -d '{{\"username\":\"testuser\",\"password\":\"123456\"}}'"
    out, err = exec_cmd(client, test_cmd)
    print(f"  注册测试: {out}")

    # 测试登录
    test_cmd = f"curl -s -X POST http://localhost:{available_port}/api/users/login -H 'Content-Type: application/json' -d '{{\"username\":\"testuser\",\"password\":\"123456\"}}'"
    out, err = exec_cmd(client, test_cmd)
    print(f"  登录测试: {out}")

    # 测试不带token访问待办（应该失败）
    test_cmd = f"curl -s http://localhost:{available_port}/api/todos"
    out, err = exec_cmd(client, test_cmd)
    print(f"  无Token测试: {out}")

    print("\n" + "="*60)
    print("部署完成!")
    print(f"  访问地址: http://{SERVER_IP}:{available_port}")
    print(f"  镜像名称: {image_name}")
    print(f"  容器名称: {container_name}")
    print("="*60)

    client.close()

if __name__ == "__main__":
    main()

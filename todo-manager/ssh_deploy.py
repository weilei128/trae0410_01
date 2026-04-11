#!/usr/bin/env python3
import paramiko
import os
import sys

SERVER_IP = "49.235.161.106"
SSH_PORT = 22
USERNAME = "root"
PASSWORD = "Wl1733811"

def ssh_connect():
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(SERVER_IP, port=SSH_PORT, username=USERNAME, password=PASSWORD, timeout=30)
    return client

def check_ports(client):
    """检查端口占用情况"""
    ports = [10011, 10012, 10013]
    for port in ports:
        cmd = f"netstat -tlnp 2>/dev/null | grep ':{port} ' || echo 'FREE'"
        stdin, stdout, stderr = client.exec_command(cmd)
        result = stdout.read().decode().strip()
        if 'FREE' in result or not result:
            print(f"端口 {port} 可用")
            return port
        else:
            print(f"端口 {port} 已被占用: {result}")
    return None

def check_image_name(client, base_name):
    """检查镜像名称是否已存在"""
    cmd = f"docker images --format '{{{{.Repository}}}}' | grep '^{base_name}$'"
    stdin, stdout, stderr = client.exec_command(cmd)
    result = stdout.read().decode().strip()

    if result:
        suffix = 1
        while True:
            new_name = f"{base_name}{suffix}"
            cmd = f"docker images --format '{{{{.Repository}}}}' | grep '^{new_name}$'"
            stdin, stdout, stderr = client.exec_command(cmd)
            result = stdout.read().decode().strip()
            if not result:
                print(f"镜像名称 {base_name} 已存在，使用新名称: {new_name}")
                return new_name
            suffix += 1
    else:
        print(f"使用镜像名称: {base_name}")
        return base_name

def stop_old_containers(client):
    """停止旧容器"""
    cmd = "docker ps -aq --filter 'name=todo-manager'"
    stdin, stdout, stderr = client.exec_command(cmd)
    containers = stdout.read().decode().strip()

    if containers:
        print(f"停止旧容器: {containers}")
        client.exec_command(f"docker stop {containers}")
        client.exec_command(f"docker rm {containers}")

def upload_and_deploy(client, port, image_name):
    """上传文件并部署"""
    sftp = client.open_sftp()

    # 创建目录
    client.exec_command("mkdir -p /app/todo-manager")

    # 上传JAR文件
    local_jar = "target/todo-manager-1.0.0.jar"
    remote_jar = "/app/todo-manager/todo-manager-1.0.0.jar"
    print(f"上传 {local_jar} 到 {remote_jar}")
    sftp.put(local_jar, remote_jar)

    # 创建Dockerfile
    dockerfile_content = '''FROM openjdk:11-jre-slim

WORKDIR /app

RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

COPY todo-manager-1.0.0.jar app.jar

RUN mkdir -p /app/data

EXPOSE 10011

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -jar app.jar"]
'''

    with sftp.file('/app/todo-manager/Dockerfile', 'w') as f:
        f.write(dockerfile_content)

    sftp.close()
    print("文件上传完成")

    # 构建镜像
    print(f"构建镜像 {image_name}...")
    cmd = f"cd /app/todo-manager && docker build -t {image_name}:latest ."
    stdin, stdout, stderr = client.exec_command(cmd)
    print(stdout.read().decode())
    err = stderr.read().decode()
    if err:
        print(f"构建错误: {err}")

    # 运行容器
    container_name = f"{image_name}-container"
    print(f"启动容器 {container_name}...")
    cmd = f"docker run -d --name {container_name} -p {port}:10011 -v /app/todo-manager/data:/app/data --restart unless-stopped {image_name}:latest"
    stdin, stdout, stderr = client.exec_command(cmd)
    result = stdout.read().decode().strip()
    err = stderr.read().decode()
    if err:
        print(f"启动错误: {err}")
    else:
        print(f"容器ID: {result}")

    return container_name

def test_service(client, port):
    """测试服务"""
    import time
    time.sleep(5)

    cmd = f"curl -s -o /dev/null -w '%{{http_code}}' http://localhost:{port} || echo '000'"
    stdin, stdout, stderr = client.exec_command(cmd)
    http_code = stdout.read().decode().strip()

    if http_code in ['200', '404']:
        print(f"服务运行正常 (HTTP {http_code})")
        return True
    else:
        print(f"服务可能未正常启动 (HTTP {http_code})")
        print("查看日志:")
        cmd = "docker logs $(docker ps -q --filter 'name=todo-manager') --tail 30"
        stdin, stdout, stderr = client.exec_command(cmd)
        print(stdout.read().decode())
        return False

def main():
    print("="*50)
    print("开始部署 Todo Manager")
    print("="*50)

    try:
        print("\n1. 连接服务器...")
        client = ssh_connect()
        print("连接成功")

        print("\n2. 检查端口占用...")
        port = check_ports(client)
        if not port:
            print("错误: 所有端口都被占用")
            return

        print(f"\n3. 检查镜像名称...")
        image_name = check_image_name(client, "todo-manager")

        print(f"\n4. 停止旧容器...")
        stop_old_containers(client)

        print(f"\n5. 上传文件并部署...")
        container_name = upload_and_deploy(client, port, image_name)

        print(f"\n6. 测试服务...")
        success = test_service(client, port)

        print("\n" + "="*50)
        if success:
            print("部署成功!")
            print(f"访问地址: http://{SERVER_IP}:{port}")
            print(f"镜像名称: {image_name}")
            print(f"容器名称: {container_name}")
        else:
            print("部署可能存在问题，请检查日志")
        print("="*50)

        client.close()

    except Exception as e:
        print(f"错误: {e}")
        import traceback
        traceback.print_exc()

if __name__ == "__main__":
    main()

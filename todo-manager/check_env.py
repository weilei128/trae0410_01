#!/usr/bin/env python3
import paramiko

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
    return stdout.read().decode().strip(), stderr.read().decode().strip()

def main():
    print("="*60)
    print("服务器环境检查")
    print("="*60)

    try:
        client = ssh_connect()
        print("✓ SSH连接成功")
    except Exception as e:
        print(f"✗ SSH连接失败: {e}")
        return

    # 检查Docker
    print("\n1. 检查Docker...")
    out, err = exec_cmd(client, "docker --version")
    if out:
        print(f"  ✓ Docker已安装: {out}")
    else:
        print(f"  ✗ Docker未安装: {err}")

    # 检查端口占用
    print("\n2. 检查端口占用情况...")
    ports = [10011, 10012, 10013]
    for port in ports:
        out, _ = exec_cmd(client, f"netstat -tlnp 2>/dev/null | grep ':{port} '")
        if out.strip():
            print(f"  ✗ 端口 {port}: 已被占用")
        else:
            print(f"  ✓ 端口 {port}: 可用")

    # 检查现有容器
    print("\n3. 检查现有容器...")
    out, _ = exec_cmd(client, "docker ps -a | grep todo-manager")
    if out:
        print(out)
    else:
        print("  无todo-manager相关容器")

    # 检查现有镜像
    print("\n4. 检查现有镜像...")
    out, _ = exec_cmd(client, "docker images | grep todo-manager")
    if out:
        print(out)
    else:
        print("  无todo-manager相关镜像")

    # 检查应用目录
    print("\n5. 检查应用目录...")
    out, _ = exec_cmd(client, "ls -la /app/todo-manager/ 2>/dev/null || echo '目录不存在'")
    print(out)

    client.close()
    print("\n" + "="*60)
    print("环境检查完成")
    print("="*60)

if __name__ == "__main__":
    main()

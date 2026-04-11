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
    client = ssh_connect()

    print("="*60)
    print("检查部署状态")
    print("="*60)

    # 检查所有容器
    print("\n1. 所有Docker容器:")
    out, _ = exec_cmd(client, "docker ps -a")
    print(out)

    # 检查镜像
    print("\n2. Docker镜像:")
    out, _ = exec_cmd(client, "docker images | grep todo")
    print(out)

    # 检查目录
    print("\n3. 应用目录:")
    out, _ = exec_cmd(client, "ls -la /app/todo-manager/")
    print(out)

    # 检查容器日志
    print("\n4. 容器日志:")
    out, _ = exec_cmd(client, "docker logs $(docker ps -aq --filter 'name=todo-manager') 2>&1 | tail -50")
    print(out)

    client.close()

if __name__ == "__main__":
    main()

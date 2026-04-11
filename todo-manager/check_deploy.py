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

def main():
    client = ssh_connect()

    print("检查容器状态...")
    stdin, stdout, stderr = client.exec_command("docker ps | grep todo-manager")
    print(stdout.read().decode())

    print("\n检查端口监听...")
    stdin, stdout, stderr = client.exec_command("netstat -tlnp | grep 1001")
    print(stdout.read().decode())

    print("\n测试服务...")
    stdin, stdout, stderr = client.exec_command("curl -s http://localhost:10012/api/users/register -X POST -H 'Content-Type: application/json' -d '{\"username\":\"testuser\",\"password\":\"123456\"}'")
    result = stdout.read().decode()
    print(result)

    client.close()

if __name__ == "__main__":
    main()

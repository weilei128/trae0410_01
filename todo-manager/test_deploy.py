#!/usr/bin/env python3
import paramiko
import json

SERVER_IP = "49.235.161.106"
SSH_PORT = 22
USERNAME = "root"
PASSWORD = "Wl1733811"
PORT = 10012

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
    print("部署状态检查")
    print("="*60)

    # 检查容器
    print("\n1. Docker容器状态:")
    out, _ = exec_cmd(client, "docker ps | grep todo-manager")
    if out:
        print(out)
    else:
        print("  没有找到运行中的todo-manager容器")

    # 检查端口
    print("\n2. 端口监听状态:")
    out, _ = exec_cmd(client, "netstat -tlnp | grep 1001")
    print(out if out else "  无")

    # 测试API
    print(f"\n3. API测试 (端口 {PORT}):")

    # 测试注册
    print("\n  a) 用户注册:")
    cmd = f"curl -s -X POST http://localhost:{PORT}/api/users/register -H 'Content-Type: application/json' -d '{{\"username\":\"testuser2\",\"password\":\"123456\"}}'"
    out, _ = exec_cmd(client, cmd)
    print(f"     {out}")

    # 测试登录
    print("\n  b) 用户登录:")
    cmd = f"curl -s -X POST http://localhost:{PORT}/api/users/login -H 'Content-Type: application/json' -d '{{\"username\":\"testuser2\",\"password\":\"123456\"}}'"
    out, _ = exec_cmd(client, cmd)
    print(f"     {out}")

    # 解析token
    token = None
    try:
        resp = json.loads(out)
        if resp.get("code") == 200:
            token = resp.get("data", {}).get("token")
    except:
        pass

    # 测试不带token访问待办
    print("\n  c) 无Token访问待办列表 (应该返回401):")
    cmd = f"curl -s http://localhost:{PORT}/api/todos"
    out, _ = exec_cmd(client, cmd)
    print(f"     {out}")

    # 测试带token访问待办
    if token:
        print("\n  d) 带Token访问待办列表:")
        cmd = f"curl -s http://localhost:{PORT}/api/todos -H 'Authorization: {token}'"
        out, _ = exec_cmd(client, cmd)
        print(f"     {out}")

        # 测试创建待办
        print("\n  e) 创建待办事项:")
        cmd = f"curl -s -X POST http://localhost:{PORT}/api/todos -H 'Content-Type: application/json' -H 'Authorization: {token}' -d '{{\"title\":\"测试待办\",\"content\":\"这是一个测试待办事项\"}}'"
        out, _ = exec_cmd(client, cmd)
        print(f"     {out}")

    print("\n" + "="*60)
    print(f"服务地址: http://{SERVER_IP}:{PORT}")
    print("="*60)

    client.close()

if __name__ == "__main__":
    main()

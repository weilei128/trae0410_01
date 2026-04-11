#!/usr/bin/env python3
import paramiko
import json

SERVER_IP = "49.235.161.106"
SSH_PORT = 22
USERNAME = "root"
PASSWORD = "Wl1733811"
PORT = 10013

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
    print(f"测试端口 {PORT} 上的服务")
    print("="*60)

    client = ssh_connect()

    # 测试注册
    print("\n1. 用户注册测试:")
    cmd = f"curl -s -X POST http://localhost:{PORT}/api/users/register -H 'Content-Type: application/json' -d '{{\"username\":\"testuser\",\"password\":\"123456\"}}'"
    out, _ = exec_cmd(client, cmd)
    print(f"   {out}")

    # 测试登录
    print("\n2. 用户登录测试:")
    cmd = f"curl -s -X POST http://localhost:{PORT}/api/users/login -H 'Content-Type: application/json' -d '{{\"username\":\"testuser\",\"password\":\"123456\"}}'"
    out, _ = exec_cmd(client, cmd)
    print(f"   {out}")

    # 解析token
    token = None
    try:
        resp = json.loads(out)
        if resp.get("code") == 200:
            token = resp.get("data", {}).get("token")
            print(f"   获取到token: {token[:20]}...")
    except Exception as e:
        print(f"   解析失败: {e}")

    # 测试无token访问
    print("\n3. 无Token访问待办列表 (应该返回401):")
    cmd = f"curl -s http://localhost:{PORT}/api/todos"
    out, _ = exec_cmd(client, cmd)
    print(f"   {out}")

    # 测试带token访问
    if token:
        print("\n4. 带Token访问待办列表:")
        cmd = f"curl -s http://localhost:{PORT}/api/todos -H 'Authorization: {token}'"
        out, _ = exec_cmd(client, cmd)
        print(f"   {out}")

        # 测试创建待办
        print("\n5. 创建待办事项:")
        cmd = f"curl -s -X POST http://localhost:{PORT}/api/todos -H 'Content-Type: application/json' -H 'Authorization: {token}' -d '{{\"title\":\"学习SpringBoot\",\"content\":\"完成项目开发\"}}'"
        out, _ = exec_cmd(client, cmd)
        print(f"   {out}")

        # 测试查询列表
        print("\n6. 查询待办列表:")
        cmd = f"curl -s http://localhost:{PORT}/api/todos -H 'Authorization: {token}'"
        out, _ = exec_cmd(client, cmd)
        print(f"   {out}")

    print("\n" + "="*60)
    print(f"测试完成 - 服务地址: http://{SERVER_IP}:{PORT}")
    print("="*60)

    client.close()

if __name__ == "__main__":
    main()

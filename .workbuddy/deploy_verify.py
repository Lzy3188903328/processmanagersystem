import paramiko
import urllib.request

host = "121.41.216.79"
user = "root"
password = "LiZiYe20031212"

def run_cmd(client, cmd, timeout=30):
    stdin, stdout, stderr = client.exec_command(cmd, timeout=timeout, get_pty=True)
    out = ""
    while True:
        line = stdout.readline()
        if not line:
            break
        out += line
    code = stdout.channel.recv_exit_status()
    return code, out

client = paramiko.SSHClient()
client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
client.connect(host, port=22, username=user, password=password, timeout=15)

print("=" * 60)
print("部署状态验证报告")
print("=" * 60)

# 服务状态
for svc in ["nginx", "mysql", "process-manager"]:
    code, out = run_cmd(client, f"systemctl is-active {svc}")
    status = "✅ 运行中" if "active" in out else "❌ 异常"
    print(f"{svc:20s}: {status}")

# 端口监听
code, out = run_cmd(client, "ss -tlnp | grep -E ':80|:8088'")
print(f"\n端口监听:\n{out}")

# 访问测试
code, out = run_cmd(client, "curl -s -o /dev/null -w '%{http_code}' http://localhost/")
print(f"前端访问 (http://localhost/): HTTP {out.strip()}")

code, out = run_cmd(client, "curl -s -w '\\n%{http_code}' http://localhost:8088/api/auth/login 2>&1 | tail -2")
print(f"后端API (http://localhost:8088/api/): {out.strip()}")

# 数据库表数量
code, out = run_cmd(client, "mysql -u root -e 'USE process_manager; SELECT COUNT(*) as tables FROM information_schema.tables WHERE table_schema=\"process_manager\";'")
print(f"\n数据库表数量: {out.strip()}")

# 初始用户
code, out = run_cmd(client, "mysql -u root -e 'USE process_manager; SELECT username, real_name, role FROM sys_user LIMIT 5;'")
print(f"\n初始用户:\n{out}")

client.close()

print("=" * 60)
print(f"🌐 访问地址: http://121.41.216.79")
print(f"📦 API地址: http://121.41.216.79/api/")
print(f"🔑 管理员账号: admin / admin123")
print("=" * 60)

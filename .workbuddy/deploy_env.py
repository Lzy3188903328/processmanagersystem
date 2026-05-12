import paramiko
import time
import sys

host = "121.41.216.79"
user = "root"
password = "LiZiYe20031212"

def run_cmd(client, cmd, timeout=120, show_output=True):
    print(f"\n>>> {cmd[:80]}...")
    stdin, stdout, stderr = client.exec_command(cmd, timeout=timeout, get_pty=True)
    output = ""
    while True:
        line = stdout.readline()
        if not line:
            break
        output += line
        if show_output:
            print(line, end="")
    err = stderr.read().decode() if stderr.readable() else ""
    exit_code = stdout.channel.recv_exit_status()
    if err and show_output:
        print("STDERR:", err[:500])
    return exit_code, output, err

client = paramiko.SSHClient()
client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
client.connect(host, port=22, username=user, password=password, timeout=15)

print("=" * 60)
print("步骤1: 更新系统包")
print("=" * 60)
run_cmd(client, "apt-get update -y", timeout=180)

print("=" * 60)
print("步骤2: 安装 Java 21")
print("=" * 60)
code, out, _ = run_cmd(client, "java -version 2>&1 | head -1")
if "21" in out or "21" in _:
    print("Java 21 已安装，跳过")
else:
    run_cmd(client, "apt-get install -y openjdk-21-jdk", timeout=300)

print("=" * 60)
print("步骤3: 安装 Nginx")
print("=" * 60)
code, out, _ = run_cmd(client, "nginx -v 2>&1")
if "nginx" in out or "nginx" in _:
    print("Nginx 已安装，跳过")
else:
    run_cmd(client, "apt-get install -y nginx", timeout=180)

print("=" * 60)
print("步骤4: 安装 MySQL 8.0")
print("=" * 60)
code, out, _ = run_cmd(client, "mysql --version 2>&1")
if "mysql" in out.lower():
    print("MySQL 已安装，跳过")
else:
    run_cmd(client, "apt-get install -y mysql-server", timeout=300)
    run_cmd(client, "systemctl start mysql")
    run_cmd(client, "systemctl enable mysql")

print("=" * 60)
print("步骤5: 验证安装")
print("=" * 60)
run_cmd(client, "java -version 2>&1")
run_cmd(client, "nginx -v 2>&1")
run_cmd(client, "mysql --version")
run_cmd(client, "systemctl is-active mysql")

client.close()
print("\n环境安装完成！")

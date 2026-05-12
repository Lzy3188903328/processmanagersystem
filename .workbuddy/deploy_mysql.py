import paramiko
import time

host = "121.41.216.79"
user = "root"
password = "LiZiYe20031212"

def run_cmd(client, cmd, timeout=300):
    print(f"\n>>> {cmd[:100]}")
    stdin, stdout, stderr = client.exec_command(cmd, timeout=timeout, get_pty=True)
    out = ""
    while True:
        line = stdout.readline()
        if not line:
            break
        out += line
        print(line, end="")
    code = stdout.channel.recv_exit_status()
    print(f"[exit: {code}]")
    return code, out

client = paramiko.SSHClient()
client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
client.connect(host, port=22, username=user, password=password, timeout=15)

print("=== 等待 apt 锁释放 ===")
for i in range(30):
    code, out = run_cmd(client, "fuser /var/lib/dpkg/lock-frontend 2>/dev/null && echo LOCKED || echo FREE", timeout=10)
    if "FREE" in out:
        print("apt 锁已释放！")
        break
    print(f"等待中... ({i+1}/30)")
    time.sleep(5)

print("=== 安装 MySQL ===")
run_cmd(client, "DEBIAN_FRONTEND=noninteractive apt-get install -y mysql-server", timeout=600)
run_cmd(client, "systemctl enable mysql && systemctl start mysql")
run_cmd(client, "mysql --version")
code, out = run_cmd(client, "systemctl is-active mysql")
if "active" in out:
    print("MySQL 运行正常！")

print("=== 配置数据库 ===")
sql = """CREATE DATABASE IF NOT EXISTS process_manager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'pmuser'@'localhost' IDENTIFIED BY 'PmPass2024!';
GRANT ALL PRIVILEGES ON process_manager.* TO 'pmuser'@'localhost';
FLUSH PRIVILEGES;"""

run_cmd(client, f'mysql -u root -e "{sql}"')
run_cmd(client, 'mysql -u root -e "SHOW DATABASES;"')

client.close()
print("\nMySQL 配置完成！")

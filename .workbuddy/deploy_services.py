import paramiko
import sys

host = "121.41.216.79"
user = "root"
password = "LiZiYe20031212"

def run_cmd(client, cmd, timeout=180):
    print(f"\n>>> {cmd[:80]}")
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

print("=== 安装 Nginx ===")
run_cmd(client, "apt-get install -y nginx", timeout=180)
run_cmd(client, "systemctl enable nginx && systemctl start nginx")
run_cmd(client, "nginx -v 2>&1")

print("=== 安装 MySQL ===")
run_cmd(client, "DEBIAN_FRONTEND=noninteractive apt-get install -y mysql-server", timeout=300)
run_cmd(client, "systemctl enable mysql && systemctl start mysql")
run_cmd(client, "mysql --version")
run_cmd(client, "systemctl is-active mysql")

print("=== 创建部署目录 ===")
run_cmd(client, "mkdir -p /opt/process_manager/upload")
run_cmd(client, "mkdir -p /var/www/process_manager")

print("=== 配置 MySQL 数据库 ===")
run_cmd(client, """mysql -u root -e "
CREATE DATABASE IF NOT EXISTS process_manager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'pmuser'@'localhost' IDENTIFIED BY 'PmPass2024!';
GRANT ALL PRIVILEGES ON process_manager.* TO 'pmuser'@'localhost';
FLUSH PRIVILEGES;
" """)
run_cmd(client, "mysql -u root -e \"SHOW DATABASES;\"")

client.close()
print("\n基础环境配置完成！")

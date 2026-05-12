import paramiko
import os
import tarfile
import io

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

print("=== 安装 Maven ===")
code, out = run_cmd(client, "mvn -version 2>&1 | head -1")
if code != 0 or "Maven" not in out:
    run_cmd(client, "apt-get install -y maven", timeout=300)
    run_cmd(client, "mvn -version")

print("=== 检查 Maven 可用 ===")
run_cmd(client, "mvn -version")
run_cmd(client, "java -version 2>&1")

client.close()
print("Maven 准备完成！")

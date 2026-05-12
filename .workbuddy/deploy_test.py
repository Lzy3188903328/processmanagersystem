import paramiko
import sys

host = "121.41.216.79"
user = "root"
password = "LiZiYe20031212"

client = paramiko.SSHClient()
client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
try:
    client.connect(host, port=22, username=user, password=password, timeout=15)
    stdin, stdout, stderr = client.exec_command("uname -a && lsb_release -a 2>/dev/null && free -h && df -h /")
    print(stdout.read().decode())
    err = stderr.read().decode()
    if err:
        print("STDERR:", err)
    client.close()
    print("CONNECTION_OK")
except Exception as e:
    print(f"CONNECTION_FAILED: {e}")
    sys.exit(1)

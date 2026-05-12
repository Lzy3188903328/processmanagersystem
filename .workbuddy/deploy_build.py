import paramiko
import os
import tarfile
import io
import time

host = "121.41.216.79"
user = "root"
password = "LiZiYe20031212"

def run_cmd(client, cmd, timeout=600):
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

def upload_dir_as_tar(sftp, local_dir, remote_tar_path, exclude_dirs=None):
    """打包本地目录并上传为tar文件"""
    if exclude_dirs is None:
        exclude_dirs = []
    
    buf = io.BytesIO()
    with tarfile.open(fileobj=buf, mode='w:gz') as tar:
        for root, dirs, files in os.walk(local_dir):
            # 排除指定目录
            dirs[:] = [d for d in dirs if d not in exclude_dirs]
            for file in files:
                full_path = os.path.join(root, file)
                arcname = os.path.relpath(full_path, os.path.dirname(local_dir))
                tar.add(full_path, arcname=arcname)
    
    buf.seek(0)
    size = buf.getbuffer().nbytes
    print(f"  打包大小: {size/1024/1024:.1f} MB")
    
    sftp.putfo(buf, remote_tar_path)
    print(f"  上传完成: {remote_tar_path}")

client = paramiko.SSHClient()
client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
client.connect(host, port=22, username=user, password=password, timeout=15)
sftp = client.open_sftp()

print("=== 上传后端源码 ===")
run_cmd(client, "mkdir -p /opt/build/process_manager")
upload_dir_as_tar(
    sftp,
    "D:/processmanagersystem/process_manager",
    "/opt/build/process_manager_src.tar.gz",
    exclude_dirs=["target", ".mvn", ".git"]
)
run_cmd(client, "cd /opt/build && tar -xzf process_manager_src.tar.gz")
run_cmd(client, "ls /opt/build/process_manager/")

print("=== 在服务器上编译后端（使用 Spring Boot 3.5 需要配置 Maven 下载依赖）===")
# 先修改 pom.xml 确保 Spring Boot 版本兼容
run_cmd(client, "cat /opt/build/process_manager/pom.xml | grep '<version>' | head -3")

# 配置 Maven 使用阿里云镜像加速
run_cmd(client, """mkdir -p ~/.m2 && cat > ~/.m2/settings.xml << 'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 http://maven.apache.org/xsd/settings-1.0.0.xsd">
  <mirrors>
    <mirror>
      <id>aliyun</id>
      <mirrorOf>central</mirrorOf>
      <name>Aliyun Maven Mirror</name>
      <url>https://maven.aliyun.com/repository/public</url>
    </mirror>
  </mirrors>
</settings>
EOF
echo "Maven settings configured" """)

print("=== 开始 Maven 编译（首次需下载依赖，约需10-20分钟）===")
run_cmd(client, "cd /opt/build/process_manager && mvn clean package -DskipTests 2>&1", timeout=1800)

print("=== 检查编译结果 ===")
code, out = run_cmd(client, "ls /opt/build/process_manager/target/*.jar 2>/dev/null")
if code == 0 and ".jar" in out:
    print("✅ 编译成功！")
    run_cmd(client, "cp /opt/build/process_manager/target/*.jar /opt/process_manager/app.jar")
else:
    print("❌ 编译失败，查看错误...")
    run_cmd(client, "cd /opt/build/process_manager && mvn clean package -DskipTests 2>&1 | tail -30", timeout=1800)

sftp.close()
client.close()

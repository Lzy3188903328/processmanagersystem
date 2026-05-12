import paramiko
import os
import tarfile
import io

host = "121.41.216.79"
user = "root"
password = "LiZiYe20031212"

def run_cmd(client, cmd, timeout=120):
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

def upload_dir_as_tar(sftp, local_dir, remote_tar_path):
    buf = io.BytesIO()
    with tarfile.open(fileobj=buf, mode='w:gz') as tar:
        for root, dirs, files in os.walk(local_dir):
            for file in files:
                full_path = os.path.join(root, file)
                arcname = os.path.relpath(full_path, local_dir)
                tar.add(full_path, arcname=arcname)
    buf.seek(0)
    size = buf.getbuffer().nbytes
    print(f"  打包大小: {size/1024/1024:.1f} MB")
    sftp.putfo(buf, remote_tar_path)
    print(f"  上传完成: {remote_tar_path}")

def upload_file(sftp, local_path, remote_path):
    sftp.put(local_path, remote_path)
    print(f"  上传: {local_path} -> {remote_path}")

client = paramiko.SSHClient()
client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
client.connect(host, port=22, username=user, password=password, timeout=15)
sftp = client.open_sftp()

# === 1. 上传前端构建产物 ===
print("=== 上传前端文件 ===")
upload_dir_as_tar(
    sftp,
    "D:/processmanagersystem/process_manager_view/dist",
    "/tmp/frontend_dist.tar.gz"
)
run_cmd(client, "rm -rf /var/www/process_manager/* && cd /tmp && tar -xzf frontend_dist.tar.gz -C /var/www/process_manager/")
run_cmd(client, "ls /var/www/process_manager/")

# === 2. 导入数据库 SQL ===
print("=== 导入数据库 ===")
sql_files = [
    "D:/processmanagersystem/process_manager/src/main/resources/schema.sql",
    "D:/processmanagersystem/process_manager/src/main/resources/migration_add_directory.sql",
    "D:/processmanagersystem/process_manager/src/main/resources/migration_add_file_preview.sql",
    "D:/processmanagersystem/process_manager/src/main/resources/migration_add_file_share.sql",
    "D:/processmanagersystem/process_manager/src/main/resources/migration_add_avatar.sql",
]
for sql_file in sql_files:
    if os.path.exists(sql_file):
        remote_path = f"/tmp/{os.path.basename(sql_file)}"
        upload_file(sftp, sql_file, remote_path)
        run_cmd(client, f"mysql -u root process_manager < {remote_path} 2>&1 || mysql -u root < {remote_path} 2>&1")
    else:
        print(f"  跳过不存在的文件: {sql_file}")

run_cmd(client, "mysql -u root -e \"USE process_manager; SHOW TABLES;\"")

# === 3. 创建后端环境变量配置 ===
print("=== 配置后端应用 ===")
run_cmd(client, """cat > /opt/process_manager/app.env << 'EOF'
DB_URL=jdbc:mysql://localhost:3306/process_manager?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
DB_USERNAME=pmuser
DB_PASSWORD=PmPass2024!
JWT_SECRET=ProcessManagerSecretKey2024GhqlWorkflowSystemJwtTokenSigningKey
JWT_EXPIRATION=86400000
FILE_UPLOAD_PATH=/opt/process_manager/upload/
EOF
echo "env file created" """)

# 修改 application.yml 中的文件上传路径
run_cmd(client, """cat > /opt/process_manager/application.yml << 'EOF'
server:
  port: 8088

spring:
  datasource:
    url: ${DB_URL:jdbc:mysql://localhost:3306/process_manager?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true}
    username: ${DB_USERNAME:pmuser}
    password: ${DB_PASSWORD:PmPass2024!}
    driver-class-name: com.mysql.cj.jdbc.Driver
  servlet:
    multipart:
      max-file-size: 100MB
      max-request-size: 100MB
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: Asia/Shanghai

mybatis-plus:
  mapper-locations: classpath:mapper/*.xml
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

jwt:
  secret: ${JWT_SECRET:ProcessManagerSecretKey2024GhqlWorkflowSystemJwtTokenSigningKey}
  expiration: ${JWT_EXPIRATION:86400000}

file:
  upload-path: /opt/process_manager/upload/
EOF
echo "application.yml created" """)

# === 4. 配置 systemd 服务 ===
print("=== 配置 systemd 服务 ===")
run_cmd(client, """cat > /etc/systemd/system/process-manager.service << 'EOF'
[Unit]
Description=Process Manager Spring Boot Application
After=network.target mysql.service
Wants=mysql.service

[Service]
Type=simple
User=root
WorkingDirectory=/opt/process_manager
EnvironmentFile=/opt/process_manager/app.env
ExecStart=/usr/bin/java -jar /opt/process_manager/app.jar --spring.config.location=file:/opt/process_manager/application.yml
StandardOutput=append:/opt/process_manager/logs/app.log
StandardError=append:/opt/process_manager/logs/app.log
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF
echo "systemd service created" """)

run_cmd(client, "mkdir -p /opt/process_manager/logs")
run_cmd(client, "systemctl daemon-reload")
run_cmd(client, "systemctl enable process-manager")
run_cmd(client, "systemctl start process-manager")

import time
print("等待应用启动...")
time.sleep(15)

run_cmd(client, "systemctl is-active process-manager")
run_cmd(client, "tail -30 /opt/process_manager/logs/app.log 2>/dev/null")

# === 5. 配置 Nginx ===
print("=== 配置 Nginx ===")
run_cmd(client, """cat > /etc/nginx/sites-available/process-manager << 'EOF'
server {
    listen 80;
    server_name _;
    
    # 前端静态文件
    root /var/www/process_manager;
    index index.html;
    
    # 上传文件访问
    location /upload/ {
        proxy_pass http://127.0.0.1:8088/upload/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
    
    # API 代理到后端
    location /api/ {
        proxy_pass http://127.0.0.1:8088/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_connect_timeout 60s;
        proxy_read_timeout 300s;
        proxy_send_timeout 300s;
        client_max_body_size 100m;
    }
    
    # Vue Router history 模式支持
    location / {
        try_files $uri $uri/ /index.html;
    }
    
    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        expires 7d;
        add_header Cache-Control "public, immutable";
    }
}
EOF
echo "nginx config created" """)

run_cmd(client, "ln -sf /etc/nginx/sites-available/process-manager /etc/nginx/sites-enabled/")
run_cmd(client, "rm -f /etc/nginx/sites-enabled/default")
run_cmd(client, "nginx -t")
run_cmd(client, "systemctl restart nginx")
run_cmd(client, "systemctl is-active nginx")

# === 6. 配置防火墙（开放80和8088端口）===
print("=== 检查防火墙 ===")
run_cmd(client, "ufw allow 80/tcp 2>/dev/null && ufw allow 8088/tcp 2>/dev/null && echo 'firewall updated' || echo 'ufw not configured'")

# 最终检查
print("=== 最终状态检查 ===")
run_cmd(client, "systemctl is-active nginx && echo 'Nginx: OK'")
run_cmd(client, "systemctl is-active mysql && echo 'MySQL: OK'")
run_cmd(client, "systemctl is-active process-manager && echo 'Backend: OK'")
run_cmd(client, "curl -s http://localhost:8088/api/auth/test 2>/dev/null || curl -s http://localhost/ | head -5")

sftp.close()
client.close()
print("\n部署完成！")

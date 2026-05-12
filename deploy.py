#!/usr/bin/env python3
"""
一键部署脚本 - 企业部门流程与文件管理系统
用法：
  python deploy.py              # 部署前端+后端（默认）
  python deploy.py --frontend   # 仅部署前端
  python deploy.py --backend    # 仅部署后端
  python deploy.py --db         # 同时导入数据库变更
  python deploy.py --skip-build # 跳过本地前端构建，直接上传已有dist
"""

import paramiko
import os
import sys
import tarfile
import io
import time
import subprocess

# ============ 配置 ============
HOST = "121.41.216.79"
USER = "root"
PASSWORD = "LiZiYe20031212"

LOCAL_BACKEND_DIR = "D:/processmanagersystem/process_manager"
LOCAL_FRONTEND_DIR = "D:/processmanagersystem/process_manager_view"

REMOTE_APP_DIR = "/opt/process_manager"
REMOTE_BUILD_DIR = "/opt/build/process_manager"
REMOTE_FRONTEND_DIR = "/var/www/process_manager"
REMOTE_JAR = "/opt/process_manager/app.jar"

# SQL 文件列表（按顺序导入）
SQL_FILES = [
    "src/main/resources/schema.sql",
    "src/main/resources/migration_add_directory.sql",
    "src/main/resources/migration_add_file_preview.sql",
    "src/main/resources/migration_add_file_share.sql",
    "src/main/resources/migration_add_avatar.sql",
]


# ============ 工具函数 ============
class Color:
    GREEN = "\033[92m"
    RED = "\033[91m"
    YELLOW = "\033[93m"
    CYAN = "\033[96m"
    BOLD = "\033[1m"
    END = "\033[0m"


def log_ok(msg):
    print(f"{Color.GREEN}  [OK]{Color.END} {msg}")


def log_fail(msg):
    print(f"{Color.RED}  [FAIL]{Color.END} {msg}")


def log_step(msg):
    print(f"\n{Color.CYAN}{Color.BOLD}==> {msg}{Color.END}")


def log_info(msg):
    print(f"  {msg}")


def run_cmd(client, cmd, timeout=600):
    """在远程服务器执行命令，实时输出"""
    print(f"  >>> {cmd[:120]}{'...' if len(cmd) > 120 else ''}")
    stdin, stdout, stderr = client.exec_command(cmd, timeout=timeout, get_pty=True)
    out = ""
    while True:
        line = stdout.readline()
        if not line:
            break
        out += line
    code = stdout.channel.recv_exit_status()
    return code, out


def run_cmd_silent(client, cmd, timeout=600):
    """静默执行命令，不打印"""
    stdin, stdout, stderr = client.exec_command(cmd, timeout=timeout)
    out = stdout.read().decode().strip()
    err = stderr.read().decode().strip()
    code = stdout.channel.recv_exit_status()
    return code, out, err


def upload_dir_as_tar(sftp, local_dir, remote_tar_path, exclude_dirs=None, flat=False):
    """打包本地目录并上传
    flat=True 时，打包内容不带外层目录名（适合前端 dist）
    """
    if exclude_dirs is None:
        exclude_dirs = []
    buf = io.BytesIO()
    with tarfile.open(fileobj=buf, mode='w:gz') as tar:
        for root, dirs, files in os.walk(local_dir):
            dirs[:] = [d for d in dirs if d not in exclude_dirs]
            for file in files:
                full_path = os.path.join(root, file)
                if flat:
                    # 直接以 local_dir 内部相对路径为 arcname
                    arcname = os.path.relpath(full_path, local_dir)
                else:
                    arcname = os.path.relpath(full_path, os.path.dirname(local_dir))
                tar.add(full_path, arcname=arcname)
    buf.seek(0)
    size = buf.getbuffer().nbytes
    print(f"  打包大小: {size/1024/1024:.1f} MB")
    sftp.putfo(buf, remote_tar_path)
    print(f"  上传完成: {remote_tar_path}")


def build_frontend():
    """本地构建前端"""
    log_step("构建前端 (npm run build)")
    dist_dir = os.path.join(LOCAL_FRONTEND_DIR, "dist")
    if not os.path.exists(os.path.join(LOCAL_FRONTEND_DIR, "node_modules")):
        log_info("安装前端依赖...")
        result = subprocess.run(
            ["npm", "install"],
            cwd=LOCAL_FRONTEND_DIR,
            shell=True,
            capture_output=True,
            text=True,
        )
        if result.returncode != 0:
            log_fail(f"npm install 失败: {result.stderr[:200]}")
            return False
        log_ok("依赖安装完成")

    log_info("执行 vite build...")
    result = subprocess.run(
        ["npm", "run", "build"],
        cwd=LOCAL_FRONTEND_DIR,
        shell=True,
        capture_output=True,
        text=True,
    )
    if result.returncode != 0:
        log_fail(f"前端构建失败: {result.stderr[:300]}")
        return False

    if os.path.exists(dist_dir):
        log_ok(f"前端构建成功: {dist_dir}")
        return True
    else:
        log_fail("前端构建后未找到 dist 目录")
        return False


def deploy_frontend(client, sftp):
    """部署前端到服务器"""
    log_step("部署前端到服务器")
    dist_dir = os.path.join(LOCAL_FRONTEND_DIR, "dist")
    if not os.path.exists(dist_dir):
        log_fail(f"前端 dist 目录不存在: {dist_dir}")
        return False

    upload_dir_as_tar(
        sftp, dist_dir, "/tmp/frontend_dist.tar.gz", flat=True
    )
    code, _ = run_cmd(client, "rm -rf /var/www/process_manager/* && cd /tmp && tar -xzf frontend_dist.tar.gz -C /var/www/process_manager/")
    if code != 0:
        log_fail("解压前端文件失败")
        return False
    log_ok("前端文件已更新")
    return True


def deploy_backend(client, sftp):
    """部署后端：上传源码 → 服务器编译 → 替换 JAR → 重启"""
    log_step("部署后端到服务器")

    # 1. 上传源码
    log_info("上传后端源码...")
    code, _ = run_cmd(client, f"mkdir -p {REMOTE_BUILD_DIR}")
    upload_dir_as_tar(
        sftp,
        LOCAL_BACKEND_DIR,
        "/tmp/backend_src.tar.gz",
        exclude_dirs=["target", ".mvn", ".git", "node_modules"],
    )
    code, _ = run_cmd(client, f"rm -rf {REMOTE_BUILD_DIR}/* && cd /opt/build && tar -xzf /tmp/backend_src.tar.gz")
    if code != 0:
        log_fail("解压后端源码失败")
        return False
    log_ok("源码上传完成")

    # 2. 确保 Maven 阿里云镜像配置
    log_info("配置 Maven 镜像...")
    run_cmd(client, """mkdir -p ~/.m2 && cat > ~/.m2/settings.xml << 'MAVENEOF'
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
MAVENEOF
echo "Maven settings OK" """)

    # 3. 服务器端编译
    log_info("服务器端编译（首次需下载依赖，后续约1-3分钟）...")
    code, out = run_cmd(client, f"cd {REMOTE_BUILD_DIR} && mvn clean package -DskipTests 2>&1", timeout=1800)
    if code != 0:
        log_fail("Maven 编译失败")
        # 打印最后30行错误
        run_cmd(client, f"cd {REMOTE_BUILD_DIR} && mvn clean package -DskipTests 2>&1 | tail -30", timeout=1800)
        return False
    log_ok("编译成功")

    # 4. 替换 JAR
    log_info("替换应用 JAR...")
    code, out, _ = run_cmd_silent(client, f"ls {REMOTE_BUILD_DIR}/target/*.jar 2>/dev/null")
    if code != 0 or ".jar" not in out:
        log_fail("未找到编译产物 JAR 文件")
        return False

    code, _ = run_cmd(client, f"cp {REMOTE_BUILD_DIR}/target/*.jar {REMOTE_JAR}")
    if code != 0:
        log_fail("复制 JAR 失败")
        return False
    log_ok("JAR 已替换")

    # 5. 重启后端服务
    log_info("重启后端服务...")
    code, _ = run_cmd(client, "systemctl restart process-manager")
    if code != 0:
        log_fail("重启服务失败")
        return False

    # 等待启动（Spring Boot 启动较慢，最多等60秒）
    log_info("等待应用启动（最多60秒）...")
    for i in range(12):
        time.sleep(5)
        code, out, _ = run_cmd_silent(client, "systemctl is-active process-manager")
        if out == "active":
            # 服务 active 但不一定完全启动，再检查端口
            code2, out2, _ = run_cmd_silent(client, "ss -tlnp | grep ':8088'")
            if ":8088" in out2:
                log_ok("后端服务已启动（端口 8088 就绪）")
                return True
            else:
                log_info(f"  服务 active，等待端口就绪... ({(i+1)*5}s)")
        else:
            log_info(f"  等待中... ({(i+1)*5}s)")

    log_fail("后端服务启动超时")
    code, out, _ = run_cmd_silent(client, "tail -20 /opt/process_manager/logs/app.log")
    log_info(f"最近日志:\n{out}")
    return False


def deploy_database(client, sftp):
    """导入数据库变更"""
    log_step("导入数据库变更")
    for sql_rel in SQL_FILES:
        local_path = os.path.join(LOCAL_BACKEND_DIR, sql_rel)
        if not os.path.exists(local_path):
            log_info(f"  跳过不存在的文件: {sql_rel}")
            continue
        remote_path = f"/tmp/{os.path.basename(sql_rel)}"
        sftp.put(local_path, remote_path)
        log_info(f"  导入: {os.path.basename(sql_rel)}")
        code, _, err = run_cmd_silent(client, f"mysql -u root process_manager < {remote_path} 2>&1")
        if code != 0 and "duplicate" not in err.lower() and "already exists" not in err.lower():
            log_info(f"  警告: {err[:100]}")
        else:
            log_ok(f"  {os.path.basename(sql_rel)} 导入完成")
    return True


def verify(client):
    """验证部署状态"""
    log_step("验证部署状态")

    # 检查各服务
    for svc in ["nginx", "mysql", "process-manager"]:
        code, out, _ = run_cmd_silent(client, f"systemctl is-active {svc}")
        if out == "active":
            log_ok(f"{svc}: active")
        else:
            log_fail(f"{svc}: {out}")

    # 检查端口
    code, out, _ = run_cmd_silent(client, "ss -tlnp | grep -E ':80 |:8088 '")
    port_80 = ":80 " in out
    port_8088 = ":8088 " in out
    if port_80 and port_8088:
        log_ok("端口 80 和 8088 均在监听")
    elif port_80:
        log_info("端口 80 在监听，8088 未就绪（后端可能仍在启动）")
    elif port_8088:
        log_info("端口 8088 在监听，80 未就绪（Nginx 可能异常）")
    else:
        log_fail(f"端口异常: {out}")

    # 本地访问测试
    code, out, _ = run_cmd_silent(client, "curl -s -o /dev/null -w '%{http_code}' http://127.0.0.1/")
    if out in ["200", "304"]:
        log_ok(f"前端访问: HTTP {out}")
    else:
        # 403 可能是 index.html 权限问题
        log_info(f"前端访问: HTTP {out}（若首次部署请检查 Nginx 配置）")

    code, out, _ = run_cmd_silent(client, "curl -s -o /dev/null -w '%{http_code}' http://127.0.0.1:8088/api/")
    if out in ["200", "401", "403", "404"]:
        log_ok(f"后端 API: HTTP {out}")
    elif out == "000":
        log_info("后端 API: 尚未就绪，可能仍在启动中")
    else:
        log_fail(f"后端 API 异常: HTTP {out}")

    print(f"\n{Color.GREEN}{Color.BOLD}部署完成！访问地址: http://121.41.216.79{Color.END}")


# ============ 主流程 ============
def main():
    # 解析参数
    args = sys.argv[1:]
    frontend_only = "--frontend" in args
    backend_only = "--backend" in args
    with_db = "--db" in args
    skip_build = "--skip-build" in args

    # 默认：前端+后端
    do_frontend = not backend_only
    do_backend = not frontend_only

    print(f"\n{Color.BOLD}{'='*50}")
    print(f"  一键部署 - 企业部门流程与文件管理系统")
    print(f"{'='*50}{Color.END}")
    print(f"  目标服务器: {HOST}")
    print(f"  部署前端: {'是' if do_frontend else '否'}")
    print(f"  部署后端: {'是' if do_backend else '否'}")
    print(f"  导入数据库: {'是' if with_db else '否'}")
    print(f"  跳过前端构建: {'是' if skip_build else '否'}")
    print()

    # 1. 本地前端构建
    if do_frontend and not skip_build:
        if not build_frontend():
            log_fail("前端构建失败，终止部署")
            sys.exit(1)

    # 2. 连接服务器
    log_step("连接服务器")
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    try:
        client.connect(HOST, port=22, username=USER, password=PASSWORD, timeout=15)
        sftp = client.open_sftp()
        log_ok(f"已连接 {HOST}")
    except Exception as e:
        log_fail(f"SSH 连接失败: {e}")
        sys.exit(1)

    # 3. 部署前端
    if do_frontend:
        if not deploy_frontend(client, sftp):
            log_fail("前端部署失败")

    # 4. 部署后端
    if do_backend:
        if not deploy_backend(client, sftp):
            log_fail("后端部署失败")

    # 5. 导入数据库
    if with_db:
        if not deploy_database(client, sftp):
            log_fail("数据库导入失败")

    # 6. 重启 Nginx（前端更新后）
    if do_frontend:
        log_info("重载 Nginx...")
        run_cmd_silent(client, "systemctl reload nginx")
        log_ok("Nginx 已重载")

    # 7. 验证
    verify(client)

    sftp.close()
    client.close()


if __name__ == "__main__":
    main()

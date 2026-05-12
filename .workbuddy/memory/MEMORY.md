# MEMORY.md - 长期记忆

## 项目信息

### 企业部门流程与文件管理系统
- **项目路径（本地）**：D:/processmanagersystem/process_manager/（后端），D:/processmanagersystem/process_manager_view/（前端）
- **技术栈**：Spring Boot 3.5 + Java 21 + MyBatis-Plus / Vue3 + Vite + Element Plus
- **后端端口**：8088
- **数据库**：MySQL，库名 process_manager

### 生产服务器（阿里云 ECS 华东1-杭州）
- **公网IP**：121.41.216.79
- **系统**：Ubuntu 22.04 LTS，2核 2GiB
- **部署时间**：2026-05-11

#### 服务器关键路径
| 内容 | 路径 |
|------|------|
| 后端 JAR | /opt/process_manager/app.jar |
| 应用日志 | /opt/process_manager/logs/app.log |
| 上传文件 | /opt/process_manager/upload/ |
| 前端静态 | /var/www/process_manager/ |
| Nginx 配置 | /etc/nginx/sites-available/process-manager |
| systemd 服务 | /etc/systemd/system/process-manager.service |

#### 访问信息
- 前端：http://121.41.216.79
- API：http://121.41.216.79/api/
- 管理员：admin / admin123
- MySQL 用户：pmuser / PmPass2024!

## 用户偏好
- 偏好中文交流，结构化步骤说明
- 功能开发偏好增量迭代
- 报告 bug 时直接粘贴控制台日志
- 先完成具体任务，再补充理论解释

## 历史工作
- 使用 Pikachu 靶场完成代理与暴力破解测试，撰写漏洞扫描报告
- 开发企业部门流程与文件管理系统，集成在线预览（图片/PDF/文本）
- 2026-05-11：完成应用部署到阿里云 ECS（121.41.216.79）

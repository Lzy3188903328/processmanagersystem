# 企业部门流程与文件流转管理系统

## 项目简介

企业内部不同部门之间进行文件上传、文件管理、文件发送、文件接收、文件归档和权限查看的管理系统。

## 技术栈

### 后端
- Java 21 + Spring Boot 3.x
- Spring Security + JWT
- MyBatis Plus + MySQL
- Lombok

### 前端
- Vue 3 + Vite
- Vue Router + Pinia
- Element Plus + Axios

## 启动步骤

### 1. 创建数据库

执行 `process_manager/src/main/resources/schema.sql` 文件创建数据库和表，并初始化10个部门数据和老板账号。

### 2. 修改数据库配置

编辑 `process_manager/src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/process_manager?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_password
```

### 3. 启动后端

```bash
cd process_manager
mvn spring-boot:run
```

后端运行在 http://localhost:8088

### 4. 安装前端依赖并启动

```bash
cd process_manager_view
npm install
npm run dev
```

前端运行在 http://localhost:5173

### 5. 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 老板(BOSS) |

注册新账号默认为普通员工(EMPLOYEE)角色。

## 系统角色

- **老板(BOSS)**: 查看所有部门、所有员工、所有文件、所有流转记录
- **部门经理(MANAGER)**: 查看本部门文件/员工，发送/接收文件
- **普通员工(EMPLOYEE)**: 查看本部门文件，发送/接收文件

## 核心功能

1. 用户登录/注册
2. 部门工作区文件管理（上传/下载/归档/删除）
3. 文件发送到其他部门指定员工
4. 文件接收/拒收
5. 老板文件流转监控
6. 用户/部门管理（老板权限）
7. 基于角色的动态菜单显示
8. JWT认证鉴权

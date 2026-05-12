-- 创建数据库
CREATE DATABASE IF NOT EXISTS process_manager DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE process_manager;

-- 部门表
CREATE TABLE IF NOT EXISTS sys_department (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '部门ID',
    department_name VARCHAR(100) NOT NULL COMMENT '部门名称',
    department_code VARCHAR(50) NOT NULL UNIQUE COMMENT '部门编码',
    description VARCHAR(255) COMMENT '部门描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '加密密码',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role VARCHAR(20) NOT NULL DEFAULT 'EMPLOYEE' COMMENT '角色：BOSS/MANAGER/EMPLOYEE',
    department_id BIGINT COMMENT '所属部门ID',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用，0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 文件目录表
CREATE TABLE IF NOT EXISTS file_directory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '目录ID',
    directory_name VARCHAR(100) NOT NULL COMMENT '目录名称',
    parent_id BIGINT COMMENT '父目录ID，NULL表示根目录',
    department_id BIGINT NOT NULL COMMENT '所属部门ID',
    creator_id BIGINT COMMENT '创建人ID',
    creator_name VARCHAR(50) COMMENT '创建人姓名',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件目录表';

-- 文件表
CREATE TABLE IF NOT EXISTS file_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文件ID',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    storage_name VARCHAR(255) NOT NULL COMMENT '存储文件名',
    file_size BIGINT NOT NULL COMMENT '文件大小(字节)',
    file_type VARCHAR(100) COMMENT '文件类型',
    file_path VARCHAR(500) NOT NULL COMMENT '文件存储路径',
    department_id BIGINT NOT NULL COMMENT '所属部门ID',
    directory_id BIGINT COMMENT '所属目录ID',
    uploader_id BIGINT NOT NULL COMMENT '上传人ID',
    uploader_name VARCHAR(50) COMMENT '上传人姓名',
    archived TINYINT DEFAULT 0 COMMENT '是否归档：0否，1是',
    archive_user_id BIGINT COMMENT '归档人ID',
    archive_time DATETIME COMMENT '归档时间',
    archive_remark VARCHAR(255) COMMENT '归档说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';

-- 文件流转表
CREATE TABLE IF NOT EXISTS file_transfer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '流转记录ID',
    file_id BIGINT NOT NULL COMMENT '文件ID',
    sender_id BIGINT NOT NULL COMMENT '发送人ID',
    sender_name VARCHAR(50) COMMENT '发送人姓名',
    sender_department_id BIGINT NOT NULL COMMENT '发送人部门ID',
    sender_department_name VARCHAR(100) COMMENT '发送人部门名称',
    receiver_id BIGINT NOT NULL COMMENT '接收人ID',
    receiver_name VARCHAR(50) COMMENT '接收人姓名',
    receiver_department_id BIGINT NOT NULL COMMENT '接收人部门ID',
    receiver_department_name VARCHAR(100) COMMENT '接收人部门名称',
    file_name VARCHAR(255) COMMENT '文件名称',
    file_size BIGINT COMMENT '文件大小',
    file_type VARCHAR(20) COMMENT '文件类型',
    send_remark VARCHAR(500) COMMENT '发送说明',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING/RECEIVED/REJECTED/ARCHIVED',
    read_status TINYINT DEFAULT 0 COMMENT '是否已读：0否，1是',
    receive_time DATETIME COMMENT '接收时间',
    reject_remark VARCHAR(500) COMMENT '拒收说明',
    archived TINYINT DEFAULT 0 COMMENT '是否归档：0否，1是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件流转表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '操作人ID',
    username VARCHAR(50) COMMENT '操作人用户名',
    operation_type VARCHAR(50) COMMENT '操作类型',
    operation_content VARCHAR(500) COMMENT '操作内容',
    ip_address VARCHAR(100) COMMENT 'IP地址',
    ip_location VARCHAR(200) COMMENT 'IP归属地',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 初始化10个部门
INSERT INTO sys_department (department_name, department_code, description) VALUES
('党群综合部门', 'DQZH', '党群综合部门'),
('人力资源部门', 'RLZY', '人力资源部门'),
('纪检审计部', 'JJSJ', '纪检审计部'),
('战略发展部', 'ZLFZ', '战略发展部'),
('财务管理部门', 'CWGL', '财务管理部门'),
('安全质量部门', 'AQZL', '安全质量部门'),
('工程技术部门', 'GCJS', '工程技术部门'),
('资产管理部', 'ZCGL', '资产管理部'),
('合同管理部门', 'HTGL', '合同管理部门'),
('投资营销部门', 'TZYX', '投资营销部门');

-- 初始化老板账号（密码: admin123，BCrypt加密）
INSERT INTO sys_user (username, password, real_name, phone, email, role, department_id, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', '13800000000', 'admin@company.com', 'BOSS', NULL, 1);

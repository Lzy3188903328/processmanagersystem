-- 增量更新脚本：添加目录功能
-- 如果已有数据库，执行此脚本

-- 创建文件目录表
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

-- file_info 表添加 directory_id 字段
ALTER TABLE file_info ADD COLUMN directory_id BIGINT COMMENT '所属目录ID' AFTER department_id;

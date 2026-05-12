CREATE TABLE IF NOT EXISTS file_share (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    file_id BIGINT NOT NULL COMMENT '文件ID',
    share_token VARCHAR(64) NOT NULL UNIQUE COMMENT '分享令牌',
    password VARCHAR(32) COMMENT '访问密码',
    expire_time DATETIME COMMENT '过期时间',
    download_count INT DEFAULT 0 COMMENT '已下载次数',
    max_downloads INT COMMENT '最大下载次数',
    created_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件分享表';

-- 增量更新脚本：文件预览功能
-- 如果已有数据库，执行此脚本

-- file_transfer 表添加 file_type 字段
ALTER TABLE file_transfer ADD COLUMN file_type VARCHAR(20) COMMENT '文件类型' AFTER file_size;

-- 为已有记录补充 file_type（从 file_info 表关联更新）
UPDATE file_transfer ft
JOIN file_info fi ON ft.file_id = fi.id
SET ft.file_type = fi.file_type
WHERE ft.file_type IS NULL;

-- 为books表添加status字段
ALTER TABLE books ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';

-- 更新现有记录的status为ACTIVE
UPDATE books SET status = 'ACTIVE' WHERE status IS NULL OR status = '';

-- 添加索引以提高查询性能
CREATE INDEX idx_books_status ON books(status); 
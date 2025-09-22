# 书籍状态功能实现说明

## 概述
本次更新为书籍管理系统添加了软删除功能，通过状态字段来控制书籍的可见性，而不是直接从数据库中删除记录。

## 主要修改

### 1. 实体层 (Entity)
- **Book.java**: 添加了 `status` 字段和 `BookStatus` 枚举
  - `ACTIVE`: 正常状态，书籍可见
  - `DISABLED`: 禁用状态，书籍不可见

### 2. 数据传输层 (DTO)
- **BookDto.java**: 添加了 `status` 字段

### 3. 数据访问层 (DAO)
- **BookDao.java**: 添加了 `softDeleteById` 方法
- **BookDaoImpl.java**: 实现了软删除逻辑，修改查询方法只返回ACTIVE状态的书籍
- **BookRepository.java**: 修改查询方法，添加状态过滤条件

### 4. 服务层 (Service)
- **BookService.java**: 添加了 `softDeleteById` 方法
- **BookServiceImpl.java**: 
  - 实现了软删除功能
  - 修改 `deleteById` 方法执行软删除而不是硬删除
  - 在转换方法中处理status字段

### 5. 业务逻辑保护
- **CartServiceImpl.java**: 添加检查，防止添加已删除书籍到购物车
- **OrderServiceImpl.java**: 添加检查，防止订购已删除书籍
- **FavoriteServiceImpl.java**: 添加检查，防止收藏已删除书籍

## 数据库迁移

### 手动执行SQL脚本
```sql
-- 为books表添加status字段
ALTER TABLE books ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';

-- 更新现有记录的status为ACTIVE
UPDATE books SET status = 'ACTIVE' WHERE status IS NULL OR status = '';

-- 添加索引以提高查询性能
CREATE INDEX idx_books_status ON books(status);
```

## 功能说明

### 软删除
- 当调用删除书籍API时，系统会将书籍状态设置为 `DISABLED`
- 被软删除的书籍不会在查询结果中显示
- 历史订单和统计数据仍然保留

### 查询过滤
- 所有书籍查询方法现在只返回 `ACTIVE` 状态的书籍
- 包括：分页查询、搜索、按分类查询等

### 业务保护
- 用户无法将已删除的书籍添加到购物车
- 用户无法订购已删除的书籍
- 用户无法收藏已删除的书籍

## API变更

### 删除书籍
- **路径**: `DELETE /api/books/{id}`
- **功能**: 执行软删除，将书籍状态设置为 `DISABLED`
- **权限**: 仅管理员

### 查询书籍
- 所有查询API现在只返回 `ACTIVE` 状态的书籍
- 返回的书籍信息包含 `status` 字段

## 注意事项

1. **数据完整性**: 软删除确保历史数据的完整性，特别是订单和统计相关数据
2. **性能**: 添加了status字段的索引以提高查询性能
3. **向后兼容**: 现有API接口保持不变，只是内部逻辑发生变化
4. **权限控制**: 删除操作仍然需要管理员权限

## 测试建议

1. 测试书籍删除功能，确认状态正确设置为 `DISABLED`
2. 测试查询功能，确认被删除的书籍不会出现在结果中
3. 测试购物车、订单、收藏功能，确认无法操作已删除的书籍
4. 测试历史订单和统计数据，确认数据完整性 
# 标签图检索 API 使用说明

该接口利用 Neo4j 中构建的书籍-标签图谱，根据用户选择的细分标签，自动扩展到两条边范围内的相关标签，并返回所有匹配书籍的完整信息。

## 接口概览

- **HTTP Method**: `GET`
- **URL**: `/books/tags/search`
- **Query 参数**:
  - `tag` (必填): 用户选中的细分标签名称，区分大小写。

### 成功响应示例

```http
GET /books/tags/search?tag=Sci_Fi HTTP/1.1
Host: localhost:5173
Accept: application/json
Authorization: Bearer <token>
```

```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "selected_tag": "Sci_Fi",
    "related_tags": [
      "Sci_Fi",
      "Fiction",
      "book",
      "Popular_Science"
    ],
    "book_ids": [1, 11],
    "total": 2,
    "books": [
      {
        "id": 1,
        "title": "三体",
        "author": "刘慈欣",
        "price": 58.0,
        "coverUrl": "https://i.postimg.cc/2Sr49FnY/R.jpg",
        "description": "这是一部宏大的中国科幻史诗，讲述了人类文明在宇宙中的艰难求存。",
        "rating": 5.0,
        "category": {
          "id": 3,
          "name": "..."
        },
        "favorite": false,
        "stock": 450,
        "isbn": "999",
        "status": "ACTIVE"
      },
      {
        "id": 11,
        "title": "科幻世界",
        "author": "科幻世界杂志社",
        "price": 25.0,
        "coverUrl": "https://www.cdstm.cn/theme/khsj/khzx/khcb/202204/W020220421544278694890.jpg",
        "description": "鄢红：我们看不到的风景",
        "rating": 4.6,
        "category": {
          "id": 1,
          "name": "..."
        },
        "favorite": false,
        "stock": 995,
        "isbn": "11",
        "status": "DISABLED"
      }
    ]
  }
}
```

> `related_tags` 中包含了目标标签、同层/父层/子层等在两条边内可达的标签，用于透明化展示搜索范围。

### 常见错误响应

| HTTP 状态 | 说明 |
|-----------|------|
| 400 | `tag` 参数缺失或为空 |
| 404 | Neo4j 中未找到指定标签 |
| 500 | Neo4j 或 MySQL 查询异常（查看日志定位） |

示例：
```json
{
  "code": 404,
  "message": "标签不存在",
  "data": null
}
```

## 使用步骤

1. **确保数据准备完成**
   - 已在 Neo4j 中导入标签树与书籍节点，并通过 `HAS_TAG` 连接二级标签。
   - Spring Boot 服务配置了 `spring.neo4j.*` 参数（见 `application.properties`）。
2. **发起请求**
   - 传入要检索的细分标签名称，例如 `Sci_Fi`、`Literary_Fiction`。
   - 可与 `category`、`query` 等原有参数组合使用（互不影响）。
3. **解析响应**
   - `book_ids`：仅包含 Neo4j 返回的书籍 ID 列表，可用于客户端缓存。
   - `books`：来自 MySQL 的完整书籍 DTO，可直接展示。

## cURL 示例

```bash
curl -H "Authorization: Bearer <token>" \
     -H "Accept: application/json" \
     "http://localhost:5173/api/books/tags/search?tag=Magical_Realism"
```

如需分页或排序，可在 `TagGraphService` 返回的 ID 列表基础上拓展 `BookService.findByIds` 的实现（例如增加分页参数或自定义排序逻辑）。

// 1. 创建约束 (保持不变)
CREATE CONSTRAINT IF NOT EXISTS FOR (t:Tag) REQUIRE t.name IS UNIQUE;
CREATE CONSTRAINT IF NOT EXISTS FOR (b:Book) REQUIRE b.bookId IS UNIQUE;

// 2. 创建根节点 'book' 并关联一级标签 (移除 Reference，修复关联逻辑)
MERGE (root:Tag {name: 'book'})
SET root.level = 0
WITH root
// 列表里去掉了 'Reference'
WITH root, ['Fiction','Non-Fiction','ScienceTech'] AS firstLevel
UNWIND firstLevel AS fname
MERGE (f:Tag {name: fname})
SET f.level = 1
// 显式建立一级标签指向根节点的关系
MERGE (f)-[:SUB_TAG_OF]->(root);

// 3. 创建二级标签并关联到父标签
WITH [
{name:'Literary_Fiction', parent:'Fiction'},
{name:'Dystopian', parent:'Fiction'},
{name:'Magical_Realism', parent:'Fiction'},
{name:'Sci_Fi', parent:'Fiction'},
{name:'History', parent:'Non-Fiction'},
{name:'Business', parent:'Non-Fiction'},
{name:'Magazine', parent:'Non-Fiction'},
{name:'Computer_Science', parent:'ScienceTech'},
{name:'Popular_Science', parent:'ScienceTech'},
{name:'Algorithms', parent:'ScienceTech'}
] AS secondLevel
UNWIND secondLevel AS s
MERGE (t:Tag {name: s.name})
SET t.level = 2
WITH t, s
MATCH (p:Tag {name: s.parent})
MERGE (t)-[:SUB_TAG_OF]->(p);

// 4. 批量创建书籍并关联到标签 (保持属性精简)
WITH [
{bookId:1, title:'三体', status:'ACTIVE', tags:['Sci_Fi','Popular_Science']},
{bookId:2, title:'原则', status:'DISABLED', tags:['Business']},
{bookId:3, title:'人类简史', status:'ACTIVE', tags:['History','Popular_Science']},
{bookId:4, title:'未来简史', status:'ACTIVE', tags:['Popular_Science']},
{bookId:5, title:'算法导论', status:'ACTIVE', tags:['Algorithms','Computer_Science']},
{bookId:6, title:'百年孤独', status:'ACTIVE', tags:['Magical_Realism','Literary_Fiction']},
{bookId:7, title:'活着', status:'ACTIVE', tags:['Literary_Fiction']},
{bookId:8, title:'1984', status:'ACTIVE', tags:['Dystopian']},
{bookId:11, title:'科幻世界', status:'DISABLED', tags:['Magazine','Sci_Fi']}
] AS books
UNWIND books AS book
MERGE (b:Book {bookId: book.bookId})
SET b.title = book.title,
    b.status = book.status,
    b.tags = book.tags
FOREACH (tagName IN book.tags |
    MERGE (t:Tag {name: tagName})
    SET t.level = coalesce(t.level, 2)
    MERGE (b)-[:HAS_TAG]->(t)
);
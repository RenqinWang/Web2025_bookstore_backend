package com.example.my_backend_1.graphql;

import com.example.my_backend_1.dto.BookDto;
import com.example.my_backend_1.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

/**
 * GraphQL 查询解析器
 * 复用现有的 BookService 实现业务逻辑
 */
@Controller
public class BookQueryResolver {

    private final BookService bookService;

    public BookQueryResolver(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * 根据书名搜索书籍（模糊查询）
     * 
     * @param title 书名关键词
     * @param page 页码（从0开始）
     * @param size 每页数量
     * @return 分页结果
     */
    @QueryMapping
    public BookPageResponse searchBooksByTitle(
            @Argument String title,
            @Argument Integer page,
            @Argument Integer size) {
        
        // Service expects 1-based page index, but GraphQL uses 0-based
        int pageNum = (page != null ? page : 0) + 1;
        int pageSize = size != null ? size : 10;
        
        // 复用现有的 searchBooks 方法，只传入 title 参数
        Page<BookDto> bookPage = bookService.searchBooks(title, null, pageNum, pageSize);
        return BookPageResponse.fromPage(bookPage);
    }

    /**
     * 复合搜索：根据书名或作者搜索，可选择分类过滤
     * 
     * @param query 搜索关键词（匹配书名或作者）
     * @param categoryId 分类ID（可选）
     * @param page 页码（从0开始）
     * @param size 每页数量
     * @return 分页结果
     */
    @QueryMapping
    public BookPageResponse searchBooks(
            @Argument String query,
            @Argument Integer categoryId,
            @Argument Integer page,
            @Argument Integer size) {
        
        // Service expects 1-based page index, but GraphQL uses 0-based
        int pageNum = (page != null ? page : 0) + 1;
        int pageSize = size != null ? size : 10;
        
        // 复用现有的 searchBooks 方法
        Page<BookDto> bookPage = bookService.searchBooks(query, categoryId, pageNum, pageSize);
        return BookPageResponse.fromPage(bookPage);
    }

    /**
     * 根据ID查询单本书籍
     * 
     * @param id 书籍ID
     * @return 书籍信息，不存在则返回null
     */
    @QueryMapping
    public BookDto bookById(@Argument Integer id) {
        // 复用现有的 findById 方法
        return bookService.findById(id).orElse(null);
    }

    /**
     * 查询所有书籍（分页）
     * 
     * @param page 页码（从0开始）
     * @param size 每页数量
     * @return 分页结果
     */
    @QueryMapping
    public BookPageResponse allBooks(
            @Argument Integer page,
            @Argument Integer size) {
        
        // Service expects 1-based page index, but GraphQL uses 0-based
        int pageNum = (page != null ? page : 0) + 1;
        int pageSize = size != null ? size : 10;
        
        // 复用现有的 findAllPaged 方法
        Page<BookDto> bookPage = bookService.findAllPaged(pageNum, pageSize);
        return BookPageResponse.fromPage(bookPage);
    }
}

package com.example.my_backend_1.controller;

import com.example.my_backend_1.dto.BookDto;
import com.example.my_backend_1.service.BookService;
import com.example.my_backend_1.service.TagGraphService;
import com.example.my_backend_1.utils.ResponseUtils;
import com.example.my_backend_1.utils.ResponseUtils.ApiResponse;
import com.example.my_backend_1.dto.BookCreateRequest;
import com.example.my_backend_1.dto.BookUpdateRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final TagGraphService tagGraphService;

    @Autowired
    public BookController(BookService bookService, TagGraphService tagGraphService) {
        this.bookService = bookService;
        this.tagGraphService = tagGraphService;
    }

    /**
     * 获取书籍列表，支持分页、搜索和分类过滤
     * @param query 搜索关键词
     * @param categoryId 分类ID
     * @param page 页码，默认1
     * @param pageSize 每页数量，默认12
     * @return 书籍列表响应
     */
    @GetMapping
    public ApiResponse<Map<String, Object>> getBooks(
            @RequestParam(required = false) String query,
            @RequestParam(name = "category_id", required = false) Integer categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(name = "page_size", defaultValue = "12") int pageSize) {

        Page<BookDto> booksPage;
        
        // 根据不同的查询条件选择不同的查询方法
        if (query != null && !query.trim().isEmpty()) {
            // 搜索查询
            booksPage = bookService.searchBooks(query, categoryId, page, pageSize);
        } else if (categoryId != null) {
            // 按分类查询
            booksPage = bookService.findByCategory(categoryId, page, pageSize);
        } else {
            // 查询所有
            booksPage = bookService.findAllPaged(page, pageSize);
        }
        
        // 构建响应数据
        Map<String, Object> response = new HashMap<>();
        response.put("total", booksPage.getTotalElements());
        response.put("page", page);
        response.put("page_size", pageSize);
        response.put("books", booksPage.getContent());
        
        return ResponseUtils.success(response, "获取成功");
    }

    /**
     * 获取单本书籍的详细信息
     * @param id 书籍ID
     * @return 书籍详情响应
     */
    @GetMapping("/{id}")
    public ApiResponse<BookDto> getBookById(@PathVariable Integer id) {
        Optional<BookDto> bookDtoOpt = bookService.findById(id);
        
        if (bookDtoOpt.isEmpty()) {
            return ResponseUtils.error(404, "书籍不存在");
        }
        
        return ResponseUtils.success(bookDtoOpt.get(), "获取成功");
    }

    /**
     * 根据 Neo4j 标签图搜索书籍
     * @param tagName 用户选中的细分标签
     */
    @GetMapping("/tags/search")
    public ApiResponse<Map<String, Object>> getBooksByTag(@RequestParam("tag") String tagName) {
        if (!StringUtils.hasText(tagName)) {
            return ResponseUtils.error(400, "标签名称不能为空");
        }

        String normalizedTag = tagName.trim();

        Optional<TagGraphService.TagSearchResult> tagSearchResult = tagGraphService.findBooksAndTags(normalizedTag);
        if (tagSearchResult.isEmpty()) {
            return ResponseUtils.error(404, "标签不存在");
        }

        TagGraphService.TagSearchResult result = tagSearchResult.get();
        List<BookDto> books = bookService.findByIds(result.bookIds());

        Map<String, Object> response = new HashMap<>();
        response.put("selected_tag", normalizedTag);
        response.put("related_tags", result.tagNames());
        response.put("book_ids", result.bookIds());
        response.put("total", books.size());
        response.put("books", books);

        return ResponseUtils.success(response, "获取成功");
    }

    // 添加图书（仅管理员）
    @PostMapping
    public ApiResponse<BookDto> createBook(@RequestBody BookCreateRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new AccessDeniedException("无权限：仅管理员可操作");
        }
        try {
            BookDto bookDto = new BookDto();
            bookDto.setTitle(request.getTitle());
            bookDto.setAuthor(request.getAuthor());
            bookDto.setPrice(request.getPrice());
            bookDto.setCoverUrl(request.getCover_url());
            bookDto.setDescription(request.getDescription());
            bookDto.setRating(request.getRating());
            if (request.getCategory_id() != null) {
                com.example.my_backend_1.dto.CategoryDto categoryDto = new com.example.my_backend_1.dto.CategoryDto();
                categoryDto.setId(request.getCategory_id());
                bookDto.setCategory(categoryDto);
            }
            if (request.getStock() != null) bookDto.setStock(request.getStock());
            if (request.getIsbn() != null) bookDto.setIsbn(request.getIsbn());
            BookDto saved = bookService.save(bookDto);
            return ResponseUtils.success(saved, "添加成功");
        } catch (Exception e) {
            return ResponseUtils.error(e.getMessage());
        }
    }

    // 修改图书（仅管理员）
    @PatchMapping("/{id}")
    public ApiResponse<BookDto> updateBook(@PathVariable Integer id, @RequestBody BookUpdateRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new AccessDeniedException("无权限：仅管理员可操作");
        }
        Optional<BookDto> bookOpt = bookService.findById(id);
        if (bookOpt.isEmpty()) {
            return ResponseUtils.error(404, "书籍不存在");
        }
        BookDto bookDto = bookOpt.get();
        if (request.getTitle() != null) bookDto.setTitle(request.getTitle());
        if (request.getAuthor() != null) bookDto.setAuthor(request.getAuthor());
        if (request.getPrice() != null) bookDto.setPrice(request.getPrice());
        if (request.getCover_url() != null) bookDto.setCoverUrl(request.getCover_url());
        if (request.getDescription() != null) bookDto.setDescription(request.getDescription());
        if (request.getRating() != null) bookDto.setRating(request.getRating());
        if (request.getCategory_id() != null) {
            com.example.my_backend_1.dto.CategoryDto categoryDto = new com.example.my_backend_1.dto.CategoryDto();
            categoryDto.setId(request.getCategory_id());
            bookDto.setCategory(categoryDto);
        }
        if (request.getStock() != null) bookDto.setStock(request.getStock());
        if (request.getIsbn() != null) bookDto.setIsbn(request.getIsbn());
        try {
            BookDto updated = bookService.save(bookDto);
            return ResponseUtils.success(updated, "修改成功");
        } catch (Exception e) {
            return ResponseUtils.error(e.getMessage());
        }
    }

    // 删除图书（仅管理员）
    @DeleteMapping("/{id}")
    public ApiResponse<Object> deleteBook(@PathVariable Integer id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new AccessDeniedException("无权限：仅管理员可操作");
        }
        try {
            bookService.deleteById(id);
            return ResponseUtils.success("删除成功");
        } catch (Exception e) {
            return ResponseUtils.error(e.getMessage());
        }
    }
} 
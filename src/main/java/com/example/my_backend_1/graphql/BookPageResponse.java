package com.example.my_backend_1.graphql;

import com.example.my_backend_1.dto.BookDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * GraphQL 分页结果包装类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookPageResponse {
    private List<BookDto> content;
    private Long totalElements;
    private Integer totalPages;
    private Integer number;
    private Integer size;
    private Integer numberOfElements;
    private Boolean first;
    private Boolean last;
    private Boolean empty;

    /**
     * 从 Spring Data Page 对象转换
     */
    public static BookPageResponse fromPage(Page<BookDto> page) {
        return new BookPageResponse(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize(),
                page.getNumberOfElements(),
                page.isFirst(),
                page.isLast(),
                page.isEmpty()
        );
    }
}

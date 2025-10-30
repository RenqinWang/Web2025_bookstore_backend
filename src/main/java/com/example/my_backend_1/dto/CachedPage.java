package com.example.my_backend_1.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Collections;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CachedPage<T> extends PageImpl<T> {

    public CachedPage() {
        super(Collections.emptyList());
    }

    public CachedPage(List<T> content, Pageable pageable, long total) {
        super(content, pageable, total);
    }

    @JsonCreator
    public CachedPage(@JsonProperty("content") List<T> content,
                      @JsonProperty("page") int page,
                      @JsonProperty("size") int size,
                      @JsonProperty("total") long total) {
        super(content, PageRequest.of(page, size), total);
    }

    @JsonProperty("page")
    public int getPageNumber() {
        return getNumber();
    }

    @JsonProperty("size")
    public int getPageSize() {
        return getSize();
    }

    @JsonProperty("total")
    public long getTotalElementsCount() {
        return getTotalElements();
    }

    @Override
    @com.fasterxml.jackson.annotation.JsonIgnore
    public Pageable getPageable() {
        return super.getPageable();
    }

    @Override
    @com.fasterxml.jackson.annotation.JsonIgnore
    public Sort getSort() {
        return super.getSort();
    }
}

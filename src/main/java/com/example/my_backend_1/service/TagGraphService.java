package com.example.my_backend_1.service;

import java.util.List;
import java.util.Optional;

public interface TagGraphService {
    /**
     * 在 Neo4j 中查找与指定标签在两条边内关联的所有标签，并返回这些标签及其关联的书籍 ID。
     *
     * @param tagName 细分标签名称
     * @return 标签名称集合与书籍 ID 集合；若标签不存在返回 empty
     */
    Optional<TagSearchResult> findBooksAndTags(String tagName);

    record TagSearchResult(List<String> tagNames, List<Integer> bookIds) {}
}

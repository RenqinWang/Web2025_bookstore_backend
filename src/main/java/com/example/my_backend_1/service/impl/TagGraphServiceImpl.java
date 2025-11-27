package com.example.my_backend_1.service.impl;

import com.example.my_backend_1.service.TagGraphService;
import org.neo4j.driver.Value;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TagGraphServiceImpl implements TagGraphService {

            private static final String TAG_SEARCH_QUERY =
                "MATCH (start:Tag {name: $tagName})\n" +
                "MATCH (start)-[:SUB_TAG_OF|HAS_TAG*0..2]-(related:Tag)\n" +
                "WITH collect(DISTINCT related.name) AS tagNames\n" +
                "WITH tagNames, tagNames AS namesForLookup\n" +
                "UNWIND namesForLookup AS tagName\n" +
                "OPTIONAL MATCH (b:Book)-[:HAS_TAG]->(:Tag {name: tagName})\n" +
                "WITH tagNames, collect(DISTINCT b.bookId) AS rawBookIds\n" +
                "RETURN tagNames, [id IN rawBookIds WHERE id IS NOT NULL] AS bookIds";

    private final Neo4jClient neo4jClient;

    public TagGraphServiceImpl(Neo4jClient neo4jClient) {
        this.neo4jClient = neo4jClient;
    }

    @Override
        public Optional<TagSearchResult> findBooksAndTags(String tagName) {
        return neo4jClient.query(TAG_SEARCH_QUERY)
            .bind(tagName).to("tagName")
            .fetchAs(TagSearchResult.class)
            .mappedBy((typeSystem, record) -> new TagSearchResult(
                record.get("tagNames").asList(Value::asString),
                record.get("bookIds").asList(Value::asInt)))
            .one();
    }
}

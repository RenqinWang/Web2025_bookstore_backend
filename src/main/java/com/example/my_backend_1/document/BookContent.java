package com.example.my_backend_1.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "book_contents")
public class BookContent {
    @Id
    private String id;

    @Indexed(unique = true)
    private Integer bookId;

    private String coverUrl;

    private String description;
}

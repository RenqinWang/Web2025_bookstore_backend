package org.example.authorservice.web;

import org.example.authorservice.dto.AuthorResponse;
import org.example.authorservice.service.AuthorLookupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthorController {

    private final AuthorLookupService lookupService;

    public AuthorController(AuthorLookupService lookupService) {
        this.lookupService = lookupService;
    }

    @GetMapping("/api/authors")
    public ResponseEntity<AuthorResponse> getAuthor(@RequestParam("title") String title) {
        String author = lookupService.findAuthorByTitle(title);
        if (author == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(new AuthorResponse(title, author));
    }
}

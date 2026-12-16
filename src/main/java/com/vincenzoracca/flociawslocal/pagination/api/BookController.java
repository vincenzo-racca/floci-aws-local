package com.vincenzoracca.flociawslocal.pagination.api;

import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.vincenzoracca.flociawslocal.dynamodb.Book;
import com.vincenzoracca.flociawslocal.model.BookFilter;
import com.vincenzoracca.flociawslocal.model.BookPage;
import com.vincenzoracca.flociawslocal.pagination.repo.BookRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("books")
@RequiredArgsConstructor
@Validated
public class BookController {

    private final BookRepository bookRepository;

    @GetMapping("{isbn}")
    public ResponseEntity<Book> findByIsbn(@PathVariable String isbn) {
        var book = bookRepository.findByIsbn(isbn);
        if (book.isPresent()) {
            return ResponseEntity.ok(book.get());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<BookPage> findAll(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String authorLastName,
            @RequestParam(required = false) String publisher,
            @RequestParam(required = false) String cursor,
            @RequestParam(required = false, defaultValue = "10") @Min(1L) @Max(30L) @Valid int limit) {
        
        if (!StringUtils.hasText(category) && !StringUtils.hasText(authorLastName) && !StringUtils.hasText(publisher)) {
            return ResponseEntity.badRequest().build();
        }
        var filter = BookFilter.builder()
                    .category(category)
                    .authorLastName(authorLastName)
                    .publisher(publisher)
                    .build();
        return ResponseEntity
                .ok(bookRepository.findAll(filter, cursor, limit));
    }

}

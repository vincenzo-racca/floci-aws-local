package com.vincenzoracca.flociawslocal.pagination.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vincenzoracca.flociawslocal.dynamodb.Book;
import com.vincenzoracca.flociawslocal.model.BookPage;
import com.vincenzoracca.flociawslocal.pagination.repo.BookRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("books")
@RequiredArgsConstructor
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

    @GetMapping("/category/{category}")
    public ResponseEntity<BookPage> findAllByCategory(@PathVariable String category,
            @RequestParam(required = false) String cursor) {
        return ResponseEntity.ok(bookRepository.findAllByCategory(category, cursor));
    }

}

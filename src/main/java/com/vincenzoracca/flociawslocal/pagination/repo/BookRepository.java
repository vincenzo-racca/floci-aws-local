package com.vincenzoracca.flociawslocal.pagination.repo;

import java.util.Optional;

import org.jspecify.annotations.NonNull;

import com.vincenzoracca.flociawslocal.dynamodb.Book;
import com.vincenzoracca.flociawslocal.model.BookFilter;
import com.vincenzoracca.flociawslocal.model.BookPage;

public interface BookRepository {

    Optional<Book> findByIsbn(String isbn);

    BookPage findAll(BookFilter bookFilter, String cursor, int limit);

    void save(@NonNull Book book);
}

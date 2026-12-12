package com.vincenzoracca.flociawslocal.pagination.repo;

import java.util.Optional;

import org.jspecify.annotations.NonNull;

import com.vincenzoracca.flociawslocal.dynamodb.Book;
import com.vincenzoracca.flociawslocal.model.BookPage;

public interface BookRepository {

    Optional<Book> findByIsbn(String isbn);

    BookPage findAllByCategory(String category, String cursor);

    void save(@NonNull Book book);
}

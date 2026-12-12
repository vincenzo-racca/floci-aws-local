package com.vincenzoracca.flociawslocal.model;

import java.util.List;

import com.vincenzoracca.flociawslocal.dynamodb.Book;

public record BookPage(
    List<Book> books,
    String cursor
) {}

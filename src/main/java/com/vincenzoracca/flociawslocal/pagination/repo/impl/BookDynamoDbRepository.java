package com.vincenzoracca.flociawslocal.pagination.repo.impl;

import java.util.Base64;
import java.util.Map;
import java.util.Optional;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import com.vincenzoracca.flociawslocal.dynamodb.Book;
import com.vincenzoracca.flociawslocal.model.BookPage;
import com.vincenzoracca.flociawslocal.pagination.repo.BookRepository;

import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

@Repository
@RequiredArgsConstructor
@Slf4j
public class BookDynamoDbRepository implements BookRepository {

    public static final String CATEGORY_INDEX = "category-index";

    private final DynamoDbTemplate dynamoDbTemplate;
    private DynamoDbTable<Book> dynamoDbTable;
    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    @PostConstruct
    public void init() {
        dynamoDbTable = dynamoDbEnhancedClient.table("book", TableSchema.fromClass(Book.class));
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        Book book = dynamoDbTemplate.load(Key.builder()
                                          .partitionValue(isbn)
                                          .build(),
                                          Book.class);
        log.info("Retrieved book with id {}: {}", isbn, book);
        return Optional.ofNullable(book);
    }

    @Override
    public BookPage findAllByCategory(String category, String cursor) {
        log.info("findAllByCategory - category: {}, cursor: {}", category, cursor);
        QueryConditional queryConditional = QueryConditional.keyEqualTo(Key.builder().partitionValue(category).build());
        QueryEnhancedRequest.Builder builder = QueryEnhancedRequest.builder()
            .queryConditional(queryConditional)
            .limit(8);

        if(cursor != null) {
            byte[] cursorByte = Base64.getDecoder().decode(cursor.getBytes());
            var lastEvaluatedKey = Map.of(
                "category", AttributeValue.createS(category),
                "isbn", AttributeValue.createS(new String(cursorByte))
            );
            builder.exclusiveStartKey(lastEvaluatedKey);
        }


       Page<Book> page = dynamoDbTable
            .index(CATEGORY_INDEX)
            .query(builder.build()).iterator().next();

        String outputCursor = null;

        var nextKey = page.lastEvaluatedKey();
        log.info("findAllByCategory - nextKey: {}", nextKey);

        if(! CollectionUtils.isEmpty(nextKey)) {
            String nextIsbn = nextKey.get("isbn").s();
            byte[] bytes = nextIsbn.getBytes();
            outputCursor = new String(Base64.getEncoder().encode(bytes));
        }
        
        BookPage bookPage = new BookPage(page.items(), outputCursor);
        return bookPage;

    }

    @Override
    public void save(@NonNull Book book) {
        var entity = dynamoDbTemplate.save(book);
        log.info("Book saved: {}", entity);
    }

}

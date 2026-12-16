package com.vincenzoracca.flociawslocal.pagination.repo.impl;

import java.util.Optional;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.vincenzoracca.flociawslocal.dynamodb.Book;
import static com.vincenzoracca.flociawslocal.dynamodb.Book.CATEGORY_INDEX;
import static com.vincenzoracca.flociawslocal.dynamodb.Book.AUTHOR_LAST_NAME_INDEX;
import static com.vincenzoracca.flociawslocal.dynamodb.Book.PUBLISHER_NAME_INDEX;
import com.vincenzoracca.flociawslocal.model.BookFilter;
import com.vincenzoracca.flociawslocal.model.BookPage;
import com.vincenzoracca.flociawslocal.pagination.repo.BookRepository;
import com.vincenzoracca.flociawslocal.pagination.util.CursorCodec;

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

@Repository
@RequiredArgsConstructor
@Slf4j
public class BookDynamoDbRepository implements BookRepository {

    private final DynamoDbTemplate dynamoDbTemplate;
    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;
    private final CursorCodec cursorCodec;
    private DynamoDbTable<Book> dynamoDbTable;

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
    public BookPage findAll(BookFilter bookFilter, String cursor, int limit) {
        log.info("findAll - bookFilter: {}, cursor: {}, limit: {}", bookFilter, cursor, limit);
        QueryBuilder queryBuilder = QueryBuilder.buildQueryBuilder(bookFilter);
        QueryEnhancedRequest.Builder builder = QueryEnhancedRequest.builder()
                .queryConditional(queryBuilder.queryConditional())
                .limit(limit);

        if (cursor != null) {
            var exclusiveStartKey = cursorCodec.decode(cursor);
            builder.exclusiveStartKey(exclusiveStartKey);
        }

        Page<Book> page = dynamoDbTable
                .index(queryBuilder.indexName())
                .query(builder.build()).iterator().next();

        String outputCursor = null;

        var lastEvaluatedKey = page.lastEvaluatedKey();
        log.info("findAll - lastEvaluatedKey: {}", lastEvaluatedKey);

        if (!CollectionUtils.isEmpty(lastEvaluatedKey)) {
            outputCursor = cursorCodec.encode(lastEvaluatedKey);
        }

        var books = page.items();
        var categoryFilter = queryBuilder.categoryFilter();
        if (categoryFilter != null) {
            books = books.stream().filter(book -> categoryFilter.equals(book.getCategory())).toList();
        }
        return new BookPage(books, outputCursor);

    }

    @Override
    public void save(@NonNull Book book) {
        var entity = dynamoDbTemplate.save(book);
        log.info("Book saved: {}", entity);
    }

    private record QueryBuilder(String indexName, QueryConditional queryConditional, String categoryFilter) {

        static QueryBuilder buildQueryBuilder(BookFilter bookFilter) {
            var category = bookFilter.category();
            var authorLastName = bookFilter.authorLastName();
            var publisher = bookFilter.publisher();

            if (StringUtils.hasText(authorLastName)) {
                // Without publisher, category must be filtered after the query.
                var categoryFilter = !StringUtils.hasText(publisher) && StringUtils.hasText(category) ? category : null;
                return resolveQuery(AUTHOR_LAST_NAME_INDEX, authorLastName, categoryFilter, publisher, category);
            }
            if (StringUtils.hasText(publisher)) {
                return resolveQuery(PUBLISHER_NAME_INDEX, publisher, null, category);
            }
            if (StringUtils.hasText(category)) {
                return resolveQuery(CATEGORY_INDEX, category, null);
            }
            throw new IllegalArgumentException("At least one filter is required");
        }

        private static QueryBuilder resolveQuery(String indexName, String partitionValue, String categoryFilter,
                String... sortValues) {
            var builder = Key.builder().addPartitionValue(partitionValue);
            for (var sortValue : sortValues) {
                if (!StringUtils.hasText(sortValue)) {
                    break;
                }
                builder.addSortValue(sortValue);
            }
            var queryBuilder = new QueryBuilder(indexName, QueryConditional.keyEqualTo(builder.build()), categoryFilter);
            return queryBuilder;
        }
    }

}

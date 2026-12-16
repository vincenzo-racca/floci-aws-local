package com.vincenzoracca.flociawslocal.dynamodb;

import lombok.Data;
import lombok.Getter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.Order;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

@DynamoDbBean
@Data
public class Book {

    public static final String CATEGORY_INDEX = "category-index";
    public static final String AUTHOR_LAST_NAME_INDEX = "authorLastName-index";
    public static final String PUBLISHER_NAME_INDEX = "publisher-index";

    public static final String ISBN_COL = "isbn";
    public static final String NAME_COL = "name";
    public static final String AUTHOR_FIRST_NAME_COL = "authorFirstName";
    public static final String AUTHOR_LAST_NAME_COL = "authorLastName";
    public static final String CATEGORY_COL = "category";
    public static final String PUBLISHER_COL = "publisher";

    @Getter(onMethod = @__({ @DynamoDbPartitionKey, @DynamoDbAttribute(ISBN_COL) }))
    private String isbn;

    @Getter(onMethod = @__({ @DynamoDbAttribute(NAME_COL) }))
    private String name;

    @Getter(onMethod = @__({ @DynamoDbAttribute(AUTHOR_FIRST_NAME_COL) }))
    private String authorFirstName;

    @Getter(onMethod = @__({
            @DynamoDbSecondaryPartitionKey(indexNames = AUTHOR_LAST_NAME_INDEX),
            @DynamoDbSecondarySortKey(indexNames = CATEGORY_INDEX, order = Order.FIRST),
            @DynamoDbSecondarySortKey(indexNames = PUBLISHER_NAME_INDEX, order = Order.SECOND),
            @DynamoDbAttribute(AUTHOR_LAST_NAME_COL) }))
    private String authorLastName;

    @Getter(onMethod = @__({
            @DynamoDbSecondaryPartitionKey(indexNames = CATEGORY_INDEX),
            @DynamoDbSecondarySortKey(indexNames = AUTHOR_LAST_NAME_INDEX, order = Order.SECOND),
            @DynamoDbSecondarySortKey(indexNames = PUBLISHER_NAME_INDEX, order = Order.FIRST),
            @DynamoDbAttribute(CATEGORY_COL) }))
    private String category;

    @Getter(onMethod = @__({
        @DynamoDbSecondaryPartitionKey(indexNames = PUBLISHER_NAME_INDEX),
        @DynamoDbSecondarySortKey(indexNames = CATEGORY_INDEX, order = Order.SECOND),
        @DynamoDbSecondarySortKey(indexNames = AUTHOR_LAST_NAME_INDEX, order = Order.FIRST),
        @DynamoDbAttribute(PUBLISHER_COL) }))
    private String publisher;

}

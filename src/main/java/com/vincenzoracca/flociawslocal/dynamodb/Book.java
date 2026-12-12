package com.vincenzoracca.flociawslocal.dynamodb;

import com.vincenzoracca.flociawslocal.pagination.repo.impl.BookDynamoDbRepository;

import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;

@DynamoDbBean
@Data
public class Book {

    private String isbn;
    private String name;
    private String authorFirstName;
    private String authorLastName;
    private String category;
    private String publisher;

    @DynamoDbPartitionKey
    public String getIsbn() {
        return this.isbn;
    }

    @DynamoDbSecondaryPartitionKey(indexNames = BookDynamoDbRepository.CATEGORY_INDEX)
    public String getCategory() {
        return this.category;
    }

}

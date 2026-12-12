package com.vincenzoracca.flociawslocal.dynamodb;

import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.vincenzoracca.flociawslocal.pagination.repo.BookRepository;

import software.amazon.awssdk.enhanced.dynamodb.Key;

import java.util.UUID;

@Component
@ConditionalOnBooleanProperty(prefix = "floci-aws-local", name = "enable-db-initializer")
@RequiredArgsConstructor
public class DbInitializer {

    private final Logger log = LoggerFactory.getLogger(DbInitializer.class);

    private final DynamoDbTemplate dynamoDbTemplate;
    private final BookRepository bookRepository;

    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        Person entity = new Person();
        UUID id = UUID.randomUUID();
        entity.setId(id);
        entity.setName("John Doe");
        entity.setLastName("Smith");

        dynamoDbTemplate.save(entity);

        Person entityFromDb = dynamoDbTemplate.load(
                Key.builder().partitionValue(id.toString()).build(),
                Person.class);

        log.info("Found Person from DynamoDb: {}", entityFromDb);

        for(int i = 0; i < 30; i ++) {
            Book bookOne = new Book();
            bookOne.setIsbn(String.valueOf(i));
            bookOne.setName("Spring Boot " + i);
            bookOne.setCategory("fantasy");

            bookRepository.save(bookOne);
        }
    }
}

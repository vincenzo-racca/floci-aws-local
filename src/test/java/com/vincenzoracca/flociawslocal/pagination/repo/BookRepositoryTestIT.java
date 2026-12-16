package com.vincenzoracca.flociawslocal.pagination.repo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.vincenzoracca.flociawslocal.FlociConfiguration;
import com.vincenzoracca.flociawslocal.model.BookFilter;

@SpringBootTest(properties = {
    "floci-aws-local.enable-db-initializer=true",
    "floci-aws-local.enable-outbox-v0=false",
    "floci-aws-local.enable-outbox-v1=false",
    "floci-aws-local.enable-outbox-v2=false"
})
@Import(FlociConfiguration.class)
class BookRepositoryTestIT {

    @Autowired
    private BookRepository bookRepository;

    @Test
    void findAllWithCategoryAndPublisherAndAuthorLastName() {
        var filter = BookFilter.builder()
                    .authorLastName("Author_00")
                    .category("Fantasy")
                    .publisher("Publisher_00")
                    .build();;
        var bookPage = bookRepository.findAll(filter, null, 10);

        assertThat(bookPage).isNotNull();
        assertThat(bookPage.cursor()).isNull();
        assertThat(bookPage.books()).hasSize(1);
    }

    @Test
    void findAllWithCategoryAndAuthorLastName() {
        var filter = BookFilter.builder()
                    .category("Fantasy")
                    .authorLastName("Author_00")
                    .build();
        var bookPage = bookRepository.findAll(filter, null, 10);

        assertThat(bookPage).isNotNull();
        assertThat(bookPage.cursor()).isNull();
        assertThat(bookPage.books()).hasSize(1);
    }

    @Test
    void findAllWithPublisherAndAuthorLastName() {
        var filter = BookFilter.builder()
                    .publisher("Publisher_00")
                    .authorLastName("Author_00")
                    .build();
        var bookPage = bookRepository.findAll(filter, null, 10);

        assertThat(bookPage).isNotNull();
        assertThat(bookPage.cursor()).isNull();
        assertThat(bookPage.books()).hasSize(1);
    }

    @Test
    void findAllWithCategoryAndPublisher() {
        var filter = BookFilter.builder()
                    .category("Fantasy")
                    .publisher("Publisher_00")
                    .build();
        var bookPage = bookRepository.findAll(filter, null, 10);

        assertThat(bookPage).isNotNull();
        assertThat(bookPage.cursor()).isNull();
        assertThat(bookPage.books()).hasSize(1);
    }

    @Test
    void findAllWithAuthorLastName() {
        var filter = BookFilter.builder()
                    .authorLastName("Author_00")
                    .build();
        var bookPage = bookRepository.findAll(filter, null, 10);

        assertThat(bookPage).isNotNull();
        assertThat(bookPage.cursor()).isNull();
        assertThat(bookPage.books()).hasSize(1);
    }

    @Test
    void findAllWithPublisher() {
        var filter = BookFilter.builder()
                    .publisher("Publisher_00")
                    .build();
        var bookPage = bookRepository.findAll(filter, null, 10);

        assertThat(bookPage).isNotNull();
        assertThat(bookPage.cursor()).isNull();
        assertThat(bookPage.books()).hasSize(1);
    }

    @Test
    void findAllWithCategory() {
        var filter = BookFilter.builder()
                    .category("Fantasy")
                    .build();
        var bookPage = bookRepository.findAll(filter, null, 10);

        assertThat(bookPage).isNotNull();
        assertThat(bookPage.cursor()).isNotNull();
        assertThat(bookPage.books()).hasSize(10);
    }

}

package com.vincenzoracca.flociawslocal.pagination.util;

import static com.vincenzoracca.flociawslocal.dynamodb.Book.*;

import java.util.Base64;
import java.util.Map;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import tools.jackson.databind.json.JsonMapper;

@Component
@Slf4j
@RequiredArgsConstructor
public class CursorCodec {

    private final JsonMapper jsonMapper;

    public String encode(Map<String, AttributeValue> lastEvaluatedKey) {
        if (lastEvaluatedKey == null)
            return null;

        var isbnValue = lastEvaluatedKey.get(ISBN_COL).s();
        var categoryValue = lastEvaluatedKey.get(CATEGORY_COL).s();
        var authorLastNameValue = lastEvaluatedKey.get(AUTHOR_LAST_NAME_COL).s();
        var publisherValue = lastEvaluatedKey.get(PUBLISHER_COL).s();
        var cursorToken = new CursorToken(isbnValue, categoryValue, authorLastNameValue, publisherValue);

        return Base64.getEncoder().encodeToString(jsonMapper.writeValueAsBytes(cursorToken));
    }

    public Map<String, AttributeValue> decode(String cursor) {
        var cursorToken = jsonMapper.readValue(Base64.getDecoder().decode(cursor), CursorToken.class);
        return Map.of(
                ISBN_COL, AttributeValue.createS(cursorToken.isbn()),
                CATEGORY_COL, AttributeValue.createS(cursorToken.category()),
                AUTHOR_LAST_NAME_COL, AttributeValue.createS(cursorToken.authorLastName()),
                PUBLISHER_COL, AttributeValue.createS(cursorToken.publisher()));
    }

    private record CursorToken(String isbn, String category, String authorLastName, String publisher) {
    }
}

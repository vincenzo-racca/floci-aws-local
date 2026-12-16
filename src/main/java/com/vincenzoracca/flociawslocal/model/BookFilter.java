package com.vincenzoracca.flociawslocal.model;

import lombok.Builder;

@Builder
public record BookFilter(
    String category,
    String authorLastName,
    String publisher) {
}

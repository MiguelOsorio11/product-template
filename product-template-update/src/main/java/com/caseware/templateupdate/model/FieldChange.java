package com.caseware.templateupdate.model;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * A single fact about a field-level change between two template versions.
 *
 * <p>For {@link ChangeType#ADDED}, {@code oldValue} is {@code null}. For
 * {@link ChangeType#REMOVED}, {@code newValue} is {@code null}. For
 * {@link ChangeType#MODIFIED}, both are present.
 */
public record FieldChange(String fieldPath, ChangeType type, JsonNode oldValue, JsonNode newValue) {
}

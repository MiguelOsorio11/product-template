package com.caseware.templateupdate.model;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * One entry of the raw JSON diff between two versions of the same template, as produced by
 * the upstream "quick and reliable way to compare two versions and extract a JSON diff"
 * that the exercise brief takes as given. Assumed shape: a flat list of per-field
 * operations, each carrying both the old and new value where applicable (not a bare
 * RFC-6902 JSON Patch, which would omit the old value on replace) — the old value is
 * required here so extraction can produce a human-readable before/after fact.
 *
 * <p>{@code oldValue} is {@code null} when {@code type == ADDED}; {@code newValue} is
 * {@code null} when {@code type == REMOVED}.
 */
public record RawDiffEntry(String fieldPath, RawChangeType type, JsonNode oldValue, JsonNode newValue) {
}

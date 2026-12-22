package edu.sst.campusequipmentlending.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Shared validation and normalization helpers for category tags and required text fields.
 */
final class ServiceValidationHelper {

    private ServiceValidationHelper() {
    }

    static Set<String> normalizeTags(List<String> rawTags) {
        if (rawTags == null || rawTags.isEmpty()) {
            return new LinkedHashSet<>();
        }
        Map<String, String> deduplicated = new LinkedHashMap<>();
        for (String raw : rawTags) {
            if (raw == null || raw.trim().isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Category tags must not be null or blank"
                );
            }
            String trimmed = raw.trim();
            String key = trimmed.toLowerCase(Locale.ROOT);
            deduplicated.putIfAbsent(key, trimmed);
        }
        return new LinkedHashSet<>(deduplicated.values());
    }

    static String requireNonBlankText(String value, String fieldName) {
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must not be blank"
            );
        }
        return trimmed;
    }
}

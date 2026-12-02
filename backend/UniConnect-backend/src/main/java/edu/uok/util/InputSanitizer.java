package edu.uok.util;

import edu.uok.exception.ApiException;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Shared input normalization and validation helpers for user-supplied lists and work modes.
 */
public final class InputSanitizer {

    public static final Set<String> WORK_MODES = Set.of("ONSITE", "REMOTE", "HYBRID");

    private InputSanitizer() {
    }

    /**
     * Trims items, drops blank values, deduplicates case-insensitively, and enforces item count/length limits.
     */
    public static List<String> cleanList(List<String> input, String field, int maxItems, int maxLength) {
        if (input == null) {
            return new ArrayList<>();
        }
        Map<String, String> unique = new LinkedHashMap<>();
        for (String item : input) {
            if (item == null || item.isBlank()) {
                continue;
            }
            String trimmed = item.trim();
            if (trimmed.length() > maxLength) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Each item in " + field + " must be " + maxLength + " characters or less");
            }
            unique.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
        }
        if (unique.size() > maxItems) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "You can add at most " + maxItems + " items to " + field);
        }
        return new ArrayList<>(unique.values());
    }

    /**
     * Normalizes, validates, and deduplicates work mode strings.
     */
    public static List<String> cleanWorkModes(List<String> input) {
        if (input == null) {
            return new ArrayList<>();
        }
        List<String> result = new ArrayList<>();
        for (String item : input) {
            if (item == null || item.isBlank()) {
                continue;
            }
            String mode = normalizeWorkMode(item);
            if (!result.contains(mode)) {
                result.add(mode);
            }
        }
        return result;
    }

    /**
     * Normalizes a single work mode string and validates it against allowed values.
     */
    public static String normalizeWorkMode(String rawMode) {
        if (rawMode == null || rawMode.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "workMode values must be ONSITE, REMOTE or HYBRID");
        }
        String mode = rawMode.trim().toUpperCase(Locale.ROOT);
        if (!WORK_MODES.contains(mode)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "workMode values must be ONSITE, REMOTE or HYBRID");
        }
        return mode;
    }
}

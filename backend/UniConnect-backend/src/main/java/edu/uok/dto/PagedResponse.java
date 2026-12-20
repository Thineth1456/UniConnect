package edu.uok.dto;

import java.util.List;

/**
 * Simple paginated response wrapper.
 */
public record PagedResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}

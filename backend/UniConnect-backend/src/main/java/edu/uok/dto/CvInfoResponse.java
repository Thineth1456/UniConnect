package edu.uok.dto;

import java.time.Instant;

public record CvInfoResponse(String fileName, long sizeBytes, Instant uploadedAt, String downloadUrl) {
}

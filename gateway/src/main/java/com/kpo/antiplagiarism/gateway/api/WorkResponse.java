package com.kpo.antiplagiarism.gateway.api;

import java.time.Instant;
import java.util.UUID;

public record WorkResponse(
        UUID id,
        String studentName,
        String assignment,
        Instant uploadedAt,
        String originalFilename,
        long size,
        String contentType,
        String fileUrl) {
}

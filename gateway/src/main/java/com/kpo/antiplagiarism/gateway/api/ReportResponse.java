package com.kpo.antiplagiarism.gateway.api;

import java.time.Instant;
import java.util.UUID;

public record ReportResponse(
        UUID id,
        UUID workId,
        String studentName,
        String assignment,
        Instant uploadedAt,
        Instant createdAt,
        String status,
        boolean flagged,
        UUID plagiarizedFromWorkId,
        String reason,
        String contentHash,
        String wordCloudUrl) {
}

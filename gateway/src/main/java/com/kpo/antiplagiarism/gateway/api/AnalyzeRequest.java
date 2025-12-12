package com.kpo.antiplagiarism.gateway.api;

import java.time.Instant;
import java.util.UUID;

public record AnalyzeRequest(
        UUID workId,
        String studentName,
        String assignment,
        Instant uploadedAt,
        String fileUrl) {
}

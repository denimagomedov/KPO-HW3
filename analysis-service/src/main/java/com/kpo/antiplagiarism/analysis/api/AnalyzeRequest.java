package com.kpo.antiplagiarism.analysis.api;

import java.time.Instant;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AnalyzeRequest(
        @NotNull UUID workId,
        @NotBlank String studentName,
        @NotBlank String assignment,
        @NotNull Instant uploadedAt,
        @NotBlank String fileUrl) {
}

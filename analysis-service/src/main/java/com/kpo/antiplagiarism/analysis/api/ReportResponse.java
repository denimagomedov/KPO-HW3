package com.kpo.antiplagiarism.analysis.api;

import java.time.Instant;
import java.util.UUID;

import com.kpo.antiplagiarism.analysis.model.Report;
import com.kpo.antiplagiarism.analysis.model.ReportStatus;

public record ReportResponse(
        UUID id,
        UUID workId,
        String studentName,
        String assignment,
        Instant uploadedAt,
        Instant createdAt,
        ReportStatus status,
        boolean flagged,
        UUID plagiarizedFromWorkId,
        String reason,
        String contentHash,
        String wordCloudUrl) {

    public static ReportResponse from(Report report) {
        return new ReportResponse(
                report.getId(),
                report.getWorkId(),
                report.getStudentName(),
                report.getAssignment(),
                report.getUploadedAt(),
                report.getCreatedAt(),
                report.getStatus(),
                report.isFlagged(),
                report.getPlagiarizedFromWorkId(),
                report.getReason(),
                report.getContentHash(),
                report.getWordCloudUrl());
    }
}

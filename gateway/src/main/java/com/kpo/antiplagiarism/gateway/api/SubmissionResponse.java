package com.kpo.antiplagiarism.gateway.api;

public record SubmissionResponse(
        WorkResponse work,
        ReportResponse report) {
}

package com.kpo.antiplagiarism.storage.api;

import java.time.Instant;
import java.util.UUID;

import com.kpo.antiplagiarism.storage.model.WorkSubmission;

public record WorkResponse(
        UUID id,
        String studentName,
        String assignment,
        Instant uploadedAt,
        String originalFilename,
        long size,
        String contentType,
        String fileUrl) {

    public static WorkResponse from(WorkSubmission entity, String fileUrl) {
        return new WorkResponse(
                entity.getId(),
                entity.getStudentName(),
                entity.getAssignment(),
                entity.getUploadedAt(),
                entity.getOriginalFilename(),
                entity.getSize(),
                entity.getContentType(),
                fileUrl);
    }
}

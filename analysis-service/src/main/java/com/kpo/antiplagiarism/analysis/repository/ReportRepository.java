package com.kpo.antiplagiarism.analysis.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kpo.antiplagiarism.analysis.model.Report;

public interface ReportRepository extends JpaRepository<Report, UUID> {

    List<Report> findByWorkId(UUID workId);

    Optional<Report> findFirstByAssignmentAndContentHashAndStudentNameNotAndUploadedAtBeforeOrderByUploadedAtAsc(
            String assignment,
            String contentHash,
            String studentName,
            Instant uploadedAt);
}

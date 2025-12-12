package com.kpo.antiplagiarism.storage.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kpo.antiplagiarism.storage.model.WorkSubmission;

public interface WorkSubmissionRepository extends JpaRepository<WorkSubmission, UUID> {
}

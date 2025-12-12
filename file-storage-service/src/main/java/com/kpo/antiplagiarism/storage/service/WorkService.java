package com.kpo.antiplagiarism.storage.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.kpo.antiplagiarism.storage.StorageProperties;
import com.kpo.antiplagiarism.storage.api.WorkResponse;
import com.kpo.antiplagiarism.storage.exception.WorkNotFoundException;
import com.kpo.antiplagiarism.storage.model.WorkSubmission;
import com.kpo.antiplagiarism.storage.repository.WorkSubmissionRepository;

@Service
public class WorkService {

    private final WorkSubmissionRepository repository;
    private final StorageProperties properties;

    public WorkService(WorkSubmissionRepository repository, StorageProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @Transactional
    public WorkResponse store(MultipartFile file, String studentName, String assignment) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }
        if (!StringUtils.hasText(studentName) || !StringUtils.hasText(assignment)) {
            throw new IllegalArgumentException("studentName and assignment are required");
        }

        var id = UUID.randomUUID();
        var sanitizedName = sanitizeFilename(file.getOriginalFilename());

        try {
            Path root = properties.getRoot();
            Files.createDirectories(root);
            var target = root.resolve(id + "_" + sanitizedName);
            Files.copy(file.getInputStream(), target);

            var entity = new WorkSubmission();
            entity.setId(id);
            entity.setStudentName(studentName.trim());
            entity.setAssignment(assignment.trim());
            entity.setUploadedAt(Instant.now());
            entity.setOriginalFilename(sanitizedName);
            entity.setSize(file.getSize());
            entity.setContentType(file.getContentType());
            entity.setStoragePath(target.toAbsolutePath().toString());

            repository.save(entity);

            return WorkResponse.from(entity, buildFileUrl(id));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot store file", e);
        }
    }

    @Transactional(readOnly = true)
    public WorkSubmission find(UUID id) {
        return repository.findById(id).orElseThrow(() -> new WorkNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<WorkSubmission> list() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Resource loadFile(UUID id) {
        var work = find(id);
        try {
            var resource = new UrlResource(Path.of(work.getStoragePath()).toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new IllegalStateException("Stored file is not readable");
            }
            return resource;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read stored file", e);
        }
    }

    @Transactional(readOnly = true)
    public WorkResponse toResponse(UUID id) {
        return toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public WorkResponse toResponse(WorkSubmission work) {
        return WorkResponse.from(work, buildFileUrl(work.getId()));
    }

    private String buildFileUrl(UUID id) {
        var base = properties.getExternalBaseUrl();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + "/files/" + id;
    }

    private String sanitizeFilename(String originalFilename) {
        if (!StringUtils.hasText(originalFilename)) {
            return "file";
        }
        var cleaned = Path.of(originalFilename).getFileName().toString();
        return cleaned.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}

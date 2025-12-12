package com.kpo.antiplagiarism.storage.api;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.kpo.antiplagiarism.storage.exception.WorkNotFoundException;
import com.kpo.antiplagiarism.storage.service.WorkService;

@RestController
public class WorkController {

    private final WorkService workService;

    public WorkController(WorkService workService) {
        this.workService = workService;
    }

    @PostMapping(value = "/works", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<WorkResponse> upload(
            @RequestPart("file") MultipartFile file,
            @RequestPart("studentName") String studentName,
            @RequestPart("assignment") String assignment) {
        return ResponseEntity.ok(workService.store(file, studentName, assignment));
    }

    @GetMapping("/works/{id}")
    public WorkResponse get(@PathVariable UUID id) {
        return workService.toResponse(id);
    }

    @GetMapping("/works")
    public List<WorkResponse> list() {
        return workService.list().stream()
                .map(workService::toResponse)
                .toList();
    }

    @GetMapping("/files/{id}")
    public ResponseEntity<Resource> download(@PathVariable UUID id) {
        var work = workService.find(id);
        var resource = workService.loadFile(id);
        var contentType = work.getContentType() != null ? work.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        var encodedName = URLEncoder.encode(work.getOriginalFilename(), StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedName + "\"")
                .body(resource);
    }

    @ExceptionHandler(WorkNotFoundException.class)
    public ResponseEntity<Void> notFound() {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> badRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> serverError(IllegalStateException ex) {
        return ResponseEntity.status(500).body(ex.getMessage());
    }
}

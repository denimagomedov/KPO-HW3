package com.kpo.antiplagiarism.analysis.service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.kpo.antiplagiarism.analysis.AnalysisProperties;
import com.kpo.antiplagiarism.analysis.api.AnalyzeRequest;
import com.kpo.antiplagiarism.analysis.api.ReportResponse;
import com.kpo.antiplagiarism.analysis.model.Report;
import com.kpo.antiplagiarism.analysis.model.ReportStatus;
import com.kpo.antiplagiarism.analysis.repository.ReportRepository;

@Service
public class ReportService {

    private final ReportRepository repository;
    private final AnalysisProperties properties;
    private final RestClient restClient;

    public ReportService(ReportRepository repository, AnalysisProperties properties) {
        this.repository = repository;
        this.properties = properties;
        this.restClient = RestClient.create();
    }

    @Transactional
    public ReportResponse analyze(AnalyzeRequest request) {
        var data = downloadFile(request.fileUrl());
        var contentHash = hash(data);

        var existing = repository
                .findFirstByAssignmentAndContentHashAndStudentNameNotAndUploadedAtBeforeOrderByUploadedAtAsc(
                        request.assignment(), contentHash, request.studentName(), request.uploadedAt())
                .orElse(null);

        var report = new Report();
        report.setId(UUID.randomUUID());
        report.setWorkId(request.workId());
        report.setStudentName(request.studentName());
        report.setAssignment(request.assignment());
        report.setUploadedAt(request.uploadedAt());
        report.setCreatedAt(Instant.now());
        report.setContentHash(contentHash);
        report.setStatus(ReportStatus.COMPLETED);

        if (existing != null) {
            report.setFlagged(true);
            report.setPlagiarizedFromWorkId(existing.getWorkId());
            report.setReason("Matches earlier submission from " + existing.getStudentName() + " (" + existing.getWorkId()
                    + ")");
        } else {
            report.setFlagged(false);
            report.setReason("No earlier duplicate found");
        }

        if (properties.isWordCloudEnabled()) {
            report.setWordCloudUrl(safeWordCloudUrl(buildWordCloudUrl(data)));
        }

        repository.save(report);
        return ReportResponse.from(report);
    }

    @Transactional(readOnly = true)
    public ReportResponse get(UUID id) {
        return repository.findById(id)
                .map(ReportResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("Report not found: " + id));
    }

    @Transactional(readOnly = true)
    public java.util.List<ReportResponse> findByWork(UUID workId) {
        return repository.findByWorkId(workId).stream()
                .map(ReportResponse::from)
                .toList();
    }

    private byte[] downloadFile(String fileUrl) {
        try {
            return restClient.get()
                    .uri(fileUrl)
                    .retrieve()
                    .body(byte[].class);
        } catch (RestClientException ex) {
            throw new IllegalStateException("Failed to fetch file from storage service: " + ex.getMessage(), ex);
        }
    }

    private String hash(byte[] data) {
        try {
            var digest = MessageDigest.getInstance("MD5");
            return HexFormat.of().formatHex(digest.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Hashing algorithm not available", e);
        }
    }

    private String buildWordCloudUrl(byte[] data) {
        var text = new String(data, StandardCharsets.UTF_8);
        var normalized = text.replaceAll("[^\\p{L}\\s]", " ").toLowerCase(Locale.ROOT);
        var words = Arrays.stream(normalized.split("\\s+"))
                .filter(StringUtils::hasText)
                .filter(word -> word.length() > 3)
                .limit(properties.getWordCloudMaxWords())
                .collect(Collectors.toList());

        if (words.isEmpty()) {
            return null;
        }

        var encodedText = URLEncoder.encode(String.join(" ", words), StandardCharsets.UTF_8);
        return properties.getQuickChartBaseUrl() + "?text=" + encodedText;
    }

    private String safeWordCloudUrl(String url) {
        if (url == null) {
            return null;
        }

        int max = 255;
        return url.length() > max ? url.substring(0, max) : url;
    }
}

package com.kpo.antiplagiarism.gateway.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import com.kpo.antiplagiarism.gateway.GatewayProperties;
import com.kpo.antiplagiarism.gateway.api.AnalyzeRequest;
import com.kpo.antiplagiarism.gateway.api.ReportResponse;
import com.kpo.antiplagiarism.gateway.api.SubmissionResponse;
import com.kpo.antiplagiarism.gateway.api.WorkResponse;

@Service
public class GatewayService {

    private final WebClient storageClient;
    private final WebClient analysisClient;

    public GatewayService(WebClient.Builder builder, GatewayProperties properties) {
        this.storageClient = builder.baseUrl(properties.getStorageBaseUrl()).build();
        this.analysisClient = builder.baseUrl(properties.getAnalysisBaseUrl()).build();
    }

    public SubmissionResponse submitWork(MultipartFile file, String studentName, String assignment) {
        var work = uploadWork(file, studentName, assignment);
        var report = analyzeWork(work);
        return new SubmissionResponse(work, report);
    }

    public WorkResponse uploadWork(MultipartFile file, String studentName, String assignment) {
        try {
            var bodyBuilder = new MultipartBodyBuilder();
            var contentType = file.getContentType();
            var resolvedContentType = (contentType != null && !contentType.isBlank())
                    ? contentType
                    : MediaType.APPLICATION_OCTET_STREAM_VALUE;
            bodyBuilder.part("file", file.getResource())
                    .filename(file.getOriginalFilename())
                    .contentType(MediaType.parseMediaType(resolvedContentType));
            bodyBuilder.part("studentName", studentName);
            bodyBuilder.part("assignment", assignment);

            return storageClient.post()
                    .uri("/works")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData(bodyBuilder.build()))
                    .retrieve()
                    .bodyToMono(WorkResponse.class)
                    .block();
        } catch (WebClientResponseException | WebClientRequestException ex) {
            throw translate("file storage service", ex);
        }
    }

    public ReportResponse analyzeWork(WorkResponse work) {
        try {
            var request = new AnalyzeRequest(
                    work.id(),
                    work.studentName(),
                    work.assignment(),
                    work.uploadedAt(),
                    work.fileUrl());

            return analysisClient.post()
                    .uri("/reports/analyze")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(ReportResponse.class)
                    .block();
        } catch (WebClientResponseException | WebClientRequestException ex) {
            throw translate("analysis service", ex);
        }
    }

    public List<ReportResponse> fetchReports(UUID workId) {
        try {
            var path = UriComponentsBuilder.fromPath("/reports/works/{workId}")
                    .build(workId)
                    .toString();

            return analysisClient.get()
                    .uri(path)
                    .retrieve()
                    .bodyToFlux(ReportResponse.class)
                    .collectList()
                    .block();
        } catch (WebClientResponseException | WebClientRequestException ex) {
            throw translate("analysis service", ex);
        }
    }

    private RuntimeException translate(String service, Exception ex) {
        if (ex instanceof WebClientResponseException responseException) {
            var status = responseException.getStatusCode();
            return new IllegalStateException("Call to " + service + " failed with status " + status.value() + " (" + status
                    + ")", ex);
        }
        return new IllegalStateException("Call to " + service + " failed: " + ex.getMessage(), ex);
    }
}

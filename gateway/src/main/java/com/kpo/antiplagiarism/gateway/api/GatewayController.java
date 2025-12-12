package com.kpo.antiplagiarism.gateway.api;

import java.util.List;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.kpo.antiplagiarism.gateway.service.GatewayService;

@RestController
@RequestMapping("/api")
public class GatewayController {

    private final GatewayService gatewayService;

    public GatewayController(GatewayService gatewayService) {
        this.gatewayService = gatewayService;
    }

    @PostMapping(value = "/works", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SubmissionResponse submit(
            @RequestPart("file") MultipartFile file,
            @RequestPart("studentName") String studentName,
            @RequestPart("assignment") String assignment) {
        return gatewayService.submitWork(file, studentName, assignment);
    }

    @GetMapping("/works/{workId}/reports")
    public List<ReportResponse> reports(@PathVariable UUID workId) {
        return gatewayService.fetchReports(workId);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> badGateway(IllegalStateException ex) {
        return ResponseEntity.status(502).body(ex.getMessage());
    }
}

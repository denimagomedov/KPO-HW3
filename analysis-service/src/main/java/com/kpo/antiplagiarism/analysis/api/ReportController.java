package com.kpo.antiplagiarism.analysis.api;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kpo.antiplagiarism.analysis.service.ReportService;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/analyze")
    public ReportResponse analyze(@Validated @RequestBody AnalyzeRequest request) {
        return reportService.analyze(request);
    }

    @GetMapping("/{id}")
    public ReportResponse get(@PathVariable UUID id) {
        return reportService.get(id);
    }

    @GetMapping("/works/{workId}")
    public List<ReportResponse> byWork(@PathVariable UUID workId) {
        return reportService.findByWork(workId);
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

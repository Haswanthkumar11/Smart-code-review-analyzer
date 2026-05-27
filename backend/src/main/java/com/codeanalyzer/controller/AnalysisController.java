package com.codeanalyzer.controller;

import com.codeanalyzer.dto.AnalysisDto;
import com.codeanalyzer.dto.ApiResponse;
import com.codeanalyzer.service.CodeAnalysisService;
import com.codeanalyzer.service.GitHubService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
@Tag(name = "Code Analysis")
@SecurityRequirement(name = "bearerAuth")
public class AnalysisController {

    private final CodeAnalysisService codeAnalysisService;
    private final GitHubService gitHubService;

    @PostMapping("/trigger/{repositoryId}")
    @Operation(summary = "Trigger SonarQube analysis for a repository")
    public ResponseEntity<ApiResponse<AnalysisDto.ReportResponse>> triggerAnalysis(
            @PathVariable Long repositoryId) {
        return ResponseEntity.ok(ApiResponse.success("Analysis complete", codeAnalysisService.triggerAnalysis(repositoryId)));
    }

    @GetMapping("/reports/{repositoryId}")
    @Operation(summary = "Get all analysis reports for a repository")
    public ResponseEntity<ApiResponse<List<AnalysisDto.ReportResponse>>> getReports(
            @PathVariable Long repositoryId) {
        return ResponseEntity.ok(ApiResponse.success(codeAnalysisService.getReportsByRepository(repositoryId)));
    }

    @GetMapping("/latest/{repositoryId}")
    @Operation(summary = "Get the latest analysis report")
    public ResponseEntity<ApiResponse<AnalysisDto.ReportResponse>> getLatest(
            @PathVariable Long repositoryId) {
        return ResponseEntity.ok(ApiResponse.success(codeAnalysisService.getLatestReport(repositoryId)));
    }

    @GetMapping("/health/{repositoryId}")
    @Operation(summary = "Get health score for a repository")
    public ResponseEntity<ApiResponse<AnalysisDto.HealthScore>> getHealthScore(
            @PathVariable Long repositoryId) {
        return ResponseEntity.ok(ApiResponse.success(codeAnalysisService.getHealthScore(repositoryId)));
    }

    @GetMapping("/github/pulls/{owner}/{repo}")
    @Operation(summary = "Get open pull requests with risk scoring")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getPullRequests(
            @PathVariable String owner, @PathVariable String repo) {
        return ResponseEntity.ok(ApiResponse.success(gitHubService.analyzeAllPRs(owner, repo)));
    }

    @GetMapping("/github/commits/{owner}/{repo}")
    @Operation(summary = "Get recent commits")
    public ResponseEntity<ApiResponse<List<Map>>> getCommits(
            @PathVariable String owner, @PathVariable String repo) {
        return ResponseEntity.ok(ApiResponse.success(gitHubService.getRecentCommits(owner, repo)));
    }
}

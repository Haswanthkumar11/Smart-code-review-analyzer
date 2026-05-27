package com.codeanalyzer.service;

import com.codeanalyzer.client.SonarClient;
import com.codeanalyzer.dto.AnalysisDto;
import com.codeanalyzer.entity.AnalysisReport;
import com.codeanalyzer.entity.RepositoryEntity;
import com.codeanalyzer.exception.ResourceNotFoundException;
import com.codeanalyzer.repository.AnalysisReportRepository;
import com.codeanalyzer.repository.RepositoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CodeAnalysisService {

    private final SonarClient sonarClient;
    private final AnalysisReportRepository reportRepository;
    private final RepositoryRepository repositoryRepository;

    public AnalysisDto.ReportResponse triggerAnalysis(Long repositoryId) {
        RepositoryEntity repo = repositoryRepository.findById(repositoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Repository not found"));

        String projectKey = repo.getRepoKey() != null ? repo.getRepoKey()
                : repo.getOwner() + "_" + repo.getRepoName();

        Map<String, Object> measuresResponse = sonarClient.getMeasures(projectKey);
        Map<String, Object> qualityGateResponse = sonarClient.getQualityGateStatus(projectKey);

        AnalysisReport report = parseAndSaveReport(repo, measuresResponse, qualityGateResponse, projectKey);
        return mapToDto(report);
    }

    private AnalysisReport parseAndSaveReport(RepositoryEntity repo,
                                               Map<String, Object> measuresResponse,
                                               Map<String, Object> qualityGateResponse,
                                               String projectKey) {
        AnalysisReport.AnalysisReportBuilder builder = AnalysisReport.builder()
                .repository(repo)
                .sonarProjectKey(projectKey);

        // Parse measures
        if (measuresResponse.containsKey("component")) {
            Map<String, Object> component = (Map<String, Object>) measuresResponse.get("component");
            List<Map<String, Object>> measures = (List<Map<String, Object>>) component.get("measures");
            if (measures != null) {
                for (Map<String, Object> measure : measures) {
                    String metric = (String) measure.get("metric");
                    String value = (String) measure.get("value");
                    if (value == null) continue;
                    switch (metric) {
                        case "coverage" -> builder.coverage(Double.parseDouble(value));
                        case "bugs" -> builder.bugs(Integer.parseInt(value));
                        case "vulnerabilities" -> builder.vulnerabilities(Integer.parseInt(value));
                        case "code_smells" -> builder.codeSmells(Integer.parseInt(value));
                        case "duplicated_lines_density" -> builder.duplicatedLinesDensity(Double.parseDouble(value));
                        case "maintainability_rating" -> builder.maintainabilityScore(ratingToGrade(value));
                        case "reliability_rating" -> builder.reliabilityRating(ratingToGrade(value));
                        case "security_rating" -> builder.securityRating(ratingToGrade(value));
                        case "ncloc" -> builder.linesOfCode(Long.parseLong(value));
                        case "alert_status" -> builder.qualityGateStatus(value);
                    }
                }
            }
        }

        // Parse quality gate
        if (qualityGateResponse.containsKey("projectStatus")) {
            Map<String, Object> status = (Map<String, Object>) qualityGateResponse.get("projectStatus");
            builder.qualityGateStatus((String) status.get("status"));
        }

        AnalysisReport report = builder.build();
        report.setRiskScore(calculateRiskScore(report));

        // Update last analyzed
        repo.setLastAnalyzed(LocalDateTime.now());
        repo.setRepoKey(projectKey);
        repositoryRepository.save(repo);

        return reportRepository.save(report);
    }

    private double calculateRiskScore(AnalysisReport report) {
        double score = 0.0;
        if (report.getBugs() != null) score += Math.min(report.getBugs() * 2, 30);
        if (report.getVulnerabilities() != null) score += Math.min(report.getVulnerabilities() * 5, 40);
        if (report.getCoverage() != null) score += Math.max(0, (80 - report.getCoverage()) * 0.3);
        if (report.getDuplicatedLinesDensity() != null) score += report.getDuplicatedLinesDensity() * 0.2;
        return Math.min(score, 100.0);
    }

    private String ratingToGrade(String rating) {
        return switch (rating) {
            case "1" -> "A";
            case "2" -> "B";
            case "3" -> "C";
            case "4" -> "D";
            case "5" -> "E";
            default -> "N/A";
        };
    }

    public List<AnalysisDto.ReportResponse> getReportsByRepository(Long repositoryId) {
        return reportRepository.findByRepositoryIdOrderByScannedAtDesc(repositoryId)
                .stream().map(this::mapToDto).toList();
    }

    public AnalysisDto.ReportResponse getLatestReport(Long repositoryId) {
        AnalysisReport report = reportRepository.findTopByRepositoryIdOrderByScannedAtDesc(repositoryId)
                .orElseThrow(() -> new ResourceNotFoundException("No analysis found for repository"));
        return mapToDto(report);
    }

    public AnalysisDto.HealthScore getHealthScore(Long repositoryId) {
        RepositoryEntity repo = repositoryRepository.findById(repositoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Repository not found"));

        AnalysisReport latest = reportRepository.findTopByRepositoryIdOrderByScannedAtDesc(repositoryId)
                .orElse(null);

        if (latest == null) {
            return new AnalysisDto.HealthScore(repositoryId, repo.getRepoName(), 0.0, "N/A", "N/A", List.of("Run first analysis"));
        }

        double score = 100.0 - (latest.getRiskScore() != null ? latest.getRiskScore() : 0);
        String grade = score >= 90 ? "A" : score >= 75 ? "B" : score >= 60 ? "C" : score >= 40 ? "D" : "F";

        List<String> recommendations = new ArrayList<>();
        if (latest.getBugs() != null && latest.getBugs() > 0) recommendations.add("Fix " + latest.getBugs() + " detected bugs");
        if (latest.getVulnerabilities() != null && latest.getVulnerabilities() > 0) recommendations.add("Resolve " + latest.getVulnerabilities() + " security vulnerabilities");
        if (latest.getCoverage() != null && latest.getCoverage() < 80) recommendations.add("Increase test coverage above 80%");
        if (latest.getDuplicatedLinesDensity() != null && latest.getDuplicatedLinesDensity() > 5) recommendations.add("Reduce code duplication");

        return new AnalysisDto.HealthScore(repositoryId, repo.getRepoName(), score, grade, "stable", recommendations);
    }

    private AnalysisDto.ReportResponse mapToDto(AnalysisReport r) {
        AnalysisDto.ReportResponse dto = new AnalysisDto.ReportResponse();
        dto.setId(r.getId());
        dto.setCoverage(r.getCoverage());
        dto.setBugs(r.getBugs());
        dto.setVulnerabilities(r.getVulnerabilities());
        dto.setCodeSmells(r.getCodeSmells());
        dto.setDuplicatedLinesDensity(r.getDuplicatedLinesDensity());
        dto.setMaintainabilityScore(r.getMaintainabilityScore());
        dto.setReliabilityRating(r.getReliabilityRating());
        dto.setSecurityRating(r.getSecurityRating());
        dto.setLinesOfCode(r.getLinesOfCode());
        dto.setQualityGateStatus(r.getQualityGateStatus());
        dto.setScannedAt(r.getScannedAt());
        dto.setSonarProjectKey(r.getSonarProjectKey());
        dto.setRiskScore(r.getRiskScore());
        if (r.getRepository() != null) {
            dto.setRepositoryId(r.getRepository().getId());
            dto.setRepositoryName(r.getRepository().getRepoName());
        }
        return dto;
    }
}

package com.codeanalyzer.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

public class AnalysisDto {

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ReportResponse {
        private Long id;
        private Double coverage;
        private Integer bugs;
        private Integer vulnerabilities;
        private Integer codeSmells;
        private Double duplicatedLinesDensity;
        private String maintainabilityScore;
        private String reliabilityRating;
        private String securityRating;
        private Long linesOfCode;
        private String qualityGateStatus;
        private LocalDateTime scannedAt;
        private String sonarProjectKey;
        private Double riskScore;
        private Long repositoryId;
        private String repositoryName;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HealthScore {
        private Long repositoryId;
        private String repositoryName;
        private Double overallScore;
        private String grade;
        private String trend;
        private List<String> recommendations;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WeeklyReport {
        private String week;
        private Long totalScans;
        private Double avgCoverage;
        private Integer totalBugs;
        private Integer totalVulnerabilities;
        private Double avgRiskScore;
    }
}

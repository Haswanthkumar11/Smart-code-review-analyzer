package com.codeanalyzer.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

public class RepositoryDto {

    @Data
    public static class AddRequest {
        @NotBlank(message = "Repository name is required")
        private String repoName;

        @NotBlank(message = "GitHub URL is required")
        private String githubUrl;

        private String branch = "main";

        @NotBlank(message = "Owner is required")
        private String owner;
    }

    @Data
    public static class Response {
        private Long id;
        private String repoName;
        private String githubUrl;
        private String branch;
        private String owner;
        private String repoKey;
        private LocalDateTime createdAt;
        private LocalDateTime lastAnalyzed;
        private String qualityGateStatus;
        private Double latestCoverage;
        private Integer latestBugs;
        private Integer latestVulnerabilities;
        private Double riskScore;
    }
}

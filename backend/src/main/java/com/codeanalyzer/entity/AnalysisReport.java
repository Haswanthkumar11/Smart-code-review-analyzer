package com.codeanalyzer.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "analysis_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "coverage")
    private Double coverage;

    @Column(name = "bugs")
    private Integer bugs;

    @Column(name = "vulnerabilities")
    private Integer vulnerabilities;

    @Column(name = "code_smells")
    private Integer codeSmells;

    @Column(name = "duplicated_lines_density")
    private Double duplicatedLinesDensity;

    @Column(name = "maintainability_score")
    private String maintainabilityScore;

    @Column(name = "reliability_rating")
    private String reliabilityRating;

    @Column(name = "security_rating")
    private String securityRating;

    @Column(name = "lines_of_code")
    private Long linesOfCode;

    @Column(name = "quality_gate_status")
    private String qualityGateStatus;

    @Column(name = "scanned_at")
    private LocalDateTime scannedAt;

    @Column(name = "sonar_project_key")
    private String sonarProjectKey;

    @Column(name = "risk_score")
    private Double riskScore;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repository_id")
    private RepositoryEntity repository;

    @PrePersist
    protected void onCreate() {
        scannedAt = LocalDateTime.now();
    }
}

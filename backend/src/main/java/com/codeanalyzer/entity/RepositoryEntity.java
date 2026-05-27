package com.codeanalyzer.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "repositories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepositoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "repo_name", nullable = false)
    private String repoName;

    @Column(name = "github_url", nullable = false)
    private String githubUrl;

    @Column(name = "branch")
    private String branch;

    @Column(name = "owner")
    private String owner;

    @Column(name = "repo_key")
    private String repoKey;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "last_analyzed")
    private LocalDateTime lastAnalyzed;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "repository", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<AnalysisReport> analysisReports;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (branch == null) branch = "main";
    }
}

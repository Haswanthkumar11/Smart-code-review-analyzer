package com.codeanalyzer.repository;

import com.codeanalyzer.entity.AnalysisReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AnalysisReportRepository extends JpaRepository<AnalysisReport, Long> {
    List<AnalysisReport> findByRepositoryIdOrderByScannedAtDesc(Long repositoryId);
    Optional<AnalysisReport> findTopByRepositoryIdOrderByScannedAtDesc(Long repositoryId);

    @Query("SELECT a FROM AnalysisReport a WHERE a.repository.user.id = :userId ORDER BY a.scannedAt DESC")
    List<AnalysisReport> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT a FROM AnalysisReport a WHERE a.scannedAt >= :from AND a.scannedAt <= :to")
    List<AnalysisReport> findByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT AVG(a.coverage) FROM AnalysisReport a WHERE a.repository.id = :repoId")
    Double findAvgCoverageByRepositoryId(@Param("repoId") Long repoId);

    @Query("SELECT COUNT(a) FROM AnalysisReport a WHERE a.repository.user.id = :userId AND a.scannedAt >= :since")
    Long countRecentScansByUser(@Param("userId") Long userId, @Param("since") LocalDateTime since);
}

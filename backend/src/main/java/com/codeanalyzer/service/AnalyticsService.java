package com.codeanalyzer.service;

import com.codeanalyzer.dto.AnalysisDto;
import com.codeanalyzer.entity.AnalysisReport;
import com.codeanalyzer.entity.User;
import com.codeanalyzer.exception.ResourceNotFoundException;
import com.codeanalyzer.repository.AnalysisReportRepository;
import com.codeanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final AnalysisReportRepository reportRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public Map<String, Object> getDashboardSummary() {
        User user = getCurrentUser();
        List<AnalysisReport> reports = reportRepository.findAllByUserId(user.getId());

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRepos", reports.stream().map(r -> r.getRepository().getId()).distinct().count());
        summary.put("totalScans", reports.size());
        summary.put("avgCoverage", reports.stream().filter(r -> r.getCoverage() != null)
                .mapToDouble(AnalysisReport::getCoverage).average().orElse(0.0));
        summary.put("totalBugs", reports.stream().filter(r -> r.getBugs() != null)
                .mapToInt(AnalysisReport::getBugs).sum());
        summary.put("totalVulnerabilities", reports.stream().filter(r -> r.getVulnerabilities() != null)
                .mapToInt(AnalysisReport::getVulnerabilities).sum());
        summary.put("avgRiskScore", reports.stream().filter(r -> r.getRiskScore() != null)
                .mapToDouble(AnalysisReport::getRiskScore).average().orElse(0.0));
        summary.put("passedQualityGate", reports.stream()
                .filter(r -> "OK".equals(r.getQualityGateStatus())).count());

        return summary;
    }

    public List<AnalysisDto.WeeklyReport> getWeeklyTrend(int weeks) {
        User user = getCurrentUser();
        List<AnalysisDto.WeeklyReport> trend = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd");

        for (int i = weeks - 1; i >= 0; i--) {
            LocalDateTime from = LocalDateTime.now().minusWeeks(i + 1);
            LocalDateTime to = LocalDateTime.now().minusWeeks(i);
            List<AnalysisReport> weekly = reportRepository.findByDateRange(from, to).stream()
                    .filter(r -> r.getRepository().getUser().getId().equals(user.getId()))
                    .toList();

            AnalysisDto.WeeklyReport w = new AnalysisDto.WeeklyReport();
            w.setWeek(from.format(fmt) + " - " + to.format(fmt));
            w.setTotalScans((long) weekly.size());
            w.setAvgCoverage(weekly.stream().filter(r -> r.getCoverage() != null)
                    .mapToDouble(AnalysisReport::getCoverage).average().orElse(0.0));
            w.setTotalBugs(weekly.stream().filter(r -> r.getBugs() != null)
                    .mapToInt(AnalysisReport::getBugs).sum());
            w.setTotalVulnerabilities(weekly.stream().filter(r -> r.getVulnerabilities() != null)
                    .mapToInt(AnalysisReport::getVulnerabilities).sum());
            w.setAvgRiskScore(weekly.stream().filter(r -> r.getRiskScore() != null)
                    .mapToDouble(AnalysisReport::getRiskScore).average().orElse(0.0));
            trend.add(w);
        }
        return trend;
    }

    public Map<String, Object> getTeamProductivity() {
        User user = getCurrentUser();
        LocalDateTime since = LocalDateTime.now().minusDays(30);
        long recentScans = reportRepository.countRecentScansByUser(user.getId(), since);

        return Map.of(
                "scansLast30Days", recentScans,
                "avgScansPerWeek", recentScans / 4.0,
                "period", "Last 30 days"
        );
    }
}

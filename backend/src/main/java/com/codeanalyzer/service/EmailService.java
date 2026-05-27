package com.codeanalyzer.service;

import com.codeanalyzer.entity.AnalysisReport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendQualityGateFailAlert(String toEmail, String repoName, AnalysisReport report) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("[Alert] Quality Gate FAILED - " + repoName);
            message.setText(buildFailBody(repoName, report));
            mailSender.send(message);
            log.info("Quality gate fail alert sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    public void sendWeeklySummary(String toEmail, String username, Object summaryData) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("[Weekly Report] Code Quality Summary");
            message.setText("Hi " + username + ",\n\nHere's your weekly code quality summary:\n\n"
                    + summaryData.toString()
                    + "\n\nVisit your dashboard for full details.\n\nSmartCodeReview Team");
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send weekly summary to {}: {}", toEmail, e.getMessage());
        }
    }

    private String buildFailBody(String repoName, AnalysisReport report) {
        return "Quality Gate FAILED for repository: " + repoName + "\n\n" +
                "Scan Date: " + report.getScannedAt() + "\n" +
                "Bugs: " + report.getBugs() + "\n" +
                "Vulnerabilities: " + report.getVulnerabilities() + "\n" +
                "Coverage: " + report.getCoverage() + "%\n" +
                "Risk Score: " + report.getRiskScore() + "/100\n\n" +
                "Please review and fix the issues.\n\nSmartCodeReview Team";
    }
}

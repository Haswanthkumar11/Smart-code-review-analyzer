package com.codeanalyzer.service;

import com.codeanalyzer.dto.AnalysisDto;
import com.codeanalyzer.entity.AnalysisReport;
import com.codeanalyzer.exception.ResourceNotFoundException;
import com.codeanalyzer.repository.AnalysisReportRepository;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final AnalysisReportRepository reportRepository;
    private final CodeAnalysisService codeAnalysisService;

    public byte[] generatePdfReport(Long repositoryId) {
        List<AnalysisReport> reports = reportRepository.findByRepositoryIdOrderByScannedAtDesc(repositoryId);
        if (reports.isEmpty()) {
            throw new ResourceNotFoundException("No analysis reports found for this repository");
        }

        AnalysisReport latest = reports.get(0);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // Title
            document.add(new Paragraph("Smart Code Review Report")
                    .setFontSize(24).setBold().setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("Repository: " + latest.getRepository().getRepoName())
                    .setFontSize(14).setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("Generated: " + java.time.LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                    .setFontSize(10).setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("\n"));

            // Quality Gate Status
            String gateStatus = latest.getQualityGateStatus() != null ? latest.getQualityGateStatus() : "N/A";
            Paragraph gatePara = new Paragraph("Quality Gate: " + gateStatus)
                    .setFontSize(16).setBold();
            if ("OK".equals(gateStatus)) {
                gatePara.setFontColor(ColorConstants.GREEN);
            } else {
                gatePara.setFontColor(ColorConstants.RED);
            }
            document.add(gatePara);
            document.add(new Paragraph("\n"));

            // Metrics Table
            document.add(new Paragraph("Code Quality Metrics").setFontSize(14).setBold());
            Table table = new Table(UnitValue.createPercentArray(new float[]{50, 50})).useAllAvailableWidth();

            addTableRow(table, "Coverage", formatDouble(latest.getCoverage()) + "%");
            addTableRow(table, "Bugs", String.valueOf(latest.getBugs()));
            addTableRow(table, "Vulnerabilities", String.valueOf(latest.getVulnerabilities()));
            addTableRow(table, "Code Smells", String.valueOf(latest.getCodeSmells()));
            addTableRow(table, "Duplicated Lines Density", formatDouble(latest.getDuplicatedLinesDensity()) + "%");
            addTableRow(table, "Maintainability Rating", latest.getMaintainabilityScore());
            addTableRow(table, "Reliability Rating", latest.getReliabilityRating());
            addTableRow(table, "Security Rating", latest.getSecurityRating());
            addTableRow(table, "Lines of Code", String.valueOf(latest.getLinesOfCode()));
            addTableRow(table, "Risk Score", formatDouble(latest.getRiskScore()) + "/100");

            document.add(table);

            // Scan History
            if (reports.size() > 1) {
                document.add(new Paragraph("\n"));
                document.add(new Paragraph("Scan History").setFontSize(14).setBold());
                Table histTable = new Table(UnitValue.createPercentArray(new float[]{30, 20, 15, 15, 20}))
                        .useAllAvailableWidth();
                histTable.addHeaderCell(new Cell().add(new Paragraph("Date").setBold()));
                histTable.addHeaderCell(new Cell().add(new Paragraph("Coverage").setBold()));
                histTable.addHeaderCell(new Cell().add(new Paragraph("Bugs").setBold()));
                histTable.addHeaderCell(new Cell().add(new Paragraph("Vulns").setBold()));
                histTable.addHeaderCell(new Cell().add(new Paragraph("Gate").setBold()));

                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                for (AnalysisReport r : reports) {
                    histTable.addCell(r.getScannedAt() != null ? r.getScannedAt().format(fmt) : "N/A");
                    histTable.addCell(formatDouble(r.getCoverage()) + "%");
                    histTable.addCell(String.valueOf(r.getBugs()));
                    histTable.addCell(String.valueOf(r.getVulnerabilities()));
                    histTable.addCell(r.getQualityGateStatus() != null ? r.getQualityGateStatus() : "N/A");
                }
                document.add(histTable);
            }

            document.close();
        } catch (Exception e) {
            log.error("PDF generation failed: {}", e.getMessage());
            throw new RuntimeException("Failed to generate PDF report", e);
        }

        return baos.toByteArray();
    }

    private void addTableRow(Table table, String label, String value) {
        table.addCell(new Cell().add(new Paragraph(label).setBold()));
        table.addCell(new Cell().add(new Paragraph(value != null ? value : "N/A")));
    }

    private String formatDouble(Double val) {
        if (val == null) return "N/A";
        return String.format("%.2f", val);
    }
}

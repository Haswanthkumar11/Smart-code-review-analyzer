package com.codeanalyzer.controller;

import com.codeanalyzer.dto.AnalysisDto;
import com.codeanalyzer.dto.ApiResponse;
import com.codeanalyzer.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics")
@SecurityRequirement(name = "bearerAuth")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard summary metrics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getDashboardSummary()));
    }

    @GetMapping("/trend")
    @Operation(summary = "Get weekly quality trend (last N weeks)")
    public ResponseEntity<ApiResponse<List<AnalysisDto.WeeklyReport>>> getTrend(
            @RequestParam(defaultValue = "8") int weeks) {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getWeeklyTrend(weeks)));
    }

    @GetMapping("/productivity")
    @Operation(summary = "Get team productivity metrics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProductivity() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getTeamProductivity()));
    }
}

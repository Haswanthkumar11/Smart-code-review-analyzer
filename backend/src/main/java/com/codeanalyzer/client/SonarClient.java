package com.codeanalyzer.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.Collections;
import java.util.Map;

@Component
@Slf4j
public class SonarClient {

    @Value("${sonar.api.base-url}")
    private String baseUrl;

    @Value("${sonar.api.token}")
    private String token;

    private final RestTemplate restTemplate = new RestTemplate();

    private HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        String credentials = token + ":";
        String encoded = Base64.getEncoder().encodeToString(credentials.getBytes());
        headers.set("Authorization", "Basic " + encoded);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    public Map<String, Object> getMeasures(String projectKey) {
        String metrics = "coverage,bugs,vulnerabilities,code_smells,duplicated_lines_density," +
                "maintainability_rating,reliability_rating,security_rating,ncloc,alert_status";
        String url = baseUrl + "/api/measures/component?component=" + projectKey + "&metricKeys=" + metrics;
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(getHeaders()), Map.class);
            return response.getBody() != null ? response.getBody() : Collections.emptyMap();
        } catch (Exception e) {
            log.error("Error fetching SonarQube measures for {}: {}", projectKey, e.getMessage());
            return Collections.emptyMap();
        }
    }

    public Map<String, Object> getQualityGateStatus(String projectKey) {
        String url = baseUrl + "/api/qualitygates/project_status?projectKey=" + projectKey;
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(getHeaders()), Map.class);
            return response.getBody() != null ? response.getBody() : Collections.emptyMap();
        } catch (Exception e) {
            log.error("Error fetching quality gate for {}: {}", projectKey, e.getMessage());
            return Collections.emptyMap();
        }
    }

    public Map<String, Object> getHotspots(String projectKey) {
        String url = baseUrl + "/api/hotspots/search?projectKey=" + projectKey;
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(getHeaders()), Map.class);
            return response.getBody() != null ? response.getBody() : Collections.emptyMap();
        } catch (Exception e) {
            log.error("Error fetching hotspots for {}: {}", projectKey, e.getMessage());
            return Collections.emptyMap();
        }
    }

    public Map<String, Object> getIssues(String projectKey, String severity) {
        String url = baseUrl + "/api/issues/search?componentKeys=" + projectKey + "&severities=" + severity;
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(getHeaders()), Map.class);
            return response.getBody() != null ? response.getBody() : Collections.emptyMap();
        } catch (Exception e) {
            log.error("Error fetching issues for {}: {}", projectKey, e.getMessage());
            return Collections.emptyMap();
        }
    }

    public Map<String, Object> getProjectsList() {
        String url = baseUrl + "/api/projects/search";
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(getHeaders()), Map.class);
            return response.getBody() != null ? response.getBody() : Collections.emptyMap();
        } catch (Exception e) {
            log.error("Error fetching SonarQube projects: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }
}

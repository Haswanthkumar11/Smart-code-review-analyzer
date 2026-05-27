package com.codeanalyzer.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class GitHubClient {

    @Value("${github.api.base-url}")
    private String baseUrl;

    @Value("${github.api.token}")
    private String token;

    private final RestTemplate restTemplate = new RestTemplate();

    private HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.set("Accept", "application/vnd.github.v3+json");
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    public Map<String, Object> getRepository(String owner, String repo) {
        String url = baseUrl + "/repos/" + owner + "/" + repo;
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(getHeaders()), Map.class);
            return response.getBody();
        } catch (Exception e) {
            log.error("Error fetching repository {}/{}: {}", owner, repo, e.getMessage());
            return Collections.emptyMap();
        }
    }

    public List<Map> getPullRequests(String owner, String repo, String state) {
        String url = baseUrl + "/repos/" + owner + "/" + repo + "/pulls?state=" + state + "&per_page=30";
        try {
            ResponseEntity<Map[]> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(getHeaders()), Map[].class);
            return response.getBody() != null ? Arrays.asList(response.getBody()) : Collections.emptyList();
        } catch (Exception e) {
            log.error("Error fetching PRs for {}/{}: {}", owner, repo, e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Map> getCommits(String owner, String repo) {
        String url = baseUrl + "/repos/" + owner + "/" + repo + "/commits?per_page=30";
        try {
            ResponseEntity<Map[]> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(getHeaders()), Map[].class);
            return response.getBody() != null ? Arrays.asList(response.getBody()) : Collections.emptyList();
        } catch (Exception e) {
            log.error("Error fetching commits for {}/{}: {}", owner, repo, e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Map> getUserRepositories(String username) {
        String url = baseUrl + "/users/" + username + "/repos?per_page=50&sort=updated";
        try {
            ResponseEntity<Map[]> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(getHeaders()), Map[].class);
            return response.getBody() != null ? Arrays.asList(response.getBody()) : Collections.emptyList();
        } catch (Exception e) {
            log.error("Error fetching repos for {}: {}", username, e.getMessage());
            return Collections.emptyList();
        }
    }

    public Map<String, Object> getLanguages(String owner, String repo) {
        String url = baseUrl + "/repos/" + owner + "/" + repo + "/languages";
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(getHeaders()), Map.class);
            return response.getBody() != null ? response.getBody() : Collections.emptyMap();
        } catch (Exception e) {
            log.error("Error fetching languages for {}/{}: {}", owner, repo, e.getMessage());
            return Collections.emptyMap();
        }
    }

    public Map<String, Object> getContributors(String owner, String repo) {
        String url = baseUrl + "/repos/" + owner + "/" + repo + "/contributors";
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(getHeaders()), Map.class);
            return response.getBody() != null ? response.getBody() : Collections.emptyMap();
        } catch (Exception e) {
            log.error("Error fetching contributors for {}/{}: {}", owner, repo, e.getMessage());
            return Collections.emptyMap();
        }
    }
}

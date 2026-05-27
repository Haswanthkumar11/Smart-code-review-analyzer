package com.codeanalyzer.service;

import com.codeanalyzer.client.GitHubClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class GitHubService {

    private final GitHubClient gitHubClient;

    public Map<String, Object> getRepositoryDetails(String owner, String repo) {
        Map<String, Object> repoData = gitHubClient.getRepository(owner, repo);
        Map<String, Object> languages = gitHubClient.getLanguages(owner, repo);

        Map<String, Object> result = new HashMap<>(repoData);
        result.put("languages", languages);
        return result;
    }

    public List<Map> getOpenPullRequests(String owner, String repo) {
        return gitHubClient.getPullRequests(owner, repo, "open");
    }

    public List<Map> getRecentCommits(String owner, String repo) {
        return gitHubClient.getCommits(owner, repo);
    }

    public double calculatePRRiskScore(Map<String, Object> pr) {
        double score = 0.0;

        // Factor 1: Number of changed files
        Object changedFiles = pr.get("changed_files");
        if (changedFiles instanceof Integer cf) {
            if (cf > 20) score += 30;
            else if (cf > 10) score += 20;
            else if (cf > 5) score += 10;
        }

        // Factor 2: Additions vs Deletions ratio
        Object additions = pr.get("additions");
        Object deletions = pr.get("deletions");
        if (additions instanceof Integer add && deletions instanceof Integer del) {
            int total = add + del;
            if (total > 1000) score += 30;
            else if (total > 500) score += 20;
            else if (total > 200) score += 10;
        }

        // Factor 3: No reviewers assigned
        Object requestedReviewers = pr.get("requested_reviewers");
        if (requestedReviewers instanceof List<?> reviewers && reviewers.isEmpty()) {
            score += 20;
        }

        // Factor 4: Draft PR going to main
        Boolean draft = (Boolean) pr.getOrDefault("draft", false);
        if (Boolean.TRUE.equals(draft)) score += 10;

        return Math.min(score, 100.0);
    }

    public List<Map<String, Object>> analyzeAllPRs(String owner, String repo) {
        List<Map> pullRequests = gitHubClient.getPullRequests(owner, repo, "open");
        List<Map<String, Object>> analyzed = new ArrayList<>();

        for (Map pr : pullRequests) {
            Map<String, Object> analysis = new HashMap<>(pr);
            analysis.put("riskScore", calculatePRRiskScore(pr));
            analyzed.add(analysis);
        }

        return analyzed;
    }

    public boolean validateRepository(String owner, String repo) {
        Map<String, Object> repoData = gitHubClient.getRepository(owner, repo);
        return !repoData.isEmpty() && repoData.containsKey("id");
    }
}

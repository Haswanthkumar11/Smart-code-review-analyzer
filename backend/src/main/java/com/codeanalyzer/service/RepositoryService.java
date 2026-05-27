package com.codeanalyzer.service;

import com.codeanalyzer.dto.RepositoryDto;
import com.codeanalyzer.entity.RepositoryEntity;
import com.codeanalyzer.entity.User;
import com.codeanalyzer.exception.BadRequestException;
import com.codeanalyzer.exception.ResourceNotFoundException;
import com.codeanalyzer.repository.AnalysisReportRepository;
import com.codeanalyzer.repository.RepositoryRepository;
import com.codeanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RepositoryService {

    private final RepositoryRepository repositoryRepository;
    private final UserRepository userRepository;
    private final AnalysisReportRepository reportRepository;
    private final GitHubService gitHubService;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public RepositoryDto.Response addRepository(RepositoryDto.AddRequest request) {
        User user = getCurrentUser();

        if (repositoryRepository.existsByGithubUrlAndUserId(request.getGithubUrl(), user.getId())) {
            throw new BadRequestException("Repository already added");
        }

        boolean valid = gitHubService.validateRepository(request.getOwner(), request.getRepoName());
        if (!valid) {
            throw new BadRequestException("GitHub repository not found or inaccessible");
        }

        RepositoryEntity repo = RepositoryEntity.builder()
                .repoName(request.getRepoName())
                .githubUrl(request.getGithubUrl())
                .branch(request.getBranch())
                .owner(request.getOwner())
                .user(user)
                .build();

        return mapToDto(repositoryRepository.save(repo));
    }

    public List<RepositoryDto.Response> getAllRepositories() {
        User user = getCurrentUser();
        return repositoryRepository.findByUserId(user.getId())
                .stream().map(this::mapToDto).toList();
    }

    public RepositoryDto.Response getRepository(Long id) {
        User user = getCurrentUser();
        RepositoryEntity repo = repositoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Repository not found"));
        if (!repo.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied");
        }
        return mapToDto(repo);
    }

    public void deleteRepository(Long id) {
        User user = getCurrentUser();
        RepositoryEntity repo = repositoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Repository not found"));
        if (!repo.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied");
        }
        repositoryRepository.delete(repo);
    }

    private RepositoryDto.Response mapToDto(RepositoryEntity repo) {
        RepositoryDto.Response dto = new RepositoryDto.Response();
        dto.setId(repo.getId());
        dto.setRepoName(repo.getRepoName());
        dto.setGithubUrl(repo.getGithubUrl());
        dto.setBranch(repo.getBranch());
        dto.setOwner(repo.getOwner());
        dto.setRepoKey(repo.getRepoKey());
        dto.setCreatedAt(repo.getCreatedAt());
        dto.setLastAnalyzed(repo.getLastAnalyzed());

        reportRepository.findTopByRepositoryIdOrderByScannedAtDesc(repo.getId()).ifPresent(latest -> {
            dto.setQualityGateStatus(latest.getQualityGateStatus());
            dto.setLatestCoverage(latest.getCoverage());
            dto.setLatestBugs(latest.getBugs());
            dto.setLatestVulnerabilities(latest.getVulnerabilities());
            dto.setRiskScore(latest.getRiskScore());
        });

        return dto;
    }
}

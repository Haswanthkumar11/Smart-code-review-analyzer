package com.codeanalyzer.repository;

import com.codeanalyzer.entity.RepositoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepositoryRepository extends JpaRepository<RepositoryEntity, Long> {
    List<RepositoryEntity> findByUserId(Long userId);
    Optional<RepositoryEntity> findByGithubUrl(String githubUrl);
    Boolean existsByGithubUrlAndUserId(String githubUrl, Long userId);
}

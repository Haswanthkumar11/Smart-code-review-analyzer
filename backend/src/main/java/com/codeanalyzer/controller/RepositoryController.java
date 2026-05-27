package com.codeanalyzer.controller;

import com.codeanalyzer.dto.ApiResponse;
import com.codeanalyzer.dto.RepositoryDto;
import com.codeanalyzer.service.RepositoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/repository")
@RequiredArgsConstructor
@Tag(name = "Repository Management")
@SecurityRequirement(name = "bearerAuth")
public class RepositoryController {

    private final RepositoryService repositoryService;

    @PostMapping("/add")
    @Operation(summary = "Add a GitHub repository for analysis")
    public ResponseEntity<ApiResponse<RepositoryDto.Response>> addRepository(
            @Valid @RequestBody RepositoryDto.AddRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Repository added", repositoryService.addRepository(request)));
    }

    @GetMapping("/all")
    @Operation(summary = "Get all repositories for the current user")
    public ResponseEntity<ApiResponse<List<RepositoryDto.Response>>> getAllRepositories() {
        return ResponseEntity.ok(ApiResponse.success(repositoryService.getAllRepositories()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a specific repository")
    public ResponseEntity<ApiResponse<RepositoryDto.Response>> getRepository(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(repositoryService.getRepository(id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a repository")
    public ResponseEntity<ApiResponse<Void>> deleteRepository(@PathVariable Long id) {
        repositoryService.deleteRepository(id);
        return ResponseEntity.ok(ApiResponse.success("Repository deleted", null));
    }
}

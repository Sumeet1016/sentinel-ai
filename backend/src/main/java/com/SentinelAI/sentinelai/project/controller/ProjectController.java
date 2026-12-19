package com.SentinelAI.sentinelai.project.controller;


import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

import com.SentinelAI.sentinelai.common.response.ApiResponse;
import com.SentinelAI.sentinelai.project.dto.CreateProjectRequest;
import com.SentinelAI.sentinelai.project.dto.ProjectResponse;
import com.SentinelAI.sentinelai.project.dto.UpdateProjectRequest;
import com.SentinelAI.sentinelai.project.service.ProjectService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectResponse>> createProject(
            @Valid @RequestBody CreateProjectRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        ProjectResponse project = projectService.createProject(
                request,
                userDetails.getUsername()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Project created successfully",
                        project
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProjectResponse>>> getAllProjects(
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        List<ProjectResponse> projects =
                projectService.getAllProjects(
                        userDetails.getUsername()
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Projects fetched successfully",
                        projects
                )
        );
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ApiResponse<ProjectResponse>> getProjectById(
            @PathVariable Long projectId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        ProjectResponse project = projectService.getProjectById(
                projectId,
                userDetails.getUsername()
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Project fetched successfully",
                        project
                )
        );
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ApiResponse<ProjectResponse>> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        ProjectResponse project = projectService.updateProject(
                projectId,
                request,
                userDetails.getUsername()
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Project updated successfully",
                        project
                )
        );
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable Long projectId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        projectService.deleteProject(
                projectId,
                userDetails.getUsername()
        );

        return ResponseEntity.noContent().build();
    }
}

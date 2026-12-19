package com.SentinelAI.sentinelai.project.dto;


import com.SentinelAI.sentinelai.project.entity.ProjectEnvironment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateProjectRequest(

        @NotBlank(message = "Project name is required")
        @Size(max = 100, message = "Project name cannot exceed 100 characters")
        String name,

        @Size(max = 500, message = "Description cannot exceed 500 characters")
        String description,

        @NotNull(message = "Environment is required")
        ProjectEnvironment environment

) {
}

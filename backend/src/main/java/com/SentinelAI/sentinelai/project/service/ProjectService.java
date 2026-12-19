package com.SentinelAI.sentinelai.project.service;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.SentinelAI.sentinelai.auth.entity.User;
import com.SentinelAI.sentinelai.auth.repository.UserRepository;
import com.SentinelAI.sentinelai.project.dto.CreateProjectRequest;
import com.SentinelAI.sentinelai.project.dto.ProjectResponse;
import com.SentinelAI.sentinelai.project.dto.UpdateProjectRequest;
import com.SentinelAI.sentinelai.project.entity.Project;
import com.SentinelAI.sentinelai.project.repository.ProjectRepository;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(
            ProjectRepository projectRepository,
            UserRepository userRepository
    ) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ProjectResponse createProject(
            CreateProjectRequest request,
            String email
    ) {

        User user = getUserByEmail(email);

        String projectName = request.name().trim();

        if (projectRepository.existsByUserIdAndNameIgnoreCase(
                user.getId(), projectName)) {
            throw new IllegalArgumentException(
                    "Project with this name already exists"
            );
        }

        Project project = new Project();

        project.setUser(user);
        project.setName(projectName);
        project.setDescription(request.description());
        project.setEnvironment(request.environment());

        Project savedProject = projectRepository.save(project);

        return mapToResponse(savedProject);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects(String email) {

        User user = getUserByEmail(email);

        return projectRepository.findAllByUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(
            Long projectId,
            String email
    ) {

        User user = getUserByEmail(email);

        Project project = getOwnedProject(projectId, user.getId());

        return mapToResponse(project);
    }

    @Transactional
    public ProjectResponse updateProject(
            Long projectId,
            UpdateProjectRequest request,
            String email
    ) {

        User user = getUserByEmail(email);

        Project project = getOwnedProject(projectId, user.getId());

        String projectName = request.name().trim();

        boolean duplicate = projectRepository
                .existsByUserIdAndNameIgnoreCase(
                        user.getId(), projectName
                );

        if (duplicate && !project.getName().equalsIgnoreCase(projectName)) {
            throw new IllegalArgumentException(
                    "Project with this name already exists"
            );
        }

        project.setName(projectName);
        project.setDescription(request.description());
        project.setEnvironment(request.environment());

        Project updatedProject = projectRepository.save(project);

        return mapToResponse(updatedProject);
    }

    @Transactional
    public void deleteProject(Long projectId, String email) {

        User user = getUserByEmail(email);

        Project project = getOwnedProject(projectId, user.getId());

        projectRepository.delete(project);
    }

    private User getUserByEmail(String email) {

        return userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElseThrow(() ->
                new IllegalArgumentException("User not found")
        );
    }

    private Project getOwnedProject(Long projectId, Long userId) {

        return projectRepository.findByIdAndUserId(
                projectId, userId
        ).orElseThrow(() ->
                new IllegalArgumentException("Project not found")
        );
    }

    private ProjectResponse mapToResponse(Project project) {

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getEnvironment(),
                project.getCreatedAt()
        );
    }
}

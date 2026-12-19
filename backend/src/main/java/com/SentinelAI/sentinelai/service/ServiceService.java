
package com.SentinelAI.sentinelai.service;

import com.SentinelAI.sentinelai.auth.entity.User;
import com.SentinelAI.sentinelai.auth.repository.UserRepository;
import com.SentinelAI.sentinelai.project.entity.Project;
import com.SentinelAI.sentinelai.project.repository.ProjectRepository;
import com.SentinelAI.sentinelai.service.dto.request.CreateServiceRequest;
import com.SentinelAI.sentinelai.service.dto.request.UpdateServiceRequest;
import com.SentinelAI.sentinelai.service.dto.response.ServiceResponse;
import com.SentinelAI.sentinelai.service.repository.ServiceRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class ServiceService {

    private final ServiceRepository serviceRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ServiceService(
            ServiceRepository serviceRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository
    ) {
        this.serviceRepository = serviceRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public ServiceResponse createService(
            Long projectId,
            String email,
            CreateServiceRequest request
    ) {
        Project project = getOwnedProject(projectId, email);

        String serviceName = request.name().trim();

        if (serviceRepository.existsByProjectIdAndNameIgnoreCase(
                projectId, serviceName)) {
            throw new IllegalArgumentException(
                    "Service already exists in this project"
            );
        }

        com.SentinelAI.sentinelai.service.entity.Service service =
                new com.SentinelAI.sentinelai.service.entity.Service();

        service.setProject(project);
        service.setName(serviceName);
        service.setDescription(request.description());

        return mapToResponse(serviceRepository.save(service));
    }

    @Transactional
    public List<ServiceResponse> getAllServices(
            Long projectId,
            String email
    ) {
        getOwnedProject(projectId, email);

        return serviceRepository.findAllByProjectId(projectId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ServiceResponse getServiceById(
            Long projectId,
            Long serviceId,
            String email
    ) {
        getOwnedProject(projectId, email);

        com.SentinelAI.sentinelai.service.entity.Service service =
                serviceRepository.findByIdAndProjectId(
                        serviceId, projectId
                ).orElseThrow(() ->
                        new IllegalArgumentException("Service not found"));

        return mapToResponse(service);
    }

    public ServiceResponse updateService(
            Long projectId,
            Long serviceId,
            String email,
            UpdateServiceRequest request
    ) {
        getOwnedProject(projectId, email);

        com.SentinelAI.sentinelai.service.entity.Service service =
                serviceRepository.findByIdAndProjectId(
                        serviceId, projectId
                ).orElseThrow(() ->
                        new IllegalArgumentException("Service not found"));

        String newName = request.name().trim();

        boolean duplicate =
                serviceRepository.existsByProjectIdAndNameIgnoreCase(
                        projectId, newName
                );

        if (duplicate && !service.getName().equalsIgnoreCase(newName)) {
            throw new IllegalArgumentException(
                    "Service already exists in this project"
            );
        }

        service.setName(newName);
        service.setDescription(request.description());

        return mapToResponse(serviceRepository.save(service));
    }

    public void deleteService(
            Long projectId,
            Long serviceId,
            String email
    ) {
        getOwnedProject(projectId, email);

        com.SentinelAI.sentinelai.service.entity.Service service =
                serviceRepository.findByIdAndProjectId(
                        serviceId, projectId
                ).orElseThrow(() ->
                        new IllegalArgumentException("Service not found"));

        serviceRepository.delete(service);
    }

    private Project getOwnedProject(Long projectId, String email) {

        User user = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        return projectRepository.findByIdAndUserId(
                projectId, user.getId()
        ).orElseThrow(() ->
                new IllegalArgumentException("Project not found"));
    }

    private ServiceResponse mapToResponse(
            com.SentinelAI.sentinelai.service.entity.Service service
    ) {
        return new ServiceResponse(
                service.getId(),
                service.getProject().getId(),
                service.getName(),
                service.getDescription(),
                service.getCreatedAt()
        );
    }
}

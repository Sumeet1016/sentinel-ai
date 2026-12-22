package com.SentinelAI.sentinelai.incident.controller;



import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.SentinelAI.sentinelai.common.response.ApiResponse;
import com.SentinelAI.sentinelai.incident.dto.IncidentPageResponse;
import com.SentinelAI.sentinelai.incident.dto.IncidentResponse;
import com.SentinelAI.sentinelai.incident.entity.IncidentStatus;
import com.SentinelAI.sentinelai.incident.service.IncidentQueryService;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class IncidentController {

    private final IncidentQueryService incidentQueryService;

    public IncidentController(
            IncidentQueryService incidentQueryService
    ) {
        this.incidentQueryService = incidentQueryService;
    }

    // Get all incidents for a project.
    @GetMapping("/projects/{projectId}/incidents")
    public ResponseEntity<ApiResponse<List<IncidentResponse>>>
    getProjectIncidents(
            @PathVariable Long projectId,
            @RequestParam(required = false) IncidentStatus status,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        List<IncidentResponse> incidents =
                incidentQueryService.getProjectIncidents(
                        projectId,
                        userDetails.getUsername(),
                        status
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Incidents fetched successfully",
                        incidents
                )
        );
    }

    // Get a particular incident.
    @GetMapping("/incidents/{incidentId}")
    public ResponseEntity<ApiResponse<IncidentResponse>>
    getIncidentById(
            @PathVariable Long incidentId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        IncidentResponse incident =
                incidentQueryService.getIncidentById(
                        incidentId,
                        userDetails.getUsername()
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Incident fetched successfully",
                        incident
                )
        );
    }


@GetMapping("/projects/{projectId}/incidents/page")
public ResponseEntity<ApiResponse<IncidentPageResponse>>
getProjectIncidentsPaged(
        @PathVariable Long projectId,
        @RequestParam(required = false) IncidentStatus status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @AuthenticationPrincipal UserDetails userDetails
) {

    IncidentPageResponse incidents =
            incidentQueryService.getProjectIncidentsPaged(
                    projectId,
                    userDetails.getUsername(),
                    status,
                    page,
                    size
            );

    return ResponseEntity.ok(
            ApiResponse.success(
                    "Incidents fetched successfully",
                    incidents
            )
    );
}

}

